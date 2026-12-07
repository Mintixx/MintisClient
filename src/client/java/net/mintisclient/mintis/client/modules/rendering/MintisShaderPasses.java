package net.mintisclient.mintis.client.modules.rendering;

/**
 * Mintis Shaders' two screen passes, called from MintisShadersPostMixin: the light chain (shadows, AO, coloured light,
 * clouds, rays - needs the world's depth, so it runs right after the world, before the hand) and the grade chain
 * (bloom, exposure/contrast/saturation, tint, vignette - after the hand, before the entity outline and the GUI).
 */
//? if >=26.2 {
/*public final class MintisShaderPasses {

	private static final net.minecraft.resources.Identifier GRADE_CHAIN = net.minecraft.resources.Identifier.withDefaultNamespace("mintis_shaders");
	private static final net.minecraft.resources.Identifier LIGHT_CHAIN = net.minecraft.resources.Identifier.withDefaultNamespace("mintis_shaders_light");
	private static boolean failed;
	private static boolean missingLogged;
	private static boolean entityShadowsFailed;

	private MintisShaderPasses() {
	}

	public static void light(net.minecraft.client.renderer.feature.FeatureRenderDispatcher features,
			net.minecraft.client.renderer.state.GameRenderState gameState, com.mojang.blaze3d.pipeline.RenderTarget main,
			com.mojang.blaze3d.resource.CrossFrameResourcePool pool) {
		if (failed || !MintisShadersModule.lightActive()) {
			return;
		}
		// The light chain samples the shadow maps by name: they have to exist before the chain loads.
		MintisShadowMap.target();
		MintisShadowMap.nearTarget();
		if (!entityShadowsFailed && MintisShadersModule.entityShadowsActive() && MintisShadowMap.valid) {
			try {
				MintisShadowEntities.render(features, gameState.levelRenderState,
						net.minecraft.client.Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false));
			} catch (Throwable t) {
				entityShadowsFailed = true;
				MintisShadowEntities.disabled = true;
				net.mintisclient.mintis.MintisClient.LOGGER.error("Mintis Shaders: entity shadows failed - off for this session", t);
			}
		}
		process(LIGHT_CHAIN, main, pool);
	}

	public static void grade(com.mojang.blaze3d.pipeline.RenderTarget main, com.mojang.blaze3d.resource.CrossFrameResourcePool pool) {
		if (failed || !MintisShadersModule.postActive()) {
			return;
		}
		process(GRADE_CHAIN, main, pool);
	}

	private static void process(net.minecraft.resources.Identifier id, com.mojang.blaze3d.pipeline.RenderTarget main,
			com.mojang.blaze3d.resource.CrossFrameResourcePool pool) {
		// Never ask for a chain the shader manager hasn't loaded: vanilla treats the failed lookup as a broken
		// resource pack - turning the shaders on in-game failed the reload and dropped every selected pack.
		if (!MintisShaderCompat.postChainLoaded(id)) {
			return;
		}
		try {
			var chain = net.minecraft.client.Minecraft.getInstance().getShaderManager().getPostChain(id,
					net.minecraft.client.renderer.LevelTargetBundle.MAIN_TARGETS);
			if (chain != null) {
				chain.process(main, pool);
			} else if (!missingLogged) {
				missingLogged = true;
				net.mintisclient.mintis.MintisClient.LOGGER.warn("Mintis Shaders: post chain {} not loaded - is the pack selected?", id);
			}
		} catch (Throwable t) {
			failed = true;
			net.mintisclient.mintis.MintisClient.LOGGER.error("Mintis Shaders: post pass failed - turned off for this session", t);
		}
	}
}
*///?} else {
public final class MintisShaderPasses {

	private MintisShaderPasses() {
	}
}
//?}
