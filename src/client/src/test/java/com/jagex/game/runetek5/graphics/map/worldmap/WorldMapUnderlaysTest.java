package com.jagex.game.runetek5.graphics.map.worldmap;

import com.jagex.game.runetek5.deob.FluType;
import com.jagex.game.runetek5.entity.EntityNodeList;
import com.jagex.game.runetek5.entity.WorldMapTile;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldMapUnderlaysTest {
	@Test
	void rollingAverageMatchesClippedWindowOnBothAxes() {
		int width = 13;
		int height = 11;
		FluType dark = new FluType();
		FluType light = new FluType();
		dark.anInt6342 = light.anInt6342 = 1;
		dark.anInt6343 = 20;
		light.anInt6343 = 180;
		int[] palette = new int[128];
		for (int i = 0; i < palette.length; i++) {
			palette[i] = 0xABC000 + i;
		}
		WorldMapUnderlays colours = new WorldMapUnderlays(width, height, id -> id == 0 ? dark : light, palette);
		byte[] ids = new byte[width * height];
		byte[] high = new byte[ids.length];
		short[] low = new short[ids.length];
		Arrays.fill(high, (byte) 1);
		for (int i = 0; i < ids.length; i++) {
			ids[i] = (byte) (i % 7 == 0 ? 0 : i % 3 == 0 ? 2 : 1);
		}
		colours.decodeUnderlayColors(ids, high, low, 0, 0);
		for (int i = 0; i < ids.length; i++) {
			int x = i % width;
			int z = i / width;
			int sum = 0;
			int count = 0;
			for (int row = Math.max(0, z - 4); row <= Math.min(height - 1, z + 5); row++) {
				for (int col = Math.max(0, x - 4); col <= Math.min(width - 1, x + 5); col++) {
					int id = ids[row * width + col];
					if (id > 0) {
						sum += id == 1 ? 20 : 180;
						count++;
					}
				}
			}
			int expected = ids[i] == 0 ? 0 : palette[(sum / count / 2) * 96 >> 7];
			assertEquals(expected, (high[i] & 255) << 16 | low[i] & 65535, "tile " + i);
		}
	}

	@Test
	void upperPlaneUsesOpaqueRgbAndLeavesBlackTransparent() {
		int[] palette = new int[3];
		WorldMapUnderlays colours = new WorldMapUnderlays(64, 64, id -> new FluType(), palette);
		EntityNodeList list = new EntityNodeList();
		WorldMapTile tile = new WorldMapTile(63, 63, 1, 0, 0, null, null);
		list.offer(tile);
		for (int rgb : new int[]{0, 0xABCD12}) {
			palette[2] = rgb;
			tile.underlayIdOrColour = 1;
			colours.colourLayer(new EntityNodeList[][]{{list}}, new byte[4096], new short[4096], 0, 0);
			assertEquals(rgb == 0 ? 0 : 0xFFABCD12, tile.underlayIdOrColour);
		}
	}
}
