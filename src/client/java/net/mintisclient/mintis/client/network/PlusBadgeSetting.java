package net.mintisclient.mintis.client.network;

import net.mintisclient.mintis.config.ConfigManager;

/**
 * Whether the + of Mintis+ shows on your badge for other players. On by default; the launcher (Mods tab) and the game
 * (Mintis Network settings) share it through {@code ~/.mintis-client/config/plus-badge.json}.
 */
public final class PlusBadgeSetting {

	private record Data(boolean show) {
	}

	private PlusBadgeSetting() {
	}

	public static boolean show() {
		return ConfigManager.load("plus-badge", Data.class, new Data(true)).show();
	}

	public static void set(boolean show) {
		ConfigManager.save("plus-badge", new Data(show));
	}
}
