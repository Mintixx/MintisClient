package net.mintisclient.mintis.dev.tweaks;

/** Item Physics: what a dropped item's render state carries on top of vanilla's (added by ItemPhysicsStateMixin). */
public interface ItemPhysicsState {

	boolean mintis$grounded();

	void mintis$setGrounded(boolean grounded);
}
