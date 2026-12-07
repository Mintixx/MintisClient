package net.mintisclient.mintis.dev.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Block Break Progress: how far the block you're mining is (0..1), and which block it is. */
//? if <26.1 {
@Mixin(net.minecraft.client.network.ClientPlayerInteractionManager.class)
public interface BreakProgressAccessor {

	@Accessor("currentBreakingProgress")
	float mintis$progress();

	@Accessor("currentBreakingPos")
	net.minecraft.util.math.BlockPos mintis$pos();

	@Accessor("breakingBlock")
	boolean mintis$breaking();
}
//?} else {
/*@Mixin(net.minecraft.client.multiplayer.MultiPlayerGameMode.class)
public interface BreakProgressAccessor {

	@Accessor("destroyProgress")
	float mintis$progress();

	@Accessor("destroyBlockPos")
	net.minecraft.core.BlockPos mintis$pos();

	@Accessor("isDestroying")
	boolean mintis$breaking();
}
*///?}
