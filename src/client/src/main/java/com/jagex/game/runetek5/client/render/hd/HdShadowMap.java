package com.jagex.game.runetek5.client.render.hd;

/**
 * Pure directional shadow-map math for 117 HD.
 *
 * <p>The shadow map is an orthographic projection around a centre point. Its
 * basis is built from the normalized sun direction: {@code right} and
 * {@code up} are perpendicular to the light axis, and shadow depth grows along
 * {@code -sunDir} (away from the sun). Invalid or downward sun directions are
 * flipped upward (or fall back to the default sun) so the map stays stable.</p>
 */
public final class HdShadowMap {

	public static final int SIZE = 1024;

	public static final int MAX_CASTERS = 1024;

	public static final float DEPTH_BIAS = 0.004F;

	public static final float STRENGTH = 0.55F;

	/** Half-size of the scene shadow box in world units. */
	public static final float SCENE_EXTENT = 4096.0F;

	/** Full depth range of the scene shadow box along the light axis. */
	public static final float SCENE_DEPTH_RANGE = 16384.0F;

	private static final float DEFAULT_SUN_X = 0.4581F;
	private static final float DEFAULT_SUN_Y = 0.8144F;
	private static final float DEFAULT_SUN_Z = 0.3563F;

	/** Immutable orthographic shadow view derived from a sun direction. */
	public static final class ShadowView {

		private final float sunX;
		private final float sunY;
		private final float sunZ;
		private final float rightX;
		private final float rightY;
		private final float rightZ;
		private final float upX;
		private final float upY;
		private final float upZ;
		private final float centreX;
		private final float centreY;
		private final float centreZ;
		private final float extentX;
		private final float extentY;
		private final float depthRange;

		private ShadowView(float sunX, float sunY, float sunZ, float rightX, float rightY,
				float rightZ, float upX, float upY, float upZ, float centreX, float centreY,
				float centreZ, float extentX, float extentY, float depthRange) {
			this.sunX = sunX;
			this.sunY = sunY;
			this.sunZ = sunZ;
			this.rightX = rightX;
			this.rightY = rightY;
			this.rightZ = rightZ;
			this.upX = upX;
			this.upY = upY;
			this.upZ = upZ;
			this.centreX = centreX;
			this.centreY = centreY;
			this.centreZ = centreZ;
			this.extentX = extentX;
			this.extentY = extentY;
			this.depthRange = depthRange;
		}

		public float getSunX() {
			return this.sunX;
		}

		public float getSunY() {
			return this.sunY;
		}

		public float getSunZ() {
			return this.sunZ;
		}

		public float getRightX() {
			return this.rightX;
		}

		public float getRightY() {
			return this.rightY;
		}

		public float getRightZ() {
			return this.rightZ;
		}

		public float getUpX() {
			return this.upX;
		}

		public float getUpY() {
			return this.upY;
		}

		public float getUpZ() {
			return this.upZ;
		}

		public float getCentreX() {
			return this.centreX;
		}

		public float getCentreY() {
			return this.centreY;
		}

		public float getCentreZ() {
			return this.centreZ;
		}

		public float getExtentX() {
			return this.extentX;
		}

		public float getExtentY() {
			return this.extentY;
		}

		public float getDepthRange() {
			return this.depthRange;
		}

		/** Projects a world-space point to shadow map coordinates {u, v, depth}. */
		public float[] project(float x, float y, float z) {
			float rx = x - this.centreX;
			float ry = y - this.centreY;
			float rz = z - this.centreZ;
			float u = (rx * this.rightX + ry * this.rightY + rz * this.rightZ)
					/ this.extentX * 0.5F + 0.5F;
			float v = (rx * this.upX + ry * this.upY + rz * this.upZ)
					/ this.extentY * 0.5F + 0.5F;
			float depth = -(rx * this.sunX + ry * this.sunY + rz * this.sunZ)
					/ this.depthRange * 0.5F + 0.5F;
			return new float[] {u, v, depth};
		}

