package com.jagex.game.runetek5.client.runelite;

import net.runelite.api.events.GameStateChanged;

/**
 * Publishes the client's game state to the shell.
 *
 * <p>592 keeps its state in one field, but it is not written by hand all over
 * the client: every transition goes through {@code Huffman.method2932(int)},
 * which reacts to the change and only then stores the new code. That setter is
 * the call site, so this class no longer polls the field — it posts from the
 * setter and dedupes a repeated state.
 */
public final class GameStateHook {

	private static final int UNSET = Integer.MIN_VALUE;

	private static int last = UNSET;

	private GameStateHook() {
	}

	/** Called by the state setter; posts only on a transition. */
	public static void post(int state) {
		if (!observe(state)) {
			return;
		}
		RuneLiteEvents.post(GameStateMapping.eventFor(state));
	}

	/**
	 * Records one observation.
	 *
	 * @return true the first time a state is seen, false while it repeats
	 */
	static boolean observe(int state) {
		if (state == last) {
			return false;
		}
		last = state;
		return true;
	}

	static void resetForTest() {
		last = UNSET;
	}

	/** Builds the event the ported plugins already subscribe to. */
	static GameStateChanged eventForTest(int state) {
		return GameStateMapping.eventFor(state);
	}
}
