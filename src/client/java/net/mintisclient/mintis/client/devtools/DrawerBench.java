package net.mintisclient.mintis.client.devtools;

import net.mintisclient.mintis.MintisClient;
import net.mintisclient.mintis.client.gui.drawer.MintisDrawerScreen;

/**
 * Dev-only: {@code -Dmintis.drawerBench=true} - once in a world, FPS with no menu, with the R-Shift panel and with the full
 * menu (a few seconds each, logged as "[drawerBench]"), then quits. For finding what the menus cost (2026-11-26).
 */
public final class DrawerBench {

	private static int ticks = -1;
	private static final java.util.List<Integer> samples = new java.util.ArrayList<>();
	private static String phase = "";

	private DrawerBench() {
	}

	public static void register() {
		if (!Boolean.getBoolean("mintis.drawerBench")) {
			return;
		}
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
			//? if <26.1 {
			if (client.player == null) {
				return;
			}
			int fps = client.getCurrentFps();
			//?} else {
			/*if (client.player == null) {
				return;
			}
			int fps = client.getFps();
			*///?}
			ticks++;
			if (ticks % 20 == 0 && !phase.isEmpty()) {
				samples.add(fps);
			}
			switch (ticks) {
				case 200 -> start("none");
				case 300 -> {
					report();
					client.setScreen(new MintisDrawerScreen());
				}
				case 330 -> start("panel");
				case 430 -> {
					report();
					MintisDrawerScreen.benchNoBlur = true;
				}
				case 450 -> start("panel-noblur");
				case 550 -> {
					report();
					MintisDrawerScreen.benchNoBlur = false;
					if (net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof MintisDrawerScreen drawer) {
						drawer.testExpanded(true);
					}
				}
				case 580 -> start("full");
				case 680 -> {
					report();
					client.setScreen(null);
				}
				case 720 -> {
					//? if >=26.1 {
					/*client.stop();
					*///?} else {
					client.scheduleStop();
					//?}
				}
				default -> {
				}
			}
		});
	}

	private static void start(String name) {
		phase = name;
		samples.clear();
	}

	private static void report() {
		double avg = samples.stream().mapToInt(Integer::intValue).average().orElse(0);
		MintisClient.LOGGER.info("[drawerBench] {}: {} fps (samples {})", phase, Math.round(avg), samples);
		phase = "";
	}
}
