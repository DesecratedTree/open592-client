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
