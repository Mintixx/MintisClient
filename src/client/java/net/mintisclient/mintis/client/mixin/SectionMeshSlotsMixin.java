package net.mintisclient.mintis.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
//? if >=26.1 {
/*import net.minecraft.client.renderer.chunk.CompiledSectionMesh;
import net.mintisclient.mintis.client.util.AllocationSlots;
import org.spongepowered.asm.mixin.Unique;
*///?}

/**
 * Lets a compiled chunk section mesh hold its own terrain buffer allocations (26.x): one slot per
 * uber buffer that holds it - three block layers times vertex + index buffer. See
 * {@link net.mintisclient.mintis.client.util.SlotMirrorMap}. Plain fields rather than arrays, so the
 * lookup touches nothing but the mesh object the renderer just read anyway.
 */
//? if >=26.1 {
/*@Mixin(CompiledSectionMesh.class)
public abstract class SectionMeshSlotsMixin implements AllocationSlots {

	@Unique
	private Object mintis$owner0, mintis$owner1, mintis$owner2, mintis$owner3, mintis$owner4, mintis$owner5;
	@Unique
	private Object mintis$value0, mintis$value1, mintis$value2, mintis$value3, mintis$value4, mintis$value5;
	// Set once more owners than slots ever held this mesh; from then on the maps answer.
	@Unique
	private boolean mintis$overflow;

	@Override
	public Object mintis$slotGet(Object owner) {
		if (mintis$overflow) {
			return UNKNOWN;
		}
		if (mintis$owner0 == owner) {
			return mintis$value0;
		}
		if (mintis$owner1 == owner) {
			return mintis$value1;
		}
		if (mintis$owner2 == owner) {
			return mintis$value2;
		}
		if (mintis$owner3 == owner) {
			return mintis$value3;
		}
		if (mintis$owner4 == owner) {
			return mintis$value4;
		}
		if (mintis$owner5 == owner) {
			return mintis$value5;
		}
		return null; // every put for this key went through a slot, so the map has nothing either
	}

	@Override
	public void mintis$slotPut(Object owner, Object value) {
		if (mintis$overflow) {
			return;
		}
		// Existing slot for this owner first - claiming a freed earlier slot instead would leave a
		// stale duplicate behind.
		if (mintis$owner0 == owner) {
			mintis$value0 = value;
		} else if (mintis$owner1 == owner) {
			mintis$value1 = value;
		} else if (mintis$owner2 == owner) {
			mintis$value2 = value;
		} else if (mintis$owner3 == owner) {
			mintis$value3 = value;
		} else if (mintis$owner4 == owner) {
			mintis$value4 = value;
		} else if (mintis$owner5 == owner) {
			mintis$value5 = value;
		} else if (mintis$owner0 == null) {
			mintis$owner0 = owner;
			mintis$value0 = value;
		} else if (mintis$owner1 == null) {
			mintis$owner1 = owner;
			mintis$value1 = value;
		} else if (mintis$owner2 == null) {
			mintis$owner2 = owner;
			mintis$value2 = value;
		} else if (mintis$owner3 == null) {
			mintis$owner3 = owner;
			mintis$value3 = value;
		} else if (mintis$owner4 == null) {
			mintis$owner4 = owner;
			mintis$value4 = value;
		} else if (mintis$owner5 == null) {
			mintis$owner5 = owner;
			mintis$value5 = value;
		} else {
			mintis$overflow = true;
		}
	}

	@Override
	public void mintis$slotRemove(Object owner) {
		if (mintis$owner0 == owner) {
			mintis$owner0 = null;
			mintis$value0 = null;
		} else if (mintis$owner1 == owner) {
			mintis$owner1 = null;
			mintis$value1 = null;
		} else if (mintis$owner2 == owner) {
			mintis$owner2 = null;
			mintis$value2 = null;
		} else if (mintis$owner3 == owner) {
			mintis$owner3 = null;
			mintis$value3 = null;
		} else if (mintis$owner4 == owner) {
			mintis$owner4 = null;
			mintis$value4 = null;
		} else if (mintis$owner5 == owner) {
			mintis$owner5 = null;
			mintis$value5 = null;
		}
	}
}
*///?} else {
@Mixin(net.minecraft.client.render.WorldRenderer.class)
public abstract class SectionMeshSlotsMixin {
}
//?}
