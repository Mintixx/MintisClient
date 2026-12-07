package net.mintisclient.mintis.client.mixin;

import net.mintisclient.mintis.client.modules.redstone.FastGrowModule;
import net.mintisclient.mintis.client.modules.redstone.TickJournal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Singleplayer redstone tools on the integrated server: Tick Mode's journal, timeline recording, gradual paste jobs and Fast Grow's random-tick scale. */
//? if <26.1 {
@Mixin(net.minecraft.server.world.ServerWorld.class)
public abstract class RedstoneServerLevelMixin {

	@Inject(method = "tick", at = @At("HEAD"))
	private void mintis$tickStart(java.util.function.BooleanSupplier shouldKeepTicking, CallbackInfo ci) {
		if (TickJournal.enabled) {
			TickJournal.onLevelTick((net.minecraft.server.world.ServerWorld) (Object) this);
		}
		if (net.mintisclient.mintis.client.redstone.Timeline.phase() == net.mintisclient.mintis.client.redstone.Timeline.Phase.RECORDING
				&& net.mintisclient.mintis.client.redstone.RmWorld.runsNormally(this)) {
			net.mintisclient.mintis.client.redstone.Timeline.onServerTick(this);
		}
		net.mintisclient.mintis.client.redstone.RmJobs.serverTick(this);
	}

	@ModifyVariable(method = "tickChunk", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int mintis$fastGrow(int randomTickSpeed) {
		return FastGrowModule.scale(randomTickSpeed);
	}
}
//?} else {
/*@Mixin(net.minecraft.server.level.ServerLevel.class)
public abstract class RedstoneServerLevelMixin {

	@Inject(method = "tick", at = @At("HEAD"))
	private void mintis$tickStart(java.util.function.BooleanSupplier haveTime, CallbackInfo ci) {
		if (TickJournal.enabled) {
			TickJournal.onLevelTick((net.minecraft.server.level.ServerLevel) (Object) this);
		}
		if (net.mintisclient.mintis.client.redstone.Timeline.phase() == net.mintisclient.mintis.client.redstone.Timeline.Phase.RECORDING
				&& net.mintisclient.mintis.client.redstone.RmWorld.runsNormally(this)) {
			net.mintisclient.mintis.client.redstone.Timeline.onServerTick(this);
		}
		net.mintisclient.mintis.client.redstone.RmJobs.serverTick(this);
	}

	@ModifyVariable(method = "tickChunk", at = @At("HEAD"), argsOnly = true, ordinal = 0)
	private int mintis$fastGrow(int randomTickSpeed) {
		return FastGrowModule.scale(randomTickSpeed);
	}
}
*///?}
