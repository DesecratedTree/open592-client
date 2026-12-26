package com.jagex.game.runetek5;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The launch gate: the RuneLite shell is what a plain launch gets, and
 * {@code --vanilla} is the only way back to the stock frame.
 */
class ClientLoaderFlagsTest {

	@Test
	@DisplayName("a plain launch asks for the shell")
	void noArguments_shouldRequestTheShell() {
		assertAll(
			() -> assertTrue(ClientLoader.shellRequested(null)),
			() -> assertTrue(ClientLoader.shellRequested(new String[0]))
		);
	}

	@Test
	@DisplayName("--vanilla opts out of the shell")
	void vanilla_shouldNotRequestTheShell() {
		assertFalse(ClientLoader.shellRequested(new String[] { "--vanilla" }));
	}

	@Test
	@DisplayName("--runelite is still accepted, because the shell is already the default")
	void runeliteFlag_shouldStillRequestTheShell() {
		assertTrue(ClientLoader.shellRequested(new String[] { "--runelite" }));
	}

	@Test
	@DisplayName("flags the launcher passes are not read as a shell opt-out")
	void unrelatedArguments_shouldKeepTheShell() {
		assertAll(
			() -> assertTrue(ClientLoader.shellRequested(new String[] { "1" })),
			() -> assertTrue(ClientLoader.shellRequested(new String[] { "--debug", "-Xmx512m" }))
		);
	}
}
