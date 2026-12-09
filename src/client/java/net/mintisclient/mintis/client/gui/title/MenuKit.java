package net.mintisclient.mintis.client.gui.title;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.mintisclient.mintis.client.gui.widget.MintisAnim;
import net.mintisclient.mintis.client.gui.widget.MintisDraw;
import net.mintisclient.mintis.client.gui.widget.MintisNavIcons;
import net.mintisclient.mintis.client.theme.ThemeManager;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * The 0.9.7 menu look shared by the title screen and the pause menu (and the redesigned Mintis screens): Sora for
 * headings, Inter for text, JetBrains Mono for numbers and keys; graphite glass panels with a hairline edge; the
 * theme accent only for what's primary or active. Same tokens as the launcher.
 */
public final class MenuKit {

	public static final int TEXT = 0xFFEDE6E6;
	public static final int TEXT_2 = 0xFFB3A8A9;
	public static final int TEXT_3 = 0xFF8E8384;
	public static final int PANEL = 0xC40C0A0A;
	public static final int SURFACE_2 = 0x0FFFFFFF;
	public static final int HAIRLINE = 0x17FFFFFF;
	public static final int GREEN = 0xFF3DDC97;
	public static final int GOLD = 0xFFF7C04A;
	public static final int BLUE = 0xFF5AA9FF;
	public static final int RED_TEXT = 0xFFFF7A7E;

	private static final Identifier LOGO = Identifier.of("mintis-client", "textures/icon/logo.png");
	private static final Identifier DISPLAY = Identifier.of("mintis-client", "display");
	private static final Identifier DISPLAY_SM = Identifier.of("mintis-client", "display_sm");
	private static final Identifier DISPLAY_LG = Identifier.of("mintis-client", "display_lg");
	private static final Identifier HERO = Identifier.of("mintis-client", "hero");
	private static final Identifier UI_SM = Identifier.of("mintis-client", "ui_sm");
	private static final Identifier MONO = Identifier.of("mintis-client", "mono");
	private static final Identifier UI = Identifier.of("mintis-client", "ui");
	private static final Identifier UI_BOLD = Identifier.of("mintis-client", "ui_bold");

	/** Line heights of the fonts above, in GUI pixels (for centring text in a row). */
	public static final int H_DISPLAY = 10;
	public static final int H_DISPLAY_SM = 8;
	public static final int H_DISPLAY_LG = 14;
	public static final int H_HERO = 21;
	public static final int H_MONO = 6;
	public static final int H_UI = 8;

	private MenuKit() {
	}

	// ---- Colours ----

	/** Mintis+ Customize: an accent for the screen being drawn (0xRRGGBB), -1 for the theme's. Set and cleared around one render. */
	public static int accentOverride = -1;

	public static int accent() {
		if (net.mintisclient.mintis.client.gui.widget.MintisStyle.glass()) {
			return net.mintisclient.mintis.client.gui.glass.GlassPrefs.accent();   // glass: the accent from Settings > Theme (white by default)
		}
		return accentOverride >= 0 ? accentOverride | 0xFF000000 : ThemeManager.active().accentStart() | 0xFF000000;
	}

	/** The accent lifted for text on dark glass (readable even for dark accents). */
	public static int accentText() {
		return MintisAnim.lerpArgb(accent(), 0xFFFFFFFF, 0.28f);
	}

	public static int onAccent() {
		if (net.mintisclient.mintis.client.gui.widget.MintisStyle.glass()) {
			return net.mintisclient.mintis.client.gui.glass.GlassPrefs.onAccent();
		}
		return ThemeManager.active().onAccent();
	}

	// ---- Fonts ----

	public static Text display(String s) {
		return font(s, DISPLAY);
	}

	public static Text displaySm(String s) {
		return font(s, DISPLAY_SM);
	}

	public static Text displayLg(String s) {
		return font(s, DISPLAY_LG);
	}

	/** Inter SemiBold 7 - kickers ("WINGS · AFTERLIFE"), section labels and counts, like the launcher's small caps. */
	public static Text small(String s) {
		return font(s, UI_SM);
	}

	/** Sora Bold 26 - store hero titles. */
	public static Text hero(String s) {
		return font(s, HERO);
	}

	public static Text mono(String s) {
		return font(s, MONO);
	}

	/** Window titles: Geist SemiBold, a size up (crisp per GUI scale). */
	public static Text title13(String s) {
		return font(s, Identifier.of("mintis-client", "menu_title"));
	}

