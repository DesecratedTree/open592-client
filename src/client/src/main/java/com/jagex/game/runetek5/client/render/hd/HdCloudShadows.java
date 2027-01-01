package com.jagex.game.runetek5.client.render.hd;

/** One world-anchored cloud field for the sky, direct light, water and reflected geometry. */
final class HdCloudShadows {
	static final int X_TILES = 16;
	static final int Z_TILES = 12;
	private static final int PERIOD = 32;

	float x, z, strength;
	float eyeX, eyeY, eyeZ;
	final float[] rotation = new float[9];

	// Wrap the base in tile units before converting to float. A scene rebase changes
	// local coordinates by the opposite amount, leaving the sampled cloud unchanged.
	static float phase(int baseTile, int tilesPerCell) {
		return Math.floorMod(baseTile, PERIOD * tilesPerCell) / (float) tilesPerCell;
	}

	void prepare(HdSettings settings, HdEnvironment env, float[] camera, float drift) {
		strength = settings.cloudShadows * 0.01f;
		if (strength == 0) return;
		x = phase(env.getRegionX(), X_TILES) + drift;
		z = phase(env.getRegionY(), Z_TILES);
		eyeX = HdGroundMist.cameraCoordinate(camera, 0);
		eyeY = HdGroundMist.cameraCoordinate(camera, 4);
		eyeZ = HdGroundMist.cameraCoordinate(camera, 8);
		for (int i = 0; i < 3; i++) System.arraycopy(camera, i * 4, rotation, i * 3, 3);
	}
}
