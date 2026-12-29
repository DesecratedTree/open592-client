package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("117 HD terrain material gate")
class HdMaterialMapTest {
	@ParameterizedTest
	@CsvSource({"-1,true,false,true", "-1,false,false,false", "-1,true,true,false",
			"276,true,false,false", "669,true,false,false", "9999,true,false,false"})
	void onlyOpaqueUntexturedModelsGetDepthOnlyDraws(int id, boolean normals, boolean alpha, boolean casts) {
		assertEquals(casts, HdMaterialMap.castsUntextured(id, normals, alpha));
	}

	@Test
	@DisplayName("unverified material IDs default to OTHER so they stay native")
	void classify_shouldDefaultToOther() {
		assertEquals(HdMaterialCategory.OTHER, HdMaterialMap.classify(-1));
		assertEquals(HdMaterialCategory.OTHER, HdMaterialMap.classify(0));
		assertEquals(HdMaterialCategory.OTHER, HdMaterialMap.classify(15));
		assertEquals(HdMaterialCategory.OTHER, HdMaterialMap.classify(99999));
	}

	@ParameterizedTest(name = "id={0} -> {1}")
	@CsvSource({
		"276, GRASS",
		"43, STONE",
		"301, STONE",
		"507, STONE",
		"600, STONE",
		"154, PATH",
		"181, PATH",
		"197, PATH",
		"499, PATH",
		"508, PATH",
		"512, PATH"
	})
	@DisplayName("recorded 592 material IDs map to their verified category")
	void classify_shouldMapRecordedIds(int materialId, HdMaterialCategory expected) {
		assertEquals(expected, HdMaterialMap.classify(materialId));
	}

	@ParameterizedTest(name = "id={0}, waterDepth={1}, waterIntensity={2} -> shadeable={3}")
	@CsvSource({
		"-1, 0, 0, false",
		"0, 0, 0, true",
		"42, 0, 0, true",
		"42, 1, 0, false",
		"42, 0, 1, false",
		"42, 8, 4, false",
		"276, 0, 0, true",
		"600, 0, 0, true",
		"508, 0, 0, true",
		"508, 0, 1, false"
	})
	@DisplayName("only textured, non-water terrain layers are shadeable")
	void isShadeableTerrain_shouldGateWaterAndUntextured(int materialId, int waterDepth,
			int waterIntensity, boolean expected) {
		assertEquals(expected, HdMaterialMap.isShadeableTerrain(materialId, waterDepth, waterIntensity));
	}

	@ParameterizedTest(name = "model id={0} hasNormals={1} -> shadeable={2}")
	@CsvSource({
		"276, true, true",
		"43, true, true",
		"301, true, true",
		"507, true, true",
		"600, true, true",
		"154, true, true",
		"181, true, true",
		"197, true, true",
		"499, true, true",
		"508, true, true",
		"512, true, true",
		"276, false, false",
		"43, false, false",
		"-1, true, false",
		"-276, true, false",
		"0, true, false",
		"1, true, false",
		"17, true, false",
		"99999, true, false"
	})
	@DisplayName("only verified opaque models with normals enter the HD model pass")
	void isShadeableModel_shouldGateNormalsAndVerifiedMaterials(int materialId, boolean hasNormals,
			boolean expected) {
		assertEquals(expected, HdMaterialMap.isShadeableModel(materialId, hasNormals));
	}

	@Test
	@DisplayName("model batches with face alpha stay native for translucent ordering")
	void isShadeableModel_shouldRejectFaceAlpha() {
		assertFalse(HdMaterialMap.isShadeableModel(276, true, true));
		assertFalse(HdMaterialMap.isShadeableModel(600, true, true));
		assertFalse(HdMaterialMap.isShadeableModel(276, false, true));
		assertFalse(HdMaterialMap.isShadeableModel(276, true, false) == false);
		assertTrue(HdMaterialMap.isShadeableModel(276, true, false));
		assertTrue(HdMaterialMap.isShadeableModel(154, true));
	}

	@Test
	@DisplayName("plain opaque tiles use their own texture even without a category")
	void plainOpaqueMaterialsKeepTheirTexture() {
		assertTrue(HdMaterialMap.isShadeableTerrain(408, 0, 0, true, 0, 0, 0));
		assertEquals(0.0F, HdTerrainMaterial.normalStrength(408));
		assertFalse(HdMaterialMap.isShadeableTerrain(408, 0, 0, false, 0, 0, 0));
		assertFalse(HdMaterialMap.isShadeableTerrain(669, 0, 0, true, 4, 0, 0));
		assertFalse(HdMaterialMap.isShadeableTerrain(408, 0, 0, true, 0, 1, 0));
	}

	@Test
	@DisplayName("unclassified IDs are not assumed to be water")
	void isShadeableTerrain_shouldRejectWaterCategory() {
		assertFalse(HdMaterialMap.classify(0) == HdMaterialCategory.WATER);
		assertTrue(HdMaterialMap.isShadeableTerrain(15, 0, 0));
	}
}
