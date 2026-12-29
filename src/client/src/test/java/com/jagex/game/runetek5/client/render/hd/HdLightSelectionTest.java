package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdLightSelectionTest {
	@Test
	void profilesKeepObjectAndGraphicsIdsSeparate() {
		assertSame(HdEmitters.CANDLE, HdEmitters.object(37007));
		assertSame(HdEmitters.TORCH, HdEmitters.object(45271));
		assertSame(HdEmitters.HEARTH, HdEmitters.object(45310));
		assertSame(HdEmitters.FIRE, HdEmitters.spell(100));
		assertSame(HdEmitters.WATER, HdEmitters.spell(95));
		assertSame(HdEmitters.EARTH, HdEmitters.spell(1463));
		assertSame(HdEmitters.FIRE, HdEmitters.spell(1465));
		assertNull(HdEmitters.spell(37007));
		assertNull(HdEmitters.object(100));
		assertNull(HdEmitters.spell(-1));
	}

	@Test
	void fireSpellsUseOsrsEmitterProfiles() {
		HdSpellEmitters.Emitter[] cast = HdSpellEmitters.graphic(99);
		assertEquals(2, cast.length);
		assertEquals(0xff0000, cast[0].colour);
		assertEquals(225, cast[0].radius);
		assertEquals(6.0F, cast[0].strength);
		assertEquals(125, cast[0].up);
		assertEquals(50, cast[0].forward);
		assertEquals(0xfc6e03, cast[1].colour);
		assertEquals(110, cast[1].radius);
		assertEquals(60, cast[1].up);

		HdSpellEmitters.Emitter[] strike = HdSpellEmitters.projectile(100);
		assertEquals(1, strike.length);
		assertEquals(0xff0000, strike[0].colour);
		assertEquals(250, strike[0].radius);
		assertEquals(4.2F, strike[0].strength);
		HdSpellEmitters.Emitter[] bolt = HdSpellEmitters.projectile(127);
		assertEquals(2, bolt.length);
		assertEquals(265, bolt[0].radius);
		assertEquals(7.0F, bolt[0].strength);
		assertEquals(-25, bolt[1].up);
		assertEquals(-25, bolt[1].forward);
		assertEquals(0xfc9403, bolt[1].colour);
		assertEquals(2, HdSpellEmitters.projectile(130).length);
		assertEquals(2, HdSpellEmitters.projectile(156).length);
		HdSpellEmitters.Emitter[] surge = HdSpellEmitters.projectile(1465);
		assertEquals(2, surge.length);
		assertEquals(400, surge[0].radius);
		assertEquals(13.8F, surge[0].strength);
		assertEquals(235, surge[1].radius);
		assertEquals(0, HdSpellEmitters.graphic(101).length);
		assertEquals(280, HdSpellEmitters.graphic(128)[0].radius);
		assertEquals(0xff4600, HdSpellEmitters.graphic(128)[0].colour);
		assertEquals(100, HdSpellEmitters.graphic(128)[0].up);
		assertEquals(325, HdSpellEmitters.graphic(131)[0].radius);
		assertEquals(425, HdSpellEmitters.graphic(157)[0].radius);
		assertEquals(425, HdSpellEmitters.graphic(1466)[0].radius);
	}

	@Test
	void waterAndEarthSpellsUseOsrsEmitterProfiles() {
		HdSpellEmitters.Emitter[] waterBlast = HdSpellEmitters.projectile(136);
		assertEquals(1, waterBlast.length);
		assertEquals(0x008cff, waterBlast[0].colour);
		assertEquals(275, waterBlast[0].radius);
		assertEquals(8.8F, waterBlast[0].strength);
		assertEquals(0x0000ff, HdSpellEmitters.graphic(122)[0].colour);
		assertEquals(400, HdSpellEmitters.projectile(1459)[0].radius);
		assertEquals(3, HdSpellEmitters.graphic(1461).length);
		assertEquals(80, HdSpellEmitters.graphic(1461)[0].right);
		assertEquals(-80, HdSpellEmitters.graphic(1461)[1].right);
		assertEquals(100, HdSpellEmitters.graphic(1461)[2].forward);
		HdSpellEmitters.Emitter[] earthSurge = HdSpellEmitters.projectile(1462);
		assertEquals(0x00ff00, earthSurge[0].colour);
		assertEquals(400, earthSurge[0].radius);
		assertEquals(12.5F, earthSurge[0].strength);
	}

	@Test
	void travellingProjectileOutranksNearbyObjectLights() {
		for (int step = 0; step <= 12; step++) {
			lights.begin(0, 0, 0);
			for (int i = 0; i < 4; i++) {
				lights.offer(sources[i], HdLightSelection.OBJECT, i * 40, 0, 0, 0xff8800, 1F, 310);
			}
			int projectileX = step * 128;
			lights.offer(sources[4], HdLightSelection.PROJECTILE, projectileX, 0, 0, 0xff0000, 0.42F, 250);
			HdPointLights active = lights.finish(20);
			assertEquals(1, lights.effects);
			boolean found = false;
			for (int i = 0; i < active.getCount(); i++) found |= active.getX(i) == projectileX;
			assertTrue(found, "projectile light missing at step " + step);
		}
	}

	@Test
	void oneSourceCanContributeMultipleEmitters() {
		lights.begin(0, 0, 0);
		lights.offer(sources[0], 0, HdLightSelection.EFFECT, 0, 0, 0, 0xff0000, 0.6F, 225);
		lights.offer(sources[0], 1, HdLightSelection.EFFECT, 0, 60, 0, 0xfc6e03, 0.4F, 110);
		HdPointLights active = lights.finish(20);
		assertEquals(2, active.getCount());
		assertEquals(2, lights.effects);
	}

	private final HdLightSelection lights = new HdLightSelection();
	private final Object[] sources = {new Object(), new Object(), new Object(), new Object(), new Object()};

	private HdPointLights crowd(int challenger, int elapsed) {
		lights.begin(0, 0, 0);
		for (int i = 0; i < 5; i++) {
			lights.offer(sources[i], HdLightSelection.OBJECT, i == 4 ? challenger : i * 100,
					0, 0, 0xff0000, 1, 256);
		}
		return lights.finish(elapsed);
	}

	@Test
	void halfTileHysteresisAndFadeBeforeReplacement() {
		assertEquals(300, crowd(301, 20).getX(3));
		assertEquals(300, crowd(240, 20).getX(3));
		assertEquals(0, lights.fading);
		HdPointLights first = crowd(230, 40);
		assertEquals(300, first.getX(3));
		assertEquals(2F / 3, first.getColourR(3), 0.0001);
		assertEquals(1, lights.fading);
		assertEquals(300, crowd(230, 40).getX(3));
		HdPointLights next = crowd(230, 40);
		assertEquals(230, next.getX(3));
		assertEquals(0.25F, next.getColourR(3));
		for (int i = 0; i < 8; i++) assertTrue(crowd(230, 20).getColourR(3) <= 1);
		assertEquals(0, lights.fading);
	}

	@Test
	void repeatedCastAtSameOriginUsesOneSlotAndBeatsDistantLights() {
		lights.begin(0, 0, 0);
		for (int i = 0; i < 4; i++) {
			lights.offer(new Object(), HdLightSelection.NATIVE, 100 + i, 0, 0, 255, 1, 200);
			lights.offer(new Object(), HdLightSelection.EFFECT, 300, 0, 0, 255, 1, 200);
		}
		assertEquals(4, lights.finish(20).getCount());
		assertEquals(1, lights.effects);
		assertEquals(5, lights.offered);
	}

	@Test
	void sameLampUsesNativeOnceWhileEffectsAndSeparateFixturesSurvive() {
		for (int offset : new int[]{0, 64, 65, 128}) {
			lights.reset();
			lights.offer(sources[0], HdLightSelection.OBJECT, 16, 0, 16, 255, 1, 200);
			lights.finish(20);
			lights.begin(0, 0, 0);
			lights.offer(sources[0], HdLightSelection.OBJECT, 16, 0, 16, 255, 1, 200);
			lights.offer(sources[1], HdLightSelection.EFFECT, 16, 0, 16, 255, 1, 200);
			lights.offer(sources[2], HdLightSelection.NATIVE, 16 + offset, 128, 16, 255, 1, 200);
			assertEquals(offset <= 64 ? 2 : 3, lights.finish(20).getCount());
			assertEquals(offset <= 64 ? 1 : 0, lights.overlaps);
		}
	}

	@Test
	void modelOnlyNativeAssignmentDoesNotDoubleAnObject() {
		lights.offer(sources[0], HdLightSelection.OBJECT, 32, 0, 32, 255, 1, 200);
		lights.finish(20);
		float[] raw = new float[28];
		raw[0] = raw[2] = 32;
		raw[3] = 1;
		raw[6] = 256;
		assertEquals(1, lights.model(raw, 1, 32, 0, 32, 10).getCount());
		raw[1] = 129;
		assertEquals(2, lights.model(raw, 1, 32, 0, 32, 10).getCount());
	}

	@Test
	void movingEffectTracksPositionAndFadesWithoutOvershoot() {
		lights.finish(0);
		for (int i = 1; i <= 3; i++) {
			lights.begin(0, 0, 0);
			for (int duplicate = 0; duplicate < 2; duplicate++)
				lights.offer(sources[0], HdLightSelection.EFFECT, i, 0, 0, 255, 1, 200);
			HdPointLights active = lights.finish(20);
			assertEquals(1, active.getCount());
			assertEquals(i, active.getX(0));
			assertEquals(Math.min(1, i / 2F), active.getColourB(0));
		}
		lights.begin(0, 0, 0);
		assertEquals(1, lights.finish(-1).getColourB(0));
		assertEquals(1 - 50 / 120F, lights.finish(500).getColourB(0), 0.0001);
		lights.finish(50);
		assertEquals(0, lights.finish(21).getCount());
	}

	@Test
	void modelRespectsReachAndNativeAssignmentsAndReset() {
		crowd(500, 20);
		float[] target = new float[28];
		float x = -256;
		assertEquals(0, lights.model(target, 0, x, 0, 0, 0).getCount());
		assertEquals(1, lights.model(target, 0, x, 0, 0, 1).getCount());
		target[0] = 8;
		assertEquals(8, lights.model(target, 1, x, 0, 0, 1).getX(0));
		lights.reset();
		assertSame(HdPointLights.NONE, lights.finish(20));
	}
}
