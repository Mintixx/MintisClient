package net.mintisclient.mintis.client.network;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mintisclient.mintis.MintisClient;
import net.mintisclient.mintis.client.auth.MintisAccountAuth;
import net.mintisclient.mintis.client.cosmetics.CapeDefinition;
import net.mintisclient.mintis.client.cosmetics.CapeManager;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

/**
 * Talks to a self-hosted Mintis Client server (see {@code /server}) so this
 * client and others running Mintis Client can see each other's badge/cape.
 * Runs entirely on its own background scheduler - never touches the render
 * thread - and degrades to a no-op the moment {@link MintisNetworkConfig}
 * isn't configured, so a player who's never set a server URL sees zero
 * behavior change.
 *
 * <p>The identity handshake ({@link #authenticate}) is the same
 * join-a-server / hasJoined flow real Minecraft servers use for online-mode
 * auth: the client's real access token is only ever sent to Mojang, never to
 * this server (see server/MojangSessionVerifier.java for the other half).
 * The token comes from the running game's own session ({@link
 * GameSessionReader}) - that's what makes this work no matter which launcher
 * started the game - with the Mintis launcher's {@code account.json} only as a
 * fallback for refreshing an expired token of that same account.
 */
public final class MintisServerClient {

	/** Extra heartbeat fields from features outside the core (dev build: the pet you have out). */
	public static final java.util.List<java.util.function.Consumer<JsonObject>> HEARTBEAT_EXTRAS = new java.util.concurrent.CopyOnWriteArrayList<>();
	/** Called with the online list's users after each poll (dev build: other players' pets). */
	public static final java.util.List<java.util.function.Consumer<com.google.gson.JsonArray>> ONLINE_LISTENERS = new java.util.concurrent.CopyOnWriteArrayList<>();

	// Deliberately independent of the server-advertised heartbeat interval
	// (see VerifyResponse#heartbeatIntervalSeconds) - a short, fixed period
	// keeps newly-joined players' badges appearing quickly for everyone else
	// without needing to coordinate the two sides' timing.
	private static final long TICK_INTERVAL_SECONDS = 20;
	/** Other players' cosmetics are fetched this often (the public /v1/online list, cheap) - 20 s felt laggy. */
	private static final long POLL_INTERVAL_SECONDS = 5;
	private static final java.util.concurrent.atomic.AtomicBoolean SYNC_QUEUED = new java.util.concurrent.atomic.AtomicBoolean();
	// Mojang rate-limits session/minecraft/join; a failing auth used to be
	// retried every single tick (20s) forever.
	private static final long AUTH_RETRY_MILLIS = 120_000;

	public static final HttpClient HTTP = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build();

	private static final AtomicReference<String> sessionToken = new AtomicReference<>();
	private static volatile String authenticatedUuid;
	private static volatile long nextAuthAttemptMillis;
	private static ScheduledExecutorService scheduler;

	/**
	 * Human-readable connection state for the UI (Friends screen, Mintis Network settings) - this
	 * used to fail silently at debug log level, so an unreachable server (e.g. the reverse proxy
	 * answering 502 because the backend was down) just looked like "nobody else has Mintis".
	 */
	private static volatile String status = "Not connected";
	private static volatile boolean warnedUnreachable;

	/** Whether a custom (non-Store) equipped cape is uploaded and shown to other Mintis users - see {@code MintisNetworkModule}. */
	public static volatile boolean shareCustomCapes = true;

	private MintisServerClient() {
	}

	/** Thrown for a non-2xx reply, so callers can tell "server said no" (e.g. 401) apart from "couldn't reach it". */
	public static final class HttpStatusException extends java.io.IOException {
		public final int status;

		public HttpStatusException(int status, String message) {
			super(message);
			this.status = status;
		}
	}

	public static String status() {
		return status;
	}

	public static boolean isRunning() {
		return scheduler != null;
	}

	/** The live session token, or null until authenticated - shared with {@link SocialClient}. */
	/** The (dashless) UUID the game is signed in as, or null for offline / dev sessions. */
	public static String sessionUuid() {
		return GameSessionReader.read().map(ActiveAccountReader.Account::uuid).orElse(null);
	}

