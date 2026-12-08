package net.mintisclient.mintis.client.devtools;

/** Temporary (ui-test branch only): screenshots of the main menu, the Right Shift hub and the mod menu. */
public final class CiShots {

	private static final long SEED = 8678942899319966093L;
	private static int ticks;
	private static int worldTicks;
	private static String lastScreen = "";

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
				if (++ticks == 120) {
					System.out.println("[ci] creating world");
					client.createIntegratedServerLoader().createAndStart("ci",
							new net.minecraft.world.level.LevelInfo("ci", net.minecraft.world.GameMode.CREATIVE, false,
									net.minecraft.world.Difficulty.PEACEFUL, true,
									new net.minecraft.world.rule.GameRules(net.minecraft.resource.DataConfiguration.SAFE_MODE.enabledFeatures()),
									net.minecraft.resource.DataConfiguration.SAFE_MODE),
							new net.minecraft.world.gen.GeneratorOptions(SEED, true, false),
							net.minecraft.world.gen.WorldPresets::createDemoOptions,
							client.currentScreen);
				}
				return;
			}
			int t = ++worldTicks;
			if (t == 20) {
				client.options.hudHidden = true;
				var net = client.player.networkHandler;
				net.sendChatCommand("time set 1500");
				net.sendChatCommand("weather clear 1000000");
				client.player.getAbilities().flying = true;
				net.sendChatCommand("tp @s ~ 110 ~ 0 14");
			}
			// four directions from the same spot, with time for the chunks to build
			if (t >= 500 && (t - 500) % 80 == 0 && (t - 500) / 80 < 4) {
				shot(client, "ci-bg-" + (t - 500) / 80 + ".png");
			}
			if (t >= 520 && (t - 520) % 80 == 0 && (t - 520) / 80 < 3) {
				client.player.getAbilities().flying = true;
				client.player.networkHandler.sendChatCommand("tp @s ~ 110 ~ " + ((t - 520) / 80 + 1) * 90 + " 14");
			}
			if (t == 800) {
				client.scheduleStop();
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
