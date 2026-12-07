package net.mintisclient.mintis.devbuild.mixin;

import org.spongepowered.asm.mixin.Mixin;

/** Mintis Rewind: which protocol (configuration / play, bound to the server's registries) the next packets are encoded with. */
//? if >=1.21.11 && <26.1 {
@Mixin(net.minecraft.network.ClientConnection.class)
public abstract class RewindProtocolMixin {

	@org.spongepowered.asm.mixin.injection.Inject(method = "transitionInbound", at = @org.spongepowered.asm.mixin.injection.At("HEAD"))
	private void mintis$rewindProtocol(net.minecraft.network.state.NetworkState<?> info, net.minecraft.network.listener.PacketListener listener,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		net.mintisclient.mintis.devbuild.rewind.RewindRecorder.onInbound(info);
	}
}
//?} else if <26.2 {
/*@Mixin(net.minecraft.client.MinecraftClient.class)
public abstract class RewindProtocolMixin {
}
*///?} else {
/*@Mixin(net.minecraft.network.Connection.class)
public abstract class RewindProtocolMixin {

	@org.spongepowered.asm.mixin.injection.Inject(method = "setupInboundProtocol", at = @org.spongepowered.asm.mixin.injection.At("HEAD"))
	private void mintis$rewindProtocol(net.minecraft.network.ProtocolInfo<?> info, net.minecraft.network.PacketListener listener,
			org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		net.mintisclient.mintis.devbuild.rewind.RewindRecorder.onInbound(info);
	}
}
*///?}
