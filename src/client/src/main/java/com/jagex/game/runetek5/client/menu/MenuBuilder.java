package com.jagex.game.runetek5.client.menu;

import net.runelite.api.MenuAction;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.client.runelite.MenuEventHook;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;

/** Owns the per-frame right-click menu queue and its entry limit. */
public final class MenuBuilder {

	public static final int MAX_ENTRIES = 500;

	private MenuBuilder() {
	}

	public static boolean canAppend(int currentSize, boolean scrollInterfaceOpen) {
		return !scrollInterfaceOpen && currentSize < MAX_ENTRIES;
	}

	public static void append(int opcode, boolean arg1, long arg2, int arg3, String target,
			boolean arg5, String option, int arg7, int arg8, int arg9) {
		if (canAppend(Skybox.anInt6710, Class4_Sub6_Sub22.aBoolean411)) {
			int identifier = arg9 == -1 ? HashTable.anInt3147 : arg9;
			OggOtherStream entry = new OggOtherStream(option, target, identifier, opcode, arg8, arg2, arg3, arg7, arg5, arg1);
			MenuEventHook.postEntryAdded(option, target, opcode, (int) arg2, arg3, arg7);
			if (opcode == MenuAction.RUNELITE_SWAP.getId()) {
				// Configuration rows go below all playable actions.
				MenuState.entries().method4133(entry);
			} else {
				MenuState.entries().method4137(entry);
			}
			Skybox.anInt6710++;
		}
	}

	public static void reset() {
		MenuState.resetDefault();
		Skybox.anInt6710 = 0;
		MenuState.entries().method4138();
		MenuEventHook.postBeforeRender();
		Class4_Sub6_Sub22.aBoolean411 = false;
	}

	public static String[] numberedActions(String[] actions) {
		String[] labels = new String[5];
		for (int i = 0; i < labels.length; i++) {
			labels[i] = i + ": " + (actions == null || actions[i] == null ? "" : actions[i]);
		}
		return labels;
	}
}
