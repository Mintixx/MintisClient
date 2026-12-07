package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 && <26.3 {
/*import net.mintisclient.mintis.client.modules.performance.GpuModelMeshes;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Mintis Turbo GPU model meshes, the recording side: a model GpuModelMeshes takes is posed (setupAnim) but not written by
 * vanilla's part walk this frame. 26.2 (MintisMixinPlugin).
 */
//? if >=26.2 && <26.3 {
/*@Mixin(net.minecraft.client.renderer.feature.ModelFeatureRenderer.class)
public abstract class TurboEntityModelMeshMixin {

	@Inject(method = "prepareModel", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$keepOnGpu(net.minecraft.client.renderer.feature.ModelFeatureRenderer.Submit<?> submit, CallbackInfo ci) {
		if (GpuModelMeshes.record(submit)) {
			ci.cancel();
		}
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.Minecraft")
public abstract class TurboEntityModelMeshMixin {
	// 26.2 only (MintisMixinPlugin skips it elsewhere).
}
//?}
