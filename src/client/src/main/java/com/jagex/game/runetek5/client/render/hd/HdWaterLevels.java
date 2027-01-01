package com.jagex.game.runetek5.client.render.hd;

import java.util.Arrays;

/** Count visible flat water tiles, independently of the layer/material key. */
public final class HdWaterLevels {
	static final int NONE = Integer.MIN_VALUE;
	private final int[] tiles;
	private final int width;
	private final int[] heights = new int[16], counts = new int[16];
	private int size;
	int first = NONE, second = NONE;

	public HdWaterLevels(int tileCount, int width) {
		this.width = width;
		tiles = new int[tileCount];
		Arrays.fill(tiles, NONE);
	}

	int heightAt(int x, int z) {
		int column = x >> 7, row = z >> 7;
		if (column < 0 || column >= width || row < 0 || row >= tiles.length / width) return NONE;
		return tiles[row * width + column];
	}

	// Native Y increases downwards. The start is exclusive so consecutive
	// segments sharing an endpoint cannot produce two splashes.
	int firstCrossing(double x, double y, double z, double endX, double endY, double endZ) {
		int hit = NONE;
		for (int i = 0; i < size; i++) {
			int height = heights[i];
			if (height <= y || height > endY || hit != NONE && height >= hit) continue;
			double t = (height - y) / (endY - y);
			int px = (int) Math.floor(x + t * (endX - x));
			int pz = (int) Math.floor(z + t * (endZ - z));
			if (heightAt(px, pz) == height) hit = height;
		}
		return hit;
	}

	public void record(int tile, int a, int b, int c) {
		if (a == b && b == c) tiles[tile] = a;
	}

	public void select(int[] visible, int count) {
		size = 0;
		for (int i = 0; i < count; i++) {
			int height = tiles[visible[i]];
			if (height == NONE) continue;
			int slot = 0;
			while (slot < size && heights[slot] != height) slot++;
			if (slot == heights.length) continue;
			if (slot == size) {
				heights[size++] = height;
				counts[slot] = 0;
			}
			counts[slot]++;
		}
		first = second = NONE;
		int a = 0, b = 0;
		for (int i = 0; i < size; i++) {
			int n = counts[i], y = heights[i];
			if (n > a || n == a && y < first) {
				b = a;
				second = first;
				first = y;
				a = n;
			} else if (n > b || n == b && y < second) {
				second = y;
				b = n;
			}
		}
	}
}
