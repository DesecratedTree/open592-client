package com.jagex.game.runetek5.client.bootstrap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StartupParametersTest {

	@Test
	void optionalNumbersFallBackOnMissingInvalidOrDeniedValues() {
		assertEquals(3, StartupParameters.optionalInt(key -> "3", "lang"));
		assertEquals(0, StartupParameters.optionalInt(key -> null, "lang"));
		assertEquals(0, StartupParameters.optionalInt(key -> " 3", "lang"));
		assertEquals(0, StartupParameters.optionalInt(key -> { throw new SecurityException(); }, "affid"));
		assertEquals(0, StartupParameters.parseOrZero("bad"));
		assertEquals(-1, StartupParameters.parseOrZero("-1"));
	}

	@Test
	void invalidPaletteIndexUsesFirstColour() {
		assertEquals(0, StartupParameters.colourIndex(-1, 4));
		assertEquals(3, StartupParameters.colourIndex(3, 4));
		assertEquals(0, StartupParameters.colourIndex(4, 4));
	}
}
