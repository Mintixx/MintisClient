package net.mintisclient.mintis.preview;

import net.mintisclient.mintis.client.addon.MintisAddon;
import net.mintisclient.mintis.module.ModuleRegistry;

/**
 * Dev build only: registers the features that aren't released yet (MintisClientMod.loadAddons loads this class by name;
 * release jars don't contain it). Hooks inside existing code check {@link net.mintisclient.mintis.client.Preview#ON} instead.
 */
public final class MintisPreview implements MintisAddon {

	@Override
	public void onMintisInitialize() {
		ModuleRegistry.register(new net.mintisclient.mintis.preview.tweaks.RideableOpacityModule());
		net.mintisclient.mintis.preview.guide.GuideTrigger.register();
		// Dev build only (src/dev, ./build-dev.sh): features still being tested - release jars don't contain the class.
		try {
			Class.forName("net.mintisclient.mintis.devbuild.DevFeatures").asSubclass(MintisAddon.class).getDeclaredConstructor().newInstance().onMintisInitialize();
		} catch (ClassNotFoundException releaseBuild) {
			// not a dev build
		} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
			net.mintisclient.mintis.MintisClient.LOGGER.error("Dev build features failed to initialize", e);
		}
	}
}
