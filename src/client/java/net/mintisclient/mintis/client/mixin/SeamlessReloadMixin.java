package net.mintisclient.mintis.client.mixin;

import net.mintisclient.mintis.client.modules.performance.SeamlessReloadModule;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Seamless Resource Reload: a reload's overlay draws the open screen and a small progress bar instead of the red screen,
 * skips vanilla's one-second grace period and goes away as soon as the reload is done. The first load at startup is the
 * Mintis Loading Screen's instead (MintisLoadingScreenModule).
 */
//? if <26.1 {
@Mixin(net.minecraft.client.gui.screen.SplashOverlay.class)
public abstract class SeamlessReloadMixin {

	@Shadow @Final private net.minecraft.client.MinecraftClient client;
	@Shadow @Final private net.minecraft.resource.ResourceReload reload;
	@Shadow @Final private boolean reloading;
	@Shadow private long reloadCompleteTime;
	@Shadow private long reloadStartTime;

	@Unique
	private float mintis$progress;

	//? if <1.21.2 {
	/*@Shadow @Final private java.util.function.Consumer<java.util.Optional<Throwable>> exceptionHandler;

	// Minecraft 1.21.1 finishes the reload inside render() (1.21.2 and later do it in tick()) - and this mixin cancels render(),
	// so on 1.21.1 the loading screen never ended: do what vanilla does when the reload is done.
	@Unique
	private void mintis$completeReload() {
		if (reloadCompleteTime == -1L && reload.isComplete()) {
			try {
				reload.throwException();
				exceptionHandler.accept(java.util.Optional.empty());
			} catch (Throwable t) {
				exceptionHandler.accept(java.util.Optional.of(t));
			}
			reloadCompleteTime = net.minecraft.util.Util.getMeasuringTimeMs();
			if (client.currentScreen != null) {
				client.currentScreen.init(client, client.getWindow().getScaledWidth(), client.getWindow().getScaledHeight());
			}
		}
	}
	*///?}

