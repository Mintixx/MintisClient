package net.mintisclient.mintis.client.gui.widget;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.narration.NarrationMessageBuilder;
import net.minecraft.client.gui.screen.narration.NarrationPart;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.Text;
import net.mintisclient.mintis.client.cosmetics.AnimatedCapeAsset;
import net.mintisclient.mintis.client.store.StoreAssets;
import net.mintisclient.mintis.client.store.StoreItem;
import net.mintisclient.mintis.client.store.StoreOwnership;
import net.mintisclient.mintis.client.theme.Theme;
import net.mintisclient.mintis.client.theme.ThemeManager;

/**
 * One item in {@link net.mintisclient.mintis.client.gui.store.StoreScreen}'s
 * grid: the cape's live animated back-panel preview (same 10x16-at-(1,1)
 * template region {@link MintisCapeTile} crops, just computed proportionally
 * since the store's bundled art is higher-resolution than the 64x32
 * template), name, price in Mintis Coins, and an "Owned" tag once bought.
 * Clicking anywhere opens the item's detail/purchase screen - there's no
 * equip/delete split here like the cape library has, buying happens on the
 * detail screen instead.
 */
public final class MintisStoreItemTile extends ClickableWidget {

	private static final int BOTTOM_STRIP_HEIGHT = StoreCard.INFO_H;

	private final StoreItem item;
	private float hover;
	private float phase = (float) (Math.random() * Math.PI * 2);
	private long lastNanos;
	private final Runnable onOpen;

	public MintisStoreItemTile(int x, int y, int width, int iconHeight, StoreItem item, Runnable onOpen) {
		super(x, y, width, iconHeight + BOTTOM_STRIP_HEIGHT, Text.literal(item.name()));
		this.item = item;
		this.onOpen = onOpen;
	}

	private int iconAreaHeight() {
		return getHeight() - BOTTOM_STRIP_HEIGHT;
	}

	@Override
	public void onClick(net.minecraft.client.gui.Click click, boolean doubled) {
		onOpen.run();
	}

	@Override
	protected void renderWidget(DrawContext context, int mouseX, int mouseY, float delta) {
		long now = System.nanoTime();
		float dt = MintisStyle.frameDelta(lastNanos, now);
		hover = MintisAnim.step(hover, isHovered() ? 1f : 0f, dt);
		phase = MintisCapeRender.advancePhase(phase, hover, dt);
		lastNanos = now;
		int iconHeight = iconAreaHeight();
		boolean owned = StoreOwnership.owns(item.id());
		int x = getX();
		int y = getY();
		int w = getWidth();

		int accent = 0xFF8B7CF6;
		int h = getHeight();
		int lift = StoreCard.frame(context, x, y, w, h, hover, accent);
		// A still thumbnail (first frame, loaded off-thread and cached); the animation only for the one under the mouse.
		AnimatedCapeAsset preview = isHovered() ? StoreAssets.preview(item) : null;
		float yaw = MintisCapeRender.idleYaw(phase, hover);
		if (preview != null) {
			MintisCapeRender.draw(context, preview.identifier(), preview.width(), preview.height(), x + w / 2f, y - lift + iconHeight - 6,
					iconHeight - 16, yaw);
		} else {
			var thumb = StoreAssets.thumbnail(item);
			if (thumb != null) {
				MintisCapeRender.draw(context, thumb.id(), thumb.width(), thumb.height(), x + w / 2f, y - lift + iconHeight - 6, iconHeight - 16, yaw);
			} else {
				// Loading: a soft pulse where the cloak will be.
				float pulse = 0.5f + 0.5f * (float) Math.sin(now / 2.5e8);
				int pw = Math.max(8, w / 4);
				int ph = Math.max(10, iconHeight - 36);
				MintisDraw.fillRounded(context, x + (w - pw) / 2, y - lift + (iconHeight - ph) / 2, pw, ph, 4,
						MintisUi.withAlpha(0xFFFFFFFF, Math.round(0x0A + 0x10 * pulse)));
			}
		}
		TextRenderer textRenderer = MinecraftClient.getInstance().textRenderer;
		StoreCard.info(context, textRenderer, x, y, w, h, lift, "Cloak", accent, item.name(), owned ? "Owned" : null, item.priceCoins());
	}

	private static String trimToWidth(String text, int maxWidth) {
		var renderer = MinecraftClient.getInstance().textRenderer;
		if (renderer.getWidth(text) <= maxWidth) {
			return text;
		}
		String trimmed = text;
		while (trimmed.length() > 1 && renderer.getWidth(trimmed + "..") > maxWidth) {
			trimmed = trimmed.substring(0, trimmed.length() - 1);
		}
		return trimmed + "..";
	}

	@Override
	protected void appendClickableNarrations(NarrationMessageBuilder builder) {
		builder.put(NarrationPart.TITLE, getMessage());
	}
}
