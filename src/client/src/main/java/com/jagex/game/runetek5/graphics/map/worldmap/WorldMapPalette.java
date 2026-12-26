package com.jagex.game.runetek5.graphics.map.worldmap;

/** Recolours floor HSL values with the current world-map hue and lightness offsets. */
public final class WorldMapPalette {

	private WorldMapPalette() {
	}

	public static int adjustHsl(int hsl, int hueOffset, int lightnessOffset) {
		int lightness = (hsl & 0x7F) + lightnessOffset;
		if (lightness < 0) {
			lightness = 0;
		} else if (lightness > 127) {
			lightness = 127;
		}
		return (hsl + hueOffset & 0xFC00) + (hsl & 0x380) + lightness;
	}
}