	/** {@code s} in any Mintis font by its id path (e.g. {@code dr_r_5}). */
	public static Text inFont(String s, String fontPath) {
		return font(s, Identifier.of("mintis-client", fontPath));
	}

	public static Text ui(String s) {
		return font(s, UI);
	}

	public static Text uiBold(String s) {
		return font(s, UI_BOLD);
	}

	/** {@code text} (a vanilla button label, any language) in the given Mintis font, keeping its words. */
	public static Text restyle(Text text, boolean bold) {
		return font(text.getString(), bold ? UI_BOLD : UI);
	}

	/** {@code text} keeping its own colours and formatting, in Inter semibold - or Sora when {@code sora} (the HUD's fonts). */
	//? if <26.1 {
	public static Text inFont(Text text, boolean sora) {
		var copy = text.copy();
		copy.setStyle(copy.getStyle().withFont(new net.minecraft.text.StyleSpriteSource.Font(sora ? DISPLAY_SM : UI_BOLD)));
		return copy;
	}
	//?} else {
	/*public static Text inFont(Text text, boolean sora) {
		var copy = text.copy();
		copy.setStyle(copy.getStyle().withFont(new net.minecraft.network.chat.FontDescription.Resource(sora ? DISPLAY_SM : UI_BOLD)));
		return copy;
	}
	*///?}

	/** {@code s} / {@code text} in one of Mintis's fonts by name ("hud_sora", "ui_bold"...), keeping the text's own styling. */
	public static Text inNamedFont(String s, String fontPath) {
		return font(s, Identifier.of("mintis-client", fontPath));
	}

	//? if <26.1 {
	public static Text inNamedFont(Text text, String fontPath) {
		var copy = text.copy();
		copy.setStyle(copy.getStyle().withFont(new net.minecraft.text.StyleSpriteSource.Font(Identifier.of("mintis-client", fontPath))));
		return copy;
	}
	//?} else {
	/*public static Text inNamedFont(Text text, String fontPath) {
		var copy = text.copy();
		copy.setStyle(copy.getStyle().withFont(new net.minecraft.network.chat.FontDescription.Resource(Identifier.of("mintis-client", fontPath))));
		return copy;
	}
	*///?}

	//? if <26.1 {
	private static Text font(String s, Identifier id) {
		return Text.literal(s).setStyle(Style.EMPTY.withFont(new net.minecraft.text.StyleSpriteSource.Font(id)));
	}
	//?} else {
	/*private static Text font(String s, Identifier id) {
		return Text.literal(s).setStyle(Style.EMPTY.withFont(new net.minecraft.network.chat.FontDescription.Resource(id)));
	}
	*///?}

	public static int width(TextRenderer renderer, Text text) {
		return renderer.getWidth(text);
	}

	/** Text without the vanilla drop shadow. */
	public static void text(DrawContext context, TextRenderer renderer, Text text, int x, int y, int color) {
		context.drawText(renderer, text, x, y, color, false);
	}

	/** Already reordered text (cached by the HUD) without the drop shadow. */
	//? if <26.1 {
	public static void textOrdered(DrawContext context, TextRenderer renderer, net.minecraft.text.OrderedText text, int x, int y, int color) {
	//?} else {
	/*public static void textOrdered(DrawContext context, TextRenderer renderer, net.minecraft.util.FormattedCharSequence text, int x, int y, int color) {
	*///?}
		context.drawText(renderer, text, x, y, color, false);
	}

	/** Text cut with "..." only as a last resort, at {@code maxWidth}. */
	public static Text fit(TextRenderer renderer, Text text, int maxWidth) {
		if (renderer.getWidth(text) <= maxWidth) {
			return text;
		}
		String s = text.getString();
		Style style = text.getStyle();
		for (int n = s.length() - 1; n > 0; n--) {
			Text cut = Text.literal(s.substring(0, n).stripTrailing() + "...").setStyle(style);
			if (renderer.getWidth(cut) <= maxWidth) {
				return cut;
			}
		}
		return Text.literal("...").setStyle(style);
	}

