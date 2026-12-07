package net.mintisclient.mintis.client.modules.utility;

import net.mintisclient.mintis.client.namestyle.NameStyles;
import net.mintisclient.mintis.client.network.MintisServerClient;
import net.mintisclient.mintis.module.AbstractModule;
import net.mintisclient.mintis.module.ConfigField;
import net.mintisclient.mintis.module.Configurable;
import net.mintisclient.mintis.module.ModuleCategory;
import net.mintisclient.mintis.module.SafetyTag;

import java.util.List;

/**
 * Connects to whichever Mintis Client server is configured in {@code
 * network.json} (see {@code MintisNetworkConfig}, server/README.md) - Mintis
 * Client's own official server by default - so this client can see the
 * "which client is this player using" badge and equipped cape on *other*
 * online Mintis Client users, not just itself - Store capes by catalog id, and
 * (with "Share Custom Cloak" on) your own imported cape, uploaded once to that
 * server. On by default; still a genuine no-op if {@code network.json} is
 * hand-edited to blank out {@code serverUrl}.
 */
public final class MintisNetworkModule extends AbstractModule implements Configurable {

	public MintisNetworkModule() {
		super("mintis-network", "Mintis Network",
				"See other online Mintis Client users' badge and cloak, and share yours (including your own custom cloak) with them.",
				ModuleCategory.COSMETICS, SafetyTag.COSMETIC_ONLY, true);
	}

	@Override
	public void onEnable() {
		MintisServerClient.start();
	}

	@Override
	public void onDisable() {
		MintisServerClient.stop();
	}

	@Override
	public List<ConfigField> configFields() {
		List<ConfigField> fields = new java.util.ArrayList<>(baseFields());
		if (net.mintisclient.mintis.client.network.OgBadgeSetting.eligible()) {
			// One of the first players (server-decided): opt-in OG badge instead of the normal one.
			fields.add(1, new ConfigField.ChoiceField("Badge", List.of("Normal", "OG"),
					() -> net.mintisclient.mintis.client.network.OgBadgeSetting.use() ? "OG" : "Normal",
					v -> net.mintisclient.mintis.client.network.OgBadgeSetting.setUse("OG".equals(v))));
		}
		return fields;
	}

	/** The badge choice lives in og-badge.json (shared with the launcher) - a profile copy would undo a launcher switch. */
	@Override
	public boolean persistField(String label) {
		return !"Badge".equals(label);
	}

		private List<ConfigField> baseFields() {
		return List.of(new ConfigField.ToggleField("Share Custom Cloak",
				() -> MintisServerClient.shareCustomCapes, v -> MintisServerClient.shareCustomCapes = v),
				new ConfigField.ToggleField("Show the + of Mintis+ on my badge",
						net.mintisclient.mintis.client.network.PlusBadgeSetting::show, net.mintisclient.mintis.client.network.PlusBadgeSetting::set),
				// What you see of other Mintis+ players' name styles (your own is set up in the Locker).
				new ConfigField.ToggleField("Others' Name Styles", () -> NameStyles.viewer().others(), v -> {
					var c = NameStyles.viewer();
					NameStyles.setViewer(new NameStyles.Viewer(v, c.chat(), c.tab(), c.nameTags(), c.animate()));
				}),
				new ConfigField.ToggleField("Name Styles in Chat", () -> NameStyles.viewer().chat(), v -> {
					var c = NameStyles.viewer();
					NameStyles.setViewer(new NameStyles.Viewer(c.others(), v, c.tab(), c.nameTags(), c.animate()));
				}),
				new ConfigField.ToggleField("Name Styles in Tab List", () -> NameStyles.viewer().tab(), v -> {
					var c = NameStyles.viewer();
					NameStyles.setViewer(new NameStyles.Viewer(c.others(), c.chat(), v, c.nameTags(), c.animate()));
				}),
				new ConfigField.ToggleField("Name Styles Above Heads", () -> NameStyles.viewer().nameTags(), v -> {
					var c = NameStyles.viewer();
					NameStyles.setViewer(new NameStyles.Viewer(c.others(), c.chat(), c.tab(), v, c.animate()));
				}),
				new ConfigField.ToggleField("Animate Others' Names", () -> NameStyles.viewer().animate(), v -> {
					var c = NameStyles.viewer();
					NameStyles.setViewer(new NameStyles.Viewer(c.others(), c.chat(), c.tab(), c.nameTags(), v));
				}));
	}
}
