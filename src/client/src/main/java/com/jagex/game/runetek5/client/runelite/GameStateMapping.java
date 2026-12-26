package com.jagex.game.runetek5.client.runelite;

import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;

import net.runelite.api.GameState;

/**
 * Translates the 592 client's game-state code into RuneLite's {@link GameState}.
 *
 * <p>The ported shell was written against the 634 deob, whose states are a
 * 1..13 sequence. The 592 client keeps a single code in
 * {@code VertexDeclarationComponent.anInt6667} instead, and its values are the
 * ones the tick and draw paths branch on, so the mapping is a table rather than
 * arithmetic:
 *
 * <ul>
 *   <li>0, 5 - starting: cache and JS5 before any world is entered;</li>
 *   <li>10, 30 - logged in: the world tick ({@code method897}) and the world
 *       draw both run in these states;</li>
 *   <li>25, 28 - login screen: the login interface draws and updates here;</li>
 *   <li>40 - world list, which RuneLite also treats as the login screen;</li>
 *   <li>1000 - the fatal error screen, which is not a game state at all.</li>
 * </ul>
 *
 * <p>Pure on purpose: every caller can be tested against the table.
 */
public final class GameStateMapping {

	private GameStateMapping() {
	}

	/**
	 * Maps one 592 game-state code.
	 *
	 * @param state the value of {@code VertexDeclarationComponent.anInt6667}
	 * @return the matching RuneLite state, never null
	 */
	public static GameState fromDeobState(int state) {
		switch (state) {
			case 0:
			case 5:
				return GameState.STARTING;
			case 10:
			case 30:
				return GameState.LOGGED_IN;
			case 25:
			case 28:
			case 40:
				return GameState.LOGIN_SCREEN;
			default:
				// Includes 1000, the error screen: no RuneLite state describes it.
				return GameState.UNKNOWN;
		}
	}

	/** The state the client is in right now. */
	public static GameState current() {
		return fromDeobState(com.jagex.game.runetek5.client.cycle.GameState.current());
	}

	/**
	 * Builds the event for one 592 state code, with the payload shape the
	 * ported plugins subscribe to.
	 *
	 * @param state the value the client's state setter just stored
	 * @return the matching event, never null
	 */
	public static net.runelite.api.events.GameStateChanged eventFor(int state) {
		net.runelite.api.events.GameStateChanged event = new net.runelite.api.events.GameStateChanged();
		event.setGameState(fromDeobState(state));
		return event;
	}
}