	@Inject(method = "render", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$seamless(net.minecraft.client.gui.DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!reloading) {
			if (net.mintisclient.mintis.client.modules.qol.MintisLoadingScreenModule.active()) {
				ci.cancel();
				//? if <1.21.2 {
				/*mintis$completeReload();
				*///?}
				float doneFor = reloadCompleteTime > -1L ? (net.minecraft.util.Util.getMeasuringTimeMs() - reloadCompleteTime) / 1000f : -1f;
				if (net.mintisclient.mintis.client.modules.qol.MintisLoadingScreenModule.safeRender(context, reload.getProgress(), doneFor, offset -> {
					if (client.currentScreen != null) {
						context.getMatrices().pushMatrix();
						try {
							context.getMatrices().translate(0f, offset);
							client.currentScreen.renderWithTooltip(context, mouseX, mouseY, delta);
						} finally {
							context.getMatrices().popMatrix();
						}
					}
				})) {
					client.setOverlay(null);
				}
			}
			return;
		}
		if (!SeamlessReloadModule.active()) {
			return;
		}
		ci.cancel();
		if (reloadStartTime == -1L) {
			reloadStartTime = net.minecraft.util.Util.getMeasuringTimeMs() - 1000L; // no grace period
		}
		//? if <1.21.2 {
		/*mintis$completeReload();
		*///?}
		if (reloadCompleteTime > -1L) {
			client.setOverlay(null);
			return;
		}
		try {
			if (client.currentScreen != null) {
				client.currentScreen.renderWithTooltip(context, mouseX, mouseY, delta);
			}
			mintis$progress = Math.max(mintis$progress, reload.getProgress());
			SeamlessReloadModule.drawProgress(context, mintis$progress);
		} catch (RuntimeException | LinkageError e) {
			SeamlessReloadModule.fail(e);
		}
	}
}
//?} else if <26.2 {
/*@Mixin(net.minecraft.client.gui.screens.LoadingOverlay.class)
public abstract class SeamlessReloadMixin {

	@Shadow @Final private net.minecraft.client.Minecraft minecraft;
	@Shadow @Final private net.minecraft.server.packs.resources.ReloadInstance reload;
	@Shadow @Final private boolean fadeIn;
	@Shadow private long fadeOutStart;
	@Shadow private long fadeInStart;

	@Unique
	private float mintis$progress;

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$seamless(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
		if (!fadeIn) {
			if (net.mintisclient.mintis.client.modules.qol.MintisLoadingScreenModule.active()) {
				ci.cancel();
				float doneFor = fadeOutStart > -1L ? (net.minecraft.util.Util.getMillis() - fadeOutStart) / 1000f : -1f;
				if (net.mintisclient.mintis.client.modules.qol.MintisLoadingScreenModule.safeRender(graphics, reload.getActualProgress(), doneFor, offset -> {
					if (minecraft.screen != null) {
						graphics.pose().pushMatrix();
						try {
							graphics.pose().translate(0f, offset);
							minecraft.screen.extractRenderStateWithTooltipAndSubtitles(graphics, mouseX, mouseY, a);
						} finally {
							graphics.pose().popMatrix();
						}
					}
				})) {
					minecraft.setOverlay(null);
				}
			}
			return;
		}
		if (!SeamlessReloadModule.active()) {
			return;
		}
		ci.cancel();
		if (fadeInStart == -1L) {
			fadeInStart = net.minecraft.util.Util.getMillis() - 1000L;
		}
		if (fadeOutStart > -1L) {
			minecraft.setOverlay(null);
			return;
		}
		try {
			if (minecraft.screen != null) {
				minecraft.screen.extractRenderStateWithTooltipAndSubtitles(graphics, mouseX, mouseY, a);
			}
			mintis$progress = Math.max(mintis$progress, reload.getActualProgress());
			SeamlessReloadModule.drawProgress(graphics, mintis$progress);
		} catch (RuntimeException | LinkageError e) {
			SeamlessReloadModule.fail(e);
		}
	}
}
*///?} else {
/*@Mixin(net.minecraft.client.gui.screens.LoadingOverlay.class)
public abstract class SeamlessReloadMixin {

	@Shadow @Final private net.minecraft.client.Minecraft minecraft;
	@Shadow @Final private net.minecraft.server.packs.resources.ReloadInstance reload;
	@Shadow @Final private boolean fadeIn;
	@Shadow private long fadeOutStart;
	@Shadow private long fadeInStart;

	@Unique
	private float mintis$progress;

	@Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$seamless(net.minecraft.client.gui.GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
		if (!fadeIn) {
			if (net.mintisclient.mintis.client.modules.qol.MintisLoadingScreenModule.active()) {
				ci.cancel();
				float doneFor = fadeOutStart > -1L ? (net.minecraft.util.Util.getMillis() - fadeOutStart) / 1000f : -1f;
				if (net.mintisclient.mintis.client.modules.qol.MintisLoadingScreenModule.safeRender(graphics, reload.getActualProgress(), doneFor, offset -> {
					if (minecraft.gui.screen() != null) {
						graphics.pose().pushMatrix();
						try {
							graphics.pose().translate(0f, offset);
							minecraft.gui.screen().extractRenderStateWithTooltipAndSubtitles(graphics, mouseX, mouseY, a);
						} finally {
							graphics.pose().popMatrix();
						}
					}
				})) {
					minecraft.gui.setOverlay(null);
				}
			}
			return;
		}
		if (!SeamlessReloadModule.active()) {
			return;
		}
		ci.cancel();
		if (fadeInStart == -1L) {
			fadeInStart = net.minecraft.util.Util.getMillis() - 1000L;
		}
		if (fadeOutStart > -1L) {
			minecraft.gui.setOverlay(null);
			return;
		}
		try {
			if (minecraft.gui.screen() != null) {
				minecraft.gui.screen().extractRenderStateWithTooltipAndSubtitles(graphics, mouseX, mouseY, a);
			}
			mintis$progress = Math.max(mintis$progress, reload.getActualProgress());
			SeamlessReloadModule.drawProgress(graphics, mintis$progress);
		} catch (RuntimeException | LinkageError e) {
			SeamlessReloadModule.fail(e);
		}
	}
}
*///?}
