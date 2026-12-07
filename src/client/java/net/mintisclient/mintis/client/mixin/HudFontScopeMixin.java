package net.mintisclient.mintis.client.mixin;

//? if <26.1 {
import net.minecraft.client.gui.hud.InGameHud;
//?} else if <26.2 {
/*import net.minecraft.client.gui.Gui;
*///?} else {
/*import net.minecraft.client.gui.Hud;
*///?}
import net.mintisclient.mintis.client.gui.MintisFonts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keeps chat/hotbar/scoreboard in the vanilla font while a Mintis menu (Inter) is open on top. */
//? if <26.1 {
@Mixin(InGameHud.class)
//?} else if <26.2 {
/*@Mixin(Gui.class)
*///?} else {
/*@Mixin(Hud.class)
*///?}
public abstract class HudFontScopeMixin {

	//? if <26.1 {
	@Inject(method = "render", at = @At("HEAD"))
	//?} else {
	/*@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At("HEAD"))
	*///?}
	private void mintis$hudFontStart(CallbackInfo ci) {
		MintisFonts.beginHud();
	}

	//? if <26.1 {
	@Inject(method = "render", at = @At("RETURN"))
	//?} else {
	/*@Inject(method = "extractRenderState(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", at = @At("RETURN"))
	*///?}
	private void mintis$hudFontEnd(CallbackInfo ci) {
		MintisFonts.endHud();
	}
}
