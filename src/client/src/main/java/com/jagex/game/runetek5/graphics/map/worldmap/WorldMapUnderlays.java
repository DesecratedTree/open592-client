package com.jagex.game.runetek5.graphics.map.worldmap;

import com.jagex.game.runetek5.deob.Class56;
import com.jagex.game.runetek5.deob.FluType;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.entity.EntityNodeList;
import com.jagex.game.runetek5.entity.WorldMapTile;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class9_Sub4;
import java.util.function.IntFunction;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

/** Rolling ten-tile window. Each axis includes offsets -4 through +5. */
public final class WorldMapUnderlays {
	private final int width;
	private final int height;
	private final IntFunction<FluType> lookup;
	private final int[] palette;

	public WorldMapUnderlays(int width, int height, IntFunction<FluType> lookup, int[] palette) {
		this.width = width;
		this.height = height;
		this.lookup = lookup;
		this.palette = palette;
	}

	public void colourLayer(EntityNodeList[][] layer, byte[] high, short[] low, int hueOffset, int lightnessOffset) {
		byte[] ids = new byte[width * height];
		forEachTile(layer, (tile, index) -> ids[index] = (byte) tile.underlayIdOrColour);
		decodeUnderlayColors(ids, high, low, hueOffset, lightnessOffset);
		forEachTile(layer, (tile, index) -> {
			int rgb = (high[index] & 255) << 16 | low[index] & 65535;
			tile.underlayIdOrColour = rgb == 0 ? 0 : rgb | 0xFF000000;
		});
	}

	private void forEachTile(EntityNodeList[][] layer, TileVisitor visitor) {
		for (int x = 0; x < layer.length; x++) {
			for (int z = 0; z < layer[x].length; z++) {
				EntityNodeList list = layer[x][z];
				if (list != null) {
					for (WorldMapTile tile = (WorldMapTile) list.method2312(); tile != null; tile = (WorldMapTile) list.method2309()) {
						visitor.visit(tile, x * 64 + tile.x + (z * 64 + tile.z) * width);
					}
				}
			}
		}
	}

	private interface TileVisitor {
		void visit(WorldMapTile tile, int index);
	}

	@OriginalMember(owner = "client!hj", name = "a", descriptor = "([B[B[SII)V")
	public void decodeUnderlayColors(@OriginalArg(0) byte[] tileUnderlayIds, @OriginalArg(1) byte[] tileRed, @OriginalArg(2) short[] tileGreenBlue, @OriginalArg(3) int hueOffset, @OriginalArg(4) int lightnessOffset) {
		int[] hues = new int[height];
		int[] saturations = new int[height];
		int[] lightnesses = new int[height];
		int[] weights = new int[height];
		int[] counts = new int[height];
		for (int x = -5; x < width; x++) {
			for (int z = 0; z < height; z++) {
				for (int sign = 1; sign >= -1; sign -= 2) {
					int column = x + sign * 5;
					if (column < 0 || column >= width) {
						continue;
					}
					int id = tileUnderlayIds[column + z * width] & 255;
					if (id != 0) {
						FluType type = lookup.apply(id - 1);
						hues[z] += sign * type.anInt6348;
						saturations[z] += sign * type.anInt6341;
						lightnesses[z] += sign * type.anInt6343;
						weights[z] += sign * type.anInt6342;
						counts[z] += sign;
					}
				}
			}
			if (x < 0) {
				continue;
			}
			int hue = 0, saturation = 0, lightness = 0, weight = 0, count = 0;
			for (int z = -5; z < height; z++) {
				int add = z + 5;
				if (add < height) {
					hue += hues[add];
					saturation += saturations[add];
					lightness += lightnesses[add];
					weight += weights[add];
					count += counts[add];
				}
				int remove = z - 5;
				if (remove >= 0) {
					hue -= hues[remove];
					saturation -= saturations[remove];
					lightness -= lightnesses[remove];
					weight -= weights[remove];
					count -= counts[remove];
				}
				if (z < 0 || count == 0) {
					continue;
				}
				int index = x + z * width;
				int rgb = 0;
				if (tileUnderlayIds[index] != 0) {
					int hsl = weight == 0 ? 0 : Class9_Sub4.method1599(saturation / count, hue * 256 / weight, lightness / count);
					int adjusted = WorldMapPalette.adjustHsl(hsl, hueOffset, lightnessOffset);
					rgb = palette[Class56.method1470(Static395.method5162(adjusted)) & 65535];
				}
				tileRed[index] = (byte) (rgb >> 16);
				tileGreenBlue[index] = (short) rgb;
			}
		}
	}
}