	/** Word-wraps {@code text} measured in the font {@code style} applies (Sora is wider than the default font). */
	public static java.util.List<Text> wrap(TextRenderer renderer, String text, java.util.function.Function<String, Text> style, int maxWidth) {
		java.util.List<Text> lines = new java.util.ArrayList<>();
		StringBuilder line = new StringBuilder();
		for (String word : text.split(" ")) {
			String candidate = line.length() == 0 ? word : line + " " + word;
			if (line.length() > 0 && renderer.getWidth(style.apply(candidate)) > maxWidth) {
				lines.add(style.apply(line.toString()));
				line = new StringBuilder(word);
			} else {
				line = new StringBuilder(candidate);
			}
		}
		if (line.length() > 0) {
			lines.add(style.apply(line.toString()));
		}
		return lines;
	}

	// ---- Shapes ----

	/** Easter egg: the logo was clicked 10 times on the title screen - gold for the rest of the session. */
	public static boolean goldLogo;
	private static final Identifier LOGO_GOLD = Identifier.of("mintis-client", "textures/icon/logo_gold.png");

	/** The logo file closest above the size it is shown at, so it is never shrunk far (which makes jagged edges). */
	public static Identifier logoFor(float guiSize) {
		double px = guiSize * MinecraftClient.getInstance().getWindow().getScaleFactor();
		return px <= 64 ? Identifier.of("mintis-client", "textures/icon/logo_64.png")
				: px <= 128 ? Identifier.of("mintis-client", "textures/icon/logo_128.png")
				: px <= 256 ? Identifier.of("mintis-client", "textures/icon/logo_256.png") : LOGO;
	}

	/** Pixel size of the (square) logo file {@link #logoFor} returned. */
	public static int logoPx(Identifier id) {
		String p = id.getPath();
		return p.endsWith("logo_64.png") ? 128 : p.endsWith("logo_128.png") ? 256 : p.endsWith("logo_256.png") ? 512 : p.endsWith("logo_gold.png") ? 500 : 2048;
	}

	public static void logo(DrawContext context, int x, int y, int size) {
		context.drawTexture(RenderPipelines.GUI_TEXTURED, goldLogo ? LOGO_GOLD : logoFor(size), x, y, 0f, 0f, size, size, logoPx(goldLogo ? LOGO_GOLD : logoFor(size)), logoPx(goldLogo ? LOGO_GOLD : logoFor(size)), logoPx(goldLogo ? LOGO_GOLD : logoFor(size)), logoPx(goldLogo ? LOGO_GOLD : logoFor(size)));
	}

	public static void icon(DrawContext context, String key, int x, int y, int size, int color) {
		context.drawTexture(RenderPipelines.GUI_TEXTURED, MintisNavIcons.of(key), x, y, 0f, 0f, size, size, 1024, 1024, 1024, 1024, color);
	}

	public static void texture(DrawContext context, Identifier texture, int x, int y, int size, int sourceSize) {
		context.drawTexture(RenderPipelines.GUI_TEXTURED, texture, x, y, 0f, 0f, size, size, sourceSize, sourceSize, sourceSize, sourceSize);
	}

	/** A glass card: soft shadow, dark translucent fill, hairline edge. */
	/** When set (the pause menu, while it draws), every panel's rect is collected here - the blur goes behind them. */
	public static java.util.List<int[]> panelSink;
	/** The pause menu's slide-in offset while it draws a column: the blur behind a panel follows the panel (MINTIS-183). */
	public static int sinkOffsetX;

	public static void panel(DrawContext context, int x, int y, int w, int h, int radius) {
		// only while the pause menu is the open screen: the sink stays set after it, and every Mintis screen opened from it
		// (the Locker...) kept adding its panels every frame - back in the menu thousands were frosted at once and the
		// game froze (reported 2026-11-28)
		if (panelSink != null && panelSink.size() < 64 && net.mintisclient.mintis.client.util.ClientCompat.currentScreen()
				instanceof net.minecraft.client.gui.screen.GameMenuScreen) {
			boolean g = net.mintisclient.mintis.client.gui.widget.MintisStyle.glass();
			panelSink.add(new int[] {x + sinkOffsetX, y, w, h, g ? Math.round(net.mintisclient.mintis.client.gui.glass.GlassPrefs.radius(radius)) : radius});
		}
		if (net.mintisclient.mintis.client.gui.widget.MintisStyle.glass()) {
			// the glass of the menus: no drop shadow (it showed through), light edge, light along the top
			float r = net.mintisclient.mintis.client.gui.glass.GlassPrefs.radius(radius);
			MintisDraw.fillRounded(context, x, y, w, h, r, net.mintisclient.mintis.client.gui.glass.GlassPrefs.tint(0xA6141418));
			MintisDraw.strokeRounded(context, x, y, w, h, r, 1f, 0x26FFFFFF);
			int ri = Math.round(r);
			if (w > ri * 2) {
				context.fill(x + ri, y, x + w - ri, y + 1, 0x33FFFFFF);
			}
			net.mintisclient.mintis.client.gui.glass.LiquidGlass.shine(context, x, y, w, h, r, 1f);
			return;
		}
		MintisDraw.shadow(context, x, y, w, h, radius, 14, 4, 0x55000000);
		MintisDraw.fillRounded(context, x, y, w, h, radius, PANEL);
		MintisDraw.strokeRounded(context, x, y, w, h, radius, HAIRLINE);
	}

