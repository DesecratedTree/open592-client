package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD gating truth table")
class HdPlanTest {

	private static final HdCapabilities FULL = new HdCapabilities(4, 6, true, true, true, true, true, true, true);

	private static final HdCapabilities SHADERS_ONLY = new HdCapabilities(2, 1, true, true, true, false, false, false, false);

	private static final HdSettings ALL_ON = new HdSettings(true, true, true, true, true, 100, 100);

	@Test
	@DisplayName("disabled request gates every feature off even with full capabilities")
	void plan_shouldBeEmpty_whenDisabled() {
		assertEquals(HdPlan.NONE, HdPlan.plan(HdSettings.DISABLED, FULL));
		HdSettings disabledAllOn = new HdSettings(false, true, true, true, true, 100, 100);
		assertEquals(HdPlan.NONE, HdPlan.plan(disabledAllOn, FULL));
	}

	@Test
	@DisplayName("enabled request without shaders falls back to the native path")
	void plan_shouldBeEmpty_whenNoShaders() {
		assertEquals(HdPlan.NONE, HdPlan.plan(ALL_ON, HdCapabilities.NONE));
	}

	@Test
	@DisplayName("enabled terrain alone only turns on terrain")
	void plan_shouldEnableOnlyRequestedFeatures() {
		HdSettings terrainOnly = new HdSettings(true, true, false, false, false, 100, 100);
		HdPlan plan = HdPlan.plan(terrainOnly, FULL);
		assertTrue(plan.isTerrain());
		assertFalse(plan.isModels());
		assertFalse(plan.isWater());
		assertFalse(plan.isShadows());
		assertFalse(plan.isLights());
		assertEquals("terrain", plan.describe());
	}

	@Test
	@DisplayName("terrain works on shaders-only contexts")
	void plan_shouldEnableTerrain_whenShadersOnly() {
		HdSettings terrainOnly = new HdSettings(true, true, false, false, false, 100, 100);
		HdPlan plan = HdPlan.plan(terrainOnly, SHADERS_ONLY);
		assertTrue(plan.isTerrain());
	}

	@Test
	@DisplayName("all requested features enable terrain, models, water, shadows and lights")
	void plan_shouldEnableAllFeatures() {
		HdPlan plan = HdPlan.plan(ALL_ON, FULL);
		assertTrue(plan.isAnyEnabled());
		assertTrue(plan.isTerrain());
		assertTrue(plan.isModels());
		assertTrue(plan.isWater());
		assertTrue(plan.isShadows());
		assertTrue(plan.isLights());
		assertEquals("terrain,models,water,shadows,lights", plan.describe());
	}

	@Test
	@DisplayName("terrain, models and point lights work on a shaders-only context without shadows")
	void plan_shouldEnableTerrainOnly() {
		HdPlan plan = HdPlan.plan(ALL_ON, SHADERS_ONLY);
		assertTrue(plan.isLights());
		assertFalse(plan.isShadows());
		assertEquals("terrain,models,water,lights", plan.describe());
	}

	@Test
	@DisplayName("removing shadows keeps terrain, models and lights")
	void withoutShadows_shouldRetainLights() {
		HdPlan plan = HdPlan.plan(ALL_ON, FULL).withoutShadows();
		assertFalse(plan.isShadows());
		assertTrue(plan.isLights());
		assertTrue(plan.isTerrain());
		assertTrue(plan.isModels());
		assertEquals("terrain,models,water,lights", plan.describe());
	}

	@Test
	@DisplayName("point lights require the shadows toggle and terrain or models")
	void plan_shouldKeepLightsOff_whenNotRequested() {
		HdSettings lightsOff = new HdSettings(true, true, true, false, false, 100, 100);
		HdPlan plan = HdPlan.plan(lightsOff, FULL);
		assertFalse(plan.isLights());
		assertEquals("terrain,models", plan.describe());
	}

	@Test
	@DisplayName("water alone accepts lights until its pass is dropped")
	void plan_dropsWaterLightsWithLastReceiver() {
		HdSettings noTerrainOrModels = new HdSettings(true, false, false, true, true, 100, 100);
		HdPlan plan = HdPlan.plan(noTerrainOrModels, FULL);
		assertTrue(plan.isWater());
		assertFalse(plan.withoutWater().isAnyEnabled());
		assertTrue(plan.isLights());
		assertFalse(plan.isShadows());
	}

	@Test
	@DisplayName("lightning requires rain, shaders and a visible receiver")
	void plan_shouldGateLightning() {
		HdSettings lightning = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 50, 0, 60);
		HdPlan plan = HdPlan.plan(lightning, SHADERS_ONLY);
		assertTrue(plan.isRain());
		assertTrue(plan.isLightning());
		assertEquals("terrain,rain,lightning", plan.describe());
		assertEquals(HdPlan.NONE, HdPlan.plan(lightning, HdCapabilities.NONE));
		assertFalse(plan.withoutRain().isLightning());
		assertTrue(plan.withoutWater().withoutPost().withoutShadows().isLightning());
		HdSettings noRain = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 60);
		assertFalse(HdPlan.plan(noRain, SHADERS_ONLY).isLightning());
		HdSettings noReceiver = new HdSettings(true, false, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 50, 0, 60);
		HdPlan rainOnly = HdPlan.plan(noReceiver, SHADERS_ONLY);
		assertTrue(rainOnly.isRain());
		assertFalse(rainOnly.isLightning());
		HdSettings skyOnly = new HdSettings(true, false, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, HdSettings.Sky.CLOUDY, -1, 0, 0, 50, 0, 60);
		HdPlan skyPlan = HdPlan.plan(skyOnly, SHADERS_ONLY);
		assertTrue(skyPlan.isSky() && skyPlan.isLightning());
		assertEquals("sky,rain,lightning", skyPlan.describe());
		assertFalse(skyPlan.withoutSky().isLightning());
	}

	@Test
	@DisplayName("water sun and moon reflections require the water pass")
	void plan_shouldGateWaterSpecular() {
		HdSettings on = new HdSettings(true, false, false, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, true);
		HdPlan plan = HdPlan.plan(on, SHADERS_ONLY);
		assertTrue(plan.isWater());
		assertTrue(plan.isWaterSpecular());
		assertEquals("water,waterSpecular", plan.describe());
		assertFalse(plan.withoutWater().isWaterSpecular());
		assertFalse(plan.withoutWater().isAnyEnabled());
		assertFalse(plan.withoutSky().isWaterSpecular());
		assertTrue(plan.withoutSky().isWater());
		assertEquals(HdPlan.NONE, HdPlan.plan(on, HdCapabilities.NONE));
		HdSettings off = new HdSettings(true, false, false, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false);
		assertFalse(HdPlan.plan(off, SHADERS_ONLY).isWaterSpecular());
		HdSettings noWater = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, true);
		assertFalse(HdPlan.plan(noWater, SHADERS_ONLY).isWaterSpecular());
	}

	@Test
	@DisplayName("models stay off when only terrain is requested")
	void plan_shouldKeepModelsOff_whenNotRequested() {
		HdSettings modelsOff = new HdSettings(true, true, false, false, false, 100, 100);
		HdPlan plan = HdPlan.plan(modelsOff, FULL);
		assertTrue(plan.isTerrain());
		assertFalse(plan.isModels());
		assertEquals("terrain", plan.describe());
	}
}
