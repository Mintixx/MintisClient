package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11 && <26.1 {
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//?} else if >=26.2 {
/*import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Mintis Turbo packet pacing. The client handles every queued packet once per frame, and the server sends chunks in
 * batches: a batch of chunk packets (parse, light sources, light engine, rebuild scheduling) all landed in one frame
 * - that was where the 1% lows went while moving (22% of slow-frame time vs 1.5% on average).
 * On the render thread, packets are now handled until a per-frame time budget is used up (3/4 of a recent frame,
 * 1 to 8 ms); the rest waits for the next frame, in order. Anything left waiting 50 ms is drained in full, so chunks,
 * teleports and keep-alives are never held back noticeably. The integrated server's own processor is untouched.
 */
//? if >=1.21.11 && <26.1 {
@Mixin(net.minecraft.network.PacketApplyBatcher.class)
public abstract class TurboPacketPacingMixin {

	@Shadow
	@Final
	private java.util.Queue<?> entries;

	@Shadow
	@Final
	private Thread thread;

	@Shadow
	private boolean closed;

	@org.spongepowered.asm.mixin.Unique
	private long mintis$lastCall;

	@org.spongepowered.asm.mixin.Unique
	private long mintis$frameAvg = 4_000_000L;

	@org.spongepowered.asm.mixin.Unique
	private long mintis$waitingSince;

	@Inject(method = "apply", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$paced(CallbackInfo ci) {
		if (!net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule.turbo
				|| !net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule.packetPacing
				|| !"Render thread".equals(thread.getName())) {
			return;
		}
		ci.cancel();
		long now = System.nanoTime();
		if (mintis$lastCall != 0) {
			long frame = Math.min(100_000_000L, now - mintis$lastCall);
			mintis$frameAvg += (frame - mintis$frameAvg) / 16;
		}
		mintis$lastCall = now;
		if (entries.isEmpty()) {
			mintis$waitingSince = 0;
			return;
		}
		boolean drainAll = mintis$waitingSince != 0 && now - mintis$waitingSince > 50_000_000L;
		long budget = Math.max(1_000_000L, Math.min(8_000_000L, mintis$frameAvg * 3 / 4));
		long deadline = now + budget;
		while (!closed && !entries.isEmpty()) {
			((TurboPacketHandleInvoker) entries.poll()).mintis$handle();
			if (!drainAll && System.nanoTime() > deadline) {
				break;
			}
		}
		if (entries.isEmpty()) {
			mintis$waitingSince = 0;
		} else if (mintis$waitingSince == 0 || drainAll) {
			mintis$waitingSince = now;
		}
	}
}
//?} else if >=26.2 {
/*@Mixin(net.minecraft.network.PacketProcessor.class)
public abstract class TurboPacketPacingMixin {

	@Shadow
	@Final
	private java.util.Queue<?> packetsToBeHandled;

	@Shadow
	@Final
	private Thread runningThread;

	@Shadow
	private boolean closed;

	@org.spongepowered.asm.mixin.Unique
	private long mintis$lastCall;

	@org.spongepowered.asm.mixin.Unique
	private long mintis$frameAvg = 4_000_000L;

	@org.spongepowered.asm.mixin.Unique
	private long mintis$waitingSince;

	@Inject(method = "processQueuedPackets", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$paced(CallbackInfo ci) {
		if (!net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule.turbo
				|| !net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule.packetPacing
				|| !"Render thread".equals(runningThread.getName())) {
			return;
		}
		ci.cancel();
		long now = System.nanoTime();
		if (mintis$lastCall != 0) {
			long frame = Math.min(100_000_000L, now - mintis$lastCall);
			mintis$frameAvg += (frame - mintis$frameAvg) / 16;
		}
		mintis$lastCall = now;
		if (packetsToBeHandled.isEmpty()) {
			mintis$waitingSince = 0;
			return;
		}
		boolean drainAll = mintis$waitingSince != 0 && now - mintis$waitingSince > 50_000_000L;
		long budget = Math.max(1_000_000L, Math.min(8_000_000L, mintis$frameAvg * 3 / 4));
		long deadline = now + budget;
		while (!closed && !packetsToBeHandled.isEmpty()) {
			((TurboPacketHandleInvoker) packetsToBeHandled.poll()).mintis$handle();
			if (!drainAll && System.nanoTime() > deadline) {
				break;
			}
		}
		if (packetsToBeHandled.isEmpty()) {
			mintis$waitingSince = 0;
		} else if (mintis$waitingSince == 0 || drainAll) {
			mintis$waitingSince = now;
		}
	}
}
*///?} else {
/*@Mixin(targets = "net.minecraft.client.MinecraftClient")
public abstract class TurboPacketPacingMixin {
	// PacketProcessor: 26.2+ (MintisMixinPlugin skips it elsewhere).
}
*///?}
