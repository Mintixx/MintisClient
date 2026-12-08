package net.mintisclient.mintis.client.devtools;

/** Temporary (ui-test branch only): screenshots of the menus at several window sizes. */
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
				switch (++ticks) {
					case 100 -> shot(client, "ci-title-720.png");
					case 110 -> client.getWindow().setWindowedSize(854, 480);
					case 160 -> shot(client, "ci-title-480.png");
					case 170 -> client.setScreen(new net.mintisclient.mintis.client.gui.drawer.MintisDrawerScreen().cosmetics());
					case 230 -> shot(client, "ci-title-cosmetics-480.png");
					case 240 -> client.getWindow().setWindowedSize(1280, 720);
					case 270 -> {
						client.setScreen(new net.minecraft.client.gui.screen.TitleScreen());
						System.out.println("[ci] creating world");
						client.createIntegratedServerLoader().createAndStart("ci",
								new net.minecraft.world.level.LevelInfo("ci", net.minecraft.world.GameMode.CREATIVE, false,
										net.minecraft.world.Difficulty.PEACEFUL, true,
										new net.minecraft.world.rule.GameRules(net.minecraft.resource.DataConfiguration.SAFE_MODE.enabledFeatures()),
										net.minecraft.resource.DataConfiguration.SAFE_MODE),
								new net.minecraft.world.gen.GeneratorOptions(8678942899319966093L, true, false),
								net.minecraft.world.gen.WorldPresets::createDemoOptions,
								client.currentScreen);
					}
					default -> {
					}
				}
				return;
			}
			int t = ++worldTicks;
			if (t == 20) {
				client.options.hudHidden = true;
				client.player.networkHandler.sendChatCommand("time set 2500");
				client.player.networkHandler.sendChatCommand("weather clear 1000000");
				client.getWindow().setWindowedSize(1920, 1080);
			}
			// background candidates: low over the land, looking slightly down, long after the chunks arrived
			for (int i = 0; i < 4; i++) {
				if (t == 40 + i * 600) {
					client.player.getAbilities().flying = true;
					client.player.networkHandler.sendChatCommand("tp @s ~ " + (i < 2 ? 92 : 80) + " ~ " + (i % 2 == 0 ? 20 : 300) + " 20");
				}
				if (t == 600 + i * 600) {
					shot(client, "ci-bg-" + i + ".png");
				}
			}
			int u = t - 2420;
			switch (u) {
				case 0 -> {
					client.options.hudHidden = false;
					client.getWindow().setWindowedSize(1280, 720);
				}
				case 40 -> {
					drawer = new net.mintisclient.mintis.client.gui.drawer.MintisDrawerScreen();
					client.setScreen(drawer);
				}
				case 100 -> shot(client, "ci-hub.png");
				case 105 -> drawer.testExpanded(true);
				case 160 -> shot(client, "ci-grid-720.png");
				case 165 -> drawer.testModule("keystrokes");
				case 220 -> shot(client, "ci-settings-720.png");
				case 225 -> drawer.cosmetics();
				case 280 -> shot(client, "ci-cosmetics-720.png");
				case 285 -> client.getWindow().setWindowedSize(854, 480);
				case 340 -> shot(client, "ci-cosmetics-480.png");
				case 345 -> drawer.testHome();
				case 400 -> shot(client, "ci-grid-480.png");
				case 405 -> drawer.testModule("keystrokes");
				case 460 -> shot(client, "ci-settings-480.png");
				case 480 -> client.scheduleStop();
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
