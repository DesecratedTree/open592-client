package com.jagex.game.runetek5.client.render.hd;

/**
 * Pure reference math for the 117 HD terrain normal map and seam wrapping.
 *
 * <p>The fragment shader computes the same wrapped neighbor samples on the
 * GPU. This class is the CPU reference so tests can prove seam continuity and
 * flat fallbacks without a GL context.</p>
 */
public final class HdNormalMap {

	private HdNormalMap() {
	}

	/** Positive modulo so negative texture coordinates wrap to the tile edge. */
	public static int wrap(int coordinate, int size) {
		if (size <= 0) {
			throw new IllegalArgumentException("size must be positive");
		}
		int wrapped = coordinate % size;
		return wrapped < 0 ? wrapped + size : wrapped;
	}

	/** Fractional part in [0, 1), matching GLSL {@code uv - floor(uv)}. */
	public static float wrapUv(float coordinate) {
		return coordinate - (float) Math.floor(coordinate);
	}

	/** Wrapped height sample in [0, 1] from an 8-bit luminance tile. */
	public static float heightAt(byte[] heights, int size, int x, int y) {
		if (heights == null || heights.length < size * size) {
			return 0.5F;
		}
		int index = wrap(y, size) * size + wrap(x, size);
		return (heights[index] & 0xFF) / 255.0F;
	}

	/**
	 * Builds tangent-space normals ({@code x, y, z} per texel) from a height
	 * tile. All neighbor samples wrap at the tile edge, so the first and last
	 * rows and columns meet without a seam. A missing or flat tile returns
	 * straight-up normals regardless of strength.
	 */
	public static float[] generate(byte[] heights, int size, float strength) {
		if (size <= 0) {
			throw new IllegalArgumentException("size must be positive");
		}
		float[] normals = new float[size * size * 3];
		boolean valid = heights != null && heights.length >= size * size;
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				float nx = 0.0F;
				float ny = 0.0F;
				if (valid && strength > 0.0F) {
					float left = heightAt(heights, size, x - 1, y);
					float right = heightAt(heights, size, x + 1, y);
					float down = heightAt(heights, size, x, y - 1);
					float up = heightAt(heights, size, x, y + 1);
					nx = (left - right) * strength;
					ny = (down - up) * strength;
				}
				float length = (float) Math.sqrt(nx * nx + ny * ny + 1.0F);
				int out = (y * size + x) * 3;
				normals[out] = nx / length;
				normals[out + 1] = ny / length;
				normals[out + 2] = 1.0F / length;
			}
		}
		return normals;
	}

	/** Approximates shader luminance as an 8-bit height tile for {@link #generate}. */
	public static byte[] heightsFromArgb(int[] argbPixels, int size) {
		byte[] heights = new byte[size * size];
		if (argbPixels == null || argbPixels.length < size * size) {
			for (int i = 0; i < heights.length; i++) {
				heights[i] = (byte) 128;
			}
			return heights;
		}
		for (int i = 0; i < heights.length; i++) {
			int argb = argbPixels[i];
			int luminance = (((argb >> 16) & 0xFF) * 77 + ((argb >> 8) & 0xFF) * 150 + (argb & 0xFF) * 29) >> 8;
			heights[i] = (byte) luminance;
		}
		return heights;
	}
}
