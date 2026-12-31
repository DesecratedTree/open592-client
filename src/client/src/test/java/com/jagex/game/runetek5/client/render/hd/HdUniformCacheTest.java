package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdUniformCacheTest {
	@Test
	void firstWriteAndEveryChangeAreSubmittedButRepeatsAreSkipped() {
		HdUniformCache cache = new HdUniformCache();
		assertTrue(cache.integer(0, 0));
		assertFalse(cache.integer(0, 0));
		assertTrue(cache.integer(0, 2));
		assertFalse(cache.integer(0, 2));
		assertTrue(cache.integer(0, 0));
		assertEquals(3, cache.submitted);
		assertEquals(2, cache.skipped);
	}

	@Test
	void vectorsCompareAllComponentsAndKeepLocationsIndependent() {
		HdUniformCache cache = new HdUniformCache();
		assertTrue(cache.floats(1, 4, 1, 2, 3, 4));
		assertTrue(cache.floats(100, 4, 1, 2, 3, 4));
		assertFalse(cache.floats(1, 4, 1, 2, 3, 4));
		assertTrue(cache.floats(1, 4, 1, 2, 3, 5));
		assertTrue(cache.floats(1, 4, 1, 2, 4, 5));
		assertTrue(cache.floats(1, 4, 1, 3, 4, 5));
		assertTrue(cache.floats(1, 4, 2, 3, 4, 5));
		assertFalse(cache.floats(100, 4, 1, 2, 3, 4));
	}

	@Test
	void inactiveUniformsAndNewProgramsNeverReuseAnotherProgramsState() {
		HdUniformCache first = new HdUniformCache();
		assertFalse(first.integer(-1, 0));
		assertFalse(first.floats(-1, 3, 0, 0, 0, 0));
		assertEquals(0, first.submitted);
		assertTrue(first.floats(2, 1, 0, 0, 0, 0));
		assertTrue(first.floats(2, 1, -0f, 0, 0, 0));
		assertTrue(first.integer(2, 0));
		assertTrue(new HdUniformCache().integer(2, 0));
	}
}
