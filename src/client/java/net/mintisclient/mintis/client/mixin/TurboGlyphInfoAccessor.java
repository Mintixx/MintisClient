package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 && <26.3 {
/*import org.spongepowered.asm.mixin.gen.Accessor;
*///?}

/** Mintis Turbo (26.2): a font glyph's atlas UVs and box, for the bulk glyph path ({@link TurboGlyphBulkMixin}). */
//? if >=26.2 && <26.3 {
/*@Mixin(net.minecraft.client.gui.font.glyphs.BakedSheetGlyph.class)
public interface TurboGlyphInfoAccessor {

	@Accessor("u0")
	float mintis$u0();

	@Accessor("u1")
	float mintis$u1();

	@Accessor("v0")
	float mintis$v0();

	@Accessor("v1")
	float mintis$v1();

	@Accessor("left")
	float mintis$left();

	@Accessor("right")
	float mintis$right();

	@Accessor("up")
	float mintis$up();

	@Accessor("down")
	float mintis$down();
}
*///?} else {
@Mixin(targets = "net.minecraft.client.MinecraftClient")
public interface TurboGlyphInfoAccessor {
}
//?}
