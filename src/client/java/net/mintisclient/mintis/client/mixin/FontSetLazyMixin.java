package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.1 {
/*import com.mojang.blaze3d.font.GlyphProvider;
import net.minecraft.client.gui.font.FontOption;
import net.minecraft.client.gui.font.FontSet;
import net.minecraft.util.RandomSource;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
*///?}

/**
 * Faster font loading (26.x): vanilla's FontSet#selectProviders walks every codepoint every
 * provider supports - with a reference to minecraft:default that includes Unifont, ~60,000 of them,
 * each looked up in every provider - for each font, on the main thread during every resource load.
 * It does that only to (1) drop providers whose glyphs are all hidden behind earlier ones and (2)
 * build the glyphs-by-width table that obfuscated (§k) text picks random glyphs from. Mintis ships
 * ~110 fonts (each UI size is its own font), so that walk took ~3 s of every launch.
 *
 * <p>Here the providers are only filtered by their options, in order. Keeping a fully hidden
 * provider changes nothing visible - glyph lookup still takes the first provider that has the
 * glyph - and the §k table is built the first time a font actually needs a random glyph.
 */
//? if >=26.1 {
/*@Mixin(FontSet.class)
public abstract class FontSetLazyMixin {

	@Unique
	private List<GlyphProvider.Conditional> mintis$pendingProviders;
	@Unique
	private Set<FontOption> mintis$pendingOptions;
	@Unique
	private boolean mintis$building;

	@Shadow
	private List<GlyphProvider> selectProviders(List<GlyphProvider.Conditional> providers, Set<FontOption> options) {
		throw new AssertionError();
	}

	@Inject(method = "selectProviders", at = @At("HEAD"), cancellable = true)
	private void mintis$selectWithoutWalk(List<GlyphProvider.Conditional> providers, Set<FontOption> options,
			CallbackInfoReturnable<List<GlyphProvider>> cir) {
		if (mintis$building) {
			return; // the deferred §k table build below runs vanilla's walk
		}
		List<GlyphProvider> selected = new ArrayList<>(providers.size());
		for (GlyphProvider.Conditional conditional : providers) {
			if (conditional.filter().apply(options)) {
				selected.add(conditional.provider());
			}
		}
		mintis$pendingProviders = providers;
		mintis$pendingOptions = Set.copyOf(options);
		cir.setReturnValue(selected);
	}

	@Inject(method = "getRandomGlyph", at = @At("HEAD"))
	private void mintis$buildWidthTableOnDemand(RandomSource random, int width, CallbackInfoReturnable<?> cir) {
		if (mintis$pendingProviders == null) {
			return;
		}
		List<GlyphProvider.Conditional> providers = mintis$pendingProviders;
		mintis$pendingProviders = null;
		mintis$building = true;
		try {
			selectProviders(providers, mintis$pendingOptions);
		} finally {
			mintis$building = false;
		}
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.font.FontStorage")
public abstract class FontSetLazyMixin {
	// 1.21.11: not ported (Mintis's many-fonts load cost is a 26.x launcher-version thing).
}
//?}
