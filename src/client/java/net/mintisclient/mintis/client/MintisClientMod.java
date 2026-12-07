package net.mintisclient.mintis.client;

import net.fabricmc.api.ClientModInitializer;
import net.mintisclient.mintis.MintisClient;
import net.mintisclient.mintis.client.hud.HudManager;
import net.mintisclient.mintis.client.keybind.MintisKeybinds;
import net.mintisclient.mintis.client.cosmetics.render.CapeFeatureRenderer;
import net.mintisclient.mintis.client.devtools.AnticheatTestController;
import net.mintisclient.mintis.client.modules.cosmetics.CapeCosmeticsModule;
import net.mintisclient.mintis.client.modules.cosmetics.KillEffectsModule;
import net.mintisclient.mintis.client.modules.debug.KeybindConflictCheckerModule;
import net.mintisclient.mintis.client.modules.debug.LookingAtInspectorModule;
import net.mintisclient.mintis.client.modules.debug.ModuleProfilerOverlayModule;
import net.mintisclient.mintis.client.modules.debug.ResourceReloadHotkeyModule;
import net.mintisclient.mintis.client.modules.hud.ActionBarLogModule;
import net.mintisclient.mintis.client.modules.hud.ArmorDurabilityModule;
import net.mintisclient.mintis.client.modules.hud.ClockModule;
import net.mintisclient.mintis.client.modules.hud.CoordinatesModule;
import net.mintisclient.mintis.client.modules.hud.FpsCounterModule;
import net.mintisclient.mintis.client.modules.hud.HeldItemModule;
import net.mintisclient.mintis.client.modules.hud.KeystrokesModule;
import net.mintisclient.mintis.client.modules.hud.MinimapModule;
import net.mintisclient.mintis.client.modules.hud.MouseButtonsModule;
import net.mintisclient.mintis.client.modules.hud.PingDisplayModule;
import net.mintisclient.mintis.client.modules.hud.PotionTimersModule;
import net.mintisclient.mintis.client.modules.hud.ScoreboardHudModule;
import net.mintisclient.mintis.client.modules.hud.SessionStatsModule;
import net.mintisclient.mintis.client.modules.hud.WaypointsModule;
import net.mintisclient.mintis.client.modules.performance.FovModule;
import net.mintisclient.mintis.client.modules.performance.FrameTimeGraphModule;
import net.mintisclient.mintis.client.modules.performance.FullBrightModule;
import net.mintisclient.mintis.client.modules.performance.GpuUtilizationModule;
import net.mintisclient.mintis.client.modules.performance.InputSamplerModule;
import net.mintisclient.mintis.client.modules.performance.MemoryMonitorModule;
import net.mintisclient.mintis.client.modules.performance.ParticleLimiterModule;
import net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule;
import net.mintisclient.mintis.client.modules.rendering.MotionBlurModule;
import net.mintisclient.mintis.client.modules.performance.RenderCullingModule;
import net.mintisclient.mintis.client.modules.qol.CustomCrosshairModule;
import net.mintisclient.mintis.client.modules.qol.FreeLookModule;
import net.mintisclient.mintis.client.modules.qol.NickHiderModule;
import net.mintisclient.mintis.client.modules.qol.SmallCapsModule;
import net.mintisclient.mintis.client.modules.qol.ToggleSneakModule;
import net.mintisclient.mintis.client.modules.qol.ToggleSprintModule;
import net.mintisclient.mintis.client.modules.qol.ZoomModule;
import net.mintisclient.mintis.client.modules.queue.BackgroundQueueModule;
import net.mintisclient.mintis.client.modules.rendering.BlockOutlineModule;
import net.mintisclient.mintis.client.modules.rendering.TimeWeatherFogModule;
import net.mintisclient.mintis.client.modules.rendering.TntTimerModule;
import net.mintisclient.mintis.client.modules.servertools.ChunkBorderOverlayModule;
import net.mintisclient.mintis.client.modules.servertools.ChunkLoadProfilerModule;
import net.mintisclient.mintis.client.modules.servertools.ClientLogViewerModule;
import net.mintisclient.mintis.client.modules.servertools.EntityCountOverlayModule;
import net.mintisclient.mintis.client.modules.servertools.HitboxVisualizerModule;
import net.mintisclient.mintis.client.modules.servertools.LightLevelOverlayModule;
import net.mintisclient.mintis.client.modules.servertools.PacketTrafficMonitorModule;
import net.mintisclient.mintis.client.modules.servertools.ParticleDebugOverlayModule;
import net.mintisclient.mintis.client.modules.servertools.TpsTickGraphModule;
import net.mintisclient.mintis.client.modules.servertools.WorldBorderVisualizerModule;
import net.mintisclient.mintis.client.modules.utility.AutoReconnectModule;
import net.mintisclient.mintis.client.modules.utility.CommandKeybindsModule;
import net.mintisclient.mintis.client.modules.utility.CopyCoordinatesModule;
import net.mintisclient.mintis.client.modules.utility.SessionAutoFixerModule;
import net.mintisclient.mintis.client.modules.utility.MintisNetworkModule;
import net.mintisclient.mintis.module.ModuleRegistry;

