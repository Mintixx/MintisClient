package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 && <26.3 {
/*import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.lwjgl.system.MemoryUtil;
*///?}

/**
 * Mintis Turbo (26.2): text glyphs written in one go. Every letter of every text on screen (the whole HUD, chat, menus)
 * went vertex by vertex through the builder - per vertex a begin/validate call, a matrix transform into a new vector
 * and, with Sodium, its copy path with a lock lookup and a thread-local stack per glyph: ~10 % of the render thread
 * with a normal HUD. Here a glyph (with its shadow and bold copies) reserves all its vertices at once and writes them
 * straight into the buffer, in the builder's own layout - the same bytes vanilla writes. Anything unusual (another
 * vertex layout, an unfinished vertex) takes vanilla's path. Off with {@code -Dmintis.noGlyphBulk}.
 */
//? if >=26.2 && <26.3 {
/*@Mixin(targets = "net.minecraft.client.gui.font.glyphs.BakedSheetGlyph$GlyphInstance")
public abstract class TurboGlyphBulkMixin {

	@Unique
	private static final boolean mintis$OFF = Boolean.getBoolean("mintis.noGlyphBulk");
	// Per vertex format: {size, position, color, uv0, light (-1 = none)}, or empty when it can't be written here.
	@Unique
	private static final java.util.IdentityHashMap<com.mojang.blaze3d.vertex.VertexFormat, int[]> mintis$LAYOUTS = new java.util.IdentityHashMap<>();
	@Unique
	private static final int[] mintis$NONE = new int[0];

	@Shadow
	@Final
	private float x;
	@Shadow
	@Final
	private float y;
	@Shadow
	@Final
	private int color;
	@Shadow
	@Final
	private int shadowColor;
	@Shadow
	@Final
	private net.minecraft.client.gui.font.glyphs.BakedSheetGlyph glyph;
	@Shadow
	@Final
	private net.minecraft.network.chat.Style style;
	@Shadow
	@Final
	private float boldOffset;
	@Shadow
	@Final
	private float shadowOffset;

	@Shadow
	private boolean hasShadow() {
		return false;
	}

	@Unique
	private static com.mojang.blaze3d.vertex.VertexFormat mintis$lastFormat;
	@Unique
	private static int[] mintis$lastLayout;

	@Unique
	private static int[] mintis$layout(com.mojang.blaze3d.vertex.VertexFormat format) {
		// the text format is the same glyph after glyph: one remembered entry before the map
		if (format == mintis$lastFormat) {
			return mintis$lastLayout;
		}
		int[] hit = mintis$LAYOUTS.get(format);
		if (hit != null) {
			mintis$lastFormat = format;
			mintis$lastLayout = hit;
			return hit;
		}
		int[] layout = {format.getVertexSize(), -1, -1, -1, -1};
		for (com.mojang.blaze3d.vertex.VertexFormatElement element : format.getElements()) {
			switch (element.name()) {
				case "Position" -> layout[1] = element.offset();
				case "Color" -> layout[2] = element.offset();
				case "UV0" -> layout[3] = element.offset();
				case "UV2" -> layout[4] = element.offset();
				default -> layout = null;
			}
			if (layout == null) {
				break;
			}
		}
		if (layout != null && (layout[1] < 0 || layout[3] < 0)) {
			layout = null;
		}
		mintis$LAYOUTS.put(format, layout == null ? mintis$NONE : layout);
		mintis$lastFormat = format;
		mintis$lastLayout = layout == null ? mintis$NONE : layout;
		return mintis$lastLayout;
	}

	@Inject(method = "render(Lorg/joml/Matrix4fc;Lcom/mojang/blaze3d/vertex/VertexConsumer;IZ)V", at = @At("HEAD"), cancellable = true)
	private void mintis$bulk(org.joml.Matrix4fc pose, com.mojang.blaze3d.vertex.VertexConsumer buffer, int light, boolean flat, CallbackInfo ci) {
		if (mintis$OFF || !(buffer instanceof com.mojang.blaze3d.vertex.BufferBuilder builder)
				|| !(buffer instanceof net.mintisclient.mintis.client.util.BulkVertexSink sink)) {
			return;
		}
		int[] layout = mintis$layout(((TurboGlyphFormatAccessor) builder).mintis$format());
		if (layout.length == 0) {
			return;
		}
		boolean bold = style.isBold();
		boolean italic = style.isItalic();
		boolean shadow = hasShadow();
		int quads = (bold ? 2 : 1) * (shadow ? 2 : 1);
		long p = sink.mintis$reserveRawVertices(quads * 4);
		if (p == -1L) {
			return;
		}
		TurboGlyphInfoAccessor g = (TurboGlyphInfoAccessor) glyph;
		float zFighter = flat ? 0f : 0.001f;
		int stride = layout[0] * 4;
		float depth = 0f;
		if (shadow) {
			mintis$quad(p, layout, pose, g, italic, x + shadowOffset, y + shadowOffset, 0f, shadowColor, bold, light);
			p += stride;
			if (bold) {
				mintis$quad(p, layout, pose, g, italic, x + boldOffset + shadowOffset, y + shadowOffset, zFighter, shadowColor, true, light);
				p += stride;
			}
			depth = flat ? 0f : 0.03f;
		}
		mintis$quad(p, layout, pose, g, italic, x, y, depth, color, bold, light);
		if (bold) {
			p += stride;
			mintis$quad(p, layout, pose, g, italic, x + boldOffset, y, depth + zFighter, color, true, light);
		}
		ci.cancel();
	}

	@Unique
	private static void mintis$quad(long p, int[] layout, org.joml.Matrix4fc pose, TurboGlyphInfoAccessor g, boolean italic, float x, float y, float z,
			int argb, boolean bold, int light) {
		float x0 = x + g.mintis$left();
		float x1 = x + g.mintis$right();
		float y0 = y + g.mintis$up();
		float y1 = y + g.mintis$down();
		float shearTop = italic ? 1f - 0.25f * g.mintis$up() : 0f;
		float shearBottom = italic ? 1f - 0.25f * g.mintis$down() : 0f;
		float e = bold ? 0.1f : 0f;
		int abgr = argb & 0xFF00FF00 | (argb >>> 16) & 0xFF | (argb & 0xFF) << 16;
		int size = layout[0];
		mintis$vertex(p, layout, pose, x0 + shearTop - e, y0 - e, z, abgr, g.mintis$u0(), g.mintis$v0(), light);
		mintis$vertex(p + size, layout, pose, x0 + shearBottom - e, y1 + e, z, abgr, g.mintis$u0(), g.mintis$v1(), light);
		mintis$vertex(p + size * 2L, layout, pose, x1 + shearBottom + e, y1 + e, z, abgr, g.mintis$u1(), g.mintis$v1(), light);
		mintis$vertex(p + size * 3L, layout, pose, x1 + shearTop + e, y0 - e, z, abgr, g.mintis$u1(), g.mintis$v0(), light);
	}

	@Unique
	private static void mintis$vertex(long p, int[] layout, org.joml.Matrix4fc m, float x, float y, float z, int abgr, float u, float v, int light) {
		long at = p + layout[1];
		MemoryUtil.memPutFloat(at, m.m00() * x + m.m10() * y + m.m20() * z + m.m30());
		MemoryUtil.memPutFloat(at + 4, m.m01() * x + m.m11() * y + m.m21() * z + m.m31());
		MemoryUtil.memPutFloat(at + 8, m.m02() * x + m.m12() * y + m.m22() * z + m.m32());
		if (layout[2] >= 0) {
			MemoryUtil.memPutInt(p + layout[2], abgr);
		}
		MemoryUtil.memPutFloat(p + layout[3], u);
		MemoryUtil.memPutFloat(p + layout[3] + 4, v);
		if (layout[4] >= 0) {
			MemoryUtil.memPutInt(p + layout[4], light);
		}
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.MinecraftClient")
public abstract class TurboGlyphBulkMixin {
}
//?}
