package net.mintisclient.mintis.client.util;

/** Mintis Turbo: an entity's last name tag (TurboEntityNameMemoMixin adds it to Entity, TurboEntityNameTagMixin uses it). */
public interface StableName {

	Object mintis$lastName();

	void mintis$lastName(Object name);
}