		public String describe() {
			return "sun=" + round(this.sunX) + "," + round(this.sunY) + "," + round(this.sunZ)
					+ " centre=" + round(this.centreX) + "," + round(this.centreY) + ","
					+ round(this.centreZ) + " extents=" + round(this.extentX) + ","
					+ round(this.extentY) + " depthRange=" + round(this.depthRange);
		}
	}

	private HdShadowMap() {
	}

	/** Builds a shadow view from a sun direction and a world-space centre. */
	public static ShadowView select(float[] sunDirection, float centreX, float centreY,
			float centreZ, float extentX, float extentY, float depthRange) {
		float dirX = DEFAULT_SUN_X;
		float dirY = DEFAULT_SUN_Y;
		float dirZ = DEFAULT_SUN_Z;
		if (sunDirection != null && sunDirection.length >= 3) {
			float x = sunDirection[0];
			float y = sunDirection[1];
			float z = sunDirection[2];
			if (isFinite(x) && isFinite(y) && isFinite(z)) {
				float length = (float) Math.sqrt(x * x + y * y + z * z);
				if (length > 0.0001F) {
					dirX = x / length;
					dirY = y / length;
					dirZ = z / length;
				}
			}
		}
		if (dirY < 0.0F) {
			dirX = -dirX;
			dirY = -dirY;
			dirZ = -dirZ;
		}
		// right = normalize(worldUp x dir); when the sun is near vertical, pick X.
		float rx = dirZ;
		float ry = 0.0F;
		float rz = -dirX;
		float rightLength = (float) Math.sqrt(rx * rx + ry * ry + rz * rz);
		if (rightLength < 0.0001F) {
			rx = 1.0F;
			ry = 0.0F;
			rz = 0.0F;
			rightLength = 1.0F;
		}
		rx /= rightLength;
		ry /= rightLength;
		rz /= rightLength;
		// up = dir x right (unit length because dir and right are orthonormal).
		float ux = dirY * rz - dirZ * ry;
		float uy = dirZ * rx - dirX * rz;
		float uz = dirX * ry - dirY * rx;
		float upLength = (float) Math.sqrt(ux * ux + uy * uy + uz * uz);
		if (upLength < 0.0001F) {
			ux = 0.0F;
			uy = 1.0F;
			uz = 0.0F;
		} else {
			ux /= upLength;
			uy /= upLength;
			uz /= upLength;
		}
		float safeExtentX = extentX > 0.0001F ? extentX : SCENE_EXTENT;
		float safeExtentY = extentY > 0.0001F ? extentY : SCENE_EXTENT;
		float safeDepth = depthRange > 0.0001F ? depthRange : SCENE_DEPTH_RANGE;
		return new ShadowView(dirX, dirY, dirZ, rx, ry, rz, ux, uy, uz,
				centreX, centreY, centreZ, safeExtentX, safeExtentY, safeDepth);
	}

	/** Scene shadow view centred on the camera position from the view matrix. */
	public static ShadowView forScene(float[] sunDirection, float[] cameraView) {
		return forScene(sunDirection, cameraView, 0, 0);
	}

	/** Anchor the sampling grid to world space, including across scene rebuilds. */
	static ShadowView forScene(float[] sunDirection, float[] cameraView, int baseX, int baseY) {
		float[] centre = cameraPosition(cameraView);
		ShadowView v = select(sunDirection, centre[0], centre[1], centre[2],
				SCENE_EXTENT, SCENE_EXTENT, SCENE_DEPTH_RANGE);
		double x = baseX * 128.0 + centre[0];
		double y = centre[1];
		double z = baseY * 128.0 + centre[2];
		// Quantize only the two projected axes. Keep depth continuous.
		float dx = snapOffset(x * v.rightX + y * v.rightY + z * v.rightZ);
		float dy = snapOffset(x * v.upX + y * v.upY + z * v.upZ);
		return new ShadowView(v.sunX, v.sunY, v.sunZ, v.rightX, v.rightY, v.rightZ, v.upX, v.upY, v.upZ,
				v.centreX + dx * v.rightX + dy * v.upX,
				v.centreY + dx * v.rightY + dy * v.upY,
				v.centreZ + dx * v.rightZ + dy * v.upZ,
				v.extentX, v.extentY, v.depthRange);
	}

