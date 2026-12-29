package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD normal map seams")
class HdNormalMapTest {

	@Test
	@DisplayName("edge coordinates wrap in both directions")
	void wrap_shouldBePositiveModulo() {
		assertEquals(0, HdNormalMap.wrap(0, 64));
		assertEquals(63, HdNormalMap.wrap(-1, 64));
		assertEquals(0, HdNormalMap.wrap(64, 64));
		assertEquals(1, HdNormalMap.wrap(65, 64));
		assertEquals(0.25F, HdNormalMap.wrapUv(1.25F), 0.0001F);
		assertEquals(0.999F, HdNormalMap.wrapUv(-0.001F), 0.0001F);
		assertEquals(0.5F, HdNormalMap.wrapUv(0.5F), 0.0F);
	}

	@Test
	@DisplayName("flat and missing height tiles give straight-up normals")
	void generate_shouldBeFlat_forFlatOrMissingTile() {
		int size = 8;
		byte[] flat = new byte[size * size];
		Arrays.fill(flat, (byte) 128);
		float[] normals = HdNormalMap.generate(flat, size, 0.85F);
		for (int i = 0; i < normals.length; i += 3) {
			assertEquals(0.0F, normals[i], 0.0001F);
			assertEquals(0.0F, normals[i + 1], 0.0001F);
			assertEquals(1.0F, normals[i + 2], 0.0001F);
		}
		float[] missing = HdNormalMap.generate(null, size, 0.85F);
		for (int i = 0; i < missing.length; i += 3) {
			assertEquals(0.0F, missing[i], 0.0F);
			assertEquals(1.0F, missing[i + 2], 0.0F);
		}
	}

	@Test
	@DisplayName("shifting a tile by one column shifts the normals with no seam break")
	void generate_shouldBeSeamlessAcrossWrapBoundary() {
		int size = 16;
		byte[] heights = new byte[size * size];
		for (int y = 0; y < size; y++) {
			for (int x = 0; x < size; x++) {
				int value = (x * 37 + y * 11 + (x * y) * 5) & 0xFF;
				heights[y * size + x] = (byte) value;
			}
		}
		// Shift the whole tile by one column in both directions: wrapped
		// neighbor sampling must make the normal field shift by the same amount.
		for (int shift : new int[]{1, -1, 5}) {
			byte[] shifted = new byte[size * size];
			for (int y = 0; y < size; y++) {
				for (int x = 0; x < size; x++) {
					shifted[y * size + x] = heights[y * size + HdNormalMap.wrap(x - shift, size)];
				}
			}
			float[] original = HdNormalMap.generate(heights, size, 0.85F);
			float[] moved = HdNormalMap.generate(shifted, size, 0.85F);
			for (int y = 0; y < size; y++) {
				for (int x = 0; x < size; x++) {
					int movedIndex = (y * size + x) * 3;
					int originalIndex = (y * size + HdNormalMap.wrap(x - shift, size)) * 3;
					for (int component = 0; component < 3; component++) {
						assertEquals(original[originalIndex + component], moved[movedIndex + component],
							0.0001F, "seam mismatch at x=" + x + " y=" + y + " shift=" + shift);
					}
				}
			}
		}
	}

	@Test
	@DisplayName("all generated normals are unit length and never point into the ground")
	void generate_shouldProduceUnitUpwardNormals() {
		int size = 32;
		byte[] heights = new byte[size * size];
		for (int i = 0; i < heights.length; i++) {
			heights[i] = (byte) ((i * 73) & 0xFF);
		}
		float[] normals = HdNormalMap.generate(heights, size, 0.85F);
		for (int i = 0; i < normals.length; i += 3) {
			float length = (float) Math.sqrt(normals[i] * normals[i] + normals[i + 1] * normals[i + 1]
				+ normals[i + 2] * normals[i + 2]);
			assertEquals(1.0F, length, 0.0005F);
			assertTrue(normals[i + 2] > 0.0F);
		}
	}

	@Test
	@DisplayName("height image conversion ignores missing pixels and stays in range")
	void heightsFromArgb_shouldHandleMissingInput() {
		byte[] missing = HdNormalMap.heightsFromArgb(null, 4);
		for (byte value : missing) {
			assertEquals(128, value & 0xFF);
		}
		byte[] heights = HdNormalMap.heightsFromArgb(
			new int[]{0xFFFFFFFF, 0xFF000000, 0xFF000000, 0xFF000000}, 2);
		assertEquals(255, heights[0] & 0xFF);
		assertEquals(0, heights[1] & 0xFF);
		assertEquals(128, HdNormalMap.heightsFromArgb(new int[]{0xFFFFFFFF}, 2)[0] & 0xFF);
		assertEquals(128.0F / 255.0F, HdNormalMap.heightAt(missing, 4, -1, -1), 0.0001F);
	}
}
