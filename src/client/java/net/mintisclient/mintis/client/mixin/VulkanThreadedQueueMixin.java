package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 && <26.3 {
/*import net.mintisclient.mintis.client.modules.performance.ThreadedPresent;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Threaded present, queue side: the graphics queue must only be used by one thread at a time, so waiting for the queue
 * to go idle first lets the present thread finish what it was handed (see
 * {@link net.mintisclient.mintis.client.modules.performance.ThreadedPresent}).
 */
//? if >=26.2 && <26.3 {
/*@Mixin(com.mojang.blaze3d.vulkan.VulkanQueue.class)
public abstract class VulkanThreadedQueueMixin {

	@Inject(method = "waitIdle", at = @At("HEAD"))
	private void mintis$drainFirst(CallbackInfo ci) {
		ThreadedPresent.drain();
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.Minecraft")
public abstract class VulkanThreadedQueueMixin {
	// 26.2 only for now (MintisMixinPlugin skips it elsewhere).
}
//?}
