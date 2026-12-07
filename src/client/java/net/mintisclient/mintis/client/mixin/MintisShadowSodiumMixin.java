package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
//? if >=26.2 && <26.3 {
/*import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuSampler;
import net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer;
import net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices;
import net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager;
import net.caffeinemc.mods.sodium.client.render.chunk.UniformBufferManager;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses;
import net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass;
import net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform;
import net.caffeinemc.mods.sodium.client.util.FogParameters;
import net.mintisclient.mintis.MintisClient;
import net.mintisclient.mintis.client.modules.rendering.MintisShadersModule;
import net.mintisclient.mintis.client.modules.rendering.MintisShadowLists;
import net.mintisclient.mintis.client.modules.rendering.MintisShadowMap;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Mintis Shaders' shadow pass: right before Sodium draws the frame's solid terrain, the solid and
 * cutout layers are drawn once more from the sun into {@link MintisShadowMap} - same meshes, same
 * draw batches, same pipeline, only the matrices (Sodium's globals) and the target change
 * ({@code MintisShadowTargetMixin}). Sodium writes its globals once per frame, so its "already
 * updated" flag is reset around the extra write.
 */
@Pseudo
//? if >=26.3 {
/*@Mixin(value = net.caffeinemc.mods.sodium.client.render.SodiumWorldRenderer.class, remap = false)
public abstract class MintisShadowSodiumMixin implements net.mintisclient.mintis.client.modules.rendering.MintisShadowPassHook {

	@org.spongepowered.asm.mixin.Shadow(remap = false)
	private net.caffeinemc.mods.sodium.client.render.chunk.RenderSectionManager renderSectionManager;
	@org.spongepowered.asm.mixin.Shadow(remap = false)
	private net.caffeinemc.mods.sodium.client.render.chunk.UniformBufferManager uniformBufferManager;
	@org.spongepowered.asm.mixin.Shadow(remap = false)
	private boolean useTranslucencySorting;
	@org.spongepowered.asm.mixin.Shadow(remap = false)
	private net.caffeinemc.mods.sodium.client.util.FogParameters lastFogParameters;

	@org.spongepowered.asm.mixin.Unique
	private static boolean mintis$failed;

	@org.spongepowered.asm.mixin.Unique
	private static java.lang.reflect.Method mintis$updateMethod;

	// Sodium 0.9.3-beta.5 added the camera to update(matrices, fog[, camera]) - call whichever this Sodium has.
	@org.spongepowered.asm.mixin.Unique
	private static void mintis$update(Object manager, Object matrices, Object fog, Object camera) throws Exception {
		java.lang.reflect.Method m = mintis$updateMethod;
		if (m == null) {
			for (java.lang.reflect.Method c : manager.getClass().getMethods()) {
				if (c.getName().equals("update") && (c.getParameterCount() == 2 || c.getParameterCount() == 3)) {
					m = c;
					if (c.getParameterCount() == 3) {
						break;
					}
				}
			}
			if (m == null) {
				throw new NoSuchMethodException("UniformBufferManager.update");
			}
			mintis$updateMethod = m;
		}
		if (m.getParameterCount() == 3) {
			m.invoke(manager, matrices, fog, camera);
		} else {
			m.invoke(manager, matrices, fog);
		}
	}

	// 26.3: called before the frame graph runs (Sodium has prepared the camera's batches; the terrain pass isn't open yet).
	@Override
	public void mintis$shadowPass(double x, double y, double z) {
		if (net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.rendering || mintis$failed
				|| !net.mintisclient.mintis.client.modules.rendering.MintisShadersModule.shadowMapActive()
				|| !net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.valid
				|| !net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.renderThisFrame
				|| renderSectionManager == null || uniformBufferManager == null || lastFogParameters == null) {
			return;
		}
		var renderer = renderSectionManager.getChunkRenderer();
		boolean[] cameraFlags = renderer instanceof net.mintisclient.mintis.client.modules.rendering.MintisShouldDrawAccess access
				? access.mintis$shouldDraw().clone() : null;
		net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.rendering = true;
		try {
			var target = net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.target();
			var device = com.mojang.blaze3d.systems.RenderSystem.getDevice();
			device.createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(), new org.joml.Vector4f(0f, 0f, 0f, 0f),
					target.getDepthTexture(), 0.0); // reversed Z: 0 = far
			var shadow = new net.caffeinemc.mods.sodium.client.render.chunk.ChunkRenderMatrices(
					net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.PROJECTION, net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.VIEW);
			((MintisSodiumUniformsAccessor) uniformBufferManager).mintis$setUpdatedThisFrame(false);
			var camera = new net.caffeinemc.mods.sodium.client.render.viewport.CameraTransform(x, y, z);
			mintis$update(uniformBufferManager, shadow, lastFogParameters, camera);
			// Its own sections: everything around the player, not just what the camera sees.
			net.mintisclient.mintis.client.modules.rendering.MintisShadowLists.INSTANCE.rebuild(renderSectionManager.regions, x, y, z,
					net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.RADIUS + 8f);
			renderer.prepare(net.mintisclient.mintis.client.modules.rendering.MintisShadowLists.INSTANCE, camera, useTranslucencySorting);
			var sampler = com.mojang.blaze3d.systems.RenderSystem.getSamplerCache()
					.getClampToEdge(com.mojang.renderpearl.api.textures.FilterMode.NEAREST);
			var pass = device.createCommandEncoder().createRenderPass(() -> "Mintis shadow map", target.getColorTextureView(),
					java.util.Optional.empty(), target.getDepthTextureView(), java.util.OptionalDouble.empty());
			try {
				for (var layer : new net.caffeinemc.mods.sodium.client.render.chunk.terrain.TerrainRenderPass[] {
						net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses.SOLID,
						net.caffeinemc.mods.sodium.client.render.chunk.terrain.DefaultTerrainRenderPasses.CUTOUT}) {
					renderer.render(shadow, net.mintisclient.mintis.client.modules.rendering.MintisShadowLists.INSTANCE, layer, camera, lastFogParameters,
							useTranslucencySorting, pass, sampler, uniformBufferManager.getUniformBuffer(), uniformBufferManager.getSectionTimeInfo(), null);
				}
			} finally {
				pass.close();
			}
		} catch (Throwable t) {
			mintis$failed = true;
			net.mintisclient.mintis.MintisClient.LOGGER.error("Mintis Shaders: shadow pass failed - shadow map off for this session", t);
		} finally {
			net.mintisclient.mintis.client.modules.rendering.MintisShadowMap.rendering = false;
			((MintisSodiumUniformsAccessor) uniformBufferManager).mintis$setUpdatedThisFrame(false);
			if (cameraFlags != null) {
				System.arraycopy(cameraFlags, 0, ((net.mintisclient.mintis.client.modules.rendering.MintisShouldDrawAccess) renderer).mintis$shouldDraw(), 0,
						cameraFlags.length);
			}
		}
	}
}
*///?} else if >=26.2 {
/*@Mixin(value = SodiumWorldRenderer.class, remap = false)
public abstract class MintisShadowSodiumMixin {

	@Shadow
	private RenderSectionManager renderSectionManager;
	@Shadow
	private UniformBufferManager uniformBufferManager;
	@Shadow
	private boolean useTranslucencySorting;

	@Unique
	private static boolean mintis$failed;

	@Inject(method = "renderLayer", at = @At("HEAD"), require = 0)
	private void mintis$shadowPass(ChunkRenderMatrices matrices, TerrainRenderPass pass, double x, double y, double z,
			FogParameters fog, GpuSampler sampler, CallbackInfo ci) {
		if (pass != DefaultTerrainRenderPasses.SOLID || MintisShadowMap.rendering || mintis$failed
				|| !MintisShadersModule.shadowMapActive() || !MintisShadowMap.valid || !MintisShadowMap.renderThisFrame || renderSectionManager == null) {
			return;
		}
		MintisShadowMap.rendering = true;
		try {
			var target = MintisShadowMap.target();
			RenderSystem.getDevice().createCommandEncoder().clearColorAndDepthTextures(target.getColorTexture(),
					new Vector4f(0f, 0f, 0f, 0f), target.getDepthTexture(), 0.0); // reversed Z: 0 = far
			var shadow = new ChunkRenderMatrices(MintisShadowMap.PROJECTION, MintisShadowMap.VIEW);
			var uniforms = (MintisSodiumUniformsAccessor) uniformBufferManager;
			uniforms.mintis$setUpdatedThisFrame(false);
			uniformBufferManager.update(shadow, fog);
			var renderer = renderSectionManager.getChunkRenderer();
			var camera = new CameraTransform(x, y, z);
			// Its own sections: everything around the player, not just what the camera sees.
			MintisShadowLists.INSTANCE.rebuild(renderSectionManager.regions, x, y, z, MintisShadowMap.RADIUS + 8f);
			for (TerrainRenderPass layer : new TerrainRenderPass[] {DefaultTerrainRenderPasses.SOLID, DefaultTerrainRenderPasses.CUTOUT}) {
				renderer.render(shadow, MintisShadowLists.INSTANCE, layer, camera, fog, useTranslucencySorting, sampler,
						uniformBufferManager.getUniformBuffer(), uniformBufferManager.getSectionTimeInfo());
			}
		} catch (Throwable t) {
			mintis$failed = true;
			MintisClient.LOGGER.error("Mintis Shaders: shadow pass failed - shadow map off for this session", t);
		} finally {
			MintisShadowMap.rendering = false;
			((MintisSodiumUniformsAccessor) uniformBufferManager).mintis$setUpdatedThisFrame(false);
		}
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.Minecraft")
public abstract class MintisShadowSodiumMixin {
	// Mintis Shaders' shadow pass: 26.2 with Sodium only (MintisMixinPlugin skips it elsewhere).
}
//?}
