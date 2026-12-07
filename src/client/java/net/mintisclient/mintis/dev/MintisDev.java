package net.mintisclient.mintis.dev;

import net.mintisclient.mintis.client.addon.MintisAddon;
import net.mintisclient.mintis.module.ModuleRegistry;

/**
 * The features that grew up in the dev build (released with 1.1): pets, World Notes, Storage Memory, Mintis Bridge,
 * Discord status and the tweak modules. The core calls this before the profile loads, like an add-on. New unreleased
 * features start in src/dev again ({@code ./build-dev.sh}) and move here when they're ready.
 */
public final class MintisDev implements MintisAddon {

	@Override
	public void onMintisInitialize() {
		ModuleRegistry.register(new net.mintisclient.mintis.dev.pets.PetsModule());
		net.mintisclient.mintis.dev.pets.PetRenderer.register();
		net.mintisclient.mintis.dev.pets.PetsLockerScreen.register();
		ModuleRegistry.register(new net.mintisclient.mintis.dev.tweaks.GlintColorizerModule());
		ModuleRegistry.register(new net.mintisclient.mintis.dev.tweaks.ItemPhysicsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.dev.tweaks.BetterTabListModule());
		//? if >=1.21.11 {
		ModuleRegistry.register(new net.mintisclient.mintis.dev.tweaks.ChatHeadsModule()); // 1.21.10's chat has no per-line hook
		//?}
		ModuleRegistry.register(new net.mintisclient.mintis.dev.tweaks.BlockBreakProgressModule());
		ModuleRegistry.register(new net.mintisclient.mintis.dev.storage.StorageMemoryModule());
		ModuleRegistry.register(new net.mintisclient.mintis.dev.notes.NotesModule());
		net.mintisclient.mintis.dev.bridge.MintisBridgeClient.init();
		ModuleRegistry.register(new net.mintisclient.mintis.dev.bridge.ServerHudModule());
		ModuleRegistry.register(new net.mintisclient.mintis.dev.discord.DiscordPresenceModule());
		//? if >=1.21.11 && <26.1 {
		ModuleRegistry.register(new net.mintisclient.mintis.dev.tweaks.ChunkAnimatorModule());
		//?} else if >=26.2 {
		/*ModuleRegistry.register(new net.mintisclient.mintis.dev.tweaks.ChunkAnimatorModule());
		*///?}
	}
}
