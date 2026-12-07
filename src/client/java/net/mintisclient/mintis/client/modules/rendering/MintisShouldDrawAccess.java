package net.mintisclient.mintis.client.modules.rendering;

/**
 * Mintis Shaders on 26.3: Sodium's chunk renderer (MintisShadowTargetMixin) remembers per pass whether the camera's lists
 * have anything to draw - the shadow pass prepares its own lists, so it puts the camera's flags back afterwards.
 */
public interface MintisShouldDrawAccess {

	boolean[] mintis$shouldDraw();
}
