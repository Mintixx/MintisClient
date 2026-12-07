package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Mintis Turbo - particle layer cache: every particle added to the frame's particle state looked its layer's storage up in a
 * HashMap (hash + equals per particle). Particles of one group come in long runs of the same layer, so the last layer and
 * its storage are kept and the map is only asked when the layer changes; cleared with the state each frame. Off with -Dmintis.particleReuse=false.
 */
//? if >=26.2 {
/*@Mixin(net.minecraft.client.renderer.state.level.QuadParticleRenderState.class)
public abstract class TurboParticleLayerCacheMixin {

	@Unique
	private static final boolean ON = !"false".equals(System.getProperty("mintis.particleReuse"));
	@Unique
	private Object mintis$lastLayer;
	@Unique
	private Object mintis$lastStorage;

	@WrapOperation(method = "add", at = @At(value = "INVOKE", target = "Ljava/util/Map;computeIfAbsent(Ljava/lang/Object;Ljava/util/function/Function;)Ljava/lang/Object;"),
			require = 0)
	private Object mintis$lastLayerStorage(java.util.Map<Object, Object> map, Object layer, java.util.function.Function<Object, Object> create,
			Operation<Object> original) {
		if (ON && layer == mintis$lastLayer && mintis$lastStorage != null) {
			return mintis$lastStorage;
		}
		Object storage = original.call(map, layer, create);
		mintis$lastLayer = layer;
		mintis$lastStorage = storage;
		return storage;
	}

	@Inject(method = "clear", at = @At("HEAD"), require = 0)
	private void mintis$forgetLayer(CallbackInfo ci) {
		mintis$lastLayer = null;
		mintis$lastStorage = null;
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.MinecraftClient")
public abstract class TurboParticleLayerCacheMixin {
	// 26.2+ only.
}
//?}
