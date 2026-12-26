package com.jagex.game.runetek5.client.menu;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;
import net.runelite.api.MenuEntry;

import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;

public final class MenuState {
	private static OggOtherStream forcedDefault;

	private MenuState() {
	}

	static Class183 entries() {
		return Class126.aClass183_28;
	}

	static void resetDefault() {
		forcedDefault = null;
	}

	public static boolean hasForcedDefault() {
		return forcedDefault != null && entries().aClass4_207.aClass4_261 == forcedDefault;
	}

	/** Only accept a permutation of this snapshot. Keep every original node and its full packet data. */
	public static void sort(Function<OggOtherStream, MenuEntry> snapshot, Consumer<MenuEntry[]> sorter) {
		List<MenuEntry> views = new ArrayList<>();
		IdentityHashMap<MenuEntry, OggOtherStream> originals = new IdentityHashMap<>();
		forEachEntry(node -> {
			MenuEntry view = snapshot.apply(node);
			views.add(view);
			originals.put(view, node);
		});
		MenuEntry[] ordered = views.toArray(new MenuEntry[0]);
		sorter.accept(ordered);
		if (ordered.length == 0) {
			return;
		}
		MenuEntry top = ordered[ordered.length - 1];
		boolean changed = false;
		for (int i = 0; i < ordered.length; i++) {
			if (ordered[i] != views.get(i)) {
				changed = true;
				break;
			}
		}
		if (!changed) {
			if (top.isForceLeftClick()) {
				forcedDefault = originals.get(top);
			}
			return;
		}
		OggOtherStream[] nodes = new OggOtherStream[ordered.length];
		for (int i = 0; i < ordered.length; i++) {
			nodes[i] = originals.remove(ordered[i]);
			if (nodes[i] == null) {
				return;
			}
		}
		for (OggOtherStream node : nodes) {
			entries().method4137(node);
		}
		if (top.isForceLeftClick() || top != views.get(ordered.length - 1)) {
			forcedDefault = nodes[nodes.length - 1];
		}
	}

	public static boolean isShiftClickEnabled() {
		return Country.aBoolean692;
	}

	public static void setShiftClickEnabled(boolean enabled) {
		Country.aBoolean692 = enabled;
	}

	/** Visit oldest first without disturbing the client's shared deque cursor. */
	public static void forEachEntry(Consumer<OggOtherStream> visitor) {
		Country sentinel = entries().aClass4_207;
		for (Country node = sentinel.aClass4_262; node != null && node != sentinel; node = node.aClass4_262) {
			if (node instanceof OggOtherStream) {
				visitor.accept((OggOtherStream) node);
			}
		}
	}
}
