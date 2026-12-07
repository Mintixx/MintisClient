package net.mintisclient.mintis.preview.mixin;

import net.mintisclient.mintis.preview.tweaks.MountAlpha;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

/** Gives every living-entity render state the alpha Rideable Opacity wants it drawn with (1 = normal). */
//? if <1.21.2 {
/*@Mixin(net.minecraft.client.MinecraftClient.class) // 1.21.1: no render states - nothing reads it there
*///?} else if <26.1 {
@Mixin(net.minecraft.client.render.entity.state.LivingEntityRenderState.class)
//?} else {
/*@Mixin(net.minecraft.client.renderer.entity.state.LivingEntityRenderState.class)
*///?}
public abstract class RideableAlphaStateMixin implements MountAlpha {

	@Unique
	private float mintis$alpha = 1f;

	@Override
	public float mintis$mountAlpha() {
		return mintis$alpha;
	}

	@Override
	public void mintis$setMountAlpha(float alpha) {
		mintis$alpha = alpha;
	}
}
