package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11 && <26.1 {
import org.spongepowered.asm.mixin.Unique;
//?} else if >=26.2 {
/*import org.spongepowered.asm.mixin.Unique;
*///?}

/** Mintis Turbo: remembers each entity's last name tag component (see TurboEntityNameTagMixin). 26.2+ (MintisMixinPlugin). */
//? if >=1.21.11 && <26.1 {
@Mixin(net.minecraft.entity.Entity.class)
public abstract class TurboEntityNameMemoMixin implements net.mintisclient.mintis.client.util.StableName {

	@Unique
	private Object mintis$lastName;

	@Override
	public Object mintis$lastName() {
		return mintis$lastName;
	}

	@Override
	public void mintis$lastName(Object name) {
		mintis$lastName = name;
	}
}
//?} else if >=26.2 {
/*@Mixin(net.minecraft.world.entity.Entity.class)
public abstract class TurboEntityNameMemoMixin implements net.mintisclient.mintis.client.util.StableName {

	@Unique
	private Object mintis$lastName;

	@Override
	public Object mintis$lastName() {
		return mintis$lastName;
	}

	@Override
	public void mintis$lastName(Object name) {
		mintis$lastName = name;
	}
}
*///?} else {
/*@Mixin(targets = "net.minecraft.client.MinecraftClient")
public abstract class TurboEntityNameMemoMixin {
	// 26.2+ only (MintisMixinPlugin skips it elsewhere).
}
*///?}
