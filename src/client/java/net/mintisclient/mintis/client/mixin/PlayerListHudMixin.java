package net.mintisclient.mintis.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.PlayerListHud;
import net.minecraft.text.Text;
import net.mintisclient.mintis.client.gui.MintisBadge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Draws a small Mintis Client badge before a player's name in the tab (player
 * list) HUD - the same "which client is this player using" badge
 * Lunar/NoRisk-style clients show. Always shown for the local player; also
 * shown for other players currently online with Mintis Client on the
 * configured server, if any (see {@link MintisBadge#isKnownMintisName}).
 * {@link MintisBadge} draws the identical badge in chat ({@link ChatHudMixin})
 * and above players' heads ({@link PlayerNameTagBadgeMixin}).
 *
 * <p>{@code PlayerListHud#render} calls {@code DrawContext#drawTextWithShadow
 * (TextRenderer, Text, int, int, int)} three times: the player name (what
 * this redirects, {@code ordinal = 0}), the right-aligned score text, and
 * the heart-count fallback text - all three share the exact same method
 * descriptor, so without the ordinal this would also (wrongly) fire for the
 * score column.
 */
@Mixin(PlayerListHud.class)
public abstract class PlayerListHudMixin {

	@Redirect(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;III)V",
			ordinal = 0))
	//? if <1.21.2 {
	/*private int mintis$drawNameWithBadge(DrawContext context, TextRenderer textRenderer, Text text, int x, int y, int color) {
		mintis$drawName(context, textRenderer, text, x, y, color);
		return x + textRenderer.getWidth(text);
	}

	private void mintis$drawName(DrawContext context, TextRenderer textRenderer, Text text, int x, int y, int color) {
	*///?} else {
	private void mintis$drawNameWithBadge(DrawContext context, TextRenderer textRenderer, Text text, int x, int y, int color) {
	//?}
		color = net.mintisclient.mintis.dev.tweaks.BetterTabListModule.fadeText(color); // Better Tab List open/close fade
		Object[] row = net.mintisclient.mintis.client.gui.TabNames.rowFor(text);
		int room = net.mintisclient.mintis.client.gui.TabNames.room(x);
		if (row == null) {
			net.mintisclient.mintis.client.gui.TabNames.draw(context, textRenderer, text, x, y, color, room);
			return;
		}
		text = (Text) row[0];
		if (!(Boolean) row[1]) {
			net.mintisclient.mintis.client.gui.TabNames.draw(context, textRenderer, text, x, y, color, room);
			return;
		}
		// Before the name (like Lunar/NoRisk), not after it - the name is shifted right by the badge's width plus a gap
		// (TabNames measured the column with it), vertically centered against the font height.
		int kind = (Integer) row[2];
		int shift = net.mintisclient.mintis.client.gui.TabNames.badgeShift(kind);
		int badgeY = y + (textRenderer.fontHeight - MintisBadge.SIZE) / 2;
		MintisBadge.draw(context, x, badgeY, kind);
		net.mintisclient.mintis.client.gui.TabNames.draw(context, textRenderer, text, x + shift, y, color, room - shift);
	}
}