	public static String sessionToken() {
		return sessionToken.get();
	}

	/** Dashless uuid of the authenticated account, or null. */
	public static String authenticatedUuid() {
		return authenticatedUuid;
	}

	/** "Retry" on the Friends screen: try signing in again right away instead of waiting for the next retry slot. */
	public static void retryNow() {
		nextAuthAttemptMillis = 0;
		ScheduledExecutorService current = scheduler;
		if (current != null) {
			current.execute(MintisServerClient::tick);
		}
		SocialClient.wake();
	}

	/** Called by {@link SocialClient} when the server rejects the token, so the next tick re-authenticates. */
	static void invalidateSession(String token) {
		sessionToken.compareAndSet(token, null);
	}

	private static void reportReachable(String message) {
		status = message;
		warnedUnreachable = false;
	}

	private static void reportUnreachable(String message, Exception cause) {
		status = message;
		if (!warnedUnreachable) {
			warnedUnreachable = true;
			MintisClient.LOGGER.warn("Mintis Network: {} ({})", message, cause.getMessage());
		} else {
			MintisClient.LOGGER.debug("Mintis Network sync failed", cause);
		}
	}

	public static synchronized void start() {
		if (scheduler != null) {
			return;
		}
		status = "Connecting...";
		SocialClient.start();
		nextAuthAttemptMillis = 0;
		scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
			Thread thread = new Thread(r, "mintis-server-client");
			thread.setDaemon(true);
			return thread;
		});
		scheduler.scheduleWithFixedDelay(MintisServerClient::tick, 0, TICK_INTERVAL_SECONDS, TimeUnit.SECONDS);
		scheduler.scheduleWithFixedDelay(() -> {
			String base = serverBaseUrl();
			if (base != null && sessionToken.get() != null) {
				poll(base);
				fetchOfflineLooks(base);
			}
		}, POLL_INTERVAL_SECONDS, POLL_INTERVAL_SECONDS, TimeUnit.SECONDS);
	}

	/**
	 * You changed what you wear (cape, wings, aura or their settings): publish it right away instead of at the next
	 * 20-second heartbeat. Changes within a quarter second are sent together.
	 */
	public static synchronized void syncSoon() {
		if (scheduler == null || !SYNC_QUEUED.compareAndSet(false, true)) {
			return;
		}
		scheduler.schedule(() -> {
			SYNC_QUEUED.set(false);
			tick();
		}, 250, TimeUnit.MILLISECONDS);
	}

	public static synchronized void stop() {
		if (scheduler == null) {
			return;
		}
		scheduler.shutdownNow();
		scheduler = null;
		SocialClient.stop();
		status = "Disabled";
		String token = sessionToken.getAndSet(null);
		authenticatedUuid = null;
		MintisUserRegistry.clear();
		if (token != null) {
			// Best-effort "going offline now" rather than waiting out the
			// server's own session TTL - fire-and-forget on a throwaway
			// thread since the module's disabling right now and shouldn't
			// block on it.
			Thread.ofVirtual().start(() -> endSessionQuietly(token));
		}
	}

	private static Boolean online;

	/** Whether a server is configured at all (read once per game start). Online-only buttons hide without one. */
	public static boolean online() {
		if (online == null) {
			online = serverBaseUrl() != null;
		}
		return online;
	}

	/** The configured server's base URL, or null if none - shared with {@code RemoteCapeCache}'s downloads. */
	public static String serverBaseUrl() {
		MintisNetworkConfig config = MintisNetworkConfig.load();
		return config.isConfigured() ? config.normalizedUrl() : null;
	}

	private static void tick() {
		try {
			String base = serverBaseUrl();
			if (base == null) {
				return;
			}
			// Switched accounts in-game (e.g. the session fixer) - the old
			// session would keep badging the previous account's name.
			Optional<ActiveAccountReader.Account> gameAccount = GameSessionReader.read();
			if (sessionToken.get() != null && gameAccount.isPresent()
					&& !gameAccount.get().uuid().equals(authenticatedUuid)) {
				String old = sessionToken.getAndSet(null);
				endSessionQuietly(old);
			}
			if (sessionToken.get() == null) {
				authenticate(base, gameAccount);
			}
			String token = sessionToken.get();
			if (token == null) {
				if (gameAccount.isEmpty() && ActiveAccountReader.read().isEmpty()) {
					status = "Offline account - sign in with a Microsoft account to use Mintis Network";
				}
				return;
			}
			String capeId = publishedCapeId(base, token);
			try {
				String accepted = heartbeat(base, token, capeId);
				if (capeId != null && capeId.startsWith(CustomCapeUploader.CUSTOM_PREFIX) && !capeId.equals(accepted)) {
					// Server no longer has our upload (data reset, or removed) - forget the mapping
					// so the next tick re-uploads (a removed/banned cape is then refused for good).
					CustomCapeUploader.forget(capeId);
				}
			} catch (HttpStatusException e) {
				if (e.status == 401) {
					sessionToken.compareAndSet(token, null);
				}
				return;
			}
			poll(base);
			fetchOfflineLooks(base);
			reportReachable("Connected");
		} catch (HttpStatusException e) {
			reportUnreachable(e.status >= 500
					? "Mintis server is down (HTTP " + e.status + ") - try again later"
					: "Mintis server rejected the request (HTTP " + e.status + ")", e);
		} catch (Exception e) {
			// Network blips land here - keep the session token, just try again next tick.
			reportUnreachable("Can't reach the Mintis server", e);
		}
	}

	/** Store capes publish their catalog id; a custom cape publishes {@code custom:<hash>} after uploading it once. */
	private static String publishedCapeId(String base, String token) {
		Optional<CapeDefinition> equipped = CapeManager.equipped();
		if (equipped.isEmpty()) {
			return null;
		}
		CapeDefinition definition = equipped.get();
		if (definition.sourceItemId() != null && !definition.sourceItemId().isBlank()) {
			return definition.sourceItemId();
		}
		if (!shareCustomCapes) {
			return null;
		}
		return CustomCapeUploader.publishedIdFor(base, token, definition);
	}

	private static void authenticate(String base, Optional<ActiveAccountReader.Account> gameAccount) {
		long now = System.currentTimeMillis();
		if (now < nextAuthAttemptMillis) {
			return;
		}
		nextAuthAttemptMillis = now + AUTH_RETRY_MILLIS;

		if (gameAccount.isPresent() && tryAuthenticate(base, gameAccount.get())) {
			nextAuthAttemptMillis = 0;
			return;
		}
		// The game's own token can expire in a very long session - the Mintis
		// launcher's saved account can refresh it, but only if it's the same
		// account actually playing (never badge someone else's name).
		Optional<ActiveAccountReader.Account> saved = ActiveAccountReader.read();
		if (saved.isEmpty()) {
			if (gameAccount.isEmpty()) {
				reportUnreachable("No signed-in Minecraft account to sign in to Mintis Network with", new IllegalStateException("no account"));
			}
			return;
		}
		String savedUuid = normalizeUuid(saved.get().uuid());
		if (gameAccount.isPresent() && !gameAccount.get().uuid().equals(savedUuid)) {
			return;
		}
		ActiveAccountReader.Account account = saved.get();
		if (!account.tokenLikelyValid()) {
			try {
				MintisAccountAuth.RefreshedSession refreshed = MintisAccountAuth.refreshActiveAccount();
				account = new ActiveAccountReader.Account(refreshed.uuid(), refreshed.username(), refreshed.accessToken(), Long.MAX_VALUE);
			} catch (MintisAccountAuth.AuthRefreshException e) {
				reportUnreachable("Your Minecraft sign-in expired - restart the game from the launcher", e);
				return;
			}
		}
		if (tryAuthenticate(base, account)) {
			nextAuthAttemptMillis = 0;
		}
	}

	private static boolean tryAuthenticate(String base, ActiveAccountReader.Account account) {
		String uuid = normalizeUuid(account.uuid());
		if (uuid == null || account.accessToken() == null || account.username() == null) {
			return false;
		}
		try {
			String serverId = requestChallenge(base, uuid, account.username());
			joinMojangSession(account.accessToken(), uuid, serverId);
			String token = verifySession(base, uuid, serverId);
			authenticatedUuid = uuid;
			sessionToken.set(token);
			// Fetch what you own right away - until then your equipped wings/cape couldn't be shown on you.
			StoreClient.refresh(true, null);
			// Signed in: the catalog now includes what you own (testing pairs the owner gave you too).
			net.mintisclient.mintis.client.cosmetics.CosmeticsCatalog.refresh(true);
			return true;
		} catch (HttpStatusException e) {
			reportUnreachable(e.status >= 500
					? "Mintis server is down (HTTP " + e.status + ") - try again later"
					: "Sign-in to the Mintis server failed (HTTP " + e.status + ")", e);
			return false;
		} catch (Exception e) {
			reportUnreachable("Sign-in to the Mintis server failed: " + e.getMessage(), e);
			return false;
		}
	}

	private static String requestChallenge(String base, String uuid, String username) throws Exception {
		JsonObject body = new JsonObject();
		body.addProperty("uuid", uuid);
		body.addProperty("username", username);
		body.addProperty("kind", "game");
		JsonObject response = postJson(base + "/v1/session/challenge", body);
		return requireString(response, "serverId");
	}

	/** Mojang's own "join a server" call - our server never sees this access token, only that this succeeded. */
	private static void joinMojangSession(String accessToken, String uuid, String serverId) throws Exception {
		JsonObject body = new JsonObject();
		body.addProperty("accessToken", accessToken);
		body.addProperty("selectedProfile", uuid);
		body.addProperty("serverId", serverId);
		HttpRequest request = HttpRequest.newBuilder(URI.create("https://sessionserver.mojang.com/session/minecraft/join"))
				.header("Content-Type", "application/json")
				.timeout(Duration.ofSeconds(15))
				.POST(HttpRequest.BodyPublishers.ofString(body.toString()))
				.build();
		HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
		if (response.statusCode() / 100 != 2) {
			throw new java.io.IOException("Mojang rejected the join request (" + response.statusCode() + ")");
		}
	}

	private static String verifySession(String base, String uuid, String serverId) throws Exception {
		JsonObject body = new JsonObject();
		body.addProperty("uuid", uuid);
		body.addProperty("serverId", serverId);
		body.addProperty("kind", "game");
		JsonObject response = postJson(base + "/v1/session/verify", body);
		return requireString(response, "sessionToken");
	}

	/** Returns the cape id the server actually accepted (null if it rejected/cleared it). */
	private static String heartbeat(String base, String token, String capeId) throws Exception {
		JsonObject body = new JsonObject();
		body.addProperty("sessionToken", token);
		if (capeId != null) {
			body.addProperty("capeId", capeId);
		}
		String wingsId = net.mintisclient.mintis.client.cosmetics.wings.WingsManager.networkValue();
		if (wingsId != null) {
			body.addProperty("wingsId", wingsId);
		}
		// Whether to show the + of Mintis+ on your badge to others (shared with the launcher's setting).
		body.addProperty("hidePlus", !PlusBadgeSetting.show());
		// The OG badge instead of the normal one (opt-in; the server only shows it for eligible accounts).
		body.addProperty("og", OgBadgeSetting.use());
		String auraId = net.mintisclient.mintis.client.cosmetics.aura.AuraManager.networkValue();
		if (auraId != null) {
			body.addProperty("auraId", auraId);
		}
		String wear = net.mintisclient.mintis.client.cosmetics.wear.WearManager.networkValue();
		if (wear != null) {
			body.addProperty("wear", wear);
		}
		String nameStyle = net.mintisclient.mintis.client.namestyle.NameStyles.networkValue();
		if (nameStyle != null) {
			body.addProperty("nameStyle", nameStyle);
		}
		String emote = net.mintisclient.mintis.client.emotes.Emotes.networkValue();
		if (emote != null) {
			body.addProperty("emote", emote);
		}
		for (var extra : HEARTBEAT_EXTRAS) {
			extra.accept(body);
		}
		JsonObject response = postJson(base + "/v1/heartbeat", body);
		if (response.has("ogEligible")) {
			OgBadgeSetting.setEligible(response.get("ogEligible").getAsBoolean());
		}
		// Older servers don't echo the cape back - treat that as "accepted as sent".
		if (!response.has("capeId")) {
			return capeId;
		}
		return response.get("capeId").isJsonNull() ? null : response.get("capeId").getAsString();
	}

	// The online list as last merged (uuid -> entry) and its feed version; a newer server answers ?since= with only
	// what changed, so a quiet poll is ~100 bytes instead of the whole list. Older servers just send the full list.
	private static final Map<String, JsonObject> ONLINE = new java.util.LinkedHashMap<>();
	private static long onlineVersion = -1;
	private static String onlineBase;

	private static synchronized void poll(String base) {
		try {
			if (!base.equals(onlineBase)) {
				onlineBase = base;
				onlineVersion = -1;
				ONLINE.clear();
			}
			String url = base + "/v1/online" + (onlineVersion >= 0 ? "?since=" + onlineVersion : "");
			HttpRequest request = HttpRequest.newBuilder(URI.create(url))
					.timeout(Duration.ofSeconds(10))
					.header("Accept-Encoding", "gzip")
					.GET()
					.build();
			HttpResponse<byte[]> response = HTTP.send(request, HttpResponse.BodyHandlers.ofByteArray());
			if (response.statusCode() / 100 != 2) {
				return;
			}
			byte[] body = response.body();
			if (response.headers().firstValue("Content-Encoding").map(v -> v.equalsIgnoreCase("gzip")).orElse(false)) {
				try (var in = new java.util.zip.GZIPInputStream(new java.io.ByteArrayInputStream(body))) {
					body = in.readAllBytes();
				}
			}
			JsonObject json = JsonParser.parseString(new String(body, java.nio.charset.StandardCharsets.UTF_8)).getAsJsonObject();
			boolean delta = json.has("delta") && json.get("delta").isJsonPrimitive() && json.get("delta").getAsBoolean();
			boolean changed = false;
			if (!delta) {
				Map<String, JsonObject> full = new java.util.LinkedHashMap<>();
				for (var element : json.getAsJsonArray("users")) {
					JsonObject user = element.getAsJsonObject();
					String uuid = normalizeUuid(user.has("uuid") ? user.get("uuid").getAsString() : null);
					if (uuid != null) {
						full.put(uuid, user);
					}
				}
				changed = !full.equals(ONLINE);
				ONLINE.clear();
				ONLINE.putAll(full);
			} else {
				for (var element : json.getAsJsonArray("users")) {
					JsonObject user = element.getAsJsonObject();
					String uuid = normalizeUuid(user.has("uuid") ? user.get("uuid").getAsString() : null);
					if (uuid != null) {
						changed |= !user.equals(ONLINE.put(uuid, user));
					}
				}
				if (json.has("removed")) {
					for (var element : json.getAsJsonArray("removed")) {
						changed |= ONLINE.remove(normalizeUuid(element.getAsString())) != null;
					}
				}
			}
			onlineVersion = json.has("version") && json.get("version").isJsonPrimitive() ? json.get("version").getAsLong() : -1;
			if (!changed && onlineSeen) {
				return; // nothing new: the registry, emotes and pets are already up to date
			}
			onlineSeen = true;
			Map<String, MintisUserRegistry.Entry> entries = new HashMap<>();
			Map<String, String> emotes = new HashMap<>();
			com.google.gson.JsonArray users = new com.google.gson.JsonArray();
			for (Map.Entry<String, JsonObject> e : ONLINE.entrySet()) {
				String uuid = e.getKey();
				JsonObject user = e.getValue();
				users.add(user);
				String username = user.has("username") && !user.get("username").isJsonNull() ? user.get("username").getAsString() : null;
				if (user.has("emote") && !user.get("emote").isJsonNull()) {
					emotes.put(uuid, user.get("emote").getAsString());
				}
				if (username != null) {
					boolean plus = user.has("plus") && !user.get("plus").isJsonNull() && user.get("plus").getAsBoolean();
					boolean og = user.has("og") && !user.get("og").isJsonNull() && user.get("og").getAsBoolean();
					entries.put(uuid, new MintisUserRegistry.Entry(username, str(user, "capeId"), str(user, "wingsId"), str(user, "auraId"), plus,
							str(user, "nameStyle"), str(user, "wear"), og));
				}
			}
			MintisUserRegistry.replaceAll(entries);
			net.mintisclient.mintis.client.emotes.Emotes.onOnline(emotes);
			for (var listener : ONLINE_LISTENERS) {
				listener.accept(users);
			}
		} catch (Exception e) {
			onlineVersion = -1; // start over with the full list next time
			MintisClient.LOGGER.debug("Mintis Network online-list poll failed", e);
		}
	}

	private static boolean onlineSeen;

	private static void endSessionQuietly(String token) {
		try {
			JsonObject body = new JsonObject();
			body.addProperty("sessionToken", token);
			String base = serverBaseUrl();
			if (base != null) {
				postJson(base + "/v1/session/end", body);
			}
		} catch (Exception ignored) {
			// Not worth surfacing - the session will simply expire on its own.
		}
	}

	/**
	 * The last in-game look of players we see who aren't online with Mintis right now (they play on another client) - asked
	 * for in batches of up to 100 the render code queued (see MintisUserRegistry#offline). Failing is harmless.
	 */
	private static void fetchOfflineLooks(String base) {
		java.util.List<String> wanted = MintisUserRegistry.takeWanted(100);
		if (wanted.isEmpty()) {
			return;
		}
		try {
			JsonObject body = new JsonObject();
			com.google.gson.JsonArray uuids = new com.google.gson.JsonArray();
			wanted.forEach(uuids::add);
			body.add("uuids", uuids);
			JsonObject json = postJson(base + "/v1/cosmetics/of", body);
			Map<String, MintisUserRegistry.Entry> found = new HashMap<>();
			for (var element : json.getAsJsonArray("users")) {
				JsonObject user = element.getAsJsonObject();
				String uuid = normalizeUuid(user.has("uuid") ? user.get("uuid").getAsString() : null);
				if (uuid == null) {
					continue;
				}
				found.put(uuid, new MintisUserRegistry.Entry("", str(user, "capeId"), str(user, "wingsId"), str(user, "auraId"), false, null,
						str(user, "wear"), false));
			}
			MintisUserRegistry.putOffline(wanted, found);
		} catch (Exception e) {
			// older server or a network blip: they're asked for again later
		}
	}

	private static String str(JsonObject json, String field) {
		return json.has(field) && !json.get(field).isJsonNull() ? json.get(field).getAsString() : null;
	}

	static JsonObject postJson(String url, JsonObject payload) throws Exception {
		HttpRequest request = HttpRequest.newBuilder(URI.create(url))
				.header("Content-Type", "application/json")
				.header("Accept", "application/json")
				.timeout(Duration.ofSeconds(15))
				.POST(HttpRequest.BodyPublishers.ofString(payload.toString()))
				.build();
		HttpResponse<String> response = HTTP.send(request, HttpResponse.BodyHandlers.ofString());
		if (response.statusCode() / 100 != 2) {
			throw new HttpStatusException(response.statusCode(), "Mintis server returned " + response.statusCode() + ": " + response.body());
		}
		return JsonParser.parseString(response.body()).getAsJsonObject();
	}

	private static String requireString(JsonObject json, String field) throws java.io.IOException {
		if (!json.has(field) || json.get(field).isJsonNull()) {
			throw new java.io.IOException("Mintis server response missing \"" + field + "\"");
		}
		return json.get(field).getAsString();
	}

	static String normalizeUuid(String uuid) {
		if (uuid == null) {
			return null;
		}
		String normalized = uuid.replace("-", "").toLowerCase();
		return normalized.length() == 32 ? normalized : null;
	}
}
