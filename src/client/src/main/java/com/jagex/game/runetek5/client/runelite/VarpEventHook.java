package com.jagex.game.runetek5.client.runelite;

import net.runelite.api.events.VarClientIntChanged;
import net.runelite.api.events.VarbitChanged;

/**
 * Varp events from the client's variable store.
 *
 * <p>The 592 store keeps two paths: a server varp update ({@code updateVarp})
 * and a client-side override ({@code setVarValueInt}). A varp update carries no
 * varbit id in this revision, so it is posted with {@code -1} exactly as the
 * ported bridge always did.
 */
public final class VarpEventHook {

	private VarpEventHook() {
	}

	/** A server varp write: {@code varpId} now holds {@code value}. */
	public static void postVarp(int varpId, int value) {
		if (!RuneLiteEvents.isActive()) {
			return;
		}
		RuneLiteEvents.post(new VarbitChanged(varpId, -1, value));
	}

	/** A client-side varp write by index. */
	public static void postVarClientInt(int index) {
		if (!RuneLiteEvents.isActive()) {
			return;
		}
		RuneLiteEvents.post(new VarClientIntChanged(index));
	}
}
