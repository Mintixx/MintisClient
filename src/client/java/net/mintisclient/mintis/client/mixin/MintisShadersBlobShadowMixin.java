package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 {
/*import net.minecraft.client.renderer.SubmitNodeStorage;
import net.mintisclient.mintis.client.modules.rendering.MintisShadersModule;
import net.mintisclient.mintis.client.modules.rendering.MintisShadowMap;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Mintis Shaders: vanilla's round blob under each entity steps aside while real entity shadows are
 * in the sun shadow map (it showed as a dark disc inside your own shadow).
 */
//? if >=26.2 {
/*@Mixin(SubmitNodeStorage.class)
public abstract class MintisShadersBlobShadowMixin {

	@Inject(method = "submitShadow", at = @At("HEAD"), cancellable = true)
	private void mintis$noBlobShadow(CallbackInfo ci) {
		if (MintisShadowMap.valid && MintisShadersModule.entityShadowsActive()) {
			ci.cancel();
		}
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.Minecraft")
public abstract class MintisShadersBlobShadowMixin {
	// Mintis Shaders: 26.2 only for now (MintisMixinPlugin skips it elsewhere).
}
//?}
