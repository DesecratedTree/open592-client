package com.jagex.game.runetek5.client.render.hd;

/** Clip a transformed model cylinder against the mirrored camera and waterline. */
final class HdMirrorFrustum {
	private final float[] clip = new float[16];
	private final float[] planes = new float[7 * 4];

	void set(float[] projection, float[] view, float height) {
		for (int i = 0; i < 16; i++) {
			int r = i % 4, c = i - r;
			clip[i] = projection[r] * view[c] + projection[r + 4] * view[c + 1]
					+ projection[r + 8] * view[c + 2] + projection[r + 12] * view[c + 3];
		}
		// Substitute y' = 2h - y in the six homogeneous clip inequalities.
		for (int i = 0; i < 6; i++) {
			int row = i / 2;
			float sign = (i & 1) == 0 ? 1 : -1;
			int j = i * 4;
			planes[j] = clip[3] + sign * clip[row];
			planes[j + 1] = -(clip[7] + sign * clip[4 + row]);
			planes[j + 2] = clip[11] + sign * clip[8 + row];
			planes[j + 3] = clip[15] + sign * clip[12 + row] - 2 * height * planes[j + 1];
		}
		planes[25] = -1;
		planes[27] = height;
	}

	boolean outside(float[] m, int radius, int low, int high) {
		if (radius < 0 || high < low) return false;
		for (int i = 0; i < planes.length; i += 4) {
			float x = planes[i], y = planes[i + 1], z = planes[i + 2];
			float b = x * m[4] + y * m[5] + z * m[6];
			float edge = x * m[12] + y * m[13] + z * m[14] + planes[i + 3] + Math.max(b * low, b * high);
			if (edge >= 0) continue;
			float a = x * m[0] + y * m[1] + z * m[2];
			float c = x * m[8] + y * m[9] + z * m[10];
			if (edge * edge > (float) radius * radius * (a * a + c * c)) return true;
		}
		return false;
	}
}
