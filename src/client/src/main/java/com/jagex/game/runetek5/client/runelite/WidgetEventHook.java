package com.jagex.game.runetek5.client.runelite;

import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.WidgetLoaded;

/**
 * Widget events from the client's interface loader.
 *
 * <p>592 loads an interface group on demand: the group's components are built
 * the first time the group is asked for, and the client marks the group loaded
 * straight after. That first successful build is the {@link WidgetLoaded} site.
 */
public final class WidgetEventHook {

	private WidgetEventHook() {
	}

	/**
	 * Posts {@link WidgetClosed} for a group the client just unloaded. 592 has no
	 * modal mode of its own, so the field keeps the value the ported payload
	 * always had for this revision: 0, with the group fully unloaded.
	 */
	public static void postClosed(int groupId, boolean unload) {
		if (!RuneLiteEvents.isActive()) {
			return;
		}
		RuneLiteEvents.post(new WidgetClosed(groupId, 0, unload));
	}

	/** Posts {@link WidgetLoaded} for a group whose components just finished loading. */
	public static void postLoaded(int groupId) {
		if (!RuneLiteEvents.isActive()) {
			return;
		}
		RuneLiteEvents.post(new WidgetLoaded(groupId));
	}
}
