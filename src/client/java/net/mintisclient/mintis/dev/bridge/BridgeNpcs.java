package net.mintisclient.mintis.dev.bridge;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import net.minecraft.client.MinecraftClient;
import net.mintisclient.mintis.client.network.MintisUserRegistry;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * The server's NPCs in Mintis cosmetics (Mintis Bridge "npc_cosmetics"): the plugin names each NPC by its entity id (the
 * NPC plugins make up their UUIDs), so the entity is looked up here and its look handed to {@link MintisUserRegistry}
 * under that entity's UUID - from there cloak, wings, aura and bodywear render like on any Mintis player.
 */
final class BridgeNpcs {

	private record Look(int entity, UUID uuid, MintisUserRegistry.Entry entry, String pet) {
	}

	private static volatile List<Look> looks = List.of();
	private static int ticks;

	private BridgeNpcs() {
	}

	static void set(JsonObject m) {
		List<Look> out = new ArrayList<>();
		for (JsonElement e : MintisBridgeClient.arr(m, "npcs")) {
			JsonObject o = e.getAsJsonObject();
			UUID uuid = null;
			try {
				String u = MintisBridgeClient.str(o, "uuid", null);
				uuid = u == null ? null : UUID.fromString(u.length() == 32
						? u.replaceFirst("(\\w{8})(\\w{4})(\\w{4})(\\w{4})(\\w{12})", "$1-$2-$3-$4-$5") : u);
			} catch (IllegalArgumentException ignored) {
				// by entity id only
			}
			int entity = o.has("entity") ? o.get("entity").getAsInt() : -1;
			out.add(new Look(entity, uuid, new MintisUserRegistry.Entry("npc", MintisBridgeClient.str(o, "cape", null), MintisBridgeClient.str(o, "wings", null),
					MintisBridgeClient.str(o, "aura", null), false, null, MintisBridgeClient.str(o, "wear", null), false), MintisBridgeClient.str(o, "pet", null)));
		}
		looks = List.copyOf(out);
		ticks = 19; // resolve on the next tick
	}

	/** Once a second: entity ids -> UUIDs (NPCs come into range, respawn). */
	static void tick(MinecraftClient client) {
		if (++ticks % 20 != 0) {
			return;
		}
		List<Look> list = looks;
		if (list.isEmpty()) {
			return;
		}
		Map<UUID, MintisUserRegistry.Entry> map = new HashMap<>();
		Map<String, String> pets = new HashMap<>();
		for (Look l : list) {
			UUID uuid = l.uuid();
			if (l.entity() >= 0) {
				//? if <26.1 {
				var entity = client.world == null ? null : client.world.getEntityById(l.entity());
				if (entity != null) {
					uuid = entity.getUuid();
				}
				//?} else {
				/*var entity = client.level == null ? null : client.level.getEntity(l.entity());
				if (entity != null) {
					uuid = entity.getUUID();
				}
				*///?}
			}
			if (uuid != null) {
				map.put(uuid, l.entry());
				if (l.pet() != null) {
					pets.put(uuid.toString(), l.pet());
				}
			}
		}
		MintisUserRegistry.putNpcs(map);
		net.mintisclient.mintis.dev.pets.PetsModule.setNpcPets(pets);
	}

	static void reset() {
		looks = List.of();
		MintisUserRegistry.putNpcs(null);
		net.mintisclient.mintis.dev.pets.PetsModule.setNpcPets(null);
	}
}
