package net.mintisclient.mintis.client.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.mintisclient.mintis.client.gui.widget.MintisDraw;
import net.mintisclient.mintis.client.gui.widget.MintisStyle;
import net.mintisclient.mintis.client.gui.widget.MintisUi;
import net.mintisclient.mintis.client.gui.window.MintisWindow;
import net.mintisclient.mintis.client.modules.servertools.GameModePresetsModule;
import net.mintisclient.mintis.client.serverpacks.ServerPacks;
import net.mintisclient.mintis.client.theme.ThemeManager;
import net.mintisclient.mintis.profile.MintisProfileManager;

import java.util.ArrayList;
import java.util.List;

/** Picks which Mintis profile each game mode loads (Game Mode Presets module). Click a row to cycle through your profiles. */
public final class ModePresetsScreen extends MintisWindow {

	private static final ServerPacks.Mode[] MODES = {ServerPacks.Mode.BEDWARS, ServerPacks.Mode.SKYWARS, ServerPacks.Mode.DUELS,
			ServerPacks.Mode.PRACTICE, ServerPacks.Mode.BRIDGE, ServerPacks.Mode.KITPVP, ServerPacks.Mode.UHC, ServerPacks.Mode.EGGWARS,
			ServerPacks.Mode.BUILD_BATTLE, ServerPacks.Mode.MURDER_MYSTERY, ServerPacks.Mode.PIT, ServerPacks.Mode.SKYBLOCK,
			ServerPacks.Mode.PARKOUR, ServerPacks.Mode.LOBBY};

	private final List<MintisUi.Hit> hits = new ArrayList<>();

	public ModePresetsScreen(Screen parent) {
		super(Text.literal("Game Mode Presets"), 420, 360);
		returnTo(parent);
	}

	@Override
	protected void layoutContent() {
		this.clearChildren();
	}

	@Override
	protected void renderContentLayer(DrawContext context, int mouseX, int mouseY, float delta) {
		hits.clear();
		GameModePresetsModule module = GameModePresetsModule.instance();
		int x = contentX();
		int y = contentY();
		int width = contentWidth();
		context.drawTextWithShadow(this.textRenderer, "Click a game mode to pick the profile it loads.", x, y, MintisUi.muted());
		int rowY = y + 16;
		int columnW = (width - 8) / 2;
		for (int i = 0; i < MODES.length; i++) {
			ServerPacks.Mode mode = MODES[i];
			int rx = x + (i % 2) * (columnW + 8);
			int ry = rowY + (i / 2) * 26;
			boolean hover = MintisUi.inside(mouseX, mouseY, rx, ry, columnW, 22);
			MintisDraw.fillRounded(context, rx, ry, columnW, 22, 5, hover ? MintisUi.withAlpha(ThemeManager.active().accentStart(), 0x40) : MintisStyle.card());
			context.drawTextWithShadow(this.textRenderer, mode.label, rx + 6, ry + 7, ThemeManager.active().text());
			String preset = module.presetFor(mode);
			String shown = MintisUi.trim(preset, columnW - this.textRenderer.getWidth(mode.label) - 20);
			int color = preset.equals(GameModePresetsModule.NONE) ? MintisUi.muted() : 0xFF8FB8FF;
			context.drawTextWithShadow(this.textRenderer, shown, rx + columnW - 6 - this.textRenderer.getWidth(shown), ry + 7, color);
			hits.add(new MintisUi.Hit(rx, ry, columnW, 22, () -> cycle(module, mode)));
		}
	}

	private static void cycle(GameModePresetsModule module, ServerPacks.Mode mode) {
		List<String> options = new ArrayList<>();
		options.add(GameModePresetsModule.NONE);
		options.addAll(MintisProfileManager.listProfileNames());
		int index = options.indexOf(module.presetFor(mode));
		module.setPreset(mode, options.get((index + 1) % options.size()));
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		for (MintisUi.Hit hit : List.copyOf(hits)) {
			if (hit.contains(click.x(), click.y())) {
				hit.action().run();
				return true;
			}
		}
		return super.mouseClicked(click, doubled);
	}
}
