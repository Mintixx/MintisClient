package net.mintisclient.mintis.client.mixin;

import net.mintisclient.mintis.client.gui.MintisFonts;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Every glyph lookup (measuring and drawing) passes through this one private method, so swapping
 * the font id here moves Mintis menus onto Inter without touching any call site - see
 * {@link MintisFonts} for the scope and the per-GUI-scale font trick.
 */
//? if <1.21.2 {
/*// 1.21.1: every glyph lookup asks getFontStorage(Identifier) for the font.
@Mixin(net.minecraft.client.font.TextRenderer.class)
public abstract class MenuFontMixin {

	@ModifyVariable(method = "getFontStorage", at = @At("HEAD"), argsOnly = true)
	private net.minecraft.util.Identifier mintis$menuFont(net.minecraft.util.Identifier id) {
		return net.mintisclient.mintis.client.compat.StyleSpriteSource.id(MintisFonts.remap(net.mintisclient.mintis.client.compat.StyleSpriteSource.of(id)));
	}
}
*///?} else if <26.1 {
@Mixin(net.minecraft.client.font.TextRenderer.class)
public abstract class MenuFontMixin {

	@ModifyVariable(method = "getGlyphs", at = @At("HEAD"), argsOnly = true)
	private net.minecraft.text.StyleSpriteSource mintis$menuFont(net.minecraft.text.StyleSpriteSource source) {
		return MintisFonts.remap(source);
	}
}
//?} else {
/*@Mixin(net.minecraft.client.gui.Font.class)
public abstract class MenuFontMixin {

	@ModifyVariable(method = "getGlyphSource", at = @At("HEAD"), argsOnly = true)
	private net.minecraft.network.chat.FontDescription mintis$menuFont(net.minecraft.network.chat.FontDescription source) {
		return MintisFonts.remap(source);
	}
}
*///?}
