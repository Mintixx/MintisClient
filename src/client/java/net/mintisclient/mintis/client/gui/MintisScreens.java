package net.mintisclient.mintis.client.gui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.mintisclient.mintis.config.MintisPaths;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Which of vanilla's screens Mintis replaces with its own (Settings > Mintis screens). Each one can be switched back to the
 * vanilla screen on its own; stored in {@code config/mintis-screens.json}, which the launcher writes too (first-setup
 * choice "Mintis or vanilla screens") - so it is re-read when it changes.
 *
 * <p>Until 1.6.0 these switches lived in {@code config/screens.json}, which is also the Mintis+ Customize look: its
 * {@code "title": {...}} object made the switches unreadable (so Title / Pause never stayed on Vanilla) and saving a
 * switch wiped the Customize look. The old values are taken over once.
 */
public final class MintisScreens {

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static final class Data {
		boolean advancements = true;
		boolean controls = true;
		boolean statistics = true;
		boolean resourcePacks = true;
		boolean title = true;
		boolean pause = true;
		/** Multiplayer: Discover / Favourites / All. */
		boolean servers = true;
		/** Singleplayer world selection. */
		boolean worlds = true;
		/** Add / edit server, direct connect, create / edit world, confirmations - Mintis's look over vanilla's screens. */
		boolean dialogs = true;
		/** The player chose (launcher first setup / one-time question) - no more asking. */
		boolean chosen;
	}

	private static Data data;
	private static long stamp = Long.MIN_VALUE;
	private static long checkedAt;

	private MintisScreens() {
	}

	public static Path file() {
		return MintisPaths.config().resolve("mintis-screens.json");
	}

	private static synchronized Data data() {
		long now = System.nanoTime();
		if (data != null && now - checkedAt < 1_000_000_000L) {
			return data;
		}
		checkedAt = now;
		Path file = file();
		long current;
		try {
			current = Files.exists(file) ? Files.getLastModifiedTime(file).toMillis() ^ Files.size(file) : 0;
		} catch (Exception e) {
			current = 0;
		}
		if (data != null && current == stamp) {
			return data;
		}
		stamp = current;
		Data read = null;
		try {
			if (current != 0) {
				read = GSON.fromJson(Files.readString(file, StandardCharsets.UTF_8), Data.class);
			} else {
				read = migrate();
			}
		} catch (Exception ignored) {
			read = data;   // half-written by the launcher: keep what we had
		}
		data = read != null ? read : new Data();
		return data;
	}

	/** The switches from before 1.6.0.23 (in screens.json, as plain true/false). */
	private static Data migrate() {
		Data d = new Data();
		try {
			Path old = MintisPaths.config().resolve("screens.json");
			if (!Files.exists(old)) {
				return d;
			}
			JsonObject o = JsonParser.parseString(Files.readString(old, StandardCharsets.UTF_8)).getAsJsonObject();
			d.advancements = flag(o, "advancements", d.advancements);
			d.controls = flag(o, "controls", d.controls);
			d.statistics = flag(o, "statistics", d.statistics);
			d.resourcePacks = flag(o, "resourcePacks", d.resourcePacks);
			d.title = flag(o, "title", d.title);
			d.pause = flag(o, "pause", d.pause);
		} catch (Exception ignored) {
			// defaults
		}
		return d;
	}

	private static boolean flag(JsonObject o, String key, boolean fallback) {
		JsonElement e = o.get(key);
		return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isBoolean() ? e.getAsBoolean() : fallback;
	}

	private static synchronized void save() {
		try {
			Files.createDirectories(file().getParent());
			Path tmp = file().resolveSibling("mintis-screens.json.tmp");
			Files.writeString(tmp, GSON.toJson(data()), StandardCharsets.UTF_8);
			Files.move(tmp, file(), java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
			stamp = Files.getLastModifiedTime(file()).toMillis() ^ Files.size(file());
		} catch (Exception ignored) {
			// Not saved this time.
		}
	}

	public static boolean advancements() {
		return data().advancements;
	}

	public static boolean controls() {
		return data().controls;
	}

	public static boolean statistics() {
		return data().statistics;
	}

	public static boolean resourcePacks() {
		return data().resourcePacks;
	}

	/** Mintis's title screen (buttons, background, logo) - off: Minecraft's own. */
	public static boolean title() {
		return data().title;
	}

	public static void setTitle(boolean on) {
		data().title = on;
		save();
	}

	/** Mintis's pause menu - off: Minecraft's own. */
	public static boolean pause() {
		return data().pause;
	}

	public static void setPause(boolean on) {
		data().pause = on;
		save();
	}

	public static void setResourcePacks(boolean on) {
		data().resourcePacks = on;
		save();
	}

	public static void setAdvancements(boolean on) {
		data().advancements = on;
		save();
	}

	public static void setControls(boolean on) {
		data().controls = on;
		save();
	}

	public static void setStatistics(boolean on) {
		data().statistics = on;
		save();
	}

	/** Mintis's server list (Discover / Favourites / All) - off: Minecraft's own. */
	public static boolean servers() {
		return data().servers;
	}

	public static void setServers(boolean on) {
		data().servers = on;
		save();
	}

	/** Mintis's world selection - off: Minecraft's own. */
	public static boolean worlds() {
		return data().worlds;
	}

	public static void setWorlds(boolean on) {
		data().worlds = on;
		save();
	}

	/** Mintis's look on add/edit server, direct connect, create/edit world and confirmations. */
	public static boolean dialogs() {
		return data().dialogs;
	}

	public static void setDialogs(boolean on) {
		data().dialogs = on;
		save();
	}

	/** Every screen at once (the launcher's "Mintis or vanilla" question). */
	public static void setAll(boolean mintis) {
		Data d = data();
		d.advancements = d.controls = d.statistics = d.resourcePacks = d.title = d.pause = d.servers = d.worlds = d.dialogs = mintis;
		d.chosen = true;
		save();
	}
}
