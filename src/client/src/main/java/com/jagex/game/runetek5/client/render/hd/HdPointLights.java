package com.jagex.game.runetek5.client.render.hd;

/**
 * Immutable snapshot of bounded native 592 point lights for HD shading.
 *
 * <p>The native scene light array holds four lights. Each snapshot entry is
 * seven floats: world x, y, z, linear colour r, g, b, and radius. Invalid,
 * zero-radius and dark entries are skipped, and at most four lights are kept.</p>
 */
public final class HdPointLights {

	public static final int MAX_LIGHTS = 4;

	public static final int SCENE_LIGHT_FLOATS = 7;

	public static final HdPointLights NONE = new HdPointLights(new float[0], new float[0], new float[0], 0);

	private final float[] positions;

	private final float[] colours;

	private final float[] radii;

	private final int count;

	private HdPointLights(float[] positions, float[] colours, float[] radii, int count) {
		this.positions = positions;
		this.colours = colours;
		this.radii = radii;
		this.count = count;
	}

	/**
	 * Copies up to {@code maxLights} valid entries from a raw scene snapshot.
	 * Entries must hold {@link #SCENE_LIGHT_FLOATS} floats each.
	 */
	public static HdPointLights select(float[] raw, int available, int maxLights) {
		if (raw == null || available <= 0 || maxLights <= 0) {
			return NONE;
		}
		int entries = Math.min(MAX_LIGHTS, Math.min(available, raw.length / SCENE_LIGHT_FLOATS));
		int limit = Math.min(entries, maxLights);
		float[] positions = new float[limit * 3];
		float[] colours = new float[limit * 3];
		float[] radii = new float[limit];
		int count = 0;
		for (int index = 0; index < entries && count < limit; index++) {
			int offset = index * SCENE_LIGHT_FLOATS;
			float x = raw[offset];
			float y = raw[offset + 1];
			float z = raw[offset + 2];
			float red = raw[offset + 3];
			float green = raw[offset + 4];
			float blue = raw[offset + 5];
			float radius = raw[offset + 6];
			if (!isFinite(x) || !isFinite(y) || !isFinite(z)) {
				continue;
			}
			if (!isFinite(radius) || radius <= 0.0F) {
				continue;
			}
			if (!isFinite(red) || !isFinite(green) || !isFinite(blue)) {
				continue;
			}
			red = Math.max(0.0F, red);
			green = Math.max(0.0F, green);
			blue = Math.max(0.0F, blue);
			if (red + green + blue <= 0.0F) {
				continue;
			}
			int target = count * 3;
			positions[target] = x;
			positions[target + 1] = y;
			positions[target + 2] = z;
			colours[target] = red;
			colours[target + 1] = green;
			colours[target + 2] = blue;
			radii[count] = radius;
			count++;
		}
		if (count == 0) {
			return NONE;
		}
		if (count != limit) {
			positions = java.util.Arrays.copyOf(positions, count * 3);
			colours = java.util.Arrays.copyOf(colours, count * 3);
			radii = java.util.Arrays.copyOf(radii, count);
		}
		return new HdPointLights(positions, colours, radii, count);
	}

	private static boolean isFinite(float value) {
		return !Float.isNaN(value) && !Float.isInfinite(value);
	}

	public int getCount() {
		return this.count;
	}

	public float getX(int index) {
		return this.positions[index * 3];
	}

	public float getY(int index) {
		return this.positions[index * 3 + 1];
	}

	public float getZ(int index) {
		return this.positions[index * 3 + 2];
	}

	public float getRadius(int index) {
		return this.radii[index];
	}

	public float getColourR(int index) {
		return this.colours[index * 3];
	}

	public float getColourG(int index) {
		return this.colours[index * 3 + 1];
	}

	public float getColourB(int index) {
		return this.colours[index * 3 + 2];
	}
}
