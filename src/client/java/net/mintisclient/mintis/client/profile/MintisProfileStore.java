package net.mintisclient.mintis.client.profile;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.mintisclient.mintis.MintisClient;
import net.mintisclient.mintis.client.hud.HudModule;
import net.mintisclient.mintis.module.Module;
import net.mintisclient.mintis.module.ModuleRegistry;
import net.mintisclient.mintis.profile.HudLayoutEntry;
import net.mintisclient.mintis.profile.ModuleStateStore;
import net.mintisclient.mintis.profile.MintisProfile;
import net.mintisclient.mintis.profile.MintisProfileManager;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Client-side glue between {@link MintisProfileManager}'s plain-data
 * {@link MintisProfile} snapshots and this mod's actual live state (module
 * settings plus each {@link HudModule}'s screen position/scale) - kept out
 * of the common sourceset since {@code HudPosition}/{@code HudModule} are
 * client-only types.
 */
public final class MintisProfileStore {

	private static boolean deferredLoadArmed;

	private MintisProfileStore() {
	}

	public static MintisProfile captureCurrent(String name) {
		Map<String, HudLayoutEntry> hudLayout = new LinkedHashMap<>();
		for (HudModule hud : layoutElements()) {
			var pos = hud.position();
			hudLayout.put(hud.id(), new HudLayoutEntry(pos.xFraction(), pos.yFraction(), pos.scale(), pos.placed()));
		}
		return new MintisProfile(name, ModuleStateStore.captureAll(), hudLayout);
	}

	public static void applyToLive(MintisProfile profile) {
		ModuleStateStore.applyAll(profile.moduleStates());
		for (HudModule hud : layoutElements()) {
			HudLayoutEntry entry = profile.hudLayout().get(hud.id());
			if (entry != null) {
				boolean placed = entry.placed() != null ? entry.placed()
						: !hud.position().isDefault(entry.xFraction(), entry.yFraction());
				hud.position().set(entry.xFraction(), entry.yFraction());
				hud.position().setScale(entry.scale());
				hud.position().setPlaced(placed);
			}
		}
	}

	/** Every HUD element with a saved position: HUD modules plus the Better F3 panels. */
	private static java.util.List<HudModule> layoutElements() {
		java.util.List<HudModule> list = new java.util.ArrayList<>();
		for (Module module : ModuleRegistry.all()) {
			if (module instanceof HudModule hud) {
				list.add(hud);
			}
			if (module instanceof net.mintisclient.mintis.client.modules.debug.BetterF3Module f3) {
				list.addAll(f3.allPanels());
			}
		}
		return list;
	}

	/** Saves the current live state as the active profile - call after any settings/HUD-layout change made through the UI. */
	public static void saveActive() {
		if (System.getProperty("mintis.screenshotTour") != null) {
			return; // the dev screenshot tour shares ~/.mintis-client with the real game - never persist its demo state
		}
		String name = MintisProfileManager.activeName();
		// captured here (the live modules), written on a background thread
		MintisProfileManager.saveLater(captureCurrent(name));
	}

	/**
	 * Loading the active profile has to wait until the client is past its
	 * own startup sequence - applying a saved "enabled" state this early
	 * calls straight into a module's {@code onEnable()}, and several of
	 * those touch systems (the sound engine, the world renderer) that don't
	 * exist yet during mod init. A one-shot tick listener is the same
	 * pattern already used elsewhere in this codebase for exactly that
	 * class of problem.
	 */
	private static boolean deferredLoadDone;

	/** Every module and HUD element as it ships (captured at startup, before the saved profile was applied). */
	private static MintisProfile defaults;

	/** Puts every module, setting and HUD position of the active profile back to how Mintis ships; false if not ready yet. */
	public static boolean resetActiveToDefaults() {
		if (defaults == null) {
			return false;
		}
		applyToLive(defaults);
		saveActive();
		return true;
	}

	public static void loadActiveDeferred() {
		if (deferredLoadArmed) {
			return;
		}
		deferredLoadArmed = true;
		// Fabric API's Event<T> has no unregister - a "have we already
		// fired" guard inside the listener is the standard way to make a
		// registration effectively one-shot instead.
		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			if (deferredLoadDone) {
				return;
			}
			deferredLoadDone = true;
			// Before any saved profile is applied every module is still as it ships: that's what "Reset to defaults" restores.
			defaults = captureCurrent("defaults");
			String name = MintisProfileManager.activeName();
			MintisProfileManager.loadByName(name).ifPresentOrElse(
					MintisProfileStore::applyToLive,
					() -> MintisClient.LOGGER.info("No saved profile named '{}' yet - starting with module defaults.", name));
			// Modules that are on by default and stayed on never went through setEnabled's off->on
			// transition, so their startup (onEnable) still has to run - now that the client is up.
			for (Module module : ModuleRegistry.all()) {
				if (module instanceof net.mintisclient.mintis.module.AbstractModule abstractModule) {
					abstractModule.startIfEnabled();
				}
			}
		});
	}
}
