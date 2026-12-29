package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.scene.CollisionMap;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdModelLightsTest {
	private final HdLightGrid grid = new HdLightGrid();

	@Test
	void aSharedEmitterIsNotDuplicatedAtTheFourZoneCorner() {
		grid.begin(1024, 0, 1024, null);
		grid.offer(this, HdLightSelection.OBJECT, 1024, 0, 1024, 0xff0000, 1, 300);
		grid.finish(20);
		for (int x = 895; x <= 1153; x++) {
			HdPointLights lights = grid.model(new float[28], 0, x, 0, x, 1);
			assertEquals(1, lights.getCount());
			assertEquals(1, lights.getColourR(0), 1e-5);
		}
	}

	@Test
	void crowdedSideFadesSmoothlyAndPreservesNativeAssignments() {
		grid.begin(1024, 0, 512, null);
		grid.offer(this, HdLightSelection.OBJECT, 900, 0, 512, 0xff0000, 1, 400);
		for (int i = 0; i < 4; i++)
			grid.offer(new Object(), HdLightSelection.NATIVE, 1536 + i, 0, 512, 255, 1, 300);
		grid.finish(20);
		float previous = 1;
		for (int x = 896; x <= 1152; x++) {
			float[] raw = new float[28];
			raw[0] = 1024;
			raw[2] = 512;
			raw[5] = 1;
			raw[6] = 300;
			HdPointLights lights = grid.model(raw, 1, x, 0, 512, 10);
			assertEquals(1, lights.getColourB(0));
			float current = lights.getCount() > 1 ? lights.getColourR(1) : 0;
			assertTrue(current <= previous && previous - current < .006F);
			if (x == 1024) assertEquals(.5F, current);
			previous = current;
		}
		assertEquals(0, previous);
	}

	@Test
	void identicalNativeSnapshotsAreSharedUntilPositionOrStrengthChanges() {
		grid.begin(1024, 0, 512, null);
		float[] raw = {1024, 0, 512, 1, 0, 0, 128};
		HdPointLights original = grid.model(raw, 1, 1024, 0, 512, 10);
		assertSame(original, grid.model(raw, 1, 1025, 0, 512, 10));
		raw[3] = .5F;
		HdPointLights dim = grid.model(raw, 1, 1025, 0, 512, 10);
		assertEquals(.5F, dim.getColourR(0));
		assertEquals(1, original.getColourR(0));
		raw[0]++;
		assertEquals(1025, grid.model(raw, 1, 1025, 0, 512, 10).getX(0));
		assertEquals(1024, dim.getX(0));
	}

	@Test
	void heightIsInterpolatedAtTheCrossingInBothDirections() {
		HdLightWalls walls = grid.walls;
		CollisionMap map = new CollisionMap();
		map.collisionFlags = new int[10][10];
		map.collisionFlags[3][4] = 4096;
		map.collisionFlags[4][4] = 65536;
		walls.set(map);
		walls.heights.begin(3, 4, null);
		assertTrue(walls.blocked(3, 4, 5, 4, -300, 0));
		walls.heights.record(4, 4, 1, -150);
		assertFalse(walls.blocked(3, 4, 5, 4, -300, 0));
		assertFalse(walls.blocked(5, 4, 3, 4, 0, -300));
		assertTrue(walls.blocked(3, 4, 5, 4, -200, 0));
		assertTrue(walls.blocked(3, 4, 5, 4, 0, -300));
		assertTrue(walls.blocked(3, 4, 5, 4, -300, Float.NaN));
		walls.heights.record(3, 4, 4, -250);
		assertTrue(walls.blocked(3, 4, 5, 4, -300, 0));
		walls.heights.begin(3, 4, null);
		assertTrue(walls.blocked(3, 4, 5, 4, -400, -400));
	}
}
