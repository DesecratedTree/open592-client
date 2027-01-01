package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdRainShelterTest {
	@Test
	void roofFlagsShelterOnlyTheMatchingTileAndStorey() {
		byte[][][] flags = new byte[4][3][3];
		flags[0][1][2] = 4;
		flags[3][2][1] = 4;
		assertTrue(HdRainShelter.covered(flags, 1, 1, 2, false));
		assertFalse(HdRainShelter.covered(flags, 1, 2, 1, false));
		assertFalse(HdRainShelter.covered(flags, 2, 1, 2, false));
		assertTrue(HdRainShelter.covered(flags, 4, 2, 1, false));
	}

	@Test
	void bridgeDecksAndUpperFloorsAreIndependentOfRoofRemoval() {
		byte[][][] flags = new byte[4][1][1];
		for (int mask = 0; mask < 16; mask++) {
			flags[1][0][0] = (byte) mask;
			assertEquals((mask & 2) != 0, HdRainShelter.covered(flags, 1, 0, 0, false));
			assertEquals((mask & 4) != 0, HdRainShelter.covered(flags, 2, 0, 0, false));
			assertFalse(HdRainShelter.covered(flags, 0, 0, 0, true));
			assertTrue(HdRainShelter.covered(flags, 3, 0, 0, true));
		}
	}

	@Test
	void incompleteSceneDataLeavesSkyOpen() {
		assertFalse(HdRainShelter.covered(null, 1, 0, 0, false));
		assertFalse(HdRainShelter.covered(new byte[4][][], 3, 1, 2, false));
		assertFalse(HdRainShelter.covered(new byte[1][1][1], 1, 0, 1, false));
		assertTrue(HdRainShelter.covered(null, 2, 0, 0, true));
	}

	@Test
	void signedHeightsRoundTripWithoutUsingTheOpenSkySentinel() {
		for (int y : new int[] {-32767, -1024, -240, 0, 126, 32767}) {
			assertEquals(y, Short.toUnsignedInt(HdRainShelter.encode(y)) - 32768);
		}
		assertEquals(1, Short.toUnsignedInt(HdRainShelter.encode(Integer.MIN_VALUE)));
		assertEquals(65535, Short.toUnsignedInt(HdRainShelter.encode(Integer.MAX_VALUE)));
	}
}
