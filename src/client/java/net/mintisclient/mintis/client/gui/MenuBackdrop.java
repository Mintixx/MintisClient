package net.mintisclient.mintis.client.gui;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

/**
 * A picture of a real Minecraft world, rendered by the game itself: sharp for previews, blurred and darkened behind the
 * title menu.
 */
public final class MenuBackdrop {

	private static final Identifier SHARP = Identifier.of("mintis-client", "textures/gui/world.png");
	private static final Identifier BLURRED = Identifier.of("mintis-client", "textures/gui/world_blurred.png");
	private static final int TW = 1920;
	private static final int TH = 1080;

	private MenuBackdrop() {
	}

	/** Fills the box, cropping the picture to the box's shape (never stretched). */
	public static void draw(DrawContext context, int x, int y, int w, int h, boolean blurred) {
		if (w <= 0 || h <= 0) {
			return;
		}
		float scale = Math.max(w / (float) TW, h / (float) TH);
		int rw = Math.min(TW, Math.round(w / scale));
		int rh = Math.min(TH, Math.round(h / scale));
		context.drawTexture(RenderPipelines.GUI_TEXTURED, blurred ? BLURRED : SHARP, x, y, (TW - rw) / 2f, (TH - rh) / 2f,
				w, h, rw, rh, TW, TH);
	}
}
