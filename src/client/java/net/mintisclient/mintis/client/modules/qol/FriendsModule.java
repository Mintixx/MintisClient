package net.mintisclient.mintis.client.modules.qol;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.mintisclient.mintis.client.gui.FriendsScreen;
import net.mintisclient.mintis.client.keybind.KeybindConfig;
import net.mintisclient.mintis.client.keybind.MintisKeybinds;
import net.mintisclient.mintis.client.network.SocialClient;
import net.mintisclient.mintis.client.social.NotificationOverlay;
import net.mintisclient.mintis.client.social.SocialSettings;
import net.mintisclient.mintis.client.util.ClientCompat;
import net.mintisclient.mintis.module.AbstractModule;
import net.mintisclient.mintis.module.ConfigField;
import net.mintisclient.mintis.module.Configurable;
import net.mintisclient.mintis.module.ModuleCategory;
import net.mintisclient.mintis.module.SafetyTag;

import java.util.List;

/**
 * Friends &amp; messaging in game: the Friends key (default O) opens the friends menu - or, while a
 * popup is showing, whatever that popup is about - and this reports where you're playing to your
 * friends (unless you chose "appear offline", which the server enforces). Needs Mintis Network.
 */
public final class FriendsModule extends AbstractModule implements Configurable {

	public static final KeyBinding OPEN_FRIENDS = KeyBindingHelper.registerKeyBinding(new KeyBinding(
			"key.mintis-client.open_friends", InputUtil.Type.KEYSYM, net.mintisclient.mintis.client.util.Keys.O, MintisKeybinds.CATEGORY));

	private int tickCounter;

	public FriendsModule() {
		super("friends", "Friends",
				"Friends list, messages and popups. Press O to open it; see where friends are playing.",
				ModuleCategory.QOL, SafetyTag.ALWAYS_SAFE, true);
		ClientTickEvents.END_CLIENT_TICK.register(this::onTick);
	}

	private void onTick(MinecraftClient client) {
		if (++tickCounter % 20 == 0) {
			reportPresence(client);
			NotificationOverlay.setHintKey(OPEN_FRIENDS.isUnbound() ? null : OPEN_FRIENDS.getBoundKeyLocalizedText().getString());
		}
		while (OPEN_FRIENDS.wasPressed()) {
			if (!isEnabled()) {
				continue;
			}
			if (ClientCompat.currentScreen() == null) {
				NotificationOverlay.Toast newest = NotificationOverlay.newest();
				if (newest != null) {
					NotificationOverlay.open(newest);
				} else {
					FriendsScreen.open();
				}
			}
		}
	}

	private static void reportPresence(MinecraftClient client) {
		if (client.world == null || client.player == null) {
			SocialClient.reportPresence("menu", null);
		} else if (ClientCompat.isSingleplayer()) {
			SocialClient.reportPresence("singleplayer", ClientCompat.singleplayerWorldName());
		} else if (ClientCompat.isRealm()) {
			SocialClient.reportPresence("realm", ClientCompat.currentServerName());
		} else {
			SocialClient.reportPresence("server", ClientCompat.currentServerAddress());
		}
	}

	@Override
	public List<ConfigField> configFields() {
		return List.of(
				new ConfigField.ActionButtonField("Open Friends...", FriendsScreen::open),
				KeybindConfig.field("Open Friends Key", OPEN_FRIENDS),
				new ConfigField.ToggleField("Do Not Disturb (no popups)", SocialSettings::doNotDisturb, SocialSettings::setDoNotDisturb));
	}
}
