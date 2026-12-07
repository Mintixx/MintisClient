package net.mintisclient.mintis.devbuild;

import net.mintisclient.mintis.client.addon.MintisAddon;
import net.mintisclient.mintis.module.ModuleRegistry;

/** Modules promoted from the dev build (loaded by name from MintisPreview). */
public final class DevFeatures implements MintisAddon {

	@Override
	public void onMintisInitialize() {
		ModuleRegistry.register(new ShieldIndicatorModule());
		ModuleRegistry.register(new net.mintisclient.mintis.devbuild.slots.NumberedInventoryModule());
		ModuleRegistry.register(new net.mintisclient.mintis.devbuild.colors.ColorCodesModule());
		//? if >=1.21.11 && <26.1 {
		ModuleRegistry.register(new net.mintisclient.mintis.devbuild.rewind.RewindModule());
		net.mintisclient.mintis.devbuild.accounts.AccountSwitcher.register();
		//?} else if >=26.2 {
		/*ModuleRegistry.register(new net.mintisclient.mintis.devbuild.rewind.RewindModule());
		net.mintisclient.mintis.devbuild.accounts.AccountSwitcher.register();
		*///?}
	}
}