	private static float snapOffset(double coordinate) {
		double step = 2.0 * SCENE_EXTENT / SIZE;
		return (float) (Math.round(coordinate / step) * step - coordinate);
	}

	/** World-space camera position from a column-major view matrix (inverse of origin). */
	public static float[] cameraPosition(float[] view) {
		if (view == null || view.length < 16) {
			return new float[] {0.0F, 0.0F, 0.0F};
		}
		float tx = view[12];
		float ty = view[13];
		float tz = view[14];
		return new float[] {
			-(view[0] * tx + view[1] * ty + view[2] * tz),
			-(view[4] * tx + view[5] * ty + view[6] * tz),
			-(view[8] * tx + view[9] * ty + view[10] * tz)
		};
	}

	/** Multiplies two column-major 4x4 matrices. */
	public static float[] multiply(float[] left, float[] right) {
		if (left == null || right == null || left.length < 16 || right.length < 16) {
			return identity();
		}
		float[] out = new float[16];
		for (int column = 0; column < 4; column++) {
			for (int row = 0; row < 4; row++) {
				float sum = 0.0F;
				for (int k = 0; k < 4; k++) {
					sum += left[k * 4 + row] * right[column * 4 + k];
				}
				out[column * 4 + row] = sum;
			}
		}
		return out;
	}

	/** Inverts a column-major affine 4x4 matrix (last row 0,0,0,1). */
	public static float[] invertAffine(float[] matrix) {
		if (matrix == null || matrix.length < 16) {
			return identity();
		}
		float a00 = matrix[0];
		float a01 = matrix[4];
		float a02 = matrix[8];
		float a10 = matrix[1];
		float a11 = matrix[5];
		float a12 = matrix[9];
		float a20 = matrix[2];
		float a21 = matrix[6];
		float a22 = matrix[10];
		float det = a00 * (a11 * a22 - a12 * a21)
				- a01 * (a10 * a22 - a12 * a20)
				+ a02 * (a10 * a21 - a11 * a20);
		if (det > -0.0000001F && det < 0.0000001F) {
			return identity();
		}
		float invDet = 1.0F / det;
		float i00 = (a11 * a22 - a12 * a21) * invDet;
		float i01 = (a02 * a21 - a01 * a22) * invDet;
		float i02 = (a01 * a12 - a02 * a11) * invDet;
		float i10 = (a12 * a20 - a10 * a22) * invDet;
		float i11 = (a00 * a22 - a02 * a20) * invDet;
		float i12 = (a02 * a10 - a00 * a12) * invDet;
		float i20 = (a10 * a21 - a11 * a20) * invDet;
		float i21 = (a01 * a20 - a00 * a21) * invDet;
		float i22 = (a00 * a11 - a01 * a10) * invDet;
		float tx = matrix[12];
		float ty = matrix[13];
		float tz = matrix[14];
		return new float[] {
			i00, i10, i20, 0.0F,
			i01, i11, i21, 0.0F,
			i02, i12, i22, 0.0F,
			-(i00 * tx + i01 * ty + i02 * tz),
			-(i10 * tx + i11 * ty + i12 * tz),
			-(i20 * tx + i21 * ty + i22 * tz),
			1.0F
		};
	}

	public static float[] identity() {
		return new float[] {
			1.0F, 0.0F, 0.0F, 0.0F,
			0.0F, 1.0F, 0.0F, 0.0F,
			0.0F, 0.0F, 1.0F, 0.0F,
			0.0F, 0.0F, 0.0F, 1.0F
		};
	}

	private static boolean isFinite(float value) {
		return !Float.isNaN(value) && !Float.isInfinite(value);
	}

	private static float round(float value) {
		return Math.round(value * 1000.0F) / 1000.0F;
	}
}
