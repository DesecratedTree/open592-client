package com.jagex.game.runetek5.graphics.map.worldmap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldMapTilesTest {

	@Test
	void spanIncludesTheLastTileOnlyWhenTheEndIsInsideTheMap() {
		assertEquals(10, WorldMapTiles.span(0, 10, 10));
		assertEquals(11, WorldMapTiles.span(0, 10, 11));
		assertEquals(4, WorldMapTiles.span(2, 5, 6));
		assertEquals(1, WorldMapTiles.span(5, 5, 6));
	}

	@Test
	void tileEdgeStaysInsideSinglePixelTiles() {
		assertEquals(10, WorldMapTiles.edge(10, 1));
		assertEquals(19, WorldMapTiles.edge(10, 10));
		assertEquals(-1, WorldMapTiles.edge(0, 0));
	}

	@Test
	void paletteClampsLightnessAndKeepsSaturationAndHueMasks() {
		assertEquals(0, WorldMapPalette.adjustHsl(0, 0, -10));
		assertEquals(127, WorldMapPalette.adjustHsl(0x7F, 0, 100));
		assertEquals(0x0523, WorldMapPalette.adjustHsl(0x0123, 0x0400, 0));
		assertEquals(0x1FF, WorldMapPalette.adjustHsl(0x01FF, 0, 0));
		assertEquals(0x4000, WorldMapPalette.adjustHsl(0x3C00, 0x0400, 0));
	}
}
