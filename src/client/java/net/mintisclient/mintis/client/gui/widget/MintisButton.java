package net.mintisclient.mintis.client.gui.widget;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.mintisclient.mintis.client.gui.title.TitleScreenTheme;
import net.mintisclient.mintis.client.theme.Theme;
import net.mintisclient.mintis.client.theme.ThemeManager;

import java.util.function.Consumer;

/**
 * Flat, theme-colored button with an animated hover/press response - the
 * mod panel's own widget instead of vanilla's beveled gray button texture.
 */
public class MintisButton extends ClickableWidget {

	private final Consumer<MintisButton> onPress;
	private float hoverProgress;
	private boolean primary;
	private boolean selected;
	private long lastNanos;
	private long pressedAt;

	public MintisButton(int x, int y, int width, int height, Text message, Consumer<MintisButton> onPress) {
		super(x, y, width, height, message);
		this.onPress = onPress;
	}

	public MintisButton primary() {
		this.primary = true;
		return this;
	}

	/** Tints the button as "currently active" (e.g. the selected sidebar category), independent of hover. */
	public MintisButton selected(boolean selected) {
		this.selected = selected;
		return this;
	}

	@Override
	public void onClick(net.minecraft.client.gui.Click click, boolean doubled) {
		if (this.active && this.visible) {
			net.mintisclient.mintis.client.sound.MintisUiSounds.click(1.0f);
			pressedAt = System.nanoTime();
			onPress.accept(this);
		}
	}

	@Override
	protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		Theme theme = ThemeManager.active();
		boolean hovered = this.active && isHovered();
		long now = System.nanoTime();
		float dt = MintisStyle.frameDelta(lastNanos, now);
		lastNanos = now;
		hoverProgress = MintisAnim.step(hoverProgress, hovered ? 1f : 0f, dt);

		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		boolean glass = MintisStyle.glass();
		float radius = glass ? Math.min(h / 2f, 10f) : Math.min(MintisStyle.RADIUS_CONTROL, h / 2);   // glass: pills (tall buttons get corners, not a stadium)
		MintisStyle.pushScale(context, x + w / 2f, y + h / 2f, MintisStyle.pressScale(pressedAt));

		// 0.9.7 (launcher look): primary = flat accent; selected (a sidebar entry) = soft accent tint with white text;
		// everything else = graphite with a hairline that brightens on hover.
		boolean tinted = primary;
		if (primary) {
			int fill = MintisAnim.lerpArgb(MintisStyle.accent(), MintisStyle.accentHover(), hoverProgress);
			if (!this.active) {
				fill = MintisAnim.lerpArgb(fill, 0xFF000000, 0.5f);
			}
			// launcher look: flat, no glow on hover
			MintisDraw.fillRounded(context, x, y, w, h, radius, fill);
		} else if (selected && glass) {
			// glass: the selected one is a white pill with dark text (like the R-Shift tabs)
			tinted = true;
			MintisDraw.fillRounded(context, x, y, w, h, radius, MintisAnim.lerpArgb(MintisStyle.accent(), 0xFF000000, 0.08f * hoverProgress));
		} else if (selected) {
			MintisDraw.fillRounded(context, x, y, w, h, radius, MintisUi.withAlpha(theme.accentStart(), 0x33 + Math.round(0x14 * hoverProgress)));
		} else {
			int bg = glass ? MintisAnim.lerpArgb(0x16FFFFFF, 0x26FFFFFF, hoverProgress) : MintisAnim.lerpArgb(0x0DFFFFFF, 0x1AFFFFFF, hoverProgress);
			if (!this.active) {
				bg = 0x08FFFFFF;
			}
			MintisDraw.fillRounded(context, x, y, w, h, radius, bg);
			if (!glass) {
				MintisDraw.strokeRounded(context, x, y, w, h, (int) radius, MintisAnim.lerpArgb(0x17FFFFFF, 0x38FFFFFF, hoverProgress));
			}
		}

		int textColor = tinted ? (glass ? net.mintisclient.mintis.client.gui.glass.GlassPrefs.onAccent() : MintisStyle.onAccent()) : selected ? 0xFFFFFFFF : MintisStyle.text();
		if (!this.active) {
			textColor = MintisStyle.textFaint();
		}
		// Long labels are cut with "..." instead of spilling past the button (and the window).
		net.minecraft.text.Text label = MintisUi.trimStyled(getMessage(), w - 8, TitleScreenTheme::bodyFont);
		if (glass) {
			// no shadow on glass (dark text on a white pill would get a smear)
			var tr = MinecraftClient.getInstance().textRenderer;
			net.mintisclient.mintis.client.gui.title.MenuKit.text(context, tr, label, x + (w - net.mintisclient.mintis.client.gui.title.MenuKit.width(tr, label)) / 2, y + (h - 8) / 2, textColor);
		} else {
			context.drawCenteredTextWithShadow(MinecraftClient.getInstance().textRenderer, label, x + w / 2, y + (h - 8) / 2, textColor);
		}
		MintisStyle.popScale(context);
	}

	private static int lighten(int argb, float amount) {
		return MintisAnim.lerpArgb(argb, 0xFFFFFFFF, amount);
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder builder) {
		builder.put(NarrationPart.TITLE, getMessage());
	}
}
