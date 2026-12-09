package net.mintisclient.mintis.client.gui.glass;

import net.minecraft.client.gui.DrawContext;
import net.mintisclient.mintis.client.gui.widget.MintisDraw;

/** The extra light a Liquid Glass panel gets on top of its (clearer) fill: a sheen, a bright rim and a soft inner glow. */
public final class LiquidGlass {

	private LiquidGlass() {
	}

	public static boolean on() {
		return GlassPrefs.liquid();
	}

	/** Call after the panel's fill. {@code alpha} 0..1 fades it with the panel. */
	public static void shine(DrawContext c, float x, float y, float w, float h, float r, float alpha) {
		if (!on() || w < 8 || h < 8) {
			return;
		}
		int ix = Math.round(x);
		int iy = Math.round(y);
		int iw = Math.round(w);
		int ih = Math.round(h);
		int ri = Math.round(r);
		// a soft sheen over the upper part, fading away
		int sheenH = Math.min(ih / 2, 70);
		MintisDraw.fillRoundedGradient(c, ix + 1, iy + 1, iw - 2, sheenH, Math.max(0, ri - 1), a(0x2A, alpha) | 0xFFFFFF, 0x00FFFFFF);
		// inner glow just inside the rim
		MintisDraw.strokeRounded(c, x + 1.5f, y + 1.5f, w - 3f, h - 3f, Math.max(0f, r - 1.5f), 1f, a(0x12, alpha) | 0xFFFFFF);
		// the rim: bright on the top edge and the left, dim at the bottom
		MintisDraw.strokeRounded(c, x, y, w, h, r, 1f, a(0x3C, alpha) | 0xFFFFFF);
		if (iw > ri * 2) {
			c.fill(ix + ri, iy, ix + iw - ri, iy + 1, a(0x99, alpha) | 0xFFFFFF);
			c.fill(ix + ri, iy + ih - 1, ix + iw - ri, iy + ih, a(0x18, alpha) | 0xFFFFFF);
		}
		if (ih > ri * 2) {
			c.fill(ix, iy + ri, ix + 1, iy + ih - ri, a(0x55, alpha) | 0xFFFFFF);
		}
	}

	private static int a(int base, float alpha) {
		return Math.round(base * Math.max(0f, Math.min(1f, alpha))) << 24;
	}
}
