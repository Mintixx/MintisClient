package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11 && <26.1 {
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mintisclient.mintis.client.modules.performance.AntiFarmLagModule;
import net.mintisclient.mintis.client.modules.performance.EntityVisCache;
import net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule;
import org.spongepowered.asm.mixin.injection.At;
//?} else if >=26.2 {
/*import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.mintisclient.mintis.client.modules.performance.AntiFarmLagModule;
import net.mintisclient.mintis.client.modules.performance.EntityVisCache;
import net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule;
import org.spongepowered.asm.mixin.injection.At;
*///?}

/** Reuses an entity's visibility answer while nothing moved - see {@link net.mintisclient.mintis.client.modules.performance.EntityVisCache}. */
//? if >=1.21.11 && <26.1 {
// 1.21.11: WorldRenderer fills the entity render states itself
@Mixin(net.minecraft.client.render.WorldRenderer.class)
public abstract class TurboEntityVisibilityMixin {

	// Once per frame: did the camera move since the last frame? Then no answer can be reused this frame, and the
	// per-entity compare + store (1.4% of every frame while moving) is skipped altogether.
	@org.spongepowered.asm.mixin.Unique
	private static double mintis$lastX, mintis$lastY, mintis$lastZ;
	@org.spongepowered.asm.mixin.Unique
	private static float mintis$lastXRot, mintis$lastYRot;
	@org.spongepowered.asm.mixin.Unique
	private static boolean mintis$camMoved = true;
	@org.spongepowered.asm.mixin.Unique
	private static long mintis$frameNanos;

	@org.spongepowered.asm.mixin.Unique
	private static boolean mintis$itemAnswer(net.minecraft.entity.Entity entity, boolean shown) {
		if (entity instanceof EntityVisCache cache) {
			cache.mintis$visStore(-AntiFarmLagModule.itemPassId(), 0, 0, 0, 0f, 0f, 0f, 0, 0, 0, shown);
		}
		return shown;
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "fillEntityRenderStates", at = @At("HEAD"))
	private void mintis$newItemFrame(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		net.minecraft.client.render.Camera camera = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera();
		net.minecraft.util.math.Vec3d pos = camera.getCameraPos();
		mintis$camMoved = pos.x != mintis$lastX || pos.y != mintis$lastY || pos.z != mintis$lastZ
				|| camera.getPitch() != mintis$lastXRot || camera.getYaw() != mintis$lastYRot;
		mintis$lastX = pos.x;
		mintis$lastY = pos.y;
		mintis$lastZ = pos.z;
		mintis$lastXRot = camera.getPitch();
		mintis$lastYRot = camera.getYaw();
		mintis$frameNanos = System.nanoTime();
		AntiFarmLagModule.beginItemFrame(mintis$camMoved);
	}

	// @Redirect, not @WrapOperation: Operation.call boxed 3 doubles + a float into an Object[] for every entity in every
	// frame the camera moved (profiled 2026-11-21: ~3% of the render thread's garbage). require = 0: if another mod
	// redirects the same call, theirs wins and this cache simply stays off.
	@org.spongepowered.asm.mixin.injection.Redirect(method = "fillEntityRenderStates", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/render/entity/EntityRenderManager;shouldRender(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/Frustum;DDD)Z"))
	private boolean mintis$reuseVisibility(net.minecraft.client.render.entity.EntityRenderManager dispatcher, net.minecraft.entity.Entity entity,
			net.minecraft.client.render.Frustum frustum, double camX, double camY, double camZ) {
		if ((entity instanceof net.minecraft.entity.ItemEntity || entity instanceof net.minecraft.entity.ExperienceOrbEntity)
				&& AntiFarmLagModule.itemFarm()) {
			if (AntiFarmLagModule.itemPassReused() && entity instanceof EntityVisCache reuse) {
				// the frame reuses the last full item pass: this item's answer from then (an item that wasn't there yet
				// waits for the next pass, at most 25 ms)
				return reuse.mintis$visTime() == -AntiFarmLagModule.itemPassId() && reuse.mintis$visResult();
			}
			double dist = entity.squaredDistanceTo(camX, camY, camZ);
			if (dist > 16) {
				// Anti Farm Lag item farms: beyond 40 blocks an item is a pixel or two - skipped; closer ones are grouped, one
				// drawn per group with a count label (AntiFarmLagModule.itemCluster).
				if (dist > 40 * 40) {
					return mintis$itemAnswer(entity, false);
				}
				int stack = entity instanceof net.minecraft.entity.ItemEntity item ? item.getStack().getCount() : 1;
				boolean[] first = {false};
				AntiFarmLagModule.ItemCluster cluster = AntiFarmLagModule.itemCluster(entity.getX(), entity.getY(), entity.getZ(), dist, stack, first);
				if (!first[0] || !AntiFarmLagModule.takeItemBudget(dist)) {
					return mintis$itemAnswer(entity, false);
				}
				// the drawn one gets the full check (frustum, EntityCulling's occlusion), so no label shows through walls
				boolean shown = dispatcher.shouldRender(entity, frustum, camX, camY, camZ);
				cluster.visible = shown;
				return mintis$itemAnswer(entity, shown);
			}
		}
		if (!PerformanceBoostModule.turbo || mintis$camMoved || !(entity instanceof EntityVisCache cache)) {
			return dispatcher.shouldRender(entity, frustum, camX, camY, camZ);
		}
		net.minecraft.client.render.Camera camera = net.minecraft.client.MinecraftClient.getInstance().gameRenderer.getCamera();
		float xRot = camera.getPitch();
		float yRot = camera.getYaw();
		float fov = 0f;   // the field of view (zoom) isn't in the key: the 5 ms limit covers it
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		long now = mintis$frameNanos;
		long at = cache.mintis$visTime();
		if (at != 0 && now - at < EntityVisCache.MAX_AGE_NANOS && cache.mintis$visMatches(camX, camY, camZ, xRot, yRot, fov, x, y, z)) {
			return cache.mintis$visResult();
		}
		boolean visible = dispatcher.shouldRender(entity, frustum, camX, camY, camZ);
		cache.mintis$visStore(now, camX, camY, camZ, xRot, yRot, fov, x, y, z, visible);
		return visible;
	}
}
//?} else if >=26.3 {
/*@Mixin(net.minecraft.client.renderer.extract.LevelExtractor.class)
public abstract class TurboEntityVisibilityMixin {

	// Once per frame: did the camera move since the last frame? Then no answer can be reused this frame, and the
	// per-entity compare + store (1.4% of every frame while moving) is skipped altogether.
	@org.spongepowered.asm.mixin.Unique
	private static double mintis$lastX, mintis$lastY, mintis$lastZ;
	@org.spongepowered.asm.mixin.Unique
	private static float mintis$lastXRot, mintis$lastYRot;
	@org.spongepowered.asm.mixin.Unique
	private static boolean mintis$camMoved = true;
	@org.spongepowered.asm.mixin.Unique
	private static long mintis$frameNanos;

	@org.spongepowered.asm.mixin.Unique
	private static boolean mintis$itemAnswer(net.minecraft.world.entity.Entity entity, boolean shown) {
		if (entity instanceof EntityVisCache cache) {
			cache.mintis$visStore(-AntiFarmLagModule.itemPassId(), 0, 0, 0, 0f, 0f, 0f, 0, 0, 0, shown);
		}
		return shown;
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "extractVisibleEntities", at = @At("HEAD"))
	private void mintis$newItemFrame(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		net.minecraft.client.Camera camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera();
		net.minecraft.world.phys.Vec3 pos = camera.position();
		mintis$camMoved = pos.x != mintis$lastX || pos.y != mintis$lastY || pos.z != mintis$lastZ
				|| camera.xRot() != mintis$lastXRot || camera.yRot() != mintis$lastYRot;
		mintis$lastX = pos.x;
		mintis$lastY = pos.y;
		mintis$lastZ = pos.z;
		mintis$lastXRot = camera.xRot();
		mintis$lastYRot = camera.yRot();
		mintis$frameNanos = System.nanoTime();
		AntiFarmLagModule.beginItemFrame(mintis$camMoved);
	}

	// @Redirect, not @WrapOperation: Operation.call boxed 3 doubles + a float into an Object[] for every entity in every
	// frame the camera moved (profiled 2026-11-21: ~3% of the render thread's garbage). require = 0: if another mod
	// redirects the same call, theirs wins and this cache simply stays off.
	@org.spongepowered.asm.mixin.injection.Redirect(method = "isEntityVisible", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDDF)Z"))
	private boolean mintis$reuseVisibility(net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher, net.minecraft.world.entity.Entity entity,
			net.minecraft.client.renderer.culling.Frustum frustum, double camX, double camY, double camZ, float partialTick) {
		if ((entity instanceof net.minecraft.world.entity.item.ItemEntity || entity instanceof net.minecraft.world.entity.ExperienceOrb)
				&& AntiFarmLagModule.itemFarm()) {
			if (AntiFarmLagModule.itemPassReused() && entity instanceof EntityVisCache reuse) {
				// the frame reuses the last full item pass: this item's answer from then (an item that wasn't there yet
				// waits for the next pass, at most 25 ms)
				return reuse.mintis$visTime() == -AntiFarmLagModule.itemPassId() && reuse.mintis$visResult();
			}
			double dist = entity.distanceToSqr(camX, camY, camZ);
			if (dist > 16) {
				// Anti Farm Lag item farms: beyond 40 blocks an item is a pixel or two - skipped; closer ones are grouped, one
				// drawn per group with a count label (AntiFarmLagModule.itemCluster).
				if (dist > 40 * 40) {
					return mintis$itemAnswer(entity, false);
				}
				int stack = entity instanceof net.minecraft.world.entity.item.ItemEntity item ? item.getItem().getCount() : 1;
				boolean[] first = {false};
				AntiFarmLagModule.ItemCluster cluster = AntiFarmLagModule.itemCluster(entity.getX(), entity.getY(), entity.getZ(), dist, stack, first);
				if (!first[0] || !AntiFarmLagModule.takeItemBudget(dist)) {
					return mintis$itemAnswer(entity, false);
				}
				// the drawn one gets the full check (frustum, EntityCulling's occlusion), so no label shows through walls
				boolean shown = dispatcher.shouldRender(entity, frustum, camX, camY, camZ, partialTick);
				cluster.visible = shown;
				return mintis$itemAnswer(entity, shown);
			}
		}
		if (!PerformanceBoostModule.turbo || mintis$camMoved || !(entity instanceof EntityVisCache cache)) {
			return dispatcher.shouldRender(entity, frustum, camX, camY, camZ, partialTick);
		}
		net.minecraft.client.Camera camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera();
		float xRot = camera.xRot();
		float yRot = camera.yRot();
		float fov = 0f;   // the field of view (zoom) isn't in the key: the 5 ms limit covers it
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		long now = mintis$frameNanos;
		long at = cache.mintis$visTime();
		if (at != 0 && now - at < EntityVisCache.MAX_AGE_NANOS && cache.mintis$visMatches(camX, camY, camZ, xRot, yRot, fov, x, y, z)) {
			return cache.mintis$visResult();
		}
		boolean visible = dispatcher.shouldRender(entity, frustum, camX, camY, camZ, partialTick);
		cache.mintis$visStore(now, camX, camY, camZ, xRot, yRot, fov, x, y, z, visible);
		return visible;
	}
}
*///?} else if >=26.2 {
/*@Mixin(net.minecraft.client.renderer.extract.LevelExtractor.class)
public abstract class TurboEntityVisibilityMixin {

	// Once per frame: did the camera move since the last frame? Then no answer can be reused this frame, and the
	// per-entity compare + store (1.4% of every frame while moving) is skipped altogether.
	@org.spongepowered.asm.mixin.Unique
	private static double mintis$lastX, mintis$lastY, mintis$lastZ;
	@org.spongepowered.asm.mixin.Unique
	private static float mintis$lastXRot, mintis$lastYRot;
	@org.spongepowered.asm.mixin.Unique
	private static boolean mintis$camMoved = true;
	@org.spongepowered.asm.mixin.Unique
	private static long mintis$frameNanos;

	@org.spongepowered.asm.mixin.Unique
	private static boolean mintis$itemAnswer(net.minecraft.world.entity.Entity entity, boolean shown) {
		if (entity instanceof EntityVisCache cache) {
			cache.mintis$visStore(-AntiFarmLagModule.itemPassId(), 0, 0, 0, 0f, 0f, 0f, 0, 0, 0, shown);
		}
		return shown;
	}

	@org.spongepowered.asm.mixin.injection.Inject(method = "extractVisibleEntities", at = @At("HEAD"))
	private void mintis$newItemFrame(org.spongepowered.asm.mixin.injection.callback.CallbackInfo ci) {
		net.minecraft.client.Camera camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera();
		net.minecraft.world.phys.Vec3 pos = camera.position();
		mintis$camMoved = pos.x != mintis$lastX || pos.y != mintis$lastY || pos.z != mintis$lastZ
				|| camera.xRot() != mintis$lastXRot || camera.yRot() != mintis$lastYRot;
		mintis$lastX = pos.x;
		mintis$lastY = pos.y;
		mintis$lastZ = pos.z;
		mintis$lastXRot = camera.xRot();
		mintis$lastYRot = camera.yRot();
		mintis$frameNanos = System.nanoTime();
		AntiFarmLagModule.beginItemFrame(mintis$camMoved);
	}

	// @Redirect, not @WrapOperation: Operation.call boxed 3 doubles + a float into an Object[] for every entity in every
	// frame the camera moved (profiled 2026-11-21: ~3% of the render thread's garbage). require = 0: if another mod
	// redirects the same call, theirs wins and this cache simply stays off.
	@org.spongepowered.asm.mixin.injection.Redirect(method = "isEntityVisible", require = 0, at = @At(value = "INVOKE",
			target = "Lnet/minecraft/client/renderer/entity/EntityRenderDispatcher;shouldRender(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/culling/Frustum;DDD)Z"))
	private boolean mintis$reuseVisibility(net.minecraft.client.renderer.entity.EntityRenderDispatcher dispatcher, net.minecraft.world.entity.Entity entity,
			net.minecraft.client.renderer.culling.Frustum frustum, double camX, double camY, double camZ) {
		if ((entity instanceof net.minecraft.world.entity.item.ItemEntity || entity instanceof net.minecraft.world.entity.ExperienceOrb)
				&& AntiFarmLagModule.itemFarm()) {
			if (AntiFarmLagModule.itemPassReused() && entity instanceof EntityVisCache reuse) {
				// the frame reuses the last full item pass: this item's answer from then (an item that wasn't there yet
				// waits for the next pass, at most 25 ms)
				return reuse.mintis$visTime() == -AntiFarmLagModule.itemPassId() && reuse.mintis$visResult();
			}
			double dist = entity.distanceToSqr(camX, camY, camZ);
			if (dist > 16) {
				// Anti Farm Lag item farms: beyond 40 blocks an item is a pixel or two - skipped; closer ones are grouped, one
				// drawn per group with a count label (AntiFarmLagModule.itemCluster).
				if (dist > 40 * 40) {
					return mintis$itemAnswer(entity, false);
				}
				int stack = entity instanceof net.minecraft.world.entity.item.ItemEntity item ? item.getItem().getCount() : 1;
				boolean[] first = {false};
				AntiFarmLagModule.ItemCluster cluster = AntiFarmLagModule.itemCluster(entity.getX(), entity.getY(), entity.getZ(), dist, stack, first);
				if (!first[0] || !AntiFarmLagModule.takeItemBudget(dist)) {
					return mintis$itemAnswer(entity, false);
				}
				// the drawn one gets the full check (frustum, EntityCulling's occlusion), so no label shows through walls
				boolean shown = dispatcher.shouldRender(entity, frustum, camX, camY, camZ);
				cluster.visible = shown;
				return mintis$itemAnswer(entity, shown);
			}
		}
		if (!PerformanceBoostModule.turbo || mintis$camMoved || !(entity instanceof EntityVisCache cache)) {
			return dispatcher.shouldRender(entity, frustum, camX, camY, camZ);
		}
		net.minecraft.client.Camera camera = net.minecraft.client.Minecraft.getInstance().gameRenderer.mainCamera();
		float xRot = camera.xRot();
		float yRot = camera.yRot();
		float fov = 0f;   // the field of view (zoom) isn't in the key: the 5 ms limit covers it
		double x = entity.getX();
		double y = entity.getY();
		double z = entity.getZ();
		long now = mintis$frameNanos;
		long at = cache.mintis$visTime();
		if (at != 0 && now - at < EntityVisCache.MAX_AGE_NANOS && cache.mintis$visMatches(camX, camY, camZ, xRot, yRot, fov, x, y, z)) {
			return cache.mintis$visResult();
		}
		boolean visible = dispatcher.shouldRender(entity, frustum, camX, camY, camZ);
		cache.mintis$visStore(now, camX, camY, camZ, xRot, yRot, fov, x, y, z, visible);
		return visible;
	}
}
*///?} else {
/*@Mixin(targets = "net.minecraft.client.MinecraftClient")
public abstract class TurboEntityVisibilityMixin {
	// Vulkan-era versions only (MintisMixinPlugin skips TurboEntity* elsewhere).
}
*///?}
