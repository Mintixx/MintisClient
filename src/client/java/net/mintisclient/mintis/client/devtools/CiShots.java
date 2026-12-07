package net.mintisclient.mintis.client.devtools;

/** Temporary (ui-test branch only): screenshots of the main menu, the Right Shift hub and the mod menu. */
public final class CiShots {

	private static int ticks;
	private static int worldTicks;
	private static String lastScreen = "";
	private static net.mintisclient.mintis.client.gui.drawer.MintisDrawerScreen drawer;

	private CiShots() {
	}

	public static void register() {
		//? if >=1.21.11 && <26.1 {
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
			String now = client.currentScreen == null ? "none" : client.currentScreen.getClass().getName();
			if (!now.equals(lastScreen)) {
				System.out.println("[ci] screen " + now);
				lastScreen = now;
			}
			if (client.getOverlay() != null) {
				return;
			}
			if (client.player == null) {
				if (++ticks == 100) {
					shot(client, "ci-1-main-menu.png");
				} else if (ticks == 120) {
					System.out.println("[ci] creating world");
					client.createIntegratedServerLoader().createAndStart("ci",
							new net.minecraft.world.level.LevelInfo("ci", net.minecraft.world.GameMode.CREATIVE, false,
									net.minecraft.world.Difficulty.PEACEFUL, true,
									new net.minecraft.world.rule.GameRules(net.minecraft.resource.DataConfiguration.SAFE_MODE.enabledFeatures()),
									net.minecraft.resource.DataConfiguration.SAFE_MODE),
							net.minecraft.world.gen.GeneratorOptions.createRandom(),
							net.minecraft.world.gen.WorldPresets::createDemoOptions,
							client.currentScreen);
				}
				return;
			}
			switch (++worldTicks) {
				case 200 -> {
					drawer = new net.mintisclient.mintis.client.gui.drawer.MintisDrawerScreen();
					client.setScreen(drawer);
				}
				case 260 -> shot(client, "ci-2-right-shift.png");
				case 265 -> drawer.testExpanded(true);
				case 310 -> shot(client, "ci-3-mod-menu.png");
				case 315 -> drawer.testCategory("PvP");
				case 350 -> shot(client, "ci-4-pvp.png");
				case 355 -> drawer.testModule("keystrokes");
				case 390 -> shot(client, "ci-5-settings.png");
				case 410 -> client.scheduleStop();
				default -> {
				}
			}
		});
		//?}
	}

	//? if >=1.21.11 && <26.1 {
	private static void shot(net.minecraft.client.MinecraftClient client, String name) {
		System.out.println("[ci] shot " + name);
		net.minecraft.client.util.ScreenshotRecorder.saveScreenshot(client.runDirectory, name, client.getFramebuffer(), 1, m -> { });
	}
	//?}
}
