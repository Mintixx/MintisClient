package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 && <26.3 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.framegraph.FramePass;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.mintisclient.mintis.client.modules.performance.DeferredSky;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Mintis Turbo deferred sky, frame side (see {@link net.mintisclient.mintis.client.modules.performance.DeferredSky}): the
 * overworld sky pass keeps its place in the frame graph but does nothing; its work runs inside the main pass right
 * after the solid entities, before the translucent features and translucent terrain.
 */
//? if >=26.2 && <26.3 {
/*@Mixin(net.minecraft.client.renderer.LevelRenderer.class)
public abstract class TurboSkyDeferMixin {

	@Shadow
	@Final
	private LevelRenderState levelRenderState;

	@Unique
	private Runnable mintis$heldSky;

	@WrapOperation(method = "addSkyPass", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FramePass;executes(Ljava/lang/Runnable;)V"))
	private void mintis$holdSky(FramePass pass, Runnable sky, Operation<Void> original) {
		mintis$heldSky = null;
		// Custom Skybox paints over the whole sky: vanilla's would only be drawn to be covered
		if (net.mintisclient.mintis.client.modules.rendering.SkyboxModule.replacesSky()) {
			original.call(pass, (Runnable) () -> { });
			return;
		}
		if (DeferredSky.enabled() && levelRenderState.skyRenderState.skybox == net.minecraft.world.level.dimension.DimensionType.Skybox.OVERWORLD) {
			mintis$heldSky = sky;
			original.call(pass, (Runnable) () -> { });
			return;
		}
		original.call(pass, sky);
	}

	@Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;executeSolid()V", shift = At.Shift.AFTER))
	private void mintis$skyAfterOpaque(CallbackInfo ci) {
		// Custom Skybox: drawn here, after the solid world, only where nothing covers the sky
		net.mintisclient.mintis.client.modules.rendering.SkyboxModule.drawFar();
		Runnable sky = mintis$heldSky;
		if (sky != null) {
			mintis$heldSky = null;
			DeferredSky.run(levelRenderState.cameraRenderState.projectionMatrix, sky);
		}
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.Minecraft")
public abstract class TurboSkyDeferMixin {
	// 26.2 only for now (MintisMixinPlugin skips it elsewhere).
}
//?}
