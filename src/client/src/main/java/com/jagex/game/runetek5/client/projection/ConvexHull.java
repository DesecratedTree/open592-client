package com.jagex.game.runetek5.client.projection;

import java.util.Arrays;

/**
 * The convex hull of a set of canvas points, for callers that need the outline
 * the client's own geometry occupies rather than a box around it.
 *
 * <p>RuneLite's NPC hull is the convex hull of every vertex of the NPC's model
 * projected onto the canvas, so it wraps the front, sides and top of the model
 * as they are actually drawn. This is that hull: a monotone chain over the
 * points, returning them once each in clockwise order with no collinear points
 * in the middle of an edge.
 *
 * <p>It is pure - no client state - so it can be tested without a client.
 */
public final class ConvexHull {

	private ConvexHull() {
	}

	/**
	 * @param xs    the points' canvas x
	 * @param ys    the points' canvas y
	 * @param count how many entries of {@code xs} and {@code ys} are in use
	 * @return {@code {x0, y0, x1, y1, ...}} in order, or null when the points
	 *         cover no area (fewer than three distinct points, or all of them
	 *         on one line)
	 */
	public static int[] hull(int[] xs, int[] ys, int count) {
		if (xs == null || ys == null) {
			return null;
		}
		int n = Math.min(count, Math.min(xs.length, ys.length));
		if (n < 3) {
			return null;
		}

		// Sorting the points as packed longs keeps x as the dominant key, so the
		// chain can be walked in order without boxing every point.
		long[] sorted = new long[n];
		for (int i = 0; i < n; i++) {
			sorted[i] = ((long) xs[i] << 32) | (ys[i] & 0xFFFFFFFFL);
		}
		Arrays.sort(sorted);

		int[] px = new int[n];
		int[] py = new int[n];
		int unique = 0;
		for (int i = 0; i < n; i++) {
			int x = (int) (sorted[i] >> 32);
			int y = (int) sorted[i];
			if (unique > 0 && px[unique - 1] == x && py[unique - 1] == y) {
				continue;
			}
			px[unique] = x;
			py[unique] = y;
			unique++;
		}
		if (unique < 3) {
			return null;
		}

		int[] chain = new int[unique * 2];
		int size = 0;
		for (int i = 0; i < unique; i++) {
			while (size >= 2 && cross(px, py, chain[size - 2], chain[size - 1], i) <= 0) {
				size--;
			}
			chain[size++] = i;
		}
		int lowerSize = size + 1;
		for (int i = unique - 2; i >= 0; i--) {
			while (size >= lowerSize && cross(px, py, chain[size - 2], chain[size - 1], i) <= 0) {
				size--;
			}
			chain[size++] = i;
		}

		// The chain closes on the point it started from, which is not repeated.
		int points = size - 1;
		if (points < 3) {
			return null;
		}
		int[] result = new int[points * 2];
		for (int i = 0; i < points; i++) {
			result[i * 2] = px[chain[i]];
			result[i * 2 + 1] = py[chain[i]];
		}
		return result;
	}

	/** Twice the signed area of the triangle a-b-c: positive when it turns left. */
	private static long cross(int[] xs, int[] ys, int a, int b, int c) {
		return (long) (xs[b] - xs[a]) * (ys[c] - ys[a]) - (long) (ys[b] - ys[a]) * (xs[c] - xs[a]);
	}
}
