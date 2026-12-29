package com.jagex.game.runetek5.client.render.hd;

/**
 * Terrain material parameters for the verified 592 grass, stone and path IDs.
 *
 * <p>Each draw uses the native material and its interpolated vertex alpha.
 * Grass and dirt follow the upstream RLHD ground material groups: grass uses
 * GRASS_1 (three variants) and dirt uses the three-entry VARIED_DIRT layout.
 * The local client has no licensed replacement images for those groups, so
 * each variant samples a rotated view of the native 592 tile. The variant
 * choice per world tile uses RLHD's Java Random sample modulo group size.</p>
 */
public final class HdTerrainMaterial {

	/** Strength of the tangent-space perturbation per category. */
	public static final float GRASS_NORMAL_STRENGTH = 0.85F;
	public static final float STONE_NORMAL_STRENGTH = 0.65F;
	public static final float PATH_NORMAL_STRENGTH = 0.50F;

	/** Number of variants in the pinned upstream GRASS_1 and VARIED_DIRT groups. */
	public static final int GRASS_VARIANTS = 3;
	public static final int DIRT_VARIANTS = 3;

	private HdTerrainMaterial() {
	}

	/** Normal map strength, or 0 for unknown, negative or unverified IDs. */
	public static float normalStrength(int materialId) {
		if (materialId < 0 || !HdMaterialMap.isVerified(materialId)) {
			return 0.0F;
		}
		switch (HdMaterialMap.classify(materialId)) {
		case GRASS:
			return GRASS_NORMAL_STRENGTH;
		case STONE:
			return STONE_NORMAL_STRENGTH;
		case PATH:
			return PATH_NORMAL_STRENGTH;
		default:
			return 0.0F;
		}
	}

	/** Grass is matte and skips the tangent-space normal map. */
	static boolean isGrass(int materialId) {
		switch (materialId) {
		case 276: case 312: case 495: case 519: case 520: return true;
		default: return false;
		}
	}

	/** Dirt underlay groups keep upstream DIRT_1/DIRT_2 lightness and gloss. */
	static boolean isDirt(int materialId) {
		switch (materialId) {
		case 154: case 197: case 510: case 512: case 517: return true;
		default: return false;
		}
	}

	// The group 1 recorder also found grass and dirt used only by underlays.
	// Keep these local to ground draws so model eligibility stays unchanged.
	static int variants(int materialId, boolean enabled) {
		if (!enabled) return 0;
		if (isGrass(materialId)) return GRASS_VARIANTS;
		if (isDirt(materialId)) return DIRT_VARIANTS;
		return 0;
	}

	/** Number of entries in the upstream ground material group for this ID. */
	static int groupSize(int materialId) {
		if (isGrass(materialId)) return GRASS_VARIANTS;
		if (isDirt(materialId)) return DIRT_VARIANTS;
		return 0;
	}

	// RLHD GroundMaterial at 7084736a takes the first Java Random 31-bit
	// sample modulo the material count. nextInt(count) rounds differently.
	static int variantSeed(int worldX, int worldY, int plane) {
		long key = (worldX * 31L + worldY) * 31L + plane;
		long multiplier = 0x5DEECE66DL;
		return (int) (((key ^ multiplier) * multiplier + 11L) >>> 17) & Integer.MAX_VALUE;
	}

	/**
	 * Upstream GroundMaterial.getRandomMaterial slot for a world tile, or -1
	 * when the material has no ground variant group.
	 */
	static int variantSlot(int materialId, int worldX, int worldY, int plane) {
		int size = groupSize(materialId);
		if (size <= 0) return -1;
		return variantSeed(worldX, worldY, plane) % size;
	}

	// Only these two mapped path IDs occur exclusively as overlays in 592.
	// The shader applies the upstream overlay curve clamp(2w - 1, 0, 1).
	static boolean pathOverlay(int id, boolean enabled) {
		return enabled && (id == 499 || id == 508);
	}

	/** Reference for terrain.frag. Each pass covers its fraction of the running total. */
	public static float layerWeight(float under, float over, float throughUnder, float throughOver,
			float overlayWeight) {
		float overlay = clamp01(overlayWeight);
		float underScale = 1F / Math.max(1F - overlay, 0.5F);
		float overScale = clamp01(2F * overlay - 1F) / Math.max(overlay, 0.5F);
		float total = throughUnder * underScale + throughOver * overScale;
		return total > 0F ? clamp01((under * underScale + over * overScale) / total) : 0F;
	}

	private static float clamp01(float value) {
		return value < 0.0F ? 0.0F : (value > 1.0F ? 1.0F : value);
	}

	/** True when native material animation offsets the texture matrix. */
	public static boolean isAnimated(int flowS, int flowT) {
		return flowS != 0 || flowT != 0;
	}

	/** Match OpenGLTextureCache.method1549, including texture preference changes. */
	public static float texelSize(boolean small, int size) {
		return small ? 1.0F / 64 : 1.0F / Math.max(1, size);
	}

	/**
	 * Native UV scale for a ground layer. GlGroundLayer scales the texture
	 * matrix by 1 / textureScale; HD mapped materials and variants must use
	 * the same divisor instead of a fixed 128, so area overrides such as
	 * 256 or 192 keep their native repeat density.
	 */
	public static float uvScale(float layerScale) {
		return layerScale > 0.0F ? layerScale : 128.0F;
	}
}
