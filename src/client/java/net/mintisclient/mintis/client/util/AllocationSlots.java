package net.mintisclient.mintis.client.util;

/**
 * A key object that carries its own values for a handful of maps (see {@link SlotMirrorMap}):
 * terrain section meshes remember their GPU buffer allocations themselves, so the per-section,
 * per-frame lookup never has to hash into a map holding thousands of meshes.
 */
public interface AllocationSlots {

	/** Returned by {@link #mintis$slotGet} when this key's slots can't answer for {@code owner}. */
	Object UNKNOWN = new Object();

	/** The value stored for {@code owner}, null if none, or {@link #UNKNOWN} if the slots overflowed. */
	Object mintis$slotGet(Object owner);

	void mintis$slotPut(Object owner, Object value);

	void mintis$slotRemove(Object owner);
}
