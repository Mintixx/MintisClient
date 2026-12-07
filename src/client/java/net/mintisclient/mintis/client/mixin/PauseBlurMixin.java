package net.mintisclient.mintis.client.mixin;

//? if <26.1 {
import net.minecraft.client.gui.screen.GameMenuScreen;
import net.minecraft.client.option.GameOptions;
//?} else {
/*import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.PauseScreen;
*///?}
import net.mintisclient.mintis.client.gui.title.ScreenLook;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Mintis+ Customize: the pause menu's own blur strength - only while the pause menu is open, never written to the
 * player's options (their menu blur everywhere else stays what they set).
 */
//? if <26.1 {
@Mixin(GameOptions.class)
public abstract class PauseBlurMixin {

	@Inject(method = "getMenuBackgroundBlurrinessValue()I", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$pauseBlur(CallbackInfoReturnable<Integer> cir) {
		if (net.mintisclient.mintis.client.util.ClientCompat.currentScreen() == null && (net.mintisclient.mintis.client.hud.HudLook.glassBlur()
				|| net.mintisclient.mintis.client.redstone.RedstoneMode.active() && net.mintisclient.mintis.client.gui.widget.MintisStyle.glass())) {
			cir.setReturnValue(net.mintisclient.mintis.client.gui.glass.GlassPrefs.blurRadius(9));   // HUD Style Glass: blur behind the HUD panels
			return;
		}
		if (net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof net.mintisclient.mintis.client.gui.drawer.MintisDrawerScreen drawer) {
			cir.setReturnValue(drawer.blurRadius());   // the full R-Shift menu: strong glass blur, faded in and out
			return;
		}
		if (net.mintisclient.mintis.client.gui.widget.MintisStyle.glass()
				&& net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof net.mintisclient.mintis.client.gui.window.MintisWindow) {
			cir.setReturnValue(net.mintisclient.mintis.client.gui.glass.GlassPrefs.blurRadius(12));   // glass windows: strong - only behind the window (SharpFrame keeps the rest sharp)
			return;
		}
		if (net.mintisclient.mintis.client.gui.widget.MintisStyle.glass() && net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof GameMenuScreen) {
			cir.setReturnValue(net.mintisclient.mintis.client.gui.glass.GlassPrefs.blurRadius(12));   // glass: strong, only behind the panels
			return;
		}
		int blur = ScreenLook.pause().blur;
		if (blur >= 0 && net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof GameMenuScreen) {
			cir.setReturnValue(blur);
		}
	}
}
//?} else {
/*@Mixin(Options.class)
public abstract class PauseBlurMixin {

	@Inject(method = "getMenuBackgroundBlurriness()I", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$pauseBlur(CallbackInfoReturnable<Integer> cir) {
		if (net.mintisclient.mintis.client.util.ClientCompat.currentScreen() == null && (net.mintisclient.mintis.client.hud.HudLook.glassBlur()
				|| net.mintisclient.mintis.client.redstone.RedstoneMode.active() && net.mintisclient.mintis.client.gui.widget.MintisStyle.glass())) {
			cir.setReturnValue(net.mintisclient.mintis.client.gui.glass.GlassPrefs.blurRadius(9));   // HUD Style Glass: blur behind the HUD panels
			return;
		}
		if (net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof net.mintisclient.mintis.client.gui.drawer.MintisDrawerScreen drawer) {
			cir.setReturnValue(drawer.blurRadius());   // the full R-Shift menu: strong glass blur, faded in and out
			return;
		}
		if (net.mintisclient.mintis.client.gui.widget.MintisStyle.glass()
				&& net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof net.mintisclient.mintis.client.gui.window.MintisWindow) {
			cir.setReturnValue(net.mintisclient.mintis.client.gui.glass.GlassPrefs.blurRadius(12));   // glass windows: strong - only behind the window (SharpFrame keeps the rest sharp)
			return;
		}
		if (net.mintisclient.mintis.client.gui.widget.MintisStyle.glass() && net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof PauseScreen) {
			cir.setReturnValue(net.mintisclient.mintis.client.gui.glass.GlassPrefs.blurRadius(12));   // glass: strong, only behind the panels
			return;
		}
		int blur = ScreenLook.pause().blur;
		if (blur >= 0 && net.mintisclient.mintis.client.util.ClientCompat.currentScreen() instanceof PauseScreen) {
			cir.setReturnValue(blur);
		}
	}
}
*///?}
