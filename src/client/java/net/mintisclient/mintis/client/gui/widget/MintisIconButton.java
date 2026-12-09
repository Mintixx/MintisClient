package net.mintisclient.mintis.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.function.IntSupplier;

/**
 * A square icon button for the Mintis menu's top bar (Friends, Waypoints, Settings...), with a
 * hover label and an optional count badge - or, with {@link #withLabel()}, a wider accent button
 * showing icon + text (used for "Edit HUD"). Client features live here so they're never mistaken
 * for module categories.
 */
public final class MintisIconButton extends ClickableWidget {

	private static final int ICON_SOURCE_SIZE = 1024;

	private final Identifier icon;
	private final Runnable action;
	private IntSupplier badge = () -> 0;
	private boolean accentWithLabel;
	private boolean plainWithLabel;
	private java.util.function.BooleanSupplier active = () -> false;
	private float hover;
	private long lastNanos;
	private long pressedAt;

	public MintisIconButton(int x, int y, int size, Identifier icon, Text label, Runnable action) {
		super(x, y, size, size, label);
		this.icon = icon;
		this.action = action;
	}

	/** Accent-colored button that shows its label next to the icon. Width = icon + text. */
	public MintisIconButton withLabel() {
		this.accentWithLabel = true;
		setWidth(getHeight() + MinecraftClient.getInstance().textRenderer.getWidth(getMessage()) + 12);
		return this;
	}

	/** Like {@link #withLabel()} but in the normal card style, not accent-filled. */
	public MintisIconButton withPlainLabel() {
		this.plainWithLabel = true;
		setWidth(getHeight() + MinecraftClient.getInstance().textRenderer.getWidth(getMessage()) + 12);
		return this;
	}

	/** Keeps the hover look (accent border, bright icon) while {@code active} is true, e.g. its menu is open. */
	public MintisIconButton active(java.util.function.BooleanSupplier active) {
		this.active = active;
		return this;
	}

	public MintisIconButton badge(IntSupplier count) {
		this.badge = count;
		return this;
	}

	/** Text for the hover label (null for labelled buttons, which already show it). */
	public String tooltip() {
		return accentWithLabel || plainWithLabel || !isHovered() ? null : getMessage().getString();
	}

	@Override
	public void onClick(net.minecraft.client.gui.Click click, boolean doubled) {
		net.mintisclient.mintis.client.sound.MintisUiSounds.click(1.0f);
		pressedAt = System.nanoTime();
		action.run();
	}

	@Override
	protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		long now = System.nanoTime();
		hover = MintisAnim.step(hover, isHovered() || active.getAsBoolean() ? 1f : 0f, MintisStyle.frameDelta(lastNanos, now));
		lastNanos = now;
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		MintisStyle.pushScale(context, x + w / 2f, y + h / 2f, MintisStyle.pressScale(pressedAt));
		int iconSize = Math.max(10, h - 10);
		int iconColor;
		if (accentWithLabel) {
			int top = MintisAnim.lerpArgb(MintisStyle.accent(), 0xFFFFFFFF, 0.12f * hover);
			MintisDraw.fillRoundedGradient(context, x, y, w, h, 7, top, MintisAnim.lerpArgb(top, 0xFF000000, 0.12f));
			iconColor = 0xFFFFFFFF;
		} else {
			MintisDraw.fillRounded(context, x, y, w, h, 7, MintisAnim.lerpArgb(MintisStyle.card(), MintisStyle.cardHover(), hover));
			MintisDraw.strokeRounded(context, x, y, w, h, 7, MintisAnim.lerpArgb(MintisStyle.border(), MintisStyle.accent(), hover * 0.8f));
			iconColor = MintisAnim.lerpArgb(MintisStyle.textMuted(), MintisStyle.text(), hover);
		}
		int iconX = accentWithLabel || plainWithLabel ? x + 6 : x + (w - iconSize) / 2;
		context.drawTexture(RenderPipelines.GUI_TEXTURED, icon, iconX, y + (h - iconSize) / 2, 0f, 0f, iconSize, iconSize,
				ICON_SOURCE_SIZE, ICON_SOURCE_SIZE, ICON_SOURCE_SIZE, ICON_SOURCE_SIZE, iconColor);
		if (accentWithLabel) {
			context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(), iconX + iconSize + 5, y + (h - 8) / 2, 0xFFFFFFFF);
		} else if (plainWithLabel) {
			context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, getMessage(), iconX + iconSize + 5, y + (h - 8) / 2, iconColor);
		}
		int count = badge.getAsInt();
		if (count > 0) {
			String text = count > 9 ? "9+" : String.valueOf(count);
			int bw = Math.max(9, MinecraftClient.getInstance().textRenderer.getWidth(text) + 4);
			MintisDraw.fillRounded(context, x + w - bw + 3, y - 3, bw, 9, 4, 0xFFE53935);
			context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x + w - bw + 3 + (bw - MinecraftClient.getInstance().textRenderer.getWidth(text)) / 2,
					y - 2, 0xFFFFFFFF);
		}
		MintisStyle.popScale(context);
	}

	/** Draws a hover label under a button (call after everything else so it sits on top). */
	public static void drawTooltip(DrawContext context, MintisIconButton button) {
		String text = button.tooltip();
		if (text == null) {
			return;
		}
		int w = MinecraftClient.getInstance().textRenderer.getWidth(text) + 10;
		int x = Math.max(2, button.getX() + button.getWidth() / 2 - w / 2);
		int y = button.getY() + button.getHeight() + 4;
		MintisDraw.fillRounded(context, x, y, w, 14, 5, 0xF0101014);
		MintisDraw.strokeRounded(context, x, y, w, 14, 5, MintisStyle.border());
		context.drawTextWithShadow(MinecraftClient.getInstance().textRenderer, text, x + 5, y + 3, MintisStyle.text());
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder builder) {
		builder.put(NarrationPart.TITLE, getMessage());
	}
}
