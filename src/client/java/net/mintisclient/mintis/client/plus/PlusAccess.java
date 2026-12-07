package net.mintisclient.mintis.client.plus;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mintisclient.mintis.MintisClient;
import net.mintisclient.mintis.client.network.MintisServerClient;
import net.mintisclient.mintis.config.MintisPaths;

import java.io.InputStream;
import java.net.URI;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.PublicKey;
import java.security.Signature;
import java.security.spec.X509EncodedKeySpec;
import java.time.Duration;
import java.util.Base64;

/**
 * Whether this player has Mintis+ (and whether the owner gave them the Addons), even offline. The server
 * hands a signed proof ({@code v1.<payload>.<signature>}, Ed25519, valid for a week at most) to members and
 * to the players the owner picked; it's saved in {@code config/mintis-plus.json} and checked here against the
 * public key built into the mod: right signature, this account's UUID, not expired. {@link #allowed()} is
 * Mintis+ itself (Clips Pro and the other local perks), {@link #addonsAllowed()} the separate Addons claim.
 * The proof is fetched each time you start the game (and by the launcher), so a membership that ends stops
 * unlocking anything within a week even if you never go online.
 */
public final class PlusAccess {

	private static volatile String reason = "";

	private PlusAccess() {
	}

	private static Path file() {
		return MintisPaths.config().resolve("mintis-plus.json");
	}

	/** True if a valid Mintis+ proof for the account the game runs as is on disk. */
	public static boolean allowed() {
		JsonObject payload = payload();
		// Proofs from before the Addons became invite-only carry no "plus" field - they were all members.
		if (payload != null && payload.has("plus") && !payload.get("plus").getAsBoolean()) {
			reason = "No Mintis+ membership.";
			return false;
		}
		return payload != null;
	}

	/** True if the proof on disk says the owner gave this account the Addons. */
	public static boolean addonsAllowed() {
		JsonObject payload = payload();
		if (payload != null && !(payload.has("addons") && payload.get("addons").getAsBoolean())) {
			reason = "Not available for this account.";
			return false;
		}
		return payload != null;
	}

	/** The checked proof's payload, or null (and {@link #reason()} says why). */
	private static JsonObject payload() {
		try {
			Path file = file();
			if (!Files.exists(file)) {
				reason = "No Mintis+ proof yet - open Mintis Client once while signed in with Mintis+.";
				return null;
			}
			JsonObject saved = JsonParser.parseString(Files.readString(file, StandardCharsets.UTF_8)).getAsJsonObject();
			String token = saved.get("token").getAsString();
			String[] parts = token.split("\\.");
			if (parts.length != 3 || !parts[0].equals("v1")) {
				reason = "Unreadable Mintis+ proof.";
				return null;
			}
			Signature verify = Signature.getInstance("Ed25519");
			verify.initVerify(publicKey());
			verify.update((parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8));
			if (!verify.verify(Base64.getUrlDecoder().decode(parts[2]))) {
				reason = "The Mintis+ proof isn't genuine.";
				return null;
			}
			JsonObject payload = JsonParser.parseString(new String(Base64.getUrlDecoder().decode(parts[1]), StandardCharsets.UTF_8)).getAsJsonObject();
			String me = MintisServerClient.sessionUuid();
			if (me == null || !me.equalsIgnoreCase(payload.get("uuid").getAsString().replace("-", ""))) {
				reason = "The Mintis+ proof is for another account.";
				return null;
			}
			if (payload.get("until").getAsLong() < System.currentTimeMillis()) {
				reason = "Your Mintis+ proof has expired - go online with Mintis Client to renew it (or subscribe again).";
				return null;
			}
			reason = "";
			return payload;
		} catch (Exception e) {
			reason = "Couldn't check Mintis+: " + e.getMessage();
			return null;
		}
	}

	/** Why {@link #allowed()} last said no (empty when it said yes). */
	public static String reason() {
		return reason;
	}

	private static PublicKey publicKey() throws Exception {
		try (InputStream in = PlusAccess.class.getResourceAsStream("/assets/mintis-client/plus/public.key")) {
			byte[] der = Base64.getDecoder().decode(new String(in.readAllBytes(), StandardCharsets.UTF_8).trim());
			return KeyFactory.getInstance("Ed25519").generatePublic(new X509EncodedKeySpec(der));
		}
	}

	/** Fetches a fresh proof from the server (members only) and saves it; in the background. */
	public static void refresh() {
		String base = MintisServerClient.serverBaseUrl();
		String session = MintisServerClient.sessionToken();
		if (base == null || session == null) {
			return;
		}
		Thread.ofVirtual().name("mintis-plus-token").start(() -> {
			try {
				HttpRequest request = HttpRequest.newBuilder(URI.create(base + "/v1/plus/token")).timeout(Duration.ofSeconds(15))
						.header("Authorization", "Bearer " + session).GET().build();
				HttpResponse<String> response = MintisServerClient.HTTP.send(request, HttpResponse.BodyHandlers.ofString());
				if (response.statusCode() == 403) {
					// Not a member (any more) and no Addons: an old proof mustn't keep unlocking things for its last days.
					Files.deleteIfExists(file());
					return;
				}
				if (response.statusCode() != 200) {
					return;
				}
				JsonObject answer = JsonParser.parseString(response.body()).getAsJsonObject();
				JsonObject out = new JsonObject();
				out.addProperty("token", answer.get("token").getAsString());
				Files.createDirectories(file().getParent());
				Files.writeString(file(), out.toString(), StandardCharsets.UTF_8);
			} catch (Exception e) {
				MintisClient.LOGGER.debug("Couldn't refresh the Mintis+ proof: {}", e.toString());
			}
		});
	}
}
