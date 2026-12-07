package net.mintisclient.mintis;

import net.fabricmc.api.ModInitializer;
import net.mintisclient.mintis.config.MintisPaths;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Common (non-client-only) entrypoint. Mintis Client is a client-side-only mod
 * today, but module registration/config live outside the {@code client}
 * source set so a future companion server plugin (e.g. exposing TPS for the
 * Server Tools graphs) can depend on this jar without pulling in rendering code.
 */
public final class MintisClient implements ModInitializer {

	public static final String MOD_ID = "mintis-client";
	public static final Logger LOGGER = LoggerFactory.getLogger("Mintis Client");

	@Override
	public void onInitialize() {
		MintisPaths.ensureDirectories();
		LOGGER.info("Mintis Client initializing (config root: {})", MintisPaths.root());
	}
}
