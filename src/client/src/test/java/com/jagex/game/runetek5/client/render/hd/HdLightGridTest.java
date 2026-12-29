package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.scene.CollisionMap;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdLightGridTest {
	private static int centre(int tile) { return tile * 128 + 64; }

	private static float mask(HdLightGrid grid, int x, int z) {
		int row = ((z - grid.originZ) >> 3) * HdLightGrid.SIDE + ((x - grid.originX) >> 3);
		return grid.pixels[HdLightGrid.maskOffset(row, x & 7, z & 7)];
	}

	@Test
	void directionalWallsAreSymmetricAndDoNotUseWalkingFlags() {
		int[][] map = new int[8][8];
		map[3][3] = 8;
		assertFalse(HdLightWalls.blocked(map, 2, 3, 5, 3));
		map[3][3] = 4096;
		assertTrue(HdLightWalls.blocked(map, 2, 3, 5, 3));
		assertTrue(HdLightWalls.blocked(map, 5, 3, 2, 3));
		assertFalse(HdLightWalls.blocked(map, 3, 3, 3, 3));
		assertFalse(HdLightWalls.blocked(map, 3, 3, 4, 4));
		map[3][3] |= 1024;
		assertTrue(HdLightWalls.blocked(map, 3, 3, 4, 4));
		assertTrue(HdLightWalls.blocked(map, 4, 4, 3, 3));
		map[3][3] = 512;
		assertTrue(HdLightWalls.blocked(map, 2, 4, 3, 3));
		assertFalse(HdLightWalls.blocked(map, 3, 3, 4, 4));
	}

	@Test
	void neighbouringZonesShareAnEmitterUntilAClosedWallBlocksIt() {
		CollisionMap map = new CollisionMap();
		map.collisionFlags = new int[16][16];
		map.anInt6230 = 16;
		map.anInt6235 = 16;
		HdLightGrid grid = new HdLightGrid();
		Object light = new Object();
		for (int frame = 0; frame < 3; frame++) {
			grid.begin(centre(23 + frame), 0, centre(20), map);
			map.collisionFlags[7][4] = frame == 1 ? 4096 : 0;
			grid.offer(light, HdLightSelection.OBJECT, centre(23), 0, centre(20), 0xff6500, 1, 200);
			grid.finish(20);
			assertEquals(1, mask(grid, 23, 20));
			assertEquals(frame == 1 ? 0 : 1, mask(grid, 24, 20));
			assertEquals(0, mask(grid, 26, 20));
			assertEquals(frame == 1 ? 0 : 1, grid.receiver(centre(24), centre(20))
					.model(new float[28], 0, centre(24), 0, centre(20), 0, grid.walls).getCount());
		}
	}

	@Test
	void distantCrowdsDoNotCompeteAndRollingSlotsForgetOldLights() {
		HdLightGrid grid = new HdLightGrid();
		grid.begin(centre(40), 0, centre(40), null);
		for (int tile : new int[]{35, 51}) for (int i = 0; i < 6; i++) {
			grid.offer(new Object(), HdLightSelection.EFFECT, centre(tile) + i, 0, centre(43), 255, 1, 200);
		}
		grid.finish(20);
		assertEquals(2, grid.populated);
		for (int tile : new int[]{35, 51}) {
			assertEquals(4, grid.receiver(centre(tile), centre(43)).model(new float[28], 0,
					centre(tile), 0, centre(43), 0, grid.walls).getCount());
		}
		grid.begin(centre(80), 0, centre(40), null);
		grid.finish(20);
		assertEquals(0, grid.populated);
	}

	@Test
	void apronRejectsUnreachableCornersAndUsesTheReceiversWall() {
		CollisionMap map = new CollisionMap();
		map.collisionFlags = new int[64][64];
		map.collisionFlags[40][40] = 4096;
		HdLightGrid grid = new HdLightGrid();
		grid.begin(centre(40), 0, centre(40), map);
		grid.offer(this, HdLightSelection.OBJECT, centre(42), 0, centre(42), 255, 1, 200);
		grid.finish(20);
		assertEquals(3, grid.populated);
		grid.reset();
		grid.begin(centre(40), 0, centre(40), map);
		grid.offer(this, HdLightSelection.OBJECT, centre(41), 0, centre(40), 255, 1, 300);
		grid.finish(20);
		for (int row : new int[]{6, 7, 11, 12}) {
			int x = row % 5 == 1 ? 8 : 0, z = row / 5 == 1 ? 8 : 0;
			assertEquals(0, grid.pixels[HdLightGrid.maskOffset(row, x, z)]);
		}
		assertEquals(1, mask(grid, 41, 40));
	}

	@Test
	void solidIntermediatesBlockBothWaysButEndpointsCanEmitAndReceive() {
		int[][] flags = new int[5][5];
		flags[2][2] = 0x20000;
		assertTrue(HdLightWalls.blocked(flags, 1, 1, 3, 3));
		assertTrue(HdLightWalls.blocked(flags, 3, 3, 1, 1));
		assertFalse(HdLightWalls.blocked(flags, 1, 1, 2, 2));
		assertFalse(HdLightWalls.blocked(flags, 2, 2, 3, 3));
		flags[2][2] = 256;
		assertFalse(HdLightWalls.blocked(flags, 1, 1, 3, 3));
	}

	@Test
	void sameBaseRebuildDropsHistoryAndEmptyInstanceChunksBlockRays() {
		HdSceneLights scene = new HdSceneLights();
		Object surface = new Object();
		int[][][] chunks = {{{0}, {-1}, {6}}};
		scene.begin(64, 0, 64, 100, surface, chunks);
		HdLightGrid grid = scene.grid(0);
		assertTrue(grid.walls.blocked(7, 1, 16, 1));
		assertTrue(grid.walls.blocked(7, 1, 8, 1));
		chunks[0][1][0] = 2;
		assertFalse(grid.walls.blocked(7, 1, 16, 1));
		grid.offer(this, HdLightSelection.OBJECT, 64, 0, 64, 255, 1, 200);
		assertEquals(1, scene.forPlane(0).getCount());
		scene.begin(64, 0, 64, 120, surface, chunks);
		assertEquals(1, scene.forPlane(0).getCount());
		scene.begin(64, 0, 64, 140, new Object(), chunks);
		assertEquals(0, scene.forPlane(0).getCount());
	}

	@Test
	void localSpellIdsAreStageSpecific() {
		assertEquals(1, HdSpellEmitters.graphic(90).length);
		assertEquals(1, HdSpellEmitters.projectile(91).length);
		assertEquals(1, HdSpellEmitters.graphic(92).length);
		assertEquals(0, HdSpellEmitters.graphic(91).length);
		assertEquals(0, HdSpellEmitters.projectile(2729).length);
		assertEquals(1, HdSpellEmitters.projectile(178).length);
		assertEquals(1, HdSpellEmitters.graphic(76).length);
	}
}
