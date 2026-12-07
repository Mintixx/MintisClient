package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 {
/*import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.mintisclient.mintis.client.modules.rendering.MintisShadersModule;
import net.mintisclient.mintis.client.modules.rendering.MintisShadowEntities;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Mintis Shaders: keeps this frame's entity render states for the entity shadow pass - vanilla clears
 * the list right after submitting them, before the shadow pass runs.
 */
//? if >=26.2 {
/*@Mixin(LevelRenderer.class)
public abstract class MintisShadowEntityStatesMixin {

	@Inject(method = "submitFeatures(Lnet/minecraft/client/renderer/state/level/LevelRenderState;Lnet/minecraft/client/renderer/SubmitNodeCollector;Z)V",
			at = @At("HEAD"), require = 1)
	private void mintis$keepEntityStates(LevelRenderState state, net.minecraft.client.renderer.SubmitNodeCollector collector, boolean outlines, CallbackInfo ci) {
		MintisShadowEntities.FRAME_STATES.clear();
		if (MintisShadersModule.entityShadowsActive()) {
			MintisShadowEntities.FRAME_STATES.addAll(state.entityRenderStates);
		}
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.Minecraft")
public abstract class MintisShadowEntityStatesMixin {
	// Mintis Shaders: 26.2 only for now (MintisMixinPlugin skips it elsewhere).
}
//?}
