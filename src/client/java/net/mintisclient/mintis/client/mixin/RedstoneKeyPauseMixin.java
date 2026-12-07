package net.mintisclient.mintis.client.mixin;

import net.mintisclient.mintis.client.keybind.MintisKeybinds;
import net.mintisclient.mintis.client.redstone.RedstoneMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * While Redstone Mode is on, every Mintis keybind (modules and the Mintis menu) reads as "not pressed" -
 * only Redstone Mode's own keys (separate category) keep working. Vanilla and other mods' keys are untouched.
 */
//? if <26.1 {
@Mixin(net.minecraft.client.option.KeyBinding.class)
public abstract class RedstoneKeyPauseMixin {

	@Inject(method = "wasPressed", at = @At("HEAD"), cancellable = true)
	private void mintis$pauseClick(CallbackInfoReturnable<Boolean> cir) {
		if (mintis$paused()) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "isPressed", at = @At("HEAD"), cancellable = true)
	private void mintis$pauseHeld(CallbackInfoReturnable<Boolean> cir) {
		if (mintis$paused()) {
			cir.setReturnValue(false);
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private boolean mintis$paused() {
		if (!RedstoneMode.active()) {
			return false;
		}
		var self = (net.minecraft.client.option.KeyBinding) (Object) this;
		return self.getCategory() == MintisKeybinds.CATEGORY;
	}
}
//?} else {
/*@Mixin(net.minecraft.client.KeyMapping.class)
public abstract class RedstoneKeyPauseMixin {

	@Inject(method = "consumeClick", at = @At("HEAD"), cancellable = true)
	private void mintis$pauseClick(CallbackInfoReturnable<Boolean> cir) {
		if (mintis$paused()) {
			cir.setReturnValue(false);
		}
	}

	@Inject(method = "isDown", at = @At("HEAD"), cancellable = true)
	private void mintis$pauseHeld(CallbackInfoReturnable<Boolean> cir) {
		if (mintis$paused()) {
			cir.setReturnValue(false);
		}
	}

	@org.spongepowered.asm.mixin.Unique
	private boolean mintis$paused() {
		if (!RedstoneMode.active()) {
			return false;
		}
		var self = (net.minecraft.client.KeyMapping) (Object) this;
		return self.getCategory() == MintisKeybinds.CATEGORY;
	}
}
*///?}
