package net.mintisclient.mintis.client.store;

import net.mintisclient.mintis.client.network.StoreClient;

/** Which store items you own - the server's record (see {@link StoreClient}). */
public final class StoreOwnership {

	private StoreOwnership() {
	}

	public static boolean owns(String itemId) {
		return StoreClient.owns(itemId);
	}
}
