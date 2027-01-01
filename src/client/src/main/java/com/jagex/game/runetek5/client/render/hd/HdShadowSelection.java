package com.jagex.game.runetek5.client.render.hd;

import java.util.Arrays;
import java.util.List;

/** Render-thread scratch. Only the distance band crossing the budget needs spatial tie breaking. */
final class HdShadowSelection {
	private int[] keys = new int[0], order = new int[0], scratch = new int[0];
	private int[] distances = new int[0], byDistance = new int[0];
	private int previousSize;
	private final int[] bins = new int[256];
	private HdShadowCaster[] selected = new HdShadowCaster[0];
	int outside, staleTerrain, stalePositions, dropped;

	void select(List<HdShadowCaster> list, HdShadowMap.ShadowView view, int budget, float x, float z) {
		outside = staleTerrain = stalePositions = dropped = 0;
		int size = list.size(), n = 0;
		for (int i = 0; i < size; i++) {
			HdShadowCaster caster = list.get(i);
			if (view != null && caster.outside(view)) {
				outside++;
			} else if (!caster.isCurrent()) {
				if (caster.terrain) staleTerrain++;
				if (!caster.positionsCurrent()) stalePositions++;
			} else {
				if (n != i) list.set(n, caster);
				n++;
			}
		}
		budget = Math.max(0, budget);
		if (n > budget) {
			dropped = n - budget;
			if (budget > 0) nearest(list, n, budget, x, z);
			n = budget;
		}
		for (int i = size - 1; i >= n; i--) list.remove(i);
	}

	private void nearest(List<HdShadowCaster> list, int n, int budget, float x, float z) {
		if (keys.length < n) {
			int capacity = Math.max(n, keys.length * 2);
			keys = new int[capacity];
			order = new int[capacity];
			scratch = new int[capacity];
			distances = new int[capacity];
			byDistance = new int[capacity];
		}
		if (selected.length < budget) selected = new HdShadowCaster[budget];
		// Reuse only the permutation, never the objects from an earlier frame. The
		// cutoff tie still uses current transforms and stable submission order.
		boolean unchanged = previousSize == n;
		for (int i = 0; i < n; i++) {
			int key = sortable(list.get(i).distanceSquared(x, z));
			if (distances[i] != key) unchanged = false;
			keys[i] = key;
		}
		if (unchanged) {
			System.arraycopy(byDistance, 0, order, 0, n);
		} else {
			for (int i = 0; i < n; i++) order[i] = i;
			sort(0, n);
			System.arraycopy(keys, 0, distances, 0, n);
			System.arraycopy(order, 0, byDistance, 0, n);
			previousSize = n;
		}
		int cutoff = keys[order[budget - 1]];
		if (cutoff == keys[order[budget]]) {
			int first = budget - 1, end = budget + 1;
			while (first > 0 && keys[order[first - 1]] == cutoff) first--;
			while (end < n && keys[order[end]] == cutoff) end++;
			// Stable least-significant field first. Identical transforms retain submission order.
			for (int axis = 14; axis >= 12; axis--) {
				for (int i = first; i < end; i++) keys[order[i]] = sortable(list.get(order[i]).worldMatrix[axis]);
				sort(first, end);
			}
		}
		for (int i = 0; i < budget; i++) selected[i] = list.get(order[i]);
		for (int i = 0; i < budget; i++) {
			list.set(i, selected[i]);
			selected[i] = null;
		}
	}

	// Unsigned integer order matching Float.compare, including negative coordinates and signed zero.
	private static int sortable(float value) {
		int bits = Float.floatToIntBits(value);
		return bits ^ ((bits >> 31) | Integer.MIN_VALUE);
	}

	private void sort(int first, int end) {
		if (end - first <= 32) {
			for (int i = first + 1; i < end; i++) {
				int index = order[i], j = i;
				while (j > first && Integer.compareUnsigned(keys[order[j - 1]], keys[index]) > 0) {
					order[j] = order[j - 1];
					j--;
				}
				order[j] = index;
			}
			return;
		}
		int[] src = order, dst = scratch;
		for (int shift = 0; shift < 32; shift += 8) {
			Arrays.fill(bins, 0);
			for (int i = first; i < end; i++) bins[keys[src[i]] >>> shift & 255]++;
			if (bins[keys[src[first]] >>> shift & 255] == end - first) continue;
			int cursor = first;
			for (int i = 0; i < bins.length; i++) {
				int count = bins[i];
				bins[i] = cursor;
				cursor += count;
			}
			for (int i = first; i < end; i++) {
				int index = src[i];
				dst[bins[keys[index] >>> shift & 255]++] = index;
			}
			int[] tmp = src;
			src = dst;
			dst = tmp;
		}
		if (src != order) System.arraycopy(src, first, order, first, end - first);
	}
}
