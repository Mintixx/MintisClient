package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11 && <26.1 {
import net.mintisclient.mintis.client.modules.performance.EntityVisCache;
import org.spongepowered.asm.mixin.Unique;
//?} else if >=26.2 {
/*import net.mintisclient.mintis.client.modules.performance.EntityVisCache;
import org.spongepowered.asm.mixin.Unique;
*///?}

/** The per-entity fields of {@link net.mintisclient.mintis.client.modules.performance.EntityVisCache}. */
//? if >=1.21.11 && <26.1 {
@Mixin(net.minecraft.entity.Entity.class)
public abstract class TurboEntityVisFieldsMixin implements EntityVisCache {

	@Unique
	private long mintis$time;
	@Unique
	private double mintis$camX;
	@Unique
	private double mintis$camY;
	@Unique
	private double mintis$camZ;
	@Unique
	private float mintis$xRot;
	@Unique
	private float mintis$yRot;
	@Unique
	private float mintis$fov;
	@Unique
	private double mintis$x;
	@Unique
	private double mintis$y;
	@Unique
	private double mintis$z;
	@Unique
	private boolean mintis$result;

	@Override
	public long mintis$visTime() {
		return mintis$time;
	}

	@Override
	public boolean mintis$visMatches(double camX, double camY, double camZ, float xRot, float yRot, float fov, double x, double y, double z) {
		return camX == mintis$camX && camY == mintis$camY && camZ == mintis$camZ && xRot == mintis$xRot && yRot == mintis$yRot && fov == mintis$fov
				&& x == mintis$x && y == mintis$y && z == mintis$z;
	}

	@Override
	public boolean mintis$visResult() {
		return mintis$result;
	}

	@Override
	public void mintis$visStore(long time, double camX, double camY, double camZ, float xRot, float yRot, float fov, double x, double y,
			double z, boolean result) {
		mintis$time = time;
		mintis$camX = camX;
		mintis$camY = camY;
		mintis$camZ = camZ;
		mintis$xRot = xRot;
		mintis$yRot = yRot;
		mintis$fov = fov;
		mintis$x = x;
		mintis$y = y;
		mintis$z = z;
		mintis$result = result;
	}
}
//?} else if >=26.2 {
/*@Mixin(net.minecraft.world.entity.Entity.class)
public abstract class TurboEntityVisFieldsMixin implements EntityVisCache {

	@Unique
	private long mintis$time;
	@Unique
	private double mintis$camX;
	@Unique
	private double mintis$camY;
	@Unique
	private double mintis$camZ;
	@Unique
	private float mintis$xRot;
	@Unique
	private float mintis$yRot;
	@Unique
	private float mintis$fov;
	@Unique
	private double mintis$x;
	@Unique
	private double mintis$y;
	@Unique
	private double mintis$z;
	@Unique
	private boolean mintis$result;

	@Override
	public long mintis$visTime() {
		return mintis$time;
	}

	@Override
	public boolean mintis$visMatches(double camX, double camY, double camZ, float xRot, float yRot, float fov, double x, double y, double z) {
		return camX == mintis$camX && camY == mintis$camY && camZ == mintis$camZ && xRot == mintis$xRot && yRot == mintis$yRot && fov == mintis$fov
				&& x == mintis$x && y == mintis$y && z == mintis$z;
	}

	@Override
	public boolean mintis$visResult() {
		return mintis$result;
	}

	@Override
	public void mintis$visStore(long time, double camX, double camY, double camZ, float xRot, float yRot, float fov, double x, double y,
			double z, boolean result) {
		mintis$time = time;
		mintis$camX = camX;
		mintis$camY = camY;
		mintis$camZ = camZ;
		mintis$xRot = xRot;
		mintis$yRot = yRot;
		mintis$fov = fov;
		mintis$x = x;
		mintis$y = y;
		mintis$z = z;
		mintis$result = result;
	}
}
*///?} else {
/*@Mixin(targets = "net.minecraft.client.MinecraftClient")
public abstract class TurboEntityVisFieldsMixin {
	// Vulkan-era versions only (MintisMixinPlugin skips TurboEntity* elsewhere).
}
*///?}
