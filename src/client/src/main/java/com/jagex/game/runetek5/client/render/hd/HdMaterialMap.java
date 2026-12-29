package com.jagex.game.runetek5.client.render.hd;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Maps 592 material IDs to the category the HD material path uses.
 *
 * <p>Only IDs recorded from the native 592 material provider are mapped. The
 * {@code tools/verify/PhaseFiveCheck} HD recorder reads floor overlay group 4,
 * resolves each referenced material through {@code materialProvider}
 * ({@code Js5TextureSource}) and saves its native tile to
 * {@code build/hd-verify/materials}. The IDs below match those 64x64 tiles:</p>
 *
 * <ul>
 * <li>GRASS: 276 (green grass blade tile; floor overlay 28).</li>
 * <li>STONE: 43, 301, 507, 600 (grey/white stone paving, block and slab
 * tiles).</li>
 * <li>PATH: 154, 181, 197, 499, 508, 512 (beige/sandy gravel and dirt path
 * tiles).</li>
 * </ul>
 *
 * <p>Any other material, including water and snow, stays
 * {@link HdMaterialCategory#OTHER}. No ID is assumed from another cache
 * revision.</p>
 */
public final class HdMaterialMap {

	private static final Map<Integer, HdMaterialCategory> VERIFIED_592;

	static {
		Map<Integer, HdMaterialCategory> verified = new HashMap<>();
		verified.put(276, HdMaterialCategory.GRASS);
		for (int id : new int[]{43, 301, 507, 600}) {
			verified.put(id, HdMaterialCategory.STONE);
		}
		for (int id : new int[] {154, 181, 197, 499, 508, 512}) {
			verified.put(id, HdMaterialCategory.PATH);
		}
		VERIFIED_592 = Collections.unmodifiableMap(verified);
	}

	private HdMaterialMap() {
	}

	public static HdMaterialCategory classify(int materialId) {
		HdMaterialCategory category = VERIFIED_592.get(materialId);
		return category == null ? HdMaterialCategory.OTHER : category;
	}

	/** True only for a material ID recorded from the native 592 provider. */
	public static boolean isVerified(int materialId) {
		return VERIFIED_592.containsKey(materialId);
	}

	static boolean castsUntextured(int materialId, boolean hasNormals, boolean faceAlpha) {
		return materialId == -1 && hasNormals && !faceAlpha;
	}

	/**
	 * Model batches shade only when they have normals and a verified opaque
	 * 592 material. Untextured, unknown and water batches keep the native draw.
	 */
	public static boolean isShadeableModel(int materialId, boolean hasNormals) {
		return isShadeableModel(materialId, hasNormals, false);
	}

	/**
	 * Model batches with face alpha stay native so their translucent draw order
	 * is unchanged; the two-argument form treats them as opaque.
	 */
	public static boolean isShadeableModel(int materialId, boolean hasNormals, boolean faceAlpha) {
		if (!hasNormals || faceAlpha || materialId < 0) {
			return false;
		}
		HdMaterialCategory category = VERIFIED_592.get(materialId);
		return category != null && category != HdMaterialCategory.WATER;
	}

	/** Unknown IDs may use their own opaque texture but never a guessed normal map. */
	public static boolean isShadeableTerrain(int materialId, int waterDepth, int waterIntensity,
			boolean opaque, int effect, int flowS, int flowT) {
		return opaque && effect == 0 && !HdTerrainMaterial.isAnimated(flowS, flowT)
				&& isShadeableTerrain(materialId, waterDepth, waterIntensity);
	}

	public static boolean isShadeableTerrain(int materialId, int waterDepth, int waterIntensity) {
		if (materialId < 0) {
			return false;
		}
		if (waterDepth != 0 || waterIntensity != 0) {
			return false;
		}
		return classify(materialId) != HdMaterialCategory.WATER;
	}
}
