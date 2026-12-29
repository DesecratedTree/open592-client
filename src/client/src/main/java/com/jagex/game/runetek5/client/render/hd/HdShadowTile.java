package com.jagex.game.runetek5.client.render.hd;

import java.util.Arrays;

/** Change detection for the native contact shadows composited over HD ground. */
public final class HdShadowTile {
	private byte[] previous;

	public boolean changed(byte[] alpha) {
		if (Arrays.equals(previous, alpha)) return false;
		if (previous == null) previous = new byte[alpha.length];
		System.arraycopy(alpha, 0, previous, 0, alpha.length);
		return true;
	}

	// The four-neighbour coverage filter reads one pixel past each edge.
	// Native coordinates have a one-pixel border around the shadow map.
	public static int first(int start) {
		return Math.max(0, (start - 2) >> 7);
	}

	public static int last(int start, int length, int tiles) {
		return Math.min(tiles - 1, (start + length - 1) >> 7);
	}
}
