package net.mintisclient.mintis.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.mintisclient.mintis.client.gui.widget.MintisButton;
import net.mintisclient.mintis.client.gui.widget.MintisStyle;
import net.mintisclient.mintis.client.gui.widget.MintisUi;
import net.mintisclient.mintis.client.gui.window.MintisWindow;

import java.util.List;

/** A small "Are you sure?" window in the Mintis style - used before deleting things. */
public final class MintisConfirmScreen extends MintisWindow {

	private final String message;
	private final String confirmLabel;
	private final Runnable onConfirm;
	private final String cancelLabel;
	private List<String> lines = List.of();

	public MintisConfirmScreen(Screen parent, String title, String message, String confirmLabel, Runnable onConfirm) {
		this(parent, title, message, "Cancel", confirmLabel, onConfirm, 280, 140);
	}

	/** A bigger notice: its own size and a different label on the dismiss button ("Got it"). */
	public MintisConfirmScreen(Screen parent, String title, String message, String cancelLabel, String confirmLabel, Runnable onConfirm, int width, int height) {
		super(Text.literal(title), width, height);
		this.message = message;
		this.cancelLabel = cancelLabel;
		this.confirmLabel = confirmLabel;
		this.onConfirm = onConfirm;
		returnTo(parent);
	}

	@Override
	protected void layoutContent() {
		this.clearChildren();
		lines = MintisUi.wrap(message, contentWidth());
		int buttonWidth = (contentWidth() - 8) / 2;
		int y = contentBottom() - 20;
		addDrawableChild(new MintisButton(contentX(), y, buttonWidth, 20, Text.literal(cancelLabel), b -> requestClose()));
		addDrawableChild(new MintisButton(contentX() + buttonWidth + 8, y, buttonWidth, 20, Text.literal(confirmLabel), b -> {
			onConfirm.run();
			requestClose();
		}).primary());
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		int y = contentY();
		for (String line : lines) {
			context.drawTextWithShadow(this.textRenderer, line, contentX(), y, MintisStyle.text());
			y += 11;
		}
	}
}