	/** An inner tile on a panel. */
	public static void tile(DrawContext context, int x, int y, int w, int h, int radius) {
		MintisDraw.fillRounded(context, x, y, w, h, radius, net.mintisclient.mintis.client.gui.widget.MintisStyle.glassOr(SURFACE_2, 0x14FFFFFF));
	}

	public static void hairline(DrawContext context, int x, int y, int w) {
		context.fill(x, y, x + w, y + 1, HAIRLINE);
	}

	/** A small switch (on = accent); {@code progress} 0..1 animates the knob. */
	public static void toggle(DrawContext context, int x, int y, float progress) {
		int w = 16;
		int h = 9;
		boolean glass = net.mintisclient.mintis.client.gui.widget.MintisStyle.glass();
		int track = MintisAnim.lerpArgb(glass ? 0x40FFFFFF : 0xFF3A3A42, accent(), progress);
		MintisDraw.fillRounded(context, x, y, w, h, h / 2, track);
		float knobX = x + 1 + (w - h) * progress;
		// glass: the track turns white when on, so the knob turns dark (white on white vanished)
		int knob = MintisAnim.lerpArgb(0xFFFFFFFF, onAccent() | 0xFF000000, progress);   // white on a white accent vanished
		MintisDraw.fillCircle(context, knobX + (h - 2) / 2f, y + h / 2f, (h - 2) / 2f, knob);
	}

	/** A keyboard key hint ("ESC", "R-SHIFT") in mono, right-aligned at {@code right}. */
	public static void keyHint(DrawContext context, TextRenderer renderer, String key, int right, int y, int color) {
		if (key == null || key.isEmpty()) {
			return;
		}
		Text t = mono(key);
		text(context, renderer, t, right - renderer.getWidth(t), y, color);
	}

	// ---- Motion ----

	private static final Map<Object, double[]> HOVER = new WeakHashMap<>();

	/** Eased 0..1 hover progress per object (a widget, a hotspot), stepped every frame it's asked. */
	public static float hover(Object key, boolean hovered) {
		// [0] the fade, [1] the last frame in nanoseconds. A double on purpose: as milliseconds-since-boot in a float the
		// time only moved in 16 ms steps after a couple of days of uptime, and every hover fade stuttered.
		double[] state = HOVER.computeIfAbsent(key, k -> new double[] {0, 0, 0});
		// [2] was it hovered last frame - a new hover plays the soft hover sound (2026-11-25)
		if (hovered && state[2] == 0) {
			net.mintisclient.mintis.client.sound.MintisUiSounds.hoverSoft();
		}
		state[2] = hovered ? 1 : 0;
		long now = System.nanoTime();
		float dt = state[1] == 0 ? 0f : (float) Math.min(0.1, (now - state[1]) / 1e9);
		state[1] = now;
		state[0] = MintisAnim.step((float) state[0], hovered ? 1f : 0f, dt);
		return (float) state[0];
	}

	public static boolean inside(int mouseX, int mouseY, int x, int y, int w, int h) {
		return mouseX >= x && mouseX < x + w && mouseY >= y && mouseY < y + h;
	}

	/** A horizontal fade (for the dark scrim behind a menu column): {@code left} at x to {@code right} at x + w. */
	public static void hGradient(DrawContext context, int x, int y, int w, int h, int left, int right) {
		int steps = Math.max(1, Math.min(48, w / 4));
		for (int i = 0; i < steps; i++) {
			int x0 = x + w * i / steps;
			int x1 = x + w * (i + 1) / steps;
			context.fill(x0, y, x1, y + h, MintisAnim.lerpArgb(left, right, (i + 0.5f) / steps));
		}
	}
}
