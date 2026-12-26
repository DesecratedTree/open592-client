package com.jagex.game.runetek5.core.datastruct;

/** Sorts an inclusive range of integer keys and their matching values. */
public final class ParallelSort {
	private ParallelSort() {
	}

	public static void sort(int[] keys, Object[] values, int first, int last) {
		if (last <= first) {
			return;
		}
		int middle = (last + first) / 2;
		int pivot = keys[middle];
		swap(keys, values, middle, last);
		int split = first;
		// Preserve 592's odd-index tie break, including its MAX_VALUE exception.
		int tie = pivot == Integer.MAX_VALUE ? 0 : 1;
		for (int i = first; i < last; i++) {
			if (keys[i] < pivot + (i & tie)) {
				swap(keys, values, i, split++);
			}
		}
		swap(keys, values, last, split);
		sort(keys, values, first, split - 1);
		sort(keys, values, split + 1, last);
	}

	private static void swap(int[] keys, Object[] values, int a, int b) {
		int key = keys[a];
		keys[a] = keys[b];
		keys[b] = key;
		Object value = values[a];
		values[a] = values[b];
		values[b] = value;
	}
}
