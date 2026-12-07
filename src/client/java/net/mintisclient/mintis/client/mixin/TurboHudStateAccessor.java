package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11 && <26.1 {
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
//?} else if >=26.2 {
/*import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
*///?}

/**
 * Mintis Turbo HUD frame cache: lets HudFrameCache swap the extractor's render state for a recording proxy while Mintis's
 * HUD modules draw. 26.2+ only (MintisMixinPlugin).
 */
//? if >=1.21.11 && <26.1 {
@Mixin(net.minecraft.client.gui.DrawContext.class)
public interface TurboHudStateAccessor {

	@Accessor("state")
	net.minecraft.client.gui.render.state.GuiRenderState mintis$state();

	@Mutable
	@Accessor("state")
	void mintis$setState(net.minecraft.client.gui.render.state.GuiRenderState state);
}
//?} else if >=26.2 {
/*@Mixin(net.minecraft.client.gui.GuiGraphicsExtractor.class)
public interface TurboHudStateAccessor {

	@Accessor("guiRenderState")
	net.minecraft.client.renderer.state.gui.GuiRenderState mintis$state();

	@Mutable
	@Accessor("guiRenderState")
	void mintis$setState(net.minecraft.client.renderer.state.gui.GuiRenderState state);
}
*///?} else {
/*@Mixin(targets = "net.minecraft.client.MinecraftClient")
public interface TurboHudStateAccessor {
	// HUD frame cache: 26.2+ only (MintisMixinPlugin skips it elsewhere).
}
*///?}
