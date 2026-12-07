package net.mintisclient.mintis.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/** The "Redstone Mode" card at the bottom left of the Mintis menu: a redstone-red button with icon, name and key hint. */
public final class RedstoneModeButton extends ClickableWidget {

	private static final Identifier ICON = Identifier.of("mintis-client", "textures/icon/rm/redstone.png");

	private final Runnable action;
	private float hover;
	private long lastNanos;
	private long pressedAt;

	public RedstoneModeButton(int x, int y, int width, int height, Runnable action) {
		super(x, y, width, height, Text.literal("Redstone Mode"));
		this.action = action;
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
		hover = MintisAnim.step(hover, isHovered() ? 1f : 0f, MintisStyle.frameDelta(lastNanos, now));
		lastNanos = now;
		int x = getX();
		int y = getY();
		int w = getWidth();
		int h = getHeight();
		MintisStyle.pushScale(context, x + w / 2f, y + h / 2f, MintisStyle.pressScale(pressedAt));
		int top = MintisAnim.lerpArgb(0xFFB3261E, 0xFFD8392F, hover);
		MintisDraw.fillRoundedGradient(context, x, y, w, h, 8, top, MintisAnim.lerpArgb(top, 0xFF3A0806, 0.45f));
		MintisDraw.strokeRounded(context, x, y, w, h, 8, MintisAnim.lerpArgb(0x60FF8A80, 0xC0FFB0A8, hover));
		int iconSize = h - 10;
		context.drawTexture(RenderPipelines.GUI_TEXTURED, ICON, x + 6, y + 5, 0f, 0f, iconSize, iconSize, 64, 64, 64, 64, 0xFFFFFFFF);
		var textRenderer = MinecraftClient.getInstance().textRenderer;
		int tx = x + 6 + iconSize + 6;
		context.drawTextWithShadow(textRenderer, getMessage(), tx, y + h / 2 - 9, 0xFFFFFFFF);
		context.drawTextWithShadow(textRenderer, Text.literal("Editor & tools · R"), tx, y + h / 2 + 2, 0xFFFFC9C4);
		MintisStyle.popScale(context);
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder builder) {
		builder.put(NarrationPart.TITLE, getMessage());
	}
}
