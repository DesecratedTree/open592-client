package com.jagex.game.runetek5.client.render.gpu;

import java.util.Arrays;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GpuTerrainTest {
	@Test
	void changingOnlyAnotherMaterialPreservesThisLayersIndices() {
		GpuTerrain terrain = new GpuTerrain(2, 16, 16);
		int[] grass = {1, 0, 0, 1};
		int[] dirt = {0, 1, 1, 0};
		terrain.begin(new int[] {0, 1, 3}, 3);
		assertTrue(terrain.layerDirty(0, grass));
		assertTrue(terrain.layerDirty(0, dirt));
		terrain.begin(new int[] {0, 2, 3}, 3);
		assertTrue(terrain.zoneDirty(0));
		assertFalse(terrain.layerDirty(0, grass));
		assertTrue(terrain.layerDirty(0, dirt));
		terrain.begin(new int[] {3, 2, 0}, 3);
		assertTrue(terrain.layerDirty(0, grass));
		assertFalse(terrain.layerDirty(0, dirt));
		terrain.begin(new int[] {2}, 1);
		assertTrue(terrain.layerDirty(0, grass));
		assertFalse(terrain.layerDirty(0, dirt));
		terrain.begin(new int[0], 0);
		assertFalse(terrain.layerDirty(0, grass));
		assertTrue(terrain.layerDirty(0, dirt));
	}

	@Test
	void comparesOnlyVisiblePrefixAndNeverAliasesSharedSceneScratch() {
		GpuTerrain terrain = new GpuTerrain(2);
		int[] tiles = {10, 20, 30, 40};
		assertFalse(terrain.begin(tiles, 3));
		tiles[3] = 99;
		assertTrue(terrain.begin(tiles, 3));
		tiles[0] = 11;
		assertFalse(terrain.begin(tiles, 3));
		assertTrue(terrain.begin(tiles.clone(), 3));
		assertFalse(terrain.begin(new int[] {30, 20, 11}, 3));
		assertFalse(terrain.begin(tiles, 2));
		assertFalse(terrain.begin(tiles, 0));
		assertTrue(terrain.begin(tiles, 0));
		assertFalse(new GpuTerrain(2).begin(tiles, 0));
		assertNotSame(terrain.layer(0), terrain.layer(1));
	}

	@Test
	void movingTheCameraRebuildsOnlyChangedZones() {
		// 32 x 32 scene => 2 x 2 zones of 16 x 16 tiles.
		GpuTerrain terrain = new GpuTerrain(2, 32, 32);
		assertEquals(4, terrain.zoneCount());
		int[] leftHalf = tilesInRange(0, 0, 15, 31);
		assertFalse(terrain.begin(leftHalf, leftHalf.length));
		for (int zone = 0; zone < 4; zone++) assertTrue(terrain.zoneDirty(zone));
		assertEquals(256, terrain.zoneTileCount(0));
		assertEquals(0, terrain.zoneTileCount(1));
		assertEquals(256, terrain.zoneTileCount(2));
		assertEquals(0, terrain.zoneTileCount(3));

		assertFalse(terrain.unchanged());
		// Stationary frame reuses every zone.
		assertTrue(terrain.begin(leftHalf, leftHalf.length));
		assertTrue(terrain.unchanged());
		for (int zone = 0; zone < 4; zone++) assertFalse(terrain.zoneDirty(zone));

		// Reveal one more column. Only the two right-hand zones change.
		int[] oneMore = tilesInRange(0, 0, 16, 31);
		assertFalse(terrain.begin(oneMore, oneMore.length));
		assertFalse(terrain.unchanged());
		assertFalse(terrain.zoneDirty(0));
		assertTrue(terrain.zoneDirty(1));
		assertFalse(terrain.zoneDirty(2));
		assertTrue(terrain.zoneDirty(3));
		assertEquals(256, terrain.zoneTileCount(0));
		assertEquals(16, terrain.zoneTileCount(1));
		assertEquals(256, terrain.zoneTileCount(2));
		assertEquals(16, terrain.zoneTileCount(3));

		// Hide that column again: the same two zones rebuild, the left stays clean.
		assertFalse(terrain.begin(leftHalf, leftHalf.length));
		assertFalse(terrain.unchanged());
		assertFalse(terrain.zoneDirty(0));
		assertTrue(terrain.zoneDirty(1));
		assertFalse(terrain.zoneDirty(2));
		assertTrue(terrain.zoneDirty(3));
		assertEquals(0, terrain.zoneTileCount(1));
	}

	@Test
	void zoneBucketsPreserveVisibleTileOrderAndScratchDoesNotAlias() {
		GpuTerrain terrain = new GpuTerrain(1, 32, 32);
		int[] tiles = {0, 1, 2, 32, 33, 34, 16 * 32, 16 * 32 + 1};
		terrain.begin(tiles, tiles.length);
		assertArrayEquals(new int[] {0, 1, 2, 32, 33, 34}, Arrays.copyOf(terrain.zoneTiles(0), terrain.zoneTileCount(0)));
		assertEquals(0, terrain.zoneTileCount(1));
		assertArrayEquals(new int[] {16 * 32, 16 * 32 + 1}, Arrays.copyOf(terrain.zoneTiles(2), terrain.zoneTileCount(2)));
		assertEquals(0, terrain.zoneTileCount(3));
		// Reordering tiles inside one zone marks that zone dirty.
		int[] swapped = {1, 0, 2, 32, 33, 34, 16 * 32, 16 * 32 + 1};
		assertFalse(terrain.begin(swapped, swapped.length));
		assertTrue(terrain.zoneDirty(0));
		assertFalse(terrain.zoneDirty(2));
		assertArrayEquals(new int[] {1, 0, 2}, Arrays.copyOf(terrain.zoneTiles(0), 3));
		// The shared source array can be mutated after the call.
		tiles[0] = 99;
		assertTrue(terrain.begin(swapped, swapped.length));
	}

	@Test
	void zoneMetricsUseWorldGridCoordinates() {
		GpuTerrain terrain = new GpuTerrain(1, 50, 33);
		assertEquals(4 * 3, terrain.zoneCount());
		terrain.begin(new int[] {32 * 50 + 49}, 1);
		assertEquals(1, terrain.zoneTileCount(2 * 4 + 3));
		assertEquals(0, terrain.zoneTileCount(0));
	}

	private static int[] tilesInRange(int x0, int z0, int x1, int z1) {
		int[] result = new int[(x1 - x0 + 1) * (z1 - z0 + 1)];
		int index = 0;
		for (int z = z0; z <= z1; z++) {
			for (int x = x0; x <= x1; x++) result[index++] = z * 32 + x;
		}
		return result;
	}

	@Test
	void packedMergedBufferUsesNonEmptyZonesInOrderWithoutAliasingSource() {
		GpuTerrain.Batch batch = new GpuTerrain(1, 32, 32).layer(0);
		byte[] first = {1, 2, 3, 4};
		batch.cacheZone(0, first, 4);
		first[0] = 99;
		assertEquals(4, batch.packMerged());
		assertArrayEquals(new byte[] {1, 2, 3, 4}, Arrays.copyOf(batch.packedBuffer(), 4));
		batch.cacheZone(2, new byte[] {5, 6}, 2);
		assertEquals(6, batch.packMerged());
		assertArrayEquals(new byte[] {1, 2, 3, 4, 5, 6}, Arrays.copyOf(batch.packedBuffer(), 6));
		batch.cacheZone(0, new byte[0], 0);
		assertEquals(2, batch.packMerged());
		assertArrayEquals(new byte[] {5, 6}, Arrays.copyOf(batch.packedBuffer(), 2));
	}

	@Test
	void hdUsesMergedWhileMovingButGpuOnlyRetainsZoneDraws() {
		assertFalse(GpuTerrain.preferMerged(false, false));
		assertTrue(GpuTerrain.preferMerged(true, false));
		assertTrue(GpuTerrain.preferMerged(false, true));
		assertTrue(GpuTerrain.preferMerged(true, true));
	}

	@Test
	void deferredZoneDataKeepsLatestIndicesAcrossMergedFrames() {
		GpuTerrain.Batch batch = new GpuTerrain(1, 32, 32).layer(0);
		batch.cacheZone(0, new byte[] {1, 2, 3, 4, 5, 6}, 6);
		assertTrue(batch.zonePending(0));
		assertEquals(3, batch.count(0));
		assertEquals(6, batch.packMerged());
		assertTrue(batch.zonePending(0));
		batch.cacheZone(0, new byte[] {7, 8}, 2);
		assertEquals(1, batch.count(0));
		assertEquals(2, batch.packMerged());
		assertArrayEquals(new byte[] {7, 8}, Arrays.copyOf(batch.packedBuffer(), 2));
		batch.cacheZone(0, new byte[0], 0);
		assertFalse(batch.zonePending(0));
		assertEquals(0, batch.count(0));
		assertEquals(0, batch.packMerged());
		batch.cacheZone(0, new byte[] {9, 10}, 2);
		assertTrue(batch.zonePending(0));
		assertEquals(2, batch.packMerged());
		assertArrayEquals(new byte[] {9, 10}, Arrays.copyOf(batch.packedBuffer(), 2));
	}

	@Test
	void pluginOffPreservesNativeViewAndPacing() {
		assertEquals(46, GpuController.radius(46, 54));
		assertEquals(3900, GpuController.far(3900));
		assertEquals(Integer.MAX_VALUE, GpuController.far(Integer.MAX_VALUE));
		assertEquals(100f, GpuController.fogStart(100f, 300f));
		assertEquals(4, GpuController.samples(4));
		assertEquals(180, GpuController.fps(180));
		assertEquals(0.7f, GpuController.brightness());
	}
}
