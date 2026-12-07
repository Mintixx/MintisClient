package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11 && <26.1 {
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} else if >=26.2 {
/*import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Mintis Turbo: fonts reloaded - drop every remembered glyph list (see
 * {@link net.mintisclient.mintis.client.modules.performance.FontPrepareMemo}). 26.2+ (MintisMixinPlugin).
 */
//? if >=1.21.11 && <26.1 {
@Mixin(net.minecraft.client.font.FontManager.class)
public abstract class TurboFontReloadMixin {

	@Inject(method = "reload(Lnet/minecraft/client/font/FontManager$ProviderIndex;Lnet/minecraft/util/profiler/Profiler;)V", at = @At("HEAD"))
	private void mintis$dropPreparedText(CallbackInfo ci) {
		net.mintisclient.mintis.client.modules.performance.FontPrepareMemo.clear();
		net.mintisclient.mintis.client.modules.performance.GpuHeldMeshes.clear(); // models are baked again in the same reload
		net.mintisclient.mintis.client.modules.performance.GpuModelMeshes.clear();
	}
}
//?} else if >=26.2 {
/*@Mixin(net.minecraft.client.gui.font.FontManager.class)
public abstract class TurboFontReloadMixin {

	@Inject(method = "apply", at = @At("HEAD"))
	private void mintis$dropPreparedText(CallbackInfo ci) {
		net.mintisclient.mintis.client.modules.performance.FontPrepareMemo.clear();
		net.mintisclient.mintis.client.modules.performance.GpuHeldMeshes.clear(); // models are baked again in the same reload
		net.mintisclient.mintis.client.modules.performance.GpuModelMeshes.clear();
	}
}
*///?} else {
/*@Mixin(targets = "net.minecraft.client.MinecraftClient")
public abstract class TurboFontReloadMixin {
	// 26.2+ only (MintisMixinPlugin skips it elsewhere).
}
*///?}
