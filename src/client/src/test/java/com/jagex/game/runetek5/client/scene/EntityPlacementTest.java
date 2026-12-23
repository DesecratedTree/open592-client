package com.jagex.game.runetek5.client.scene;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class EntityPlacementTest {

	@Test
	void oddSizesUseTileCentresAndEvenSizesUseEdges() {
		for (int size = 1; size <= 5; size++) {
			int centre = size % 2 == 1 ? 320 : 256;
			assertTrue(EntityPlacement.aligned(centre, centre, size));
			assertFalse(EntityPlacement.aligned(centre + 1, centre, size));
			assertFalse(EntityPlacement.aligned(centre, centre - 1, size));
			int radius = EntityPlacement.footprintRadius(size);
			assertEquals(size, ((centre + radius) >> 7) - ((centre - radius) >> 7) + 1);
		}
	}

	@Test
	void strongerPriorityReplacesTiesAndWeakerPriorityIsIgnored() {
		int[] priorities = { 0 };
		int[] counts = { 0 };
		for (int score : new int[] { 4, 4, 3 }) {
			EntityPlacement.record(priorities, counts, 0, score);
		}
		assertEquals(4, priorities[0]);
		assertEquals(2, counts[0]);
		EntityPlacement.record(priorities, counts, 0, 5);
		assertEquals(5, priorities[0]);
		assertEquals(1, counts[0]);
	}

	@Test
	void crowdThresholdsAreExclusive() {
		assertFalse(EntityPlacement.suppressAnimations(0, 50));
		assertTrue(EntityPlacement.suppressAnimations(0, 51));
		assertFalse(EntityPlacement.suppressAnimations(1, 200));
		assertTrue(EntityPlacement.suppressAnimations(1, 201));
		assertFalse(EntityPlacement.suppressAnimations(2, 201));
	}
}
