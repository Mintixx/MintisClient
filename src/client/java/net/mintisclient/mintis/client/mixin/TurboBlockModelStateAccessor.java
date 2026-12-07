package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 {
/*import org.spongepowered.asm.mixin.gen.Accessor;
*///?}

/** Field access for {@link TurboBlockModelCacheMixin} (26.2+). */
//? if >=26.2 {
/*@Mixin(net.minecraft.client.renderer.block.BlockModelRenderState.class)
public interface TurboBlockModelStateAccessor {

	@Accessor("modelParts")
	java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart> mintis$modelParts();

	@Accessor("modelParts")
	void mintis$setModelParts(java.util.List<net.minecraft.client.renderer.block.dispatch.BlockStateModelPart> parts);

	@Accessor("transformation")
	org.joml.Matrix4fc mintis$transformation();

	@Accessor("transformation")
	void mintis$setTransformation(org.joml.Matrix4fc transformation);

	@Accessor("renderType")
	net.minecraft.client.renderer.rendertype.RenderType mintis$renderType();

	@Accessor("renderType")
	void mintis$setRenderType(net.minecraft.client.renderer.rendertype.RenderType renderType);

	@Accessor("specialRenderer")
	net.minecraft.client.renderer.special.SpecialModelRenderer<?> mintis$specialRenderer();

	@Accessor("specialRenderer")
	void mintis$setSpecialRenderer(net.minecraft.client.renderer.special.SpecialModelRenderer<?> renderer);

	@Accessor("specialRendererTransformation")
	org.joml.Matrix4fc mintis$specialTransformation();

	@Accessor("specialRendererTransformation")
	void mintis$setSpecialTransformation(org.joml.Matrix4fc transformation);
}
*///?} else {
@Mixin(targets = "net.minecraft.client.MinecraftClient")
public interface TurboBlockModelStateAccessor {
	// 26.2+ only.
}
//?}
