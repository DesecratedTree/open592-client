package com.jagex.game.runetek5.client.cursor;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.IntPredicate;

import org.junit.jupiter.api.Test;

class CursorControllerTest {
	@Test
	void menuOverridesComponentThenFallsBackToScriptDefault() {
		assertEquals(0, CursorController.select(0, 5, 8));
		assertEquals(5, CursorController.select(-1, 5, 8));
		assertEquals(8, CursorController.select(-1, -1, 8));
		assertEquals(-1, CursorController.select(-1, -1, -1));
	}

	@Test
	void missingSpritesRetryAndDisabledCursorsResetOnlyOnce() {
		List<Integer> calls = new ArrayList<>();
		IntPredicate install = id -> {
			calls.add(id);
			return id == 5;
		};
		Runnable restore = () -> calls.add(-1);
		int current = CursorController.apply(5, -1, true, install, restore);
		assertEquals(5, current);
		assertEquals(5, CursorController.apply(5, current, true, install, restore));
		current = CursorController.apply(6, current, true, install, restore);
		assertEquals(-1, current);
		assertEquals(-1, CursorController.apply(6, current, true, install, restore));
		current = CursorController.apply(5, current, true, install, restore);
		current = CursorController.apply(5, current, false, install, restore);
		assertEquals(-1, current);
		assertEquals(-1, CursorController.apply(5, current, false, install, restore));
		assertEquals(Arrays.asList(5, 6, -1, 6, 5, -1), calls);
	}
}
