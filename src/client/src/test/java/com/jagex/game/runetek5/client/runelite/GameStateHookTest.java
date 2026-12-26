package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The state seam must post once per transition: a repeated state is not news,
 * and every new one is.
 */
class GameStateHookTest {

	@AfterEach
	void reset() {
		GameStateHook.resetForTest();
	}

	@Test
	@DisplayName("the first observation is published")
	void firstObservation_shouldPublish() {
		GameStateHook.resetForTest();
		assertTrue(GameStateHook.observe(0));
	}

	@Test
	@DisplayName("a repeated state is not published again")
	void repeatedState_shouldNotPublish() {
		GameStateHook.resetForTest();

		assertAll(
			() -> assertTrue(GameStateHook.observe(0)),
			() -> assertFalse(GameStateHook.observe(0)),
			() -> assertFalse(GameStateHook.observe(0))
		);
	}

	@Test
	@DisplayName("every transition is published once")
	void transitions_shouldPublishOnce() {
		GameStateHook.resetForTest();

		assertAll(
			() -> assertTrue(GameStateHook.observe(0)),
			() -> assertTrue(GameStateHook.observe(5)),
			() -> assertTrue(GameStateHook.observe(28)),
			() -> assertTrue(GameStateHook.observe(10)),
			() -> assertFalse(GameStateHook.observe(10)),
			() -> assertTrue(GameStateHook.observe(1000))
		);
	}
}
