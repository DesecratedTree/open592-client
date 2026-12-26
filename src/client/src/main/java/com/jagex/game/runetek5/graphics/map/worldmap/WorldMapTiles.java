package com.jagex.game.runetek5.graphics.map.worldmap;

import com.jagex.game.runetek5.LocType;
import com.jagex.game.runetek5.config.loctype.LocTypeList;
import com.jagex.game.runetek5.graphics.Toolkit;

/** World-map tile geometry and tile drawing helpers extracted from the map renderer. */
public final class WorldMapTiles {

	private WorldMapTiles() {
	}

	public static int span(int viewStart, int viewEnd, int mapSize) {
		int span = viewEnd - viewStart;
		if (viewEnd < mapSize) {
			span++;
		}
		return span;
	}

	public static int edge(int origin, int size) {
		return size == 1 ? origin : origin + size - 1;
	}

	public static void drawTile(Toolkit toolkit, int x, int y, int width, int height,
			int underlayColour, int overlay, int tileShapeAndRotation, short[] locIds,
			byte[] locShapes, boolean opaque, int[] overlayFloorColors, int tileSize,
			byte[][][] tileShapePatterns, LocTypeList locTypes) {
		if (opaque || underlayColour != 0 || overlay > 0) {
			if (overlay == 0) {
				toolkit.O(x, y, width, height, underlayColour, 0);
			} else {
				int shape = tileShapeAndRotation & 0x3F;
				if (shape == 0 || width <= 1 || height <= 1) {
					int overlayColour = overlayFloorColors[overlay];
					if (opaque || overlayColour != 0) {
						toolkit.O(x, y, width, height, overlayColour, 0);
					}
				} else {
					int alpha = opaque ? 0 : 1;
					locTypes.method5563(tileShapeAndRotation >> 6 & 0x3, tileSize, toolkit,
							underlayColour, width, height, alpha, x, y, shape,
							overlayFloorColors[overlay], tileShapePatterns);
				}
			}
		}
		if (locIds == null) {
			return;
		}
		int right = edge(x, width);
		int bottom = edge(y, height);
		for (int i = 0; i < locIds.length; i++) {
			int shape = locShapes[i] & 0x3F;
			if (shape != 0 && shape != 2 && shape != 3 && shape != 9) {
				continue;
			}
			LocType locType = locTypes.method5560(locIds[i] & 0xFFFF);
			if (locType.anInt5803 != -1) {
				continue;
			}
			int colour = -3355444;
			if (locType.anInt5813 == 1) {
				colour = -3407872;
			}
			int rotation = locShapes[i] >> 6 & 0x3;
			if (shape == 0) {
				if (rotation == 0) {
					toolkit.TA(x, y, height, colour, 0);
				} else if (rotation == 1) {
					toolkit.b(x, y, width, colour, 0);
				} else if (rotation == 2) {
					toolkit.TA(right, y, height, colour, 0);
				} else {
					toolkit.b(x, bottom, width, colour, 0);
				}
			} else if (shape == 2) {
				if (rotation == 0) {
					toolkit.TA(x, y, height, -1, 0);
					toolkit.b(x, y, width, colour, 0);
				} else if (rotation == 1) {
					toolkit.TA(right, y, height, -1, 0);
					toolkit.b(x, y, width, colour, 0);
				} else if (rotation == 2) {
					toolkit.TA(right, y, height, -1, 0);
					toolkit.b(x, bottom, width, colour, 0);
				} else {
					toolkit.TA(x, y, height, -1, 0);
					toolkit.b(x, bottom, width, colour, 0);
				}
			} else if (shape == 3) {
				if (rotation == 0) {
					toolkit.b(x, y, 1, colour, 0);
				} else if (rotation == 1) {
					toolkit.b(right, y, 1, colour, 0);
				} else if (rotation == 2) {
					toolkit.b(right, bottom, 1, colour, 0);
				} else {
					toolkit.b(x, bottom, 1, colour, 0);
				}
			} else if (shape == 9) {
				if (rotation == 0 || rotation == 2) {
					for (int offset = 0; offset < height; offset++) {
						toolkit.b(x + offset, bottom - offset, 1, colour, 0);
					}
				} else {
					for (int offset = 0; offset < height; offset++) {
						toolkit.b(x + offset, y + offset, 1, colour, 0);
					}
				}
			}
		}
	}
}
