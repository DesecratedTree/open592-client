package com.jagex.game.runetek5.core.datastruct;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ParallelSortTest {
	@Test
	void sortsOnlyInclusiveRangeAndMovesValuesWithKeys() {
		int[] keys = {99, 3, Integer.MAX_VALUE, 1, -1, -99};
		String[] names = {"a", "b", "c", "d", "e", "f"};
		ParallelSort.sort(keys, names, 1, 4);
		assertArrayEquals(new int[]{99, -1, 1, 3, Integer.MAX_VALUE, -99}, keys);
		assertArrayEquals(new String[]{"a", "e", "d", "b", "c", "f"}, names);
	}

	@Test
	void preservesOddIndexTieBreakExceptForMaxValue() {
		String[] names = {"a", "b", "c"};
		ParallelSort.sort(new int[]{5, 5, 5}, names, 0, 2);
		assertArrayEquals(new String[]{"c", "b", "a"}, names);
		names = new String[]{"a", "b", "c"};
		ParallelSort.sort(new int[]{Integer.MAX_VALUE, Integer.MAX_VALUE, Integer.MAX_VALUE}, names, 0, 2);
		assertArrayEquals(new String[]{"b", "c", "a"}, names);
	}
}
