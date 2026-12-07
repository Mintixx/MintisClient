package net.mintisclient.mintis.client.mixin;

//? if <26.1 {
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Drawable;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.ClickableWidget;
import net.minecraft.text.TranslatableTextContent;
//?} else {
/*import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.contents.TranslatableContents;
*///?}
import net.minecraft.text.Text;
import net.mintisclient.mintis.client.gui.title.TitleMenu;
import net.mintisclient.mintis.client.gui.title.TitleScreenTheme;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * The 0.9.7 title screen - drawn by {@link TitleMenu}; this mixin is only the per-version glue: it adds Mintis's own
 * clickable entries, tells the menu which buttons are vanilla's (by real translation key) and lets it stop vanilla
 * from painting what the menu paints.
 *
 * <p>Vanilla's buttons are never removed from the screen, only moved and painted over: Flashback (and others) find
 * their own place by looking for vanilla's buttons in the screen's drawables, and never show up if those are gone.
 * Vanilla's logo and splash are cancelled in {@link TitleLogoMixin} / {@link TitleSplashMixin}, the panorama is
 * Mintis's ({@link TitlePanoramaMixin}).
 */
//? if <26.1 {
@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {

	/**
	 * Vanilla's Realms notification icons (the newspaper with the gem) sit at the spot of vanilla's own Realms button -
	 * Mintis moves the buttons, so they floated on top of Multiplayer (owner 2026-11-25). Realms is its own entry here.
	 */
	@Inject(method = "isRealmsNotificationsGuiDisplayed", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$noRealmsIcons(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
		if (net.mintisclient.mintis.client.gui.MintisScreens.title()) {
			cir.setReturnValue(false);
		}
	}

	/** The Play Deck shows the versions itself (bottom right): vanilla's "Minecraft x (n Mods)" line goes. */
	@org.spongepowered.asm.mixin.injection.ModifyArg(method = "render", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/DrawContext;drawTextWithShadow"), index = 1, require = 0)
	private String mintis$hideVersionLine(String text) {
		return net.mintisclient.mintis.client.gui.MintisScreens.title()
				&& TitleMenu.deck(net.mintisclient.mintis.client.gui.title.ScreenLook.title()) ? "" : text;
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void mintis$restyle(CallbackInfo ci) {
		if (!net.mintisclient.mintis.client.gui.MintisScreens.title()) {
			return; // the player picked vanilla's screen (Settings > Screens)
		}
		TitleScreen self = (TitleScreen) (Object) this;
		@SuppressWarnings("unchecked")
		List<Element> children = (List<Element>) self.children();
		children.addAll(TitleMenu.createHotspots(self));
		for (var child : self.children()) {
			if (child instanceof ButtonWidget widget && TitleScreenTheme.TITLE_KEY_ORDER.contains(String.valueOf(mintis$keyOf(widget.getMessage())))) {
				TitleMenu.adopt(widget);
			}
		}
	}

	@Unique
	private static String mintis$keyOf(Text text) {
		return text != null && text.getContent() instanceof TranslatableTextContent t ? t.getKey() : null;
	}

	/** ukulib's icon-only button (empty label, so nothing to match by text) - kept by ukulib in a field of this name. */
	@Unique
	private static ButtonWidget mintis$ukulibButton(TitleScreen self) {
		try {
			var field = self.getClass().getDeclaredField("ukulibButton");
			field.setAccessible(true);
			return field.get(self) instanceof ButtonWidget widget ? widget : null;
		} catch (ReflectiveOperationException e) {
			return null;
		}
	}

	@Inject(method = "render", at = @At("HEAD"))
	private void mintis$beforeVanilla(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!net.mintisclient.mintis.client.gui.MintisScreens.title()) {
			return; // the player picked vanilla's screen (Settings > Screens)
		}
		TitleMenu.beforeVanilla();
	}

	@Inject(method = "render", at = @At("RETURN"))
	private void mintis$overlay(DrawContext context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!net.mintisclient.mintis.client.gui.MintisScreens.title()) {
			return; // the player picked vanilla's screen (Settings > Screens)
		}
		TitleScreen self = (TitleScreen) (Object) this;
		List<Drawable> drawables = ((ScreenAccessMixin) (Object) this).mintis$drawables();
		TitleMenu.render(context, self.width, self.height, mouseX, mouseY, new TitleMenu.Env() {
			@Override
			public List<ClickableWidget> buttons() {
				List<ClickableWidget> out = new ArrayList<>();
				for (var child : self.children()) {
					if (child instanceof ButtonWidget widget) {
						out.add(widget);
					}
				}
				return out;
			}

			@Override
			public String keyOf(ClickableWidget widget) {
				return mintis$keyOf(widget.getMessage());
			}

			@Override
			public void undraw(ClickableWidget widget) {
				drawables.remove(widget);
			}

			@Override
			public ClickableWidget ukulib() {
				return mintis$ukulibButton(self);
			}
		});
	}
}
//?} else {
/*@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {

	/^* Vanilla's Realms notification icons sat on top of Multiplayer (Mintis moves the buttons) - Realms is its own entry. *^/
	@Inject(method = "realmsNotificationsEnabled", at = @At("HEAD"), cancellable = true, require = 0)
	private void mintis$noRealmsIcons(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean> cir) {
		if (net.mintisclient.mintis.client.gui.MintisScreens.title()) {
			cir.setReturnValue(false);
		}
	}

	/^* The Play Deck shows the versions itself (bottom right): vanilla's "Minecraft x (n Mods)" line goes. *^/
	@org.spongepowered.asm.mixin.injection.ModifyArg(method = "extractRenderState", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;text(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)V"), index = 1, require = 0)
	private String mintis$hideVersionLine(String text) {
		return net.mintisclient.mintis.client.gui.MintisScreens.title()
				&& TitleMenu.deck(net.mintisclient.mintis.client.gui.title.ScreenLook.title()) ? "" : text;
	}

	@Inject(method = "init", at = @At("RETURN"))
	private void mintis$restyle(CallbackInfo ci) {
		if (!net.mintisclient.mintis.client.gui.MintisScreens.title()) {
			return; // the player picked vanilla's screen (Settings > Screens)
		}
		TitleScreen self = (TitleScreen) (Object) this;
		@SuppressWarnings("unchecked")
		List<GuiEventListener> children = (List<GuiEventListener>) self.children();
		children.addAll(TitleMenu.createHotspots(self));
		for (var child : self.children()) {
			if (child instanceof Button widget && TitleScreenTheme.TITLE_KEY_ORDER.contains(String.valueOf(mintis$keyOf(widget.getMessage())))) {
				TitleMenu.adopt(widget);
			}
		}
	}

	@Unique
	private static String mintis$keyOf(Text text) {
		return text != null && text.getContents() instanceof TranslatableContents t ? t.getKey() : null;
	}

	@Unique
	private static Button mintis$ukulibButton(TitleScreen self) {
		try {
			var field = self.getClass().getDeclaredField("ukulibButton");
			field.setAccessible(true);
			return field.get(self) instanceof Button widget ? widget : null;
		} catch (ReflectiveOperationException e) {
			return null;
		}
	}

	@Inject(method = "extractRenderState", at = @At("HEAD"))
	private void mintis$beforeVanilla(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!net.mintisclient.mintis.client.gui.MintisScreens.title()) {
			return; // the player picked vanilla's screen (Settings > Screens)
		}
		TitleMenu.beforeVanilla();
	}

	@Inject(method = "extractRenderState", at = @At("RETURN"))
	private void mintis$overlay(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta, CallbackInfo ci) {
		if (!net.mintisclient.mintis.client.gui.MintisScreens.title()) {
			return; // the player picked vanilla's screen (Settings > Screens)
		}
		TitleScreen self = (TitleScreen) (Object) this;
		List<Renderable> renderables = ((ScreenAccessMixin) (Object) this).mintis$drawables();
		TitleMenu.render(context, self.width, self.height, mouseX, mouseY, new TitleMenu.Env() {
			@Override
			public List<AbstractWidget> buttons() {
				List<AbstractWidget> out = new ArrayList<>();
				for (var child : self.children()) {
					if (child instanceof Button widget) {
						out.add(widget);
					}
				}
				return out;
			}

			@Override
			public String keyOf(AbstractWidget widget) {
				return mintis$keyOf(widget.getMessage());
			}

			@Override
			public void undraw(AbstractWidget widget) {
				renderables.remove(widget);
			}

			@Override
			public AbstractWidget ukulib() {
				return mintis$ukulibButton(self);
			}
		});
	}
}
*///?}
