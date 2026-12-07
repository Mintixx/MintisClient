package net.mintisclient.mintis.client.network;

import net.mintisclient.mintis.config.ConfigManager;

/**
 * Which server this client talks to for cross-player badge/cape sync. Empty by
 * default ({@link #DEFAULT_SERVER_URL}): the online features stay off until you
 * run your own server and put its URL here - set by hand-editing {@code network.json} (design
 * spec section 8's convention, same as {@code cosmetics-cape.json} etc.) for
 * anyone who wants to point at a different/self-hosted one instead (see
 * server/README.md).
 */
public record MintisNetworkConfig(String serverUrl) {

	private static final String MODULE_ID = "network";
	public static final String DEFAULT_SERVER_URL = "";
	/** Where the official server used to live - a {@code network.json} still naming it follows the move. */
	private static final java.util.Set<String> LEGACY_SERVER_URLS = java.util.Set.of();

	public static MintisNetworkConfig load() {
		MintisNetworkConfig config = ConfigManager.load(MODULE_ID, MintisNetworkConfig.class, new MintisNetworkConfig(DEFAULT_SERVER_URL));
		if (config.isConfigured() && LEGACY_SERVER_URLS.contains(config.normalizedUrl())) {
			return new MintisNetworkConfig(DEFAULT_SERVER_URL);
		}
		return config;
	}

	/** Null/blank (e.g. a hand-edited {@code network.json} with an empty {@code serverUrl}) opts out entirely - the network module simply stays idle. */
	public boolean isConfigured() {
		return serverUrl != null && !serverUrl.isBlank();
	}

	public String normalizedUrl() {
		String trimmed = serverUrl.trim();
		return trimmed.endsWith("/") ? trimmed.substring(0, trimmed.length() - 1) : trimmed;
	}
}
