package com.jagex.game.runetek5.client.runelite;

import com.GameClient;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.ItemQuantityChanged;
import net.runelite.api.events.ItemSpawned;

/**
 * Ground item events from the client's tile item stack call sites.
 *
 * <p>The ported plugins key ground items by a {@code plane:localX:localY} tile
 * string and carry a {@link GameClient.GroundItemInfo}; both are preserved here
 * so the payload shapes stay exactly what the plugins read today.
 */
public final class GroundItemEventHook {

	private GroundItemEventHook() {
	}

	/** Posts {@link ItemSpawned} for an item that just appeared on a tile. */
	public static void postSpawned(GameClient.GroundItemInfo item) {
		if (!RuneLiteEvents.isActive() || item == null) {
			return;
		}
		RuneLiteEvents.post(new ItemSpawned(tileKey(item), item));
	}

	/** Posts {@link ItemDespawned} for an item that just left a tile. */
	public static void postDespawned(GameClient.GroundItemInfo item) {
		if (!RuneLiteEvents.isActive() || item == null) {
			return;
		}
		RuneLiteEvents.post(new ItemDespawned(tileKey(item), item));
	}

	/** Posts {@link ItemQuantityChanged} for an item whose stack was rewritten. */
	public static void postQuantityChanged(GameClient.GroundItemInfo item, int oldQuantity) {
		if (!RuneLiteEvents.isActive() || item == null) {
			return;
		}
		RuneLiteEvents.post(new ItemQuantityChanged(item, tileKey(item), oldQuantity, item.getQuantity()));
	}

	/** The tile key the ported plugins already use. */
	static String tileKey(GameClient.GroundItemInfo item) {
		return item.getPlane() + ":" + item.getLocalX() + ":" + item.getLocalY();
	}
}
