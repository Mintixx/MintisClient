package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=1.21.11 && <26.1 {
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.vertex.format.common.ParticleVertex;
import net.minecraft.client.render.VertexConsumer;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Unique;
//?} else if >=26.2 {
/*import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.caffeinemc.mods.sodium.api.util.ColorARGB;
import net.caffeinemc.mods.sodium.api.vertex.format.common.ParticleVertex;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.spongepowered.asm.mixin.Unique;
*///?}

/**
 * Mintis Turbo - particle direct write (Sodium): Sodium writes each particle quad by opening a MemoryStack frame
 * ({@code MemoryStack.stackPush()} = a ThreadLocal lookup), building the 4 vertices in it and pushing them. With the
 * tens of thousands of particles of a TNT array that ThreadLocal lookup alone was ~21% of the render thread (profiled
 * 2026-11-11). This writes the same 4 vertices (same corners, UVs, ABGR colour and light as Sodium) into one reused
 * native scratch and pushes them with a stack owned by the render thread - no per-particle ThreadLocal, no per-particle
 * stack frame. Anything that isn't a Sodium-writable consumer, or not on the render thread, takes the original path.
 * Off with -Dmintis.particleDirectWrite=false.
 */
//? if >=1.21.11 && <26.1 {
@Mixin(net.minecraft.client.particle.BillboardParticleSubmittable.class)
public abstract class TurboSodiumParticleWriteMixin {

	@Unique
	private static final boolean ON = !"false".equals(System.getProperty("mintis.particleDirectWrite"));
	@Unique
	private static final Quaternionf MINTIS$Q = new Quaternionf();
	@Unique
	private static final Vector3f MINTIS$V = new Vector3f();
	// Quads collected before one push: every push reserves buffer space (16% of the render thread when done per quad).
	@Unique
	private static final int BATCH_QUADS = 512;
	@Unique
	private static long mintis$scratch;
	@Unique
	private static MemoryStack mintis$stack;
	// While a layer is being built: its writer and how many quads wait in the scratch.
	@Unique
	private static Object mintis$batchWriter;
	@Unique
	private static VertexConsumer mintis$batchConsumer;
	@Unique
	private static int mintis$batched;
	@Unique
	private static boolean mintis$inLayer;

	// 1.21.11 builds every layer in one submit() (a new BufferBuilder per layer, so a layer change flushes by itself)
	@WrapMethod(method = "submit(Lnet/minecraft/client/render/command/LayeredCustomCommandRenderer$VerticesCache;)Lnet/minecraft/client/particle/BillboardParticleSubmittable$Buffers;",
			require = 0)
	private net.minecraft.client.particle.BillboardParticleSubmittable.Buffers mintis$batchLayer(
			net.minecraft.client.render.command.LayeredCustomCommandRenderer.VerticesCache cache,
			Operation<net.minecraft.client.particle.BillboardParticleSubmittable.Buffers> original) {
		if (!ON || mintis$inLayer || !com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread()) {
			return original.call(cache);
		}
		mintis$inLayer = true;
		try {
			return original.call(cache);
		} finally {
			mintis$flush();
			mintis$inLayer = false;
			mintis$batchWriter = null;
			mintis$batchConsumer = null;
		}
	}

	// a layer's vertices must all be in the buffer before submit() reads where the layer ends
	@org.spongepowered.asm.mixin.injection.Inject(method = "submit(Lnet/minecraft/client/render/command/LayeredCustomCommandRenderer$VerticesCache;)Lnet/minecraft/client/particle/BillboardParticleSubmittable$Buffers;",
			at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE",
					target = "Lnet/minecraft/client/particle/BillboardParticleSubmittable$Vertices;render(Lnet/minecraft/client/particle/BillboardParticleSubmittable$Consumer;)V",
					shift = org.spongepowered.asm.mixin.injection.At.Shift.AFTER), require = 0)
	private void mintis$flushAfterLayer(org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<?> cir) {
		mintis$flush();
	}

	@WrapMethod(method = "drawFace", require = 0)
	private void mintis$directWrite(VertexConsumer consumer, float x, float y, float z, float qx, float qy, float qz, float qw, float size,
			float u0, float u1, float v0, float v1, int color, int light, Operation<Void> original) {
		// by name: Sodium 0.9.3-beta.5 renamed tryOf/push (sodium$...) and calling the old one crashed every 26.3 player
		Object writer = ON && net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule.turbo
				&& com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread() ? net.mintisclient.mintis.client.util.SodiumWriter.tryOf(consumer) : null;
		if (writer == null) {
			mintis$flush();
			original.call(consumer, x, y, z, qx, qy, qz, qw, size, u0, u1, v0, v1, color, light);
			return;
		}
		if (mintis$scratch == 0L) {
			mintis$scratch = MemoryUtil.nmemAlloc((long) BATCH_QUADS * 4L * ParticleVertex.STRIDE);
			mintis$stack = MemoryStack.create(16 * 1024);
		}
		if (consumer != mintis$batchConsumer) {
			mintis$flush();
			mintis$batchConsumer = consumer;
			mintis$batchWriter = writer;
		}
		Quaternionf q = MINTIS$Q.set(qx, qy, qz, qw);
		int abgr = ColorARGB.toABGR(color);
		long p = mintis$scratch + (long) mintis$batched * 4L * ParticleVertex.STRIDE;
		mintis$corner(p, q, 1f, -1f, size, x, y, z, u1, v1, abgr, light);
		mintis$corner(p + ParticleVertex.STRIDE, q, 1f, 1f, size, x, y, z, u1, v0, abgr, light);
		mintis$corner(p + 2L * ParticleVertex.STRIDE, q, -1f, 1f, size, x, y, z, u0, v0, abgr, light);
		mintis$corner(p + 3L * ParticleVertex.STRIDE, q, -1f, -1f, size, x, y, z, u0, v1, abgr, light);
		mintis$batched++;
		// outside a layer build (a mod calling in directly) every quad goes out at once, as before
		if (!mintis$inLayer || mintis$batched == BATCH_QUADS) {
			mintis$flush();
		}
	}

	@Unique
	private static void mintis$flush() {
		if (mintis$batched > 0 && mintis$batchWriter != null) {
			net.mintisclient.mintis.client.util.SodiumWriter.push(mintis$batchWriter, mintis$stack, mintis$scratch, mintis$batched * 4, ParticleVertex.FORMAT);
		}
		mintis$batched = 0;
	}

	@Unique
	private static void mintis$corner(long ptr, Quaternionf q, float cx, float cy, float size, float x, float y, float z, float u, float v,
			int abgr, int light) {
		Vector3f p = MINTIS$V.set(cx, cy, 0f).rotate(q).mul(size).add(x, y, z);
		ParticleVertex.put(ptr, p.x, p.y, p.z, u, v, abgr, light);
	}
}
//?} else if >=26.2 {
/*@Mixin(net.minecraft.client.renderer.state.level.QuadParticleRenderState.class)
public abstract class TurboSodiumParticleWriteMixin {

	@Unique
	private static final boolean ON = !"false".equals(System.getProperty("mintis.particleDirectWrite"));
	@Unique
	private static final Quaternionf MINTIS$Q = new Quaternionf();
	@Unique
	private static final Vector3f MINTIS$V = new Vector3f();
	// Quads collected before one push: every push reserves buffer space (16% of the render thread when done per quad).
	@Unique
	private static final int BATCH_QUADS = 512;
	@Unique
	private static long mintis$scratch;
	@Unique
	private static MemoryStack mintis$stack;
	// While a layer is being built: its writer and how many quads wait in the scratch.
	@Unique
	private static Object mintis$batchWriter;
	@Unique
	private static VertexConsumer mintis$batchConsumer;
	@Unique
	private static int mintis$batched;
	@Unique
	private static boolean mintis$inLayer;

	@WrapMethod(method = "buildLayer", require = 0)
	private void mintis$batchLayer(net.minecraft.client.particle.SingleQuadParticle.Layer layer, VertexConsumer consumer, Operation<Void> original) {
		if (!ON || mintis$inLayer || !com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread()) {
			original.call(layer, consumer);
			return;
		}
		mintis$inLayer = true;
		try {
			original.call(layer, consumer);
		} finally {
			mintis$flush();
			mintis$inLayer = false;
			mintis$batchWriter = null;
			mintis$batchConsumer = null;
		}
	}

	@WrapMethod(method = "renderRotatedQuad", require = 0)
	private void mintis$directWrite(VertexConsumer consumer, float x, float y, float z, float qx, float qy, float qz, float qw, float size,
			float u0, float u1, float v0, float v1, int color, int light, Operation<Void> original) {
		// by name: Sodium 0.9.3-beta.5 renamed tryOf/push (sodium$...) and calling the old one crashed every 26.3 player
		Object writer = ON && net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule.turbo
				&& com.mojang.blaze3d.systems.RenderSystem.isOnRenderThread() ? net.mintisclient.mintis.client.util.SodiumWriter.tryOf(consumer) : null;
		if (writer == null) {
			mintis$flush();
			original.call(consumer, x, y, z, qx, qy, qz, qw, size, u0, u1, v0, v1, color, light);
			return;
		}
		if (mintis$scratch == 0L) {
			mintis$scratch = MemoryUtil.nmemAlloc((long) BATCH_QUADS * 4L * ParticleVertex.STRIDE);
			mintis$stack = MemoryStack.create(16 * 1024);
		}
		if (consumer != mintis$batchConsumer) {
			mintis$flush();
			mintis$batchConsumer = consumer;
			mintis$batchWriter = writer;
		}
		Quaternionf q = MINTIS$Q.set(qx, qy, qz, qw);
		int abgr = ColorARGB.toABGR(color);
		long p = mintis$scratch + (long) mintis$batched * 4L * ParticleVertex.STRIDE;
		mintis$corner(p, q, 1f, -1f, size, x, y, z, u1, v1, abgr, light);
		mintis$corner(p + ParticleVertex.STRIDE, q, 1f, 1f, size, x, y, z, u1, v0, abgr, light);
		mintis$corner(p + 2L * ParticleVertex.STRIDE, q, -1f, 1f, size, x, y, z, u0, v0, abgr, light);
		mintis$corner(p + 3L * ParticleVertex.STRIDE, q, -1f, -1f, size, x, y, z, u0, v1, abgr, light);
		mintis$batched++;
		// outside a layer build (a mod calling in directly) every quad goes out at once, as before
		if (!mintis$inLayer || mintis$batched == BATCH_QUADS) {
			mintis$flush();
		}
	}

	@Unique
	private static void mintis$flush() {
		if (mintis$batched > 0 && mintis$batchWriter != null) {
			net.mintisclient.mintis.client.util.SodiumWriter.push(mintis$batchWriter, mintis$stack, mintis$scratch, mintis$batched * 4, ParticleVertex.FORMAT);
		}
		mintis$batched = 0;
	}

	@Unique
	private static void mintis$corner(long ptr, Quaternionf q, float cx, float cy, float size, float x, float y, float z, float u, float v,
			int abgr, int light) {
		Vector3f p = MINTIS$V.set(cx, cy, 0f).rotate(q).mul(size).add(x, y, z);
		ParticleVertex.put(ptr, p.x, p.y, p.z, u, v, abgr, light);
	}
}
*///?} else {
/*@Mixin(targets = "net.minecraft.client.MinecraftClient")
public abstract class TurboSodiumParticleWriteMixin {
	// 26.2+ with Sodium only (MintisMixinPlugin skips it elsewhere).
}
*///?}
