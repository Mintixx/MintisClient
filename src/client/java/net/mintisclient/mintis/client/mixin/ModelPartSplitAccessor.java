package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.10 {
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
//?}

/** Bendy limbs (emotes, see emotes/BendyLimbs): a model part's boxes and children, writable so a limb can be cut in two. */
//? if >=1.21.10 && <26.1 {
@Mixin(net.minecraft.client.model.ModelPart.class)
public interface ModelPartSplitAccessor {

	@Accessor("cuboids")
	java.util.List<net.minecraft.client.model.ModelPart.Cuboid> mintis$cubes();

	@Mutable
	@Accessor("cuboids")
	void mintis$setCubes(java.util.List<net.minecraft.client.model.ModelPart.Cuboid> cubes);

	@Accessor("children")
	java.util.Map<String, net.minecraft.client.model.ModelPart> mintis$children();

	@Mutable
	@Accessor("children")
	void mintis$setChildren(java.util.Map<String, net.minecraft.client.model.ModelPart> children);
}
//?} else if >=26.1 {
/*@Mixin(net.minecraft.client.model.geom.ModelPart.class)
public interface ModelPartSplitAccessor {

	@Accessor("cubes")
	java.util.List<net.minecraft.client.model.geom.ModelPart.Cube> mintis$cubes();

	@Mutable
	@Accessor("cubes")
	void mintis$setCubes(java.util.List<net.minecraft.client.model.geom.ModelPart.Cube> cubes);

	@Accessor("children")
	java.util.Map<String, net.minecraft.client.model.geom.ModelPart> mintis$children();

	@Mutable
	@Accessor("children")
	void mintis$setChildren(java.util.Map<String, net.minecraft.client.model.geom.ModelPart> children);
}
*///?} else {
/*@Mixin(targets = "net.minecraft.client.MinecraftClient")
public interface ModelPartSplitAccessor {
	// elbows and knees: 1.21.10 and later
}
*///?}
