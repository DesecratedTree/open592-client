package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.cache.node.GlGroundLayer;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.scene.ground.GlGround;
import java.util.Arrays;

/** One cached index list per original terrain plane, independent of the main camera's visibility. */
final class HdMirrorGround {
	private int[] tiles = new int[128];
	private int size, previousSize = -1;
	private boolean changed;
	private byte[] data = new byte[0];
	private ArrayBufferGL indices;
	private short[][] source;
	private int bytes;
	private GlGroundLayer[] layers;
	private int[] tileStart, owners, offsets, cursor;

	void begin() {
		size = 0;
	}

	void add(int x, int z) {
		int key = x << 16 | z;
		if (size == tiles.length) tiles = Arrays.copyOf(tiles, size * 2);
		if (tiles[size] != key) changed = true;
		tiles[size++] = key;
	}

	int size() { return size; }

	boolean pack(short[][] geometry, int width, boolean bigEndian) {
		return pack(geometry, width, bigEndian, null, null);
	}

	private boolean pack(short[][] geometry, int width, boolean bigEndian, GlToolkit gl, GlGround ground) {
		if (!changed && source == geometry && size == previousSize) return false;
		if (source != geometry) {
			source = geometry;
			classify(gl, ground);
		}
		previousSize = size;
		changed = false;
		Arrays.fill(offsets, 0);
		for (int i = 0; i < size; i++) {
			int tile = tileIndex(i, width);
			if (tile < 0) continue;
			for (int j = tileStart[tile]; j < tileStart[tile + 1]; j++) offsets[owners[j] + 1] += 3;
		}
		for (int i = 0; i < cursor.length; i++) {
			cursor[i] = offsets[i] * 2;
			offsets[i + 1] += offsets[i];
		}
		bytes = offsets[cursor.length] * 2;
		if (bytes > data.length) data = new byte[bytes];
		for (int i = 0; i < size; i++) {
			int tile = tileIndex(i, width);
			if (tile < 0) continue;
			short[] triangles = source[tile];
			for (int j = tileStart[tile], k = 0; j < tileStart[tile + 1]; j++) {
				int g = owners[j];
				for (int v = 0; v < 3; v++) {
					short index = triangles[k++];
					data[cursor[g]++] = (byte) (bigEndian ? index >>> 8 : index);
					data[cursor[g]++] = (byte) (bigEndian ? index : index >>> 8);
				}
			}
		}
		return true;
	}

	private int tileIndex(int i, int width) {
		int x = tiles[i] >>> 16, tile = (tiles[i] & 65535) * width + x;
		return x < width && tile < source.length ? tile : -1;
	}

	int count() { return bytes / 2; }

	// Use the first opaque layer per triangle. Replaying all overlapping layers
	// would count blended edges more than once.
	private void classify(GlToolkit gl, GlGround ground) {
		layers = ground == null ? null : ground.hdMirrorLayers();
		int groups = layers == null ? 1 : layers.length + 1;
		offsets = new int[groups + 1];
		cursor = new int[groups];
		tileStart = new int[source.length + 1];
		for (int i = 0; i < source.length; i++)
			tileStart[i + 1] = tileStart[i] + (source[i] == null ? 0 : source[i].length / 3);
		owners = new int[tileStart[source.length]];
		for (int g = 1; g < groups; g++) {
			GlGroundLayer layer = layers[g - 1];
			if (layer.anInt1647 < 0 || gl.materialProvider == null) continue;
			com.jagex.game.runetek5.config.material.MaterialType m = gl.materialProvider.getMetrics(layer.anInt1647);
			if (m == null || !HdMaterialMap.isShadeableTerrain(layer.anInt1647, layer.anInt1640, layer.waterDepth,
					m.aBoolean640, m.aByte89, m.aByte91, m.aByte93)) continue;
			for (int tile = 0; tile < source.length; tile++) {
				int mask = layer.hdTriangleMask(tile);
				if (mask == 0) continue;
				for (int i = tileStart[tile]; i < tileStart[tile + 1]; i++) {
					if (owners[i] == 0 && (mask & 1 << (i - tileStart[tile])) != 0) owners[i] = g;
				}
			}
		}
	}

	int draw(GlToolkit gl, GlGround ground, HdMirrorLighting lighting, HdGroundTextures pack) {
		if (ground.aClass177_15 == null || ground.hdMirrorColours() == null) return 0;
		if (pack(ground.tileVertexIndices, ground.anInt5262, gl.bigEndianess, gl, ground) && bytes > 0) {
			if (indices == null) indices = gl.method1955(bytes, false, data);
			else indices.method3657(data, bytes);
		}
		if (bytes == 0) return 0;
		gl.method1934(ground.hdMirrorColours(), ground.aClass177_16, null, ground.aClass177_15);
		for (int g = 0; g < cursor.length; g++) {
			int count = offsets[g + 1] - offsets[g];
			if (count == 0) continue;
			lighting.ground(gl, g == 0 ? null : layers[g - 1], pack, ground.aClass177_16 != null);
			gl.method1967(offsets[g], count, indices);
		}
		return count() / 3;
	}
}
