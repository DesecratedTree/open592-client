package com.jagex.game.runetek5.client.render.gpu;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GpuZoneRangesTest {
	private static GpuZoneRanges ranges() {
		GpuTerrain terrain = new GpuTerrain(1, 48, 16);
		int[] masks = new int[48];
		short[][] tiles = new short[48][];
		for (int i : new int[]{0, 1, 16, 32}) {
			masks[i] = -1;
			tiles[i] = new short[3];
		}
		return new GpuZoneRanges(terrain, masks, tiles);
	}

	@Test
	void fullSlotsCollapseIntoOneDrawAndPartialSlotsSkipStaleTriangles() {
		GpuZoneRanges ranges = ranges();
		assertEquals(24, ranges.bytes());
		ranges.prepare(new int[]{12, 6, 6});
		assertEquals(1, ranges.runs());
		assertEquals(12, ranges.total());
		ranges.prepare(new int[]{6, 6, 6});
		assertEquals(2, ranges.runs());
		assertEquals(3, ranges.count(0));
		assertEquals(6, ranges.count(1));
		assertEquals(12, ranges.offset(1));
		assertEquals(9, ranges.total());
		ranges.prepare(new int[]{0, 0, 6});
		assertEquals(1, ranges.runs());
		assertEquals(18, ranges.offset(0));
		ranges.prepare(new int[3]);
		assertEquals(0, ranges.runs());
		assertEquals(0, ranges.total());
		ranges.prepare(new int[]{12, 0, 6});
		assertEquals(2, ranges.runs());
		assertEquals(18, ranges.offset(1));
	}

	@Test
	void matchesWrappedTriangleBitsAndSkipsAbsentGeometry() {
		GpuTerrain terrain = new GpuTerrain(1, 16, 17);
		int[] masks = new int[257];
		short[][] tiles = new short[257][];
		masks[0] = 1 | Integer.MIN_VALUE;
		tiles[0] = new short[33 * 3];
		masks[1] = -1;
		masks[256] = 2;
		tiles[256] = new short[6];
		GpuZoneRanges ranges = new GpuZoneRanges(terrain, masks, tiles);
		assertEquals(18, ranges.start(1));
		assertEquals(24, ranges.bytes());
	}

	@Test
	void rejectsOverlappingOrIncompleteTriangles() {
		GpuZoneRanges ranges = ranges();
		for (int length : new int[]{-6, 2, 8, 18}) {
			assertThrows(IllegalArgumentException.class, () -> ranges.prepare(new int[]{length, 0, 0}));
		}
	}
}
