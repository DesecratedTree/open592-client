package com.jagex.game.runetek5.client.render.hd;

import java.util.Arrays;

/** Last submitted values for one linked program. Uniforms survive program switches. */
final class HdUniformCache {
	private byte[] types = new byte[32];
	private int[] values = new int[32 * 4];
	long submitted, skipped;

	boolean integer(int location, int value) {
		return changed(location, 1, value, 0, 0, 0);
	}

	boolean floats(int location, int count, float x, float y, float z, float w) {
		return changed(location, count + 1, Float.floatToRawIntBits(x), Float.floatToRawIntBits(y),
				Float.floatToRawIntBits(z), Float.floatToRawIntBits(w));
	}

	private boolean changed(int location, int type, int a, int b, int c, int d) {
		if (location < 0) return false; // Inactive or optimized-out uniform.
		if (location >= types.length) {
			int capacity = Math.max(location + 1, types.length * 2);
			types = Arrays.copyOf(types, capacity);
			values = Arrays.copyOf(values, capacity * 4);
		}
		int offset = location * 4;
		if (types[location] == type && values[offset] == a && values[offset + 1] == b
				&& values[offset + 2] == c && values[offset + 3] == d) {
			skipped++;
			return false;
		}
		types[location] = (byte) type;
		values[offset] = a;
		values[offset + 1] = b;
		values[offset + 2] = c;
		values[offset + 3] = d;
		submitted++;
		return true;
	}
}
