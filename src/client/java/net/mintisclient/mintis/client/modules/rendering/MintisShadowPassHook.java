package net.mintisclient.mintis.client.modules.rendering;

/**
 * Mintis Shaders on 26.3: Sodium's world renderer (MintisShadowSodiumMixin) draws the shadow map when asked - 26.3 opens
 * the frame's terrain pass itself, so the shadow pass runs before that, from MintisShadowTriggerMixin.
 */
public interface MintisShadowPassHook {

	/** Draws the solid and cutout terrain from the sun into the shadow map (camera position in world space). */
	void mintis$shadowPass(double cameraX, double cameraY, double cameraZ);
}
