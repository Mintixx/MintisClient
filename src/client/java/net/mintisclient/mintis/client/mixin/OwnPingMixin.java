package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Reads the server's echo of Mintis's ping request (OwnPing) - your real ping; vanilla's own handling runs as normal. */
//? if <26.1 {
@Mixin(net.minecraft.client.network.ClientPlayNetworkHandler.class)
public abstract class OwnPingMixin {

	@Inject(method = "onPingResult", at = @At("HEAD"), require = 0)
	private void mintis$ownPing(net.minecraft.network.packet.s2c.query.PingResultS2CPacket packet, CallbackInfo ci) {
		if (net.minecraft.client.MinecraftClient.getInstance().isOnThread()) {
			net.mintisclient.mintis.client.util.OwnPing.answered(packet.startTime());
		}
	}
}
//?} else {
/*@Mixin(net.minecraft.client.multiplayer.ClientPacketListener.class)
public abstract class OwnPingMixin {

	@Inject(method = "handlePongResponse", at = @At("HEAD"), require = 0)
	private void mintis$ownPing(net.minecraft.network.protocol.ping.ClientboundPongResponsePacket packet, CallbackInfo ci) {
		if (net.minecraft.client.Minecraft.getInstance().isSameThread()) {
			net.mintisclient.mintis.client.util.OwnPing.answered(packet.time());
		}
	}
}
*///?}
