package com.jagex.game.runetek5.client.projection;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.Test;

class ConvexHullTest {

	@Test
	void hullWrapsTheOuterPointsAndDropsTheOnesInside() {
		int[] xs = {0, 10, 10, 0, 5, 10, 2};
		int[] ys = {0, 0, 10, 10, 5, 0, 8};

		int[] hull = ConvexHull.hull(xs, ys, xs.length);

		assertArrayEquals(new int[]{0, 0, 10, 0, 10, 10, 0, 10}, hull);
	}

	@Test
	void hullOfPointsOnOneLineIsNull() {
		assertNull(ConvexHull.hull(new int[]{0, 5, 10}, new int[]{0, 5, 10}, 3));
	}

	@Test
	void hullOfFewerThanThreeDistinctPointsIsNull() {
		assertNull(ConvexHull.hull(new int[]{4, 4, 4}, new int[]{9, 9, 9}, 3));
		assertNull(ConvexHull.hull(new int[]{1, 2}, new int[]{1, 2}, 2));
	}

	@Test
	void hullOnlyUsesTheFirstCountPoints() {
		int[] xs = {0, 10, 0, 999};
		int[] ys = {0, 0, 10, 999};

		assertArrayEquals(new int[]{0, 0, 10, 0, 0, 10}, ConvexHull.hull(xs, ys, 3));
	}
}
