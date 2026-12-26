package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.config.rsinterface.Component;

/** Pure lookup helpers for interface script opcodes 6700–6717. */
public final class ScriptInterface {

	private ScriptInterface() {
	}

	public static int pack(int interfaceId, int componentId) {
		return interfaceId << 16 | componentId;
	}

	public static String title(Component[] group) {
		String name = group == null ? null : group[0].name;
		return name == null ? "" : name.substring(0, name.indexOf(':'));
	}

	public static int count(Component[] group) {
		return group == null ? 0 : group.length;
	}

	public static String name(Component[] group, int componentId) {
		String name = group == null ? null : group[componentId].name;
		return name == null ? "" : name;
	}

	public static int serverTriggers(Component[] group, int componentId) {
		return group == null ? 0 : group[componentId].serverTriggers;
	}
}