/** Client-only entrypoint: registers every built-in module, the keybind and the HUD renderer. */
public final class MintisClientMod implements ClientModInitializer {

	@Override
	public void onInitializeClient() {
		// Instant Play: a waiting (hidden) game watches for the launcher's signal to show its window.
		net.mintisclient.mintis.client.util.ParkedGame.init();
		// Cosmetics are per Minecraft account: the Mintis launcher says which (-Dmintis.account), other launchers via --uuid.
		if (net.mintisclient.mintis.config.MintisPaths.account() == null) {
			String[] args = net.fabricmc.loader.api.FabricLoader.getInstance().getLaunchArguments(false);
			for (int i = 0; i + 1 < args.length; i++) {
				if ("--uuid".equals(args[i])) {
					net.mintisclient.mintis.config.MintisPaths.setAccount(args[i + 1]);
				}
			}
		}
		// A Cloud Sync restore waiting for this start goes in before anything reads its settings.
		net.mintisclient.mintis.client.cloud.CloudSync.applyPendingAtStartup();
		// Dedicated GPUs on "Default" (= OpenGL) move to Vulkan once; undoes itself if that start fails.
		net.mintisclient.mintis.client.modules.performance.AutoVulkan.beforeOptionsLoad();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STARTED.register(
				client -> net.mintisclient.mintis.client.modules.performance.AutoVulkan.onStarted());
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				client -> net.mintisclient.mintis.client.cloud.CloudSync.tick());
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				net.mintisclient.mintis.client.devtools.StartupTimer::tick);
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				client -> net.mintisclient.mintis.client.cosmetics.LockerFileSync.tick());
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				client -> net.mintisclient.mintis.client.report.BugReporter.snapshotTick());
		// the Mintis team's questions about this player's bug reports (toast -> answer window)
		net.mintisclient.mintis.client.report.ReportQuestions.start();
		net.mintisclient.mintis.client.util.TextureMemory.init();
		// AWT windows left open (a file picker, a folder opener - Mintis's or another mod's) keep AWT's non-daemon threads alive
		// after the game ends, so Java can't exit and Minecraft's shutdown watchdog writes a "crash" (reports 2026-11-28:
		// AWT-EventQueue-0 / AWT-Shutdown still running). Closing them lets AWT shut itself down.
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(client -> {
			try {
				if (!java.awt.GraphicsEnvironment.isHeadless()) {
					for (java.awt.Window window : java.awt.Window.getWindows()) {
						window.dispose();
					}
				}
			} catch (Throwable ignored) {
				// no AWT here
			}
		});
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.CLIENT_STOPPING.register(
				client -> {
					net.mintisclient.mintis.client.cloud.CloudSync.onStop();
					net.mintisclient.mintis.profile.MintisProfileManager.flushPending();
				});
		// The launcher's Stop / Relaunch asks the game to close instead of killing it (saves the world).
		net.mintisclient.mintis.client.util.CloseRequest.register();
		// Your real ping (tab list row, Ping HUD) - servers often send fake per-player pings.
		net.mintisclient.mintis.client.util.OwnPing.register();
		// Before any profile loads: saved keybinds convert between GLFW (<26.3) and SDL (26.3+) codes.
		net.mintisclient.mintis.profile.ModuleStateStore.currentKeyFormat = net.mintisclient.mintis.client.util.Keys.format();
		net.mintisclient.mintis.profile.ModuleStateStore.keyConverter = net.mintisclient.mintis.client.util.Keys::convert;
		//? if <1.21.11 {
		/*net.mintisclient.mintis.client.render.gizmo.GizmoDrawing.init();
		*///?}
		// Mintis is the mod list: mods' Mod Menu settings screens load without Mod Menu installed.
		net.mintisclient.mintis.client.mods.ModMenuApiShim.install();
		registerModules();
		loadAddons();
		HudManager.register();
		net.mintisclient.mintis.client.sound.MintisUiSounds.register();
		MintisKeybinds.register();
		net.mintisclient.mintis.client.keybind.MenuKeySync.register();
		net.mintisclient.mintis.client.util.ClassWarmup.register();
		net.mintisclient.mintis.client.util.MemoryTrim.register();
		net.mintisclient.mintis.client.devtools.SkyboxSmoke.register();
		net.mintisclient.mintis.client.devtools.DrawerTour.register();
		net.mintisclient.mintis.client.devtools.CiShots.register();
		net.mintisclient.mintis.client.devtools.DrawerBench.register();
		net.mintisclient.mintis.client.devtools.FullBrightTest.register();
		net.mintisclient.mintis.client.devtools.TierTagTest.register();
		net.mintisclient.mintis.client.util.PerfTelemetry.register();
		net.mintisclient.mintis.client.util.FontWarmup.register();
		net.mintisclient.mintis.client.util.StuckButtons.register();
		net.mintisclient.mintis.client.report.FreezeWatchdog.register();
		net.mintisclient.mintis.client.util.MemoryStatsRecorder.start();
		CapeFeatureRenderer.register();
		net.mintisclient.mintis.client.cosmetics.render.WingsFeatureRenderer.register();
		net.mintisclient.mintis.client.cosmetics.render.WearFeatureRenderer.register();
		net.mintisclient.mintis.client.cosmetics.render.AuraFeatureRenderer.register();
		net.mintisclient.mintis.client.cosmetics.render.EmoteFxRenderer.register();
		net.mintisclient.mintis.client.cosmetics.render.KillFxRenderer.register();
		net.mintisclient.mintis.client.network.RewardsReporter.register();
		registerSocialOverlay();
		net.mintisclient.mintis.client.social.PartyFollow.register();
		net.mintisclient.mintis.client.social.PartyVoice.register();
		net.mintisclient.mintis.client.social.PartyCommand.register();
		net.mintisclient.mintis.client.social.MintisCommands.register();
		net.mintisclient.mintis.client.gui.title.LastServer.register();
		net.mintisclient.mintis.client.stats.PlayTimeDays.register();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				client -> {
					net.mintisclient.mintis.client.cosmetics.AnimatedCapeAsset.tickAll();
					net.mintisclient.mintis.client.cosmetics.GazeCapes.tick();
					net.mintisclient.mintis.client.cosmetics.SnowGlobeCapes.tick();
				});
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				net.mintisclient.mintis.client.gui.RemoteTextureLoader::tick);
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				net.mintisclient.mintis.client.util.HeapPressureGuard::tick);
		// PvP trackers and Anti Farm Lag (each does nothing while its modules are off).
		net.mintisclient.mintis.client.pvp.CombatTracker.register();
		net.mintisclient.mintis.client.pvp.FightTracker.register();
		net.mintisclient.mintis.client.clips.AutoClips.register();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				client -> net.mintisclient.mintis.client.hosting.WorldHosting.tickPending());
		net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.DISCONNECT.register(
				(handler, client) -> net.mintisclient.mintis.client.hosting.WorldHosting.onWorldLeft());
		net.mintisclient.mintis.client.serverpacks.GameSession.register();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.START_CLIENT_TICK.register(
				client -> net.mintisclient.mintis.client.modules.pvp.OldAnimationsModule.tick());
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(client -> {
			net.mintisclient.mintis.client.pvp.CombatTracker.tick();
			net.mintisclient.mintis.client.pvp.FightTracker.tick();
			net.mintisclient.mintis.client.serverpacks.GameSession.get().tick(net.mintisclient.mintis.client.modules.hud.ServerOverlaysModule.active());
			net.mintisclient.mintis.client.pvp.EnemyTracker.tick();
			net.mintisclient.mintis.client.pvp.TotemPopTracker.tick();
			net.mintisclient.mintis.client.modules.performance.AntiFarmLagModule.tickAll();
			net.mintisclient.mintis.client.modules.pvp.HitColorModule.tickAll();
			net.mintisclient.mintis.client.modules.debug.BetterF3Module.tickShortcuts();
			net.mintisclient.mintis.client.modules.pvp.DamageNumbersModule.tickAll();
			net.mintisclient.mintis.client.pvp.ServerHealth.tick();
			net.mintisclient.mintis.client.worldmap.PartyLocator.tick();
			net.mintisclient.mintis.client.social.PartyFollow.tick();
			net.mintisclient.mintis.client.social.PartyVoice.tick();
		});
		net.mintisclient.mintis.client.profile.MintisProfileStore.loadActiveDeferred();
		// Previously only loaded lazily the first time the Crosshair select
		// screen was opened, so the persisted "equipped" crosshair never
		// actually rendered on a fresh launch - CustomCrosshairModule reads
		// CrosshairManager.equipped() every frame, which stayed null until
		// then, until the user opened that screen (which happened to load
		// it) at least once.
		net.mintisclient.mintis.client.crosshair.CrosshairManager.loadLibrary();
		ModuleRegistry.exportManifest();
		AnticheatTestController.initIfEnabled();
		net.mintisclient.mintis.client.devtools.ScreenshotTour.initIfRequested();
		net.mintisclient.mintis.client.devtools.CosmeticsBench.register();
		net.mintisclient.mintis.client.devtools.CrowdBench.register();
		net.mintisclient.mintis.client.devtools.SpawnBench.register();
		net.mintisclient.mintis.client.devtools.ServerBench.register();
		net.mintisclient.mintis.client.devtools.MoveBench.register();
		net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.END_CLIENT_TICK.register(
				net.mintisclient.mintis.client.modules.performance.HudCacheTuner::tick);
		net.mintisclient.mintis.client.devtools.FarmBench.register();
		net.mintisclient.mintis.client.devtools.ItemBench.register();
		MintisClient.LOGGER.info("Mintis Client ready ({} modules registered)", ModuleRegistry.all().size());
	}

	/**
	 * Runs every installed add-on (see {@link net.mintisclient.mintis.client.addon.MintisAddon}) - e.g.
	 * the optional "Mintis Client Addons" jar with the experimental modules. Before the profile loads,
	 * so their saved state restores like any built-in module's. One broken add-on is logged and
	 * skipped rather than taking the client down with it.
	 */
	private void loadAddons() {
		// The features that started in the dev build (pets, notes, storage, bridge...) register here, like an add-on.
		try {
			Class.forName("net.mintisclient.mintis.dev.MintisDev").asSubclass(net.mintisclient.mintis.client.addon.MintisAddon.class)
					.getDeclaredConstructor().newInstance().onMintisInitialize();
			MintisClient.LOGGER.info("Loaded the Mintis Client feature modules");
		} catch (ClassNotFoundException missing) {
			// not packed (a stripped-down build)
		} catch (Throwable t) {
			MintisClient.LOGGER.error("Mintis Client feature modules failed to initialize", t);
		}
		// Dev builds only (src/dev): features that aren't released yet.
		try {
			Class.forName("net.mintisclient.mintis.preview.MintisPreview").asSubclass(net.mintisclient.mintis.client.addon.MintisAddon.class)
					.getDeclaredConstructor().newInstance().onMintisInitialize();
			MintisClient.LOGGER.info("Loaded the guide, menu and interface sound features");
		} catch (ClassNotFoundException missing) {
			// a release build
		} catch (Throwable t) {
			MintisClient.LOGGER.error("Preview features failed to initialize", t);
		}
		for (var container : net.fabricmc.loader.api.FabricLoader.getInstance()
				.getEntrypointContainers(net.mintisclient.mintis.client.addon.MintisAddon.ENTRYPOINT, net.mintisclient.mintis.client.addon.MintisAddon.class)) {
			try {
				container.getEntrypoint().onMintisInitialize();
				MintisClient.LOGGER.info("Loaded Mintis add-on {}", container.getProvider().getMetadata().getId());
			} catch (Throwable t) {
				MintisClient.LOGGER.error("Mintis add-on {} failed to initialize", container.getProvider().getMetadata().getId(), t);
			}
		}
	}

	/**
	 * Friend popups: drawn on the HUD while playing (see HudManager) and on top of every screen,
	 * where the mouse is free so they can be clicked - a click that lands on a popup is consumed
	 * before the screen underneath sees it.
	 */
	/** Options > Skin Customization gets a "Mintis Skins" button (manage and switch skins). */
	private static void addSkinsButton(net.minecraft.client.gui.screen.Screen screen, int width) {
		//? if <26.1 {
		boolean skinOptions = screen instanceof net.minecraft.client.gui.screen.option.SkinOptionsScreen;
		//?} else {
		/*boolean skinOptions = screen instanceof net.minecraft.client.gui.screens.options.SkinCustomizationScreen;
		*///?}
		if (!skinOptions) {
			return;
		}
		var button = new net.mintisclient.mintis.client.gui.widget.MintisButton(width - 112, 6, 106, 20, net.minecraft.text.Text.literal("Mintis Skins  >"),
				b -> net.minecraft.client.MinecraftClient.getInstance().setScreen(new net.mintisclient.mintis.client.gui.MintisSkinsScreen(screen))).primary();
		//? if <26.1 {
		net.fabricmc.fabric.api.client.screen.v1.Screens.getButtons(screen).add(button);
		//?} else {
		/*net.fabricmc.fabric.api.client.screen.v1.Screens.getWidgets(screen).add(button);
		*///?}
	}

	/** First title screen after a crash: offer to send the crash report. */
	private static void offerCrashReport(net.minecraft.client.MinecraftClient client, net.minecraft.client.gui.screen.Screen screen) {
		if (!(screen instanceof net.minecraft.client.gui.screen.TitleScreen)) {
			return;
		}
		java.nio.file.Path crash = net.mintisclient.mintis.client.report.CrashCheck.pendingCrash();
		if (crash != null) {
			client.execute(() -> client.setScreen(new net.mintisclient.mintis.client.gui.BugReportScreen(screen, crash)));
		}
	}

	private void registerSocialOverlay() {
		net.mintisclient.mintis.client.social.SocialNotifications.register();
		// Mintis's Statistics and Controls screens replace vanilla's.
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			net.mintisclient.mintis.client.gui.MintisStatsScreen.maybeReplace(client, screen);
			net.mintisclient.mintis.client.gui.MintisKeybindsScreen.maybeReplace(client, screen);
			net.mintisclient.mintis.client.gui.MintisAdvancementsScreen.maybeReplace(client, screen);
			net.mintisclient.mintis.client.gui.packs.MintisPacksScreen.maybeReplace(client, screen);
			net.mintisclient.mintis.client.gui.servers.MintisServers.afterInit(client, screen);
			addSkinsButton(screen, scaledWidth);
			offerCrashReport(client, screen);
		});
		net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.afterRender(screen).register((s, context, mouseX, mouseY, tickDelta) -> {
				net.mintisclient.mintis.client.modules.qol.ShulkerPreview.render(s, context, mouseX, mouseY);
				if (net.mintisclient.mintis.client.util.MenuWarmup.isLoadingScreen(s)) {
					net.mintisclient.mintis.client.util.MenuWarmup.afterLoadingFrame(s, context);
				}
				net.mintisclient.mintis.client.social.NotificationOverlay.renderOverScreen(s, context, mouseX, mouseY);
			});
			//? if <1.21.2 {
			/*net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseClick(screen).register((s, x, y, button) ->
					!net.mintisclient.mintis.client.modules.qol.ShulkerPreview.click(s, x, y, button));
			net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.allowKeyPress(screen).register((s, key, scancode, modifiers) ->
					!(key == net.mintisclient.mintis.client.util.Keys.ESCAPE && net.mintisclient.mintis.client.modules.qol.ShulkerPreview.escape(s)));
			net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseClick(screen).register((s, x, y, button) ->
					!net.mintisclient.mintis.client.social.NotificationOverlay.click(x, y));
			*///?} else {
			net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseClick(screen).register((s, click) ->
					!net.mintisclient.mintis.client.modules.qol.ShulkerPreview.click(s, click.x(), click.y(), click.button()));
			net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.allowKeyPress(screen).register((s, key) ->
					!(key.key() == net.mintisclient.mintis.client.util.Keys.ESCAPE && net.mintisclient.mintis.client.modules.qol.ShulkerPreview.escape(s)));
			net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseClick(screen).register((s, click) ->
					!net.mintisclient.mintis.client.social.NotificationOverlay.click(click.x(), click.y()));
			//?}
		});
	}

	private void registerModules() {
		// PvP
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.OldAnimationsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.TierTaggerModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.ItemPositionModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.HoldUpItemsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.ParticleSizeModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.ColorGradingModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.HitColorModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.HitParticlesModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.CooldownsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.HealthIndicatorModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.EnemyEffectsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.EnemyHungerModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.TargetHudModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.ComboCounterModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.ReachDisplayModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.PotCounterModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.DamageNumbersModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.HitSoundsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.AutoGgModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.HeightLimitModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.SpeedHudModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.DirectionHudModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.ArrowCounterModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.LowHealthWarningModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.LowFireModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.FightRecapModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.ClipsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.PartyPingModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.ChatTweaksModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.redstone.HopperSpeedModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.redstone.FastGrowModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.FlySpeedModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.PhantomModule());
		net.mintisclient.mintis.client.redstone.RedstoneMode.init();
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.ServerOverlaysModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.PlayerLevelsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.servertools.GameModePresetsModule());
		// HUD / QoL (section 6.2)
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.HudStyleModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.cosmetics.WingsCosmeticsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.cosmetics.AuraCosmeticsModule());
		ModuleRegistry.register(new FpsCounterModule());
		ModuleRegistry.register(new PingDisplayModule());
		ModuleRegistry.register(new CoordinatesModule());
		ModuleRegistry.register(new ClockModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.MediaPlayerModule());
		ModuleRegistry.register(new ArmorDurabilityModule());
		ModuleRegistry.register(new PotionTimersModule());
		ModuleRegistry.register(new HeldItemModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.TotemCounterModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.InventoryHudModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.MiniPlayerModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.ModuleListModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.ServerDisplayModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.CustomLinesModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.CustomImageModule());
		// the Video Player became the Mintis Browser (same module id: it keeps its on/off state)
		ModuleRegistry.register(new net.mintisclient.mintis.client.browser.BrowserModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.lyrics.LyricsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.TotemPopsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.pvp.NoTotemPopModule());
		ModuleRegistry.register(new KeystrokesModule());
		ModuleRegistry.register(new MouseButtonsModule());
		net.mintisclient.mintis.client.worldmap.WorldMap.register();
		net.mintisclient.mintis.client.worldmap.WorldMapKeys.register();
		ModuleRegistry.register(new net.mintisclient.mintis.client.worldmap.WorldMapModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.HeartsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.HungerModule());
		net.mintisclient.mintis.client.util.AppleSkinCompat.vetoFoodOverlays(net.mintisclient.mintis.client.modules.hud.HungerModule::ownsFoodOverlay);
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.ArmorBarModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.XpBarModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.HotbarModule());
		ModuleRegistry.register(new ActionBarLogModule());
		ModuleRegistry.register(new SessionStatsModule());
		ModuleRegistry.register(new WaypointsModule());
		ModuleRegistry.register(new ScoreboardHudModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.hud.BossBarModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.ShulkerPreviewModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.OwnNameTagModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.debug.BetterF3Module());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.servertools.SpawnRadiusModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.servertools.SimulationDistanceModule());
		ModuleRegistry.register(new ToggleSprintModule());
		ModuleRegistry.register(new ToggleSneakModule());
		ModuleRegistry.register(new ZoomModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.CenteredInventoryModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.C2meModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.AlternateCurrentModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.CosmeticsQualityModule());
		ModuleRegistry.register(new CustomCrosshairModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.AttackIndicatorModule());
		ModuleRegistry.register(new MinimapModule());
		ModuleRegistry.register(new FreeLookModule());
		ModuleRegistry.register(new NickHiderModule());
		ModuleRegistry.register(new SmallCapsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.FriendsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.EmojiChatModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.HideFoliageModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.NoBreakParticlesModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.AntiDeepslateModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.AntiCoordsLeakModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.SeamlessReloadModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.qol.MintisLoadingScreenModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.ContainerAnimationsModule());
		//? if >=26.2 {
		/*ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.MintisShadersModule());
		net.mintisclient.mintis.client.modules.rendering.MintisShadersModule.registerPack();
		*///?}

		// Rendering
		ModuleRegistry.register(new TntTimerModule());
		ModuleRegistry.register(new BlockOutlineModule());
		ModuleRegistry.register(new TimeWeatherFogModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.ClearLiquidsModule());

		// Cosmetics (section 6.5)
		ModuleRegistry.register(new CapeCosmeticsModule());
		ModuleRegistry.register(new KillEffectsModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.cosmetics.EmotesModule());
		ModuleRegistry.register(new MintisNetworkModule());

		// Performance (section 6.1)
		ModuleRegistry.register(new FrameTimeGraphModule());
		ModuleRegistry.register(new MemoryMonitorModule());
		ModuleRegistry.register(new GpuUtilizationModule());
		ModuleRegistry.register(new ParticleLimiterModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.AntiFarmLagModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.TntOptimizerModule());
		if (net.mintisclient.mintis.client.modules.performance.GpuHeldMeshes.supported()) {
			ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.GpuMeshesModule());
		}
		ModuleRegistry.register(new PerformanceBoostModule());
		ModuleRegistry.register(new RenderCullingModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.ShaderCacheModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.EntityDetailModule());
		ModuleRegistry.register(new MotionBlurModule());
		if (net.mintisclient.mintis.client.modules.rendering.SkyboxModule.supported()) {
			ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.SkyboxModule());
		}
		ModuleRegistry.register(new FullBrightModule());
		ModuleRegistry.register(new FovModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.rendering.ScreenStretchModule());
		ModuleRegistry.register(new InputSamplerModule());
		ModuleRegistry.register(new net.mintisclient.mintis.client.modules.performance.LowLatencyModule());

		// Utility
		ModuleRegistry.register(new CopyCoordinatesModule());
		ModuleRegistry.register(new CommandKeybindsModule());
		ModuleRegistry.register(new AutoReconnectModule());
		ModuleRegistry.register(new SessionAutoFixerModule());

		// Server Tools (section 6.3)
		ModuleRegistry.register(new EntityCountOverlayModule());
		ModuleRegistry.register(new ChunkBorderOverlayModule());
		ModuleRegistry.register(new ChunkLoadProfilerModule());
		ModuleRegistry.register(new HitboxVisualizerModule());
		ModuleRegistry.register(new WorldBorderVisualizerModule());
		ModuleRegistry.register(new LightLevelOverlayModule());
		ModuleRegistry.register(new TpsTickGraphModule());
		ModuleRegistry.register(new PacketTrafficMonitorModule());
		ModuleRegistry.register(new ParticleDebugOverlayModule());
		ModuleRegistry.register(new ClientLogViewerModule());
		ModuleRegistry.register(new BackgroundQueueModule());

		// Debug (section 6.4)
		ModuleRegistry.register(new ResourceReloadHotkeyModule());
		ModuleRegistry.register(new KeybindConflictCheckerModule());
		ModuleRegistry.register(new LookingAtInspectorModule());
		ModuleRegistry.register(new ModuleProfilerOverlayModule());
	}
}
