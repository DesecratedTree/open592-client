package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class HdWetGroundTest {
	@ParameterizedTest
	@CsvSource({"276,GRASS", "519,GRASS", "154,DIRT", "517,DIRT", "181,PATH", "43,STONE", "-1,DRY", "99999,DRY"})
	void recordedMaterials(int id, HdWetGround expected) {
		assertEquals(expected, HdWetGround.material(id));
	}

	@ParameterizedTest
	@CsvSource({"STONE,0.25", "PATH,0.35", "DIRT,0.55"})
	void poolsGrowFromMaterialThresholdAndSaturate(HdWetGround ground, float onset) {
		assertEquals(0f, ground.pooling(-1));
		assertEquals(0f, ground.pooling(onset));
		assertEquals(0.5f, ground.pooling((1 + onset) / 2), 0.00001f);
		assertEquals(1f, ground.pooling(1));
		assertEquals(1f, ground.pooling(2));
	}

	@Test
	void grassAndUnknownSurfacesNeverPool() {
		assertEquals(0f, HdWetGround.GRASS.pooling(1));
		assertEquals(0f, HdWetGround.DRY.pooling(1));
	}

	@Test
	void porousSurfacesAbsorbMoreLightAndReflectLess() {
		assertEquals(0f, HdWetGround.DRY.darkening);
		assertEquals(0f, HdWetGround.DRY.sheen);
		assertTrue(HdWetGround.DIRT.darkening > HdWetGround.STONE.darkening);
		assertTrue(HdWetGround.GRASS.sheen < HdWetGround.DIRT.sheen);
		assertTrue(HdWetGround.DIRT.sheen < HdWetGround.PATH.sheen);
		assertTrue(HdWetGround.PATH.sheen < HdWetGround.STONE.sheen);
	}
}
