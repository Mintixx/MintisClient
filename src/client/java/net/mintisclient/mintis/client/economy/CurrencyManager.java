package net.mintisclient.mintis.client.economy;

import net.mintisclient.mintis.client.network.StoreClient;

/** Your Mintis Coins balance - kept by the Mintis server; this is the last value it reported (-1 = unknown yet). */
public final class CurrencyManager {

	private CurrencyManager() {
	}

	public static int balance() {
		return StoreClient.balance();
	}
}
