package com.jagex.game.runetek5.client.render.hd;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import static org.junit.jupiter.api.Assertions.*;

class HdShadowTileTest {
	@Test
	void sameRowMoveAndEdgeCoverageRefreshTheSharedScratchImage() {
		HdShadowTile tile = new HdShadowTile();
		byte[] scratch = new byte[128 * 128];
		scratch[20] = 68;
		assertTrue(tile.changed(scratch));
		assertFalse(tile.changed(scratch));
		scratch[20] = 0;
		scratch[21] = 68;
		assertTrue(tile.changed(scratch));
		scratch[127] = 17;
		assertTrue(tile.changed(scratch));
		assertFalse(tile.changed(scratch.clone()));
	}

	@ParameterizedTest
	@CsvSource({"1,1,0,0", "127,1,0,0", "128,1,0,1", "129,1,0,1",
			"130,1,1,1", "128,129,0,2", "384,1,2,2"})
	void invalidatesNeighboursOnlyAtFilteredEdges(int start, int length, int first, int last) {
		assertEquals(first, HdShadowTile.first(start));
		assertEquals(last, HdShadowTile.last(start, length, 3));
	}
}
