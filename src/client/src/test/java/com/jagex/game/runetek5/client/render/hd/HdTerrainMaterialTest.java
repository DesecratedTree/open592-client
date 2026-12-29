package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("117 HD terrain material normal maps and texel size")
class HdTerrainMaterialTest {
	@Test
	void variantMatchesFirstJavaRandomSampleAcrossSceneBasesAndPlanes() {
		for (int plane = 0; plane < 4; plane++) {
			for (int x : new int[] {0, 3168, 3222, 16383}) {
				for (int y : new int[] {0, 3219, 9728, 16383}) {
					long key = (31L * x + y) * 31L + plane;
					assertEquals(new java.util.Random(key).nextInt() >>> 1,
							HdTerrainMaterial.variantSeed(x, y, plane));
				}
			}
		}
	}

	@ParameterizedTest(name = "id={0} -> normalStrength={1}")
	@CsvSource({
		"276, 0.85",
		"43, 0.65",
		"301, 0.65",
		"507, 0.65",
		"600, 0.65",
		"154, 0.50",
		"181, 0.50",
		"197, 0.50",
		"499, 0.50",
		"508, 0.50",
		"512, 0.50"
	})
	@DisplayName("recorded grass, stone and path IDs get a normal map strength")
	void normalStrength_shouldMatchRecordedCategory(int materialId, float expected) {
		assertEquals(expected, HdTerrainMaterial.normalStrength(materialId), 0.0001F);
	}

	@Test
	@DisplayName("unknown, negative and water-like IDs get no normal map")
	void normalStrength_shouldBeZeroForUnknownMaterials() {
		assertEquals(0.0F, HdTerrainMaterial.normalStrength(-1), 0.0F);
		assertEquals(0.0F, HdTerrainMaterial.normalStrength(-276), 0.0F);
		assertEquals(0.0F, HdTerrainMaterial.normalStrength(0), 0.0F);
		assertEquals(0.0F, HdTerrainMaterial.normalStrength(1), 0.0F);
		assertEquals(0.0F, HdTerrainMaterial.normalStrength(137), 0.0F);
		assertEquals(0.0F, HdTerrainMaterial.normalStrength(651), 0.0F);
		assertEquals(0.0F, HdTerrainMaterial.normalStrength(99999), 0.0F);
		assertFalse(HdMaterialMap.isVerified(276 * -1));
	}

	@Test
	void variantsRequireHdGroundAndVerifiedUnderlays() {
		for (int id : new int[]{276, 312, 495, 519, 520}) {
			assertEquals(HdTerrainMaterial.GRASS_VARIANTS, HdTerrainMaterial.variants(id, true));
			assertEquals(0, HdTerrainMaterial.variants(id, false));
			assertTrue(HdTerrainMaterial.isGrass(id));
			assertFalse(HdTerrainMaterial.isDirt(id));
		}
		for (int id : new int[]{154, 197, 510, 512, 517}) {
			assertEquals(HdTerrainMaterial.DIRT_VARIANTS, HdTerrainMaterial.variants(id, true));
			assertEquals(0, HdTerrainMaterial.variants(id, false));
			assertTrue(HdTerrainMaterial.isDirt(id));
			assertFalse(HdTerrainMaterial.isGrass(id));
		}
		for (int id : new int[]{-1, 1, 43, 181, 499, 508, 515, 99999}) {
			assertEquals(0, HdTerrainMaterial.variants(id, true));
			assertEquals(0, HdTerrainMaterial.groupSize(id));
			assertEquals(-1, HdTerrainMaterial.variantSlot(id, 3200, 3200, 0));
		}
		assertEquals(HdGroundTextures.Material.GRAVEL, HdGroundTextures.material(515));
	}

