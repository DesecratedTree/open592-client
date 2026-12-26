package com.jagex.game.runetek5.client.runelite;

import java.util.ArrayList;
import java.util.List;
import com.jagex.game.runetek5.client.menu.MenuState;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.PostMenuSort;
import net.runelite.api.events.BeforeMenuRender;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.MenuShouldLeftClick;

/**
 * Menu events from the client's menu builder.
 *
 * <p>592 rebuilds the menu every frame: the builder clears its entry deque and
 * then appends one entry per candidate. The clear is the narrowest place to
 * announce that a fresh menu is about to be built, and the append is the entry
 * added event the ported plugins hook.
 */
public final class MenuEventHook {

	private MenuEventHook() {
	}

	/**
	 * Returns true when a subscriber consumed the click before vanilla dispatch.
	 *
	 * <p>The action comes from {@link MenuActionMapping}: an opcode this revision
	 * names no action for posts nothing, so a plugin never sees a guessed action.
	 */
	public static boolean postOptionClicked(int opcode, String option, String target, int identifier, int param0, int param1) {
		if (!RuneLiteEvents.isActive()) {
			return false;
		}
		MenuAction action = MenuActionMapping.fromDeobOpcode(opcode);
		if (action == null) {
			return false;
		}
		MenuOptionClicked event = new MenuOptionClicked();
		event.setMenuOption(option == null ? "" : option);
		event.setMenuTarget(target == null ? "" : target);
		event.setMenuAction(action);
		event.setId(identifier);
		event.setParam0(param0);
		event.setParam1(param1);
		event.setSelectedItemIndex(-1);
		RuneLiteEvents.post(event);
		return event.isConsumed();
	}

	private static final PostMenuSort POST_MENU_SORT = new PostMenuSort();

	public static void postMenuSort() {
		if (RuneLiteEvents.isActive()) {
			RuneLiteEvents.post(POST_MENU_SORT);
		}
	}

	/** Called before the client measures and freezes the open menu. */
	public static void postMenuOpened() {
		if (RuneLiteEvents.isActive()) {
			List<MenuEntry> entries = new ArrayList<>();
			MenuState.forEachEntry(node -> entries.add(DeobGameClient.toMenuEntry(node)));
			RuneLiteEvents.post(new MenuOpened(entries.toArray(new MenuEntry[0])));
		}
	}

	private static int lastShouldLeftClick = Integer.MIN_VALUE;

	/**
	 * Posts {@link MenuShouldLeftClick} when the client's decision changes.
	 *
	 * <p>The decision is evaluated every frame the menu is alive, so an edge
	 * trigger keeps a plugin from being told the same thing sixty times a
	 * second.
	 */
	public static void postShouldLeftClick(boolean forceRightClick) {
		if (!RuneLiteEvents.isActive()) {
			return;
		}
		int value = forceRightClick ? 1 : 0;
		if (value == lastShouldLeftClick) {
			return;
		}
		lastShouldLeftClick = value;
		MenuShouldLeftClick event = new MenuShouldLeftClick();
		event.setForceRightClick(forceRightClick);
		RuneLiteEvents.post(event);
	}

	static void resetForTest() {
		lastShouldLeftClick = Integer.MIN_VALUE;
		pluginEntryInProgress = false;
	}

	/**
	 * Set while a plugin's own {@code addMenuEntry} call is inside the client's
	 * menu builder. Upstream only posts the added-event for entries the client
	 * built itself, so the event the builder posts for a plugin entry is dropped.
	 */
	private static boolean pluginEntryInProgress;

	static void beginPluginEntry() {
		pluginEntryInProgress = true;
	}

	static void endPluginEntry() {
		pluginEntryInProgress = false;
	}

	/** The menu deque was cleared: a new menu is about to be built. */
	public static void postBeforeRender() {
		if (!RuneLiteEvents.isActive()) {
			return;
		}
		RuneLiteEvents.post(new BeforeMenuRender());
	}

	/**
	 * One menu entry was appended.
	 *
	 * @param type      the 592 menu opcode, passed through unchanged
	 * @param identifier the entry's identifier
	 */
	public static void postEntryAdded(String option, String target, int type, int identifier, int param0, int param1) {
		if (!RuneLiteEvents.isActive() || pluginEntryInProgress) {
			return;
		}
		RuneLiteEvents.post(new MenuEntryAdded(
			option == null ? "" : option,
			target == null ? "" : target,
			type,
			identifier,
			param0,
			param1));
	}
}
