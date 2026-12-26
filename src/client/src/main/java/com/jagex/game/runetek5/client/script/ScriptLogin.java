package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.client.cycle.GameState;

/** Pure state gates for login screen script opcodes. */
public final class ScriptLogin {

	private ScriptLogin() {
	}

	public static boolean isLoginScreen(int state) {
		return state == GameState.LOGIN_SCREEN;
	}

	public static boolean allowsScreen(int state, int npcModal, int byteModal, int itemModal) {
		return allowsScreen(state, npcModal, byteModal, itemModal, 0);
	}

	public static boolean allowsScreen(int state, int npcModal, int byteModal, int itemModal, int otherModal) {
		return isLoginScreen(state) && npcModal == 0 && byteModal == 0 && itemModal == 0 && otherModal == 0;
	}
}
