package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.2 && <26.3 {
/*import com.mojang.blaze3d.IndexType;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.textures.GpuSampler;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vulkan.VulkanBindGroupLayout;
import com.mojang.blaze3d.vulkan.VulkanGpuBuffer;
import com.mojang.blaze3d.vulkan.VulkanRenderPass;
import com.mojang.blaze3d.vulkan.VulkanRenderPipeline;
import net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule;
import org.jspecify.annotations.Nullable;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.KHRPushDescriptor;
import org.lwjgl.vulkan.VkCommandBuffer;
import org.lwjgl.vulkan.VkDescriptorBufferInfo;
import org.lwjgl.vulkan.VkWriteDescriptorSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.HashMap;
import java.util.List;
*///?}
//? if >=26.3 {
/*import net.mintisclient.mintis.client.modules.performance.PerformanceBoostModule;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
*///?}

/**
 * Removes redundant per-draw work from 26.2's Vulkan render pass (Sodium doesn't run on Vulkan, so
 * nothing else touches this path).
 *
 * Vanilla re-pushes the pipeline's WHOLE descriptor set - every uniform buffer and sampler, each
 * found by a string HashMap lookup and written into freshly allocated native structs - whenever
 * any single uniform changes. Terrain changes exactly one ("ChunkSection") before every section
 * draw, so a frame pays that full rebuild ~1000+ times. Push descriptors can be updated
 * incrementally (they stay valid until the pipeline layout changes), so while the pipeline is
 * unchanged this pushes only the uniform buffers that actually changed. Pipeline or texture
 * changes still take vanilla's full push. Setting a uniform to the slice it already holds no
 * longer dirties anything, and vertex/index buffer binds identical to the current binding are
 * skipped (bindings survive pipeline switches in Vulkan).
 */
//? if >=26.2 && <26.3 {
/*@Mixin(VulkanRenderPass.class)
public abstract class VulkanDrawStateMixin {

	@Unique
	private static final int MINTIS_MAX_TRACKED = 8;
	@Unique
	private static final int MINTIS_VERTEX_SLOTS = 4;

	@Shadow
	@Final
	private VkCommandBuffer commandBuffer;
	@Shadow
	protected @Nullable VulkanRenderPipeline pipeline;
	@Shadow
	private boolean anyDescriptorDirty;
	@Shadow
	@Final
	protected HashMap<String, GpuBufferSlice> uniforms;
	// What this pass last bound per sampler name (vanilla's map holds a protected record type).
	@Unique
	private final String[] mintis$texNames = new String[6];
	@Unique
	private final Object[] mintis$texViews = new Object[6];
	@Unique
	private final Object[] mintis$texSamplers = new Object[6];
	@Unique
	private int mintis$texNext;

	@Unique
	private boolean mintis$needsFullPush = true;
	@Unique
	private @Nullable VulkanRenderPipeline mintis$pushedPipeline;
	@Unique
	private final String[] mintis$changed = new String[MINTIS_MAX_TRACKED];
	@Unique
	private int mintis$changedCount;
	@Unique
	private final long[] mintis$vertexHandle = {-1L, -1L, -1L, -1L};
	@Unique
	private final long[] mintis$vertexOffset = new long[MINTIS_VERTEX_SLOTS];
	// The last few uniform slices set, by name identity - a cheap "is this the value it already
	// has" check without hashing the name into the uniforms map on every draw.
	@Unique
	private final String[] mintis$recentNames = new String[4];
	@Unique
	private final GpuBufferSlice[] mintis$recentValues = new GpuBufferSlice[4];
	@Unique
	private int mintis$recentNext;
	@Unique
	private long mintis$indexHandle = -1L;
	@Unique
	private @Nullable IndexType mintis$indexType;

	@Inject(method = "setPipeline", at = @At("HEAD"))
	private void mintis$pipelineChanged(com.mojang.blaze3d.pipeline.RenderPipeline renderPipeline, CallbackInfo ci) {
		mintis$needsFullPush = true;
	}

	@Inject(method = "bindTexture", at = @At("HEAD"), cancellable = true)
	private void mintis$textureChanged(String name, @Nullable GpuTextureView view, @Nullable GpuSampler sampler, CallbackInfo ci) {
		// Sodium binds the same block atlas + sampler again for every region and layer; vanilla still marks the whole
		// descriptor set dirty each time, so the partial push never got a chance (0% partial pushes with Sodium).
		// Re-binding exactly what is bound changes nothing - skip it, dirty flag included.
		int slot = -1;
		for (int i = 0; i < mintis$texNames.length; i++) {
			if (mintis$texNames[i] != null && (mintis$texNames[i] == name || mintis$texNames[i].equals(name))) {
				slot = i;
				break;
			}
		}
		if (PerformanceBoostModule.fastDrawPath && view != null && sampler != null && slot >= 0
				&& mintis$texViews[slot] == view && mintis$texSamplers[slot] == sampler) {
			ci.cancel();
			return;
		}
		if (slot < 0) {
			slot = mintis$texNext;
			mintis$texNext = (slot + 1) % mintis$texNames.length;
		}
		mintis$texNames[slot] = name;
		mintis$texViews[slot] = view;
		mintis$texSamplers[slot] = sampler;
		mintis$needsFullPush = true;
	}

	@Inject(method = "setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBuffer;)V", at = @At("HEAD"))
	private void mintis$uniformBufferChanged(String name, GpuBuffer value, CallbackInfo ci) {
		mintis$forgetRecent(name);
		mintis$noteChanged(name);
	}

	@Inject(method = "setUniform(Ljava/lang/String;Lcom/mojang/blaze3d/buffers/GpuBufferSlice;)V", at = @At("HEAD"), cancellable = true)
	private void mintis$uniformSliceChanged(String name, GpuBufferSlice value, CallbackInfo ci) {
		if (!PerformanceBoostModule.fastDrawPath) {
			java.util.Arrays.fill(mintis$recentNames, null); // vanilla writes the map behind the cache's back now
			mintis$noteChanged(name);
			return;
		}
		for (int i = 0; i < mintis$recentNames.length; i++) {
			if (mintis$recentNames[i] == name) {
				GpuBufferSlice current = mintis$recentValues[i];
				if (current.buffer() == value.buffer() && current.offset() == value.offset() && current.length() == value.length()) {
					ci.cancel();
					return;
				}
				mintis$recentValues[i] = value;
				mintis$noteChanged(name);
				return;
			}
		}
		// Another String instance with the same name may be cached - it's about to be overwritten.
		mintis$forgetRecent(name);
		int slot = mintis$recentNext;
		mintis$recentNext = (slot + 1) & 3;
		mintis$recentNames[slot] = name;
		mintis$recentValues[slot] = value;
		mintis$noteChanged(name);
	}

	// The map's value for this name; the recent cache always matches the map while the fast path is on.
	@Unique
	private GpuBufferSlice mintis$currentUniform(String name) {
		for (int i = 0; i < mintis$recentNames.length; i++) {
			if (mintis$recentNames[i] == name) {
				return mintis$recentValues[i];
			}
		}
		return uniforms.get(name);
	}

	@Unique
	private void mintis$forgetRecent(String name) {
		for (int i = 0; i < mintis$recentNames.length; i++) {
			if (mintis$recentNames[i] != null && mintis$recentNames[i].equals(name)) {
				mintis$recentNames[i] = null;
			}
		}
	}

	@Unique
	private void mintis$noteChanged(String name) {
		if (mintis$needsFullPush) {
			return;
		}
		for (int i = 0; i < mintis$changedCount; i++) {
			if (mintis$changed[i] == name || mintis$changed[i].equals(name)) {
				return;
			}
		}
		if (mintis$changedCount == MINTIS_MAX_TRACKED) {
			mintis$needsFullPush = true;
			return;
		}
		mintis$changed[mintis$changedCount++] = name;
	}

	@Inject(method = "pushDescriptors", at = @At("HEAD"), cancellable = true)
	private void mintis$pushChangedOnly(CallbackInfo ci) {
		if (!anyDescriptorDirty || pipeline == null) {
			return;
		}
		if (!PerformanceBoostModule.fastDrawPath || mintis$needsFullPush || pipeline != mintis$pushedPipeline
				|| mintis$changedCount == 0 || VulkanRenderPass.VALIDATION || !mintis$pushPartial()) {
			// Vanilla's full push runs next; it re-establishes every binding for this pipeline.
			if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
				net.mintisclient.mintis.client.devtools.RenderProfiler.fullPushes++;
			}
			mintis$pushedPipeline = pipeline;
			mintis$needsFullPush = !PerformanceBoostModule.fastDrawPath;
			mintis$changedCount = 0;
			return;
		}
		anyDescriptorDirty = false;
		mintis$changedCount = 0;
		if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
			net.mintisclient.mintis.client.devtools.RenderProfiler.partialPushes++;
		}
		ci.cancel();
	}

	// Pushes just the changed uniform buffers. False (nothing pushed) when any of them isn't a plain uniform buffer.
	@Unique
	private boolean mintis$pushPartial() {
		List<VulkanBindGroupLayout.Entry> entries = pipeline.layout().entries();
		try (MemoryStack stack = MemoryStack.stackPush()) {
			VkWriteDescriptorSet.Buffer writes = VkWriteDescriptorSet.calloc(mintis$changedCount, stack);
			int count = 0;
			for (int c = 0; c < mintis$changedCount; c++) {
				String name = mintis$changed[c];
				int binding = -1;
				for (int i = 0; i < entries.size(); i++) {
					String entryName = entries.get(i).name();
					if (entryName == name || entryName.equals(name)) { // mostly the same interned constant: skip the char compare
						binding = i;
						break;
					}
				}
				if (binding < 0) {
					continue; // not used by this pipeline
				}
				if (entries.get(binding).type() != VulkanBindGroupLayout.VulkanBindGroupEntryType.UNIFORM_BUFFER) {
					return false;
				}
				GpuBufferSlice slice = mintis$currentUniform(name);
				if (slice == null) {
					return false; // let vanilla report the missing uniform
				}
				VkDescriptorBufferInfo.Buffer bufferInfo = VkDescriptorBufferInfo.calloc(1, stack);
				bufferInfo.buffer(((VulkanGpuBuffer) slice.buffer()).vkBuffer());
				bufferInfo.offset(slice.offset());
				bufferInfo.range(slice.length());
				VkWriteDescriptorSet write = writes.get(count++).sType$Default();
				write.dstBinding(binding);
				write.dstArrayElement(0);
				write.descriptorCount(1);
				write.descriptorType(6); // VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER, as vanilla
				write.pBufferInfo(bufferInfo);
			}
			if (count > 0) {
				writes.limit(count);
				KHRPushDescriptor.vkCmdPushDescriptorSetKHR(commandBuffer, 0, pipeline.pipelineLayout(), 0, writes);
			}
			return true;
		}
	}

	@Inject(method = "setVertexBuffer", at = @At("HEAD"), cancellable = true)
	private void mintis$skipSameVertexBuffer(int slot, @Nullable GpuBufferSlice vertexBuffer, CallbackInfo ci) {
		if (slot < 0 || slot >= MINTIS_VERTEX_SLOTS) {
			return;
		}
		long handle = vertexBuffer != null ? ((VulkanGpuBuffer) vertexBuffer.buffer()).vkBuffer() : 0L;
		long offset = vertexBuffer != null ? vertexBuffer.offset() : 0L;
		if (PerformanceBoostModule.fastDrawPath && mintis$vertexHandle[slot] == handle && mintis$vertexOffset[slot] == offset) {
			if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
				net.mintisclient.mintis.client.devtools.RenderProfiler.skippedBinds++;
			}
			ci.cancel();
			return;
		}
		if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
			net.mintisclient.mintis.client.devtools.RenderProfiler.binds++;
		}
		mintis$vertexHandle[slot] = handle;
		mintis$vertexOffset[slot] = offset;
	}

	@Inject(method = "setIndexBuffer", at = @At("HEAD"), cancellable = true)
	private void mintis$skipSameIndexBuffer(GpuBuffer indexBuffer, IndexType indexType, CallbackInfo ci) {
		long handle = ((VulkanGpuBuffer) indexBuffer).vkBuffer();
		if (PerformanceBoostModule.fastDrawPath && mintis$indexHandle == handle && mintis$indexType == indexType) {
			if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
				net.mintisclient.mintis.client.devtools.RenderProfiler.skippedBinds++;
			}
			ci.cancel();
			return;
		}
		if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
			net.mintisclient.mintis.client.devtools.RenderProfiler.binds++;
		}
		mintis$indexHandle = handle;
		mintis$indexType = indexType;
	}
}
*///?} else if >=26.3 {
/*@Mixin(com.mojang.renderpearl.backend.vulkan.VulkanRenderPass.class)
public abstract class VulkanDrawStateMixin {

	// 26.3 port: uniforms are an index-based list now (no more name lookups), but a change to any
	// single uniform still re-pushes the whole descriptor set before the next draw. Same idea as the
	// 26.2 version: track which uniform slots changed and push only those uniform buffers.

	@Unique
	private static final int MINTIS_MAX_TRACKED = 8;
	@Unique
	private static final int MINTIS_VERTEX_SLOTS = 4;

	@Shadow
	@Final
	private org.lwjgl.vulkan.VkCommandBuffer commandBuffer;
	@Shadow
	protected com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline pipeline;
	@Shadow
	private boolean anyDescriptorDirty;
	@Shadow
	@Final
	protected it.unimi.dsi.fastutil.objects.ReferenceList<Object> uniforms;

	@Unique
	private boolean mintis$needsFullPush = true;
	@Unique
	private com.mojang.renderpearl.backend.vulkan.VulkanRenderPipeline mintis$pushedPipeline;
	@Unique
	private final int[] mintis$changed = new int[MINTIS_MAX_TRACKED];
	@Unique
	private int mintis$changedCount;
	@Unique
	private final long[] mintis$vertexHandle = {-1L, -1L, -1L, -1L};
	@Unique
	private final long[] mintis$vertexOffset = new long[MINTIS_VERTEX_SLOTS];
	@Unique
	private long mintis$indexHandle = -1L;
	@Unique
	private Object mintis$indexType;

	@Inject(method = "setPipeline", at = @At("HEAD"))
	private void mintis$pipelineChanged(com.mojang.renderpearl.backend.api.BackendRenderPipeline renderPipeline, CallbackInfo ci) {
		mintis$needsFullPush = true;
	}

	@Inject(method = "setUniform(ILjava/lang/Object;)V", at = @At("HEAD"), cancellable = true)
	private void mintis$uniformChanged(int index, Object value, CallbackInfo ci) {
		Object current = index >= 0 && index < uniforms.size() ? uniforms.get(index) : null;
		if (PerformanceBoostModule.fastDrawPath && current != null && mintis$same(current, value)) {
			ci.cancel();
			return;
		}
		if (!(value instanceof com.mojang.renderpearl.api.buffers.GpuBufferSlice)) {
			mintis$needsFullPush = true; // textures/samplers/texel buffers: let vanilla push everything
			return;
		}
		mintis$noteChanged(index);
	}

	@Unique
	private static boolean mintis$same(Object current, Object value) {
		if (current == value) {
			return true;
		}
		return current instanceof com.mojang.renderpearl.api.buffers.GpuBufferSlice a
				&& value instanceof com.mojang.renderpearl.api.buffers.GpuBufferSlice b
				&& a.buffer() == b.buffer() && a.offset() == b.offset() && a.length() == b.length();
	}

	@Unique
	private void mintis$noteChanged(int index) {
		if (mintis$needsFullPush) {
			return;
		}
		for (int i = 0; i < mintis$changedCount; i++) {
			if (mintis$changed[i] == index) {
				return;
			}
		}
		if (mintis$changedCount == MINTIS_MAX_TRACKED) {
			mintis$needsFullPush = true;
			return;
		}
		mintis$changed[mintis$changedCount++] = index;
	}

	@Inject(method = "pushDescriptors", at = @At("HEAD"), cancellable = true)
	private void mintis$pushChangedOnly(CallbackInfo ci) {
		if (!anyDescriptorDirty || pipeline == null) {
			return;
		}
		if (!PerformanceBoostModule.fastDrawPath || mintis$needsFullPush || pipeline != mintis$pushedPipeline
				|| mintis$changedCount == 0 || !mintis$pushPartial()) {
			// Vanilla's full push runs next; it re-establishes every binding for this pipeline.
			if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
				net.mintisclient.mintis.client.devtools.RenderProfiler.fullPushes++;
			}
			mintis$pushedPipeline = pipeline;
			mintis$needsFullPush = !PerformanceBoostModule.fastDrawPath;
			mintis$changedCount = 0;
			return;
		}
		anyDescriptorDirty = false;
		mintis$changedCount = 0;
		if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
			net.mintisclient.mintis.client.devtools.RenderProfiler.partialPushes++;
		}
		ci.cancel();
	}

	// Pushes just the changed uniform buffers. False (nothing pushed) when any of them isn't a plain uniform buffer.
	@Unique
	private boolean mintis$pushPartial() {
		var descriptions = pipeline.uniforms();
		try (org.lwjgl.system.MemoryStack stack = org.lwjgl.system.MemoryStack.stackPush()) {
			org.lwjgl.vulkan.VkWriteDescriptorSet.Buffer writes = org.lwjgl.vulkan.VkWriteDescriptorSet.calloc(mintis$changedCount, stack);
			int count = 0;
			for (int c = 0; c < mintis$changedCount; c++) {
				int binding = mintis$changed[c];
				if (binding < 0 || binding >= descriptions.size()) {
					continue;
				}
				if (descriptions.get(binding).type() != com.mojang.renderpearl.api.pipeline.UniformType.UNIFORM_BUFFER) {
					return false;
				}
				if (!(uniforms.get(binding) instanceof com.mojang.renderpearl.api.buffers.GpuBufferSlice slice)) {
					return false; // let vanilla report the missing uniform
				}
				org.lwjgl.vulkan.VkDescriptorBufferInfo.Buffer bufferInfo = org.lwjgl.vulkan.VkDescriptorBufferInfo.calloc(1, stack);
				bufferInfo.buffer(((com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer) slice.buffer()).vkBuffer());
				bufferInfo.offset(slice.offset());
				bufferInfo.range(slice.length());
				org.lwjgl.vulkan.VkWriteDescriptorSet write = writes.get(count++).sType$Default();
				write.dstBinding(binding);
				write.dstArrayElement(0);
				write.descriptorCount(1);
				write.descriptorType(6); // VK_DESCRIPTOR_TYPE_UNIFORM_BUFFER, as vanilla
				write.pBufferInfo(bufferInfo);
			}
			if (count > 0) {
				writes.limit(count);
				org.lwjgl.vulkan.KHRPushDescriptor.vkCmdPushDescriptorSetKHR(commandBuffer, 0, pipeline.pipelineLayout(), 0, writes);
			}
			return true;
		}
	}

	@Inject(method = {"drawIndexed", "multiDrawIndexed", "draw", "multiDraw"}, at = @At("HEAD"))
	private void mintis$countDraw(CallbackInfo ci) {
		if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
			net.mintisclient.mintis.client.devtools.RenderProfiler.drawCalls++;
		}
	}

	@Inject(method = "setVertexBuffer", at = @At("HEAD"), cancellable = true)
	private void mintis$skipSameVertexBuffer(int slot, com.mojang.renderpearl.api.buffers.GpuBufferSlice vertexBuffer, CallbackInfo ci) {
		if (slot < 0 || slot >= MINTIS_VERTEX_SLOTS) {
			return;
		}
		long handle = vertexBuffer != null ? ((com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer) vertexBuffer.buffer()).vkBuffer() : 0L;
		long offset = vertexBuffer != null ? vertexBuffer.offset() : 0L;
		if (PerformanceBoostModule.fastDrawPath && mintis$vertexHandle[slot] == handle && mintis$vertexOffset[slot] == offset) {
			if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
				net.mintisclient.mintis.client.devtools.RenderProfiler.skippedBinds++;
			}
			ci.cancel();
			return;
		}
		if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
			net.mintisclient.mintis.client.devtools.RenderProfiler.binds++;
		}
		mintis$vertexHandle[slot] = handle;
		mintis$vertexOffset[slot] = offset;
	}

	@Inject(method = "setIndexBuffer", at = @At("HEAD"), cancellable = true)
	private void mintis$skipSameIndexBuffer(com.mojang.renderpearl.api.buffers.GpuBuffer indexBuffer,
			com.mojang.renderpearl.api.pipeline.IndexType indexType, CallbackInfo ci) {
		long handle = ((com.mojang.renderpearl.backend.vulkan.VulkanGpuBuffer) indexBuffer).vkBuffer();
		if (PerformanceBoostModule.fastDrawPath && mintis$indexHandle == handle && mintis$indexType == indexType) {
			if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
				net.mintisclient.mintis.client.devtools.RenderProfiler.skippedBinds++;
			}
			ci.cancel();
			return;
		}
		if (net.mintisclient.mintis.client.devtools.RenderProfiler.ENABLED) {
			net.mintisclient.mintis.client.devtools.RenderProfiler.binds++;
		}
		mintis$indexHandle = handle;
		mintis$indexType = indexType;
	}
}
*///?} else {
@Mixin(targets = "net.minecraft.client.renderer.chunk.ChunkSectionsToRender")
public abstract class VulkanDrawStateMixin {
}
//?}
