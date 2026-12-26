package com.jagex.game.runetek5.client.cycle;

import com.jagex.game.runetek5.deob.Huffman;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;

/** Names for the original 592 states. The client still owns the sole state field. */
public final class GameState {

	public static final int LOADING = 0;
	public static final int TITLE_LOADING = 5;
	public static final int LOGIN_SCREEN = 10;
	public static final int REGION_LOADING = 25;
	public static final int LOGIN_REGION_LOADING = 28;
	public static final int LOGGED_IN = 30;
	public static final int RECONNECTING = 40;
	public static final int FATAL_ERROR = 1000;

	private GameState() {
	}

	public static int current() {
		return VertexDeclarationComponent.anInt6667;
	}

	public static boolean loading(int state) {
		return state == LOADING || state == TITLE_LOADING;
	}

	public static boolean loadingRegion(int state) {
		return state == REGION_LOADING || state == LOGIN_REGION_LOADING;
	}

	public static boolean interactive(int state) {
		return state == LOGIN_SCREEN || state == LOGGED_IN;
	}

	/** Matches the logged-out JS5 signal sent on state transitions in Huffman.method2932. */
	public static boolean title(int state) {
		return state == TITLE_LOADING || state == LOGIN_SCREEN || state == LOGIN_REGION_LOADING;
	}
}
