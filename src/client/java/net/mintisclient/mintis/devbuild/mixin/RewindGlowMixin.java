package net.mintisclient.mintis.devbuild.mixin;

import org.spongepowered.asm.mixin.Mixin;

// Mintis Rewind: outlines for the selected / hidden entities in the editor; a player's glow can be hidden.
//? if >=1.21.11 && <26.1 {
import org.spongepowered.asm.mixin.Mixin;

// Mintis Rewind: outlines for the selected / hidden entities in the editor; a player's glow can be hidden.
@Mixin(net.minecraft.client.MinecraftClient.class)
public abstract class RewindGlowMixin {

	@org.spongepowered.asm.mixin.injection.Inject(method = "hasOutline", at = @org.spongepowered.asm.mixin.injection.At("RETURN"), cancellable = true)
	private void mintis$rewindGlow(net.minecraft.entity.Entity entity, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
		Boolean glow = net.mintisclient.mintis.devbuild.rewind.RewindApply.glowing(entity);
		if (glow != null) {
			cir.setReturnValue(glow);
		}
	}
}
//?} else if <26.2 {
/*@Mixin(net.minecraft.client.MinecraftClient.class)
public abstract class RewindGlowMixin {
}
*///?} else {
/*@Mixin(net.minecraft.client.Minecraft.class)
public abstract class RewindGlowMixin {

	@org.spongepowered.asm.mixin.injection.Inject(method = "shouldEntityAppearGlowing", at = @org.spongepowered.asm.mixin.injection.At("RETURN"), cancellable = true)
	private void mintis$rewindGlow(net.minecraft.world.entity.Entity entity, org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
		Boolean glow = net.mintisclient.mintis.devbuild.rewind.RewindApply.glowing(entity);
		if (glow != null) {
			cir.setReturnValue(glow);
		}
	}
}
*///?}
