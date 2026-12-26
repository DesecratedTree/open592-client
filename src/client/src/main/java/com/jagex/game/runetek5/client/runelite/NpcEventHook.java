package com.jagex.game.runetek5.client.runelite;

import com.GameClient;
import com.jagex.game.runetek5.entity.NPCEntity;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;

/**
 * NPC events from the client's NPC update loop.
 *
 * <p>592 creates an {@code NPCEntity} in the update loop when the server
 * announces an index the client has not seen, and clears the slot when the
 * update loop drops it. Both call sites hand the entity here, and this class
 * turns it into the {@link GameClient.NpcInfo} payload the ported plugins
 * already subscribe to.
 */
public final class NpcEventHook {

	private NpcEventHook() {
	}

	/**
	 * Builds the payload the ported plugins read from a 592 NPC entity. Null-safe
	 * on both the entity and its composition, because the update loop can clear
	 * an NPC before its type has been resolved.
	 */
	static GameClient.NpcInfo info(NPCEntity npc, int index) {
		if (npc == null) {
			return null;
		}
		int id = npc.npcType == null ? -1 : npc.npcType.id;
		String name = npc.npcType == null || npc.npcType.aString70 == null ? "" : npc.npcType.aString70;
		int size = npc.npcType == null ? 1 : npc.npcType.anInt7201;
		// opcode 95 of the NPC config: the level the client itself prints after
		// the name. -1 when the type has none, which the plugins read as "no level".
		int combatLevel = npc.npcType == null ? -1 : npc.npcType.lb;
		// The height the client itself places this NPC's overhead text and health
		// bar at: its model's own height, or the NPC config's icon height when it
		// sets one, and the client's default while the model has not been built.
		// It reads the type, so an NPC whose type has not been resolved yet gets
		// no height rather than throwing.
		int height = npc.npcType == null ? 0 : npc.getOverheadHeight();
		// Path entries are scene tile numbers. Projection and WorldPoint.fromLocal
		// require 1/128-tile local units; the entity position also follows movement
		// between tile centres, while the path head is its true tile.
		int trueLocalX = (npc.movementBaseX[0] << 7) + (Math.max(1, size) << 6);
		int trueLocalY = (npc.movementBaseY[0] << 7) + (Math.max(1, size) << 6);
		return new GameClient.NpcInfo(
			index,
			id,
			name,
			npc.anInt6893,
			npc.anInt6892,
			trueLocalX,
			trueLocalY,
			npc.aByte82,
			height,
			size,
			combatLevel,
			false,
			false);
	}

	/** Posts {@link NpcSpawned} for an entity the update loop just created. */
	public static void postSpawned(NPCEntity npc, int index) {
		postSpawned(info(npc, index));
	}

	/** Posts {@link NpcDespawned} for an entity the client just dropped. */
	public static void postDespawned(NPCEntity npc, int index) {
		postDespawned(info(npc, index));
	}

	/** Posts {@link NpcSpawned}. */
	public static void postSpawned(GameClient.NpcInfo npc) {
		if (!RuneLiteEvents.isActive() || npc == null) {
			return;
		}
		net.runelite.client.game.GameEventBridgeHooks.markDirectNpcHooks();
		RuneLiteEvents.post(new NpcSpawned(npc));
	}

	/** Posts {@link NpcDespawned}. */
	public static void postDespawned(GameClient.NpcInfo npc) {
		if (!RuneLiteEvents.isActive() || npc == null) {
			return;
		}
		net.runelite.client.game.GameEventBridgeHooks.markDirectNpcHooks();
		RuneLiteEvents.post(new NpcDespawned(npc));
	}
}
