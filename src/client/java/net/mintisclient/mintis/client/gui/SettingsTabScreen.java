package net.mintisclient.mintis.client.gui;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.mintisclient.mintis.client.gui.widget.MintisDraw;
import net.mintisclient.mintis.client.gui.widget.MintisStyle;
import net.mintisclient.mintis.client.gui.widget.MintisValueRow;
import net.mintisclient.mintis.client.gui.window.MintisWindow;

/**
 * Catch-all "Settings" tab (gear icon) grouping actions that don't belong to
 * any particular module - previously two of their own standalone sidebar
 * rows in {@link ModMenuScreen} (Theme Editor, Open Mods Folder), folded in
 * here to cut down on side-nav clutter.
 */
public final class SettingsTabScreen extends MintisWindow implements net.mintisclient.mintis.client.gui.window.MenuPage {

	@Override
	public String railId() {
		return "settings";
	}

	@Override
	public int shellMaxContentWidth() {
		return 440;
	}


	private static final int ROW_HEIGHT = 22;
	private static final int CARD_PAD = 8;
	private static final int SECTION_GAP = 22;

	private Text status = Text.literal("");
	/** Card rectangles + their section titles, computed in layout and drawn behind the rows. */
	private final java.util.List<int[]> cards = new java.util.ArrayList<>();
	private final java.util.List<String> cardTitles = new java.util.ArrayList<>();

	public SettingsTabScreen(Screen parent) {
		super(Text.literal("Settings"), 340, 384);
		returnTo(parent);
	}

