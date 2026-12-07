package net.mintisclient.mintis.client.modules.performance;

import net.fabricmc.loader.api.FabricLoader;
import net.mintisclient.mintis.MintisClient;
import net.mintisclient.mintis.module.AbstractModule;
import net.mintisclient.mintis.module.ModuleCategory;
import net.mintisclient.mintis.module.SafetyTag;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * C2ME (Experimental): asks the Mintis launcher to add the C2ME mod, which generates, loads and saves chunks on every CPU
 * core - singleplayer and LAN worlds load and explore much faster on many-core CPUs. It does nothing on multiplayer
 * servers (the server makes the chunks there).
 *
 * <p>A game can't add a mod to itself while it runs, so this only writes {@code config/mintis-client/experimental-mods.properties};
 * the launcher reads it before the next start and installs C2ME (or removes the copy it installed). Opt-in because it
 * was never measured next to Mintis and is marked experimental upstream - see PerformanceModsInstaller.
 */
public final class C2meModule extends AbstractModule {

	public static final String KEY = "c2me";

	public C2meModule() {
		super("c2me", "C2ME (Experimental)",
				"Faster world generation and loading in singleplayer on every CPU core. Applies on your next start from the Mintis launcher.",
				ModuleCategory.PERFORMANCE, SafetyTag.ALWAYS_SAFE, false);
	}

	@Override
	public void onEnable() {
		writeFlag(KEY, true);
	}

	@Override
	public void onDisable() {
		writeFlag(KEY, false);
	}

	/** Whether C2ME is actually running in this session (the launcher installed it, or the player did). */
	public static boolean loaded() {
		return FabricLoader.getInstance().isModLoaded("c2me");
	}

	/** Records an opt-in mod choice for the launcher, which applies it before the next start. */
	static void writeFlag(String key, boolean wanted) {
		Path file = FabricLoader.getInstance().getConfigDir().resolve("mintis-client").resolve("experimental-mods.properties");
		try {
			java.util.Properties props = new java.util.Properties();
			if (Files.exists(file)) {
				try (var in = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
					props.load(in);
				}
			}
			if (String.valueOf(wanted).equals(props.getProperty(key))) {
				return;
			}
			props.setProperty(key, String.valueOf(wanted));
			Files.createDirectories(file.getParent());
			try (var out = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
				props.store(out, "Written by Mintis Client - read by the Mintis launcher before the game starts");
			}
		} catch (IOException e) {
			MintisClient.LOGGER.warn("Couldn't save the {} choice", key, e);
		}
	}
}