	@Test
	void variantSlotMatchesUpstreamGroundGroupSelection() {
		// Upstream GroundMaterial.getRandomMaterial takes the 31-bit sample
		// modulo the group entry count. Both pinned groups have three entries.
		for (int id : new int[]{276, 312, 495, 519, 520, 154, 197, 510, 512, 517}) {
			int size = HdTerrainMaterial.groupSize(id);
			assertEquals(3, size);
			for (int plane = 0; plane < 4; plane++) {
				for (int x : new int[]{0, 3168, 3222, 16383}) {
					for (int y : new int[]{0, 3219, 9728, 16383}) {
						long hash = ((long) x * 31L + y) * 31L + plane;
						long seed = (hash ^ 0x5DEECE66DL) & ((1L << 48) - 1);
						seed = (seed * 0x5DEECE66DL + 0xBL) & ((1L << 48) - 1);
						int r = (int) (seed >>> 17);
						assertEquals(r % size, HdTerrainMaterial.variantSlot(id, x, y, plane));
					}
				}
			}
		}
	}

	@Test
	void sharedOrUnderlayGravelKeepsNativeCoverage() {
		for (int id : new int[]{499, 508}) {
			assertTrue(HdTerrainMaterial.pathOverlay(id, true));
			assertFalse(HdTerrainMaterial.pathOverlay(id, false));
		}
		for (int id : new int[]{181, 425, 515, 276}) assertFalse(HdTerrainMaterial.pathOverlay(id, true));
	}

	@Test
	void layerWeightPreservesSharesAcrossDrawOrders() {
		checkShares(new float[]{.2F, .3F, .5F}, new float[3], new float[]{.2F, .3F, .5F});
		checkShares(new float[3], new float[]{.2F, .3F, .5F}, new float[]{.2F, .3F, .5F});
		checkShares(new float[]{.2F, 0, 0}, new float[]{0, .3F, .5F}, new float[]{.4F, .225F, .375F});
		checkShares(new float[]{.2F, 0, 0}, new float[]{.3F, 0, .5F}, new float[]{.625F, 0, .375F});
		checkShares(new float[]{.3F, .2F, 0}, new float[]{0, 0, .5F}, new float[]{.6F, .4F, 0});
	}

	private static void checkShares(float[] under, float[] over, float[] expected) {
		for (int first = 0; first < 3; first++) {
			for (int step = 1; step <= 2; step++) {
				float[] result = new float[3];
				float u = 0, o = 0;
				for (int draw = 0; draw < 3; draw++) {
					int i = (first + step * draw) % 3;
					u += under[i];
					o += over[i];
					float alpha = HdTerrainMaterial.layerWeight(under[i], over[i], u, o, over[0] + over[1] + over[2]);
					for (int j = 0; j < 3; j++) result[j] *= 1 - alpha;
					result[i] += alpha;
				}
				for (int j = 0; j < 3; j++) assertEquals(expected[j], result[j], 1E-5F);
			}
		}
	}

	@Test
	void uvScaleUsesNativeLayerScaleAndFallsBackToOneTile() {
		assertEquals(128.0F, HdTerrainMaterial.uvScale(128.0F), 0.0F);
		assertEquals(256.0F, HdTerrainMaterial.uvScale(256.0F), 0.0F);
		assertEquals(192.0F, HdTerrainMaterial.uvScale(192.0F), 0.0F);
		assertEquals(128.0F, HdTerrainMaterial.uvScale(0.0F), 0.0F);
		assertEquals(128.0F, HdTerrainMaterial.uvScale(-64.0F), 0.0F);
	}

	@Test
	void texelSpacingMatchesNativeUploads() {
		assertEquals(1.0F / 64, HdTerrainMaterial.texelSize(true, 128));
		assertEquals(1.0F / 128, HdTerrainMaterial.texelSize(false, 128));
		assertEquals(1.0F / 256, HdTerrainMaterial.texelSize(false, 256));
		assertFalse(HdTerrainMaterial.isAnimated(0, 0));
		assertTrue(HdTerrainMaterial.isAnimated(-1, 0));
		assertTrue(HdTerrainMaterial.isAnimated(0, 1));
	}
}
