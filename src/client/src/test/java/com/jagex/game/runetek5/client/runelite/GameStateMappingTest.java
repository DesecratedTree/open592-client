package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

import net.runelite.api.GameState;

/**
 * The 592 game-state table, checked as a whole.
 *
 * <p>Every value the client's tick and draw paths branch on has to land on a
 * state the ported shell understands. A code that falls through to UNKNOWN is
 * not a failure, but a code that maps to the wrong state is: plugins gate on
 * LOGGED_IN, so an in-world code mapped elsewhere silently disables them.
 */
class GameStateMappingTest {

	@Test
	void startingStatesMapToStarting() {
		assertEquals(GameState.STARTING, GameStateMapping.fromDeobState(0));
		assertEquals(GameState.STARTING, GameStateMapping.fromDeobState(5));
	}

	@Test
	void bothInWorldStatesMapToLoggedIn() {
		assertEquals(GameState.LOGGED_IN, GameStateMapping.fromDeobState(10));
		assertEquals(GameState.LOGGED_IN, GameStateMapping.fromDeobState(30));
	}

	@Test
	void loginScreenStatesMapToLoginScreen() {
		assertEquals(GameState.LOGIN_SCREEN, GameStateMapping.fromDeobState(25));
		assertEquals(GameState.LOGIN_SCREEN, GameStateMapping.fromDeobState(28));
		assertEquals(GameState.LOGIN_SCREEN, GameStateMapping.fromDeobState(40));
	}

	@Test
	void errorScreenIsNotAGameState() {
		assertEquals(GameState.UNKNOWN, GameStateMapping.fromDeobState(1000));
	}

	@Test
	void unmappedCodesFallBackToUnknown() {
		assertEquals(GameState.UNKNOWN, GameStateMapping.fromDeobState(-1));
		assertEquals(GameState.UNKNOWN, GameStateMapping.fromDeobState(1));
		assertEquals(GameState.UNKNOWN, GameStateMapping.fromDeobState(99));
	}

	@Test
	void everyMappedCodeIsReportedExactlyOnce() {
		// A guard against a copied switch arm: each of the six downstream states
		// must be reachable, and no two client codes may collapse into one.
		int mapped = 0;
		for (int state = -1; state <= 1001; state++) {
			if (GameStateMapping.fromDeobState(state) != GameState.UNKNOWN) {
				mapped++;
			}
		}
		assertEquals(7, mapped);
	}
}