	@Override
	protected void layoutContent() {
		this.clearChildren();
		cards.clear();
		cardTitles.clear();
		int x = contentX() + CARD_PAD;
		int width = contentWidth() - CARD_PAD * 2;
		int y = contentY() + 12 - settingsScroll;

		y = section("Appearance", y, 1);
		addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("Theme"), MintisValueRow.Kind.LINK,
				() -> net.mintisclient.mintis.client.gui.widget.MintisStyle.glass() ? net.mintisclient.mintis.client.gui.glass.GlassPrefs.accentName()
						: net.mintisclient.mintis.client.theme.ThemeManager.active().name(), null,
				b -> this.client.setScreen(net.mintisclient.mintis.client.gui.widget.MintisStyle.glass()
						? new net.mintisclient.mintis.client.gui.glass.ThemeScreen(this) : new ThemeEditorScreen(this))));
		y += ROW_HEIGHT + CARD_PAD + SECTION_GAP;


		if (net.mintisclient.mintis.client.Preview.ON) {
			y = section("Sound", y, 2);
			addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("Interface sounds"), MintisValueRow.Kind.CHOICE,
					() -> net.mintisclient.mintis.client.sound.UiPrefs.sounds() ? "On" : "Off", null,
					b -> net.mintisclient.mintis.client.sound.UiPrefs.setSounds(!net.mintisclient.mintis.client.sound.UiPrefs.sounds())));
			y += ROW_HEIGHT;
			addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("Title screen music"), MintisValueRow.Kind.CHOICE,
					() -> net.mintisclient.mintis.client.sound.UiPrefs.titleMusic() ? "On" : "Off", null,
					b -> net.mintisclient.mintis.client.sound.UiPrefs.setTitleMusic(!net.mintisclient.mintis.client.sound.UiPrefs.titleMusic())));
			y += ROW_HEIGHT + CARD_PAD + SECTION_GAP;
		}

		y = section("Controls", y, 4);
		var menuKey = net.mintisclient.mintis.client.keybind.MintisKeybinds.OPEN_MOD_MENU;
		addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("Open Mintis menu"), MintisValueRow.Kind.KEY,
				() -> menuKey.getBoundKeyLocalizedText().getString(), null,
				b -> {
					listeningForMenuKey = true;
					layoutContent();
				}).listening(listeningForMenuKey));
		y += ROW_HEIGHT;
		addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("The menu key opens"), MintisValueRow.Kind.CHOICE,
				net.mintisclient.mintis.client.gui.drawer.DrawerPrefs::mode, null, b -> net.mintisclient.mintis.client.gui.drawer.DrawerPrefs.cycleMode()));
		y += ROW_HEIGHT;
		addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("Menu tour"), MintisValueRow.Kind.CHOICE,
				() -> net.mintisclient.mintis.client.gui.drawer.DrawerPrefs.toured() ? "Show again" : "Next time the menu opens", null,
				b -> net.mintisclient.mintis.client.gui.drawer.DrawerPrefs.setToured(!net.mintisclient.mintis.client.gui.drawer.DrawerPrefs.toured())));
		y += ROW_HEIGHT;
		// 2026-11-28: some players find the menu too small - 100 % stays the designed size
		addDrawableChild(new net.mintisclient.mintis.client.gui.widget.MintisSlider(x, y + 2, width, ROW_HEIGHT - 4, "Menu size", 100, 140,
				() -> net.mintisclient.mintis.client.gui.drawer.DrawerPrefs.size() * 100.0,
				v -> net.mintisclient.mintis.client.gui.drawer.DrawerPrefs.setSize((float) (v / 100.0)),
				v -> Math.round(v / 5.0) * 5.0, v -> Math.round(v) + " %").strongLabel());
		y += ROW_HEIGHT + CARD_PAD + SECTION_GAP;

		// One "all" switch, then two columns of single screens.
		y = section("Mintis screens", y, 6);
		int half = (width - CARD_PAD) / 2;
		int right = x + half + CARD_PAD;
		addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("All Minecraft screens"), MintisValueRow.Kind.CHOICE,
				() -> allScreens() == null ? "Mixed" : allScreens() ? "Mintis" : "Vanilla", null,
				b -> MintisScreens.setAll(!Boolean.TRUE.equals(allScreens()))));
		y += ROW_HEIGHT;
		addDrawableChild(screenRow(x, y, half, "Multiplayer", MintisScreens::servers, MintisScreens::setServers));
		addDrawableChild(screenRow(right, y, half, "Singleplayer worlds", MintisScreens::worlds, MintisScreens::setWorlds));
		y += ROW_HEIGHT;
		addDrawableChild(screenRow(x, y, half, "Dialogs (add server, new world...)", MintisScreens::dialogs, MintisScreens::setDialogs));
		y += ROW_HEIGHT;
		addDrawableChild(screenRow(x, y, half, "Title screen", MintisScreens::title, MintisScreens::setTitle));
		addDrawableChild(screenRow(right, y, half, "Pause menu", MintisScreens::pause, MintisScreens::setPause));
		y += ROW_HEIGHT;
		addDrawableChild(screenRow(x, y, half, "Resource packs", MintisScreens::resourcePacks, MintisScreens::setResourcePacks));
		addDrawableChild(screenRow(right, y, half, "Controls (key binds)", MintisScreens::controls, MintisScreens::setControls));
		y += ROW_HEIGHT;
		addDrawableChild(screenRow(x, y, half, "Statistics", MintisScreens::statistics, MintisScreens::setStatistics));
		addDrawableChild(screenRow(right, y, half, "Advancements", MintisScreens::advancements, MintisScreens::setAdvancements));
		y += ROW_HEIGHT + CARD_PAD + SECTION_GAP;

		y = section("Setup & files", y, 2);
		addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("Setup guide (pick modules, HUD and look again)"), MintisValueRow.Kind.LINK,
				() -> "Start", null, b -> {
					try {
						net.mintisclient.mintis.preview.guide.GuideTrigger.open();
					} catch (LinkageError missing) {
						status = Text.literal("The setup guide isn't in this build.");
					}
				}));
		y += ROW_HEIGHT;
		addDrawableChild(new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal("Mods folder"), MintisValueRow.Kind.LINK,
				() -> "Open", null,
				b -> FileManagerOpener.open(FabricLoader.getInstance().getGameDir().resolve("mods").toFile(),
						msg -> status = Text.literal(msg))));
		y += ROW_HEIGHT + CARD_PAD + 16;
		// scrolling: how far the page goes, and rows out of view can't be clicked
		maxScroll = Math.max(0, y + settingsScroll - contentBottom());
		if (settingsScroll > maxScroll) {
			settingsScroll = maxScroll;
			layoutContent();
			return;
		}
		for (var child : this.children()) {
			if (child instanceof net.minecraft.client.gui.widget.ClickableWidget w) {
				w.visible = w.getY() + w.getHeight() > contentY() && w.getY() < contentBottom();
			}
		}
	}

	private int settingsScroll;
	private int maxScroll;

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
		if (maxScroll > 0) {
			settingsScroll = Math.max(0, Math.min(maxScroll, settingsScroll - (int) Math.round(verticalAmount * 24)));
			layoutContent();
			return true;
		}
		return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
	}

	@Override
	protected void renderOverlayLayer(DrawContext context, int mouseX, int mouseY, float delta) {
		context.disableScissor();
		if (maxScroll > 0) {
			// a thin scroll bar on the right edge
			int areaH = contentBottom() - contentY();
			int barH = Math.max(20, areaH * areaH / (areaH + maxScroll));
			int barY = contentY() + (areaH - barH) * settingsScroll / maxScroll;
			MintisDraw.fillRounded(context, windowX + windowWidth - 7, barY, 3, barH, 1.5f, 0x40FFFFFF);
		}
	}

	/** True / false when every screen is Mintis / vanilla, null when mixed. */
	private static Boolean allScreens() {
		boolean[] all = {MintisScreens.title(), MintisScreens.pause(), MintisScreens.resourcePacks(), MintisScreens.controls(), MintisScreens.statistics(),
				MintisScreens.advancements(), MintisScreens.servers(), MintisScreens.worlds(), MintisScreens.dialogs()};
		boolean first = all[0];
		for (boolean b : all) {
			if (b != first) {
				return null;
			}
		}
		return first;
	}

	/** "Mintis" / "Vanilla" switch for one of the screens Mintis replaces. */
	private MintisValueRow screenRow(int x, int y, int width, String label, java.util.function.BooleanSupplier get,
			java.util.function.Consumer<Boolean> set) {
		return new MintisValueRow(x, y, width, ROW_HEIGHT, Text.literal(label), MintisValueRow.Kind.CHOICE,
				() -> get.getAsBoolean() ? "Mintis" : "Vanilla", null, b -> set.accept(!get.getAsBoolean()));
	}

	/** Reserves a titled card for {@code rows} rows starting at {@code y}; returns the first row's y. */
	private int section(String title, int y, int rows) {
		int height = rows * ROW_HEIGHT + CARD_PAD;
		cards.add(new int[] {contentX(), y, contentWidth(), height});
		cardTitles.add(title);
		return y + CARD_PAD / 2;
	}

	@Override
	protected void renderContentLayer(DrawContext context, int mouseX, int mouseY, float delta) {
		// the page scrolls under the header: everything up to renderOverlayLayer is clipped to the content area
		context.enableScissor(windowX, contentY() - 4, windowX + windowWidth, contentBottom());
		for (int i = 0; i < cards.size(); i++) {
			int[] c = cards.get(i);
			context.drawTextWithShadow(this.textRenderer, net.mintisclient.mintis.client.gui.title.TitleScreenTheme.tileFont(cardTitles.get(i)),
					c[0] + 2, c[1] - 12, MintisStyle.textMuted());
			MintisDraw.fillRounded(context, c[0], c[1], c[2], c[3], MintisStyle.RADIUS_CARD, MintisStyle.card());
			MintisDraw.strokeRounded(context, c[0], c[1], c[2], c[3], MintisStyle.RADIUS_CARD, MintisStyle.border());
		}
	}

	private boolean listeningForMenuKey;

	@Override
	public boolean keyPressed(net.minecraft.client.input.KeyInput input) {
		if (listeningForMenuKey) {
			listeningForMenuKey = false;
			if (input.key() != net.mintisclient.mintis.client.util.Keys.ESCAPE) {
				var key = net.minecraft.client.util.InputUtil.Type.KEYSYM.createFromCode(input.key());
				//? if <26.1 {
				net.mintisclient.mintis.client.keybind.MenuKeySync.set(key.getTranslationKey());
				//?} else {
				/*net.mintisclient.mintis.client.keybind.MenuKeySync.set(key.getName());
				*///?}
				status = Text.literal("Saved - the launcher shows the same key.");
			}
			layoutContent();
			return true;
		}
		return super.keyPressed(input);
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		if (listeningForMenuKey) {
			context.drawTextWithShadow(this.textRenderer, "Press the new key - Esc cancels", contentX() + 2, contentBottom() - 10, MintisStyle.textMuted());
		} else {
			context.drawTextWithShadow(this.textRenderer, status, contentX() + 2, contentBottom() - 10, MintisStyle.textMuted());
		}
	}
}
