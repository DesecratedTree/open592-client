package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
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
		if (!changed && source == geometry && size == previousSize) return false;
		source = geometry;
		previousSize = size;
		changed = false;
		bytes = 0;
		for (int i = 0; i < size; i++) {
			int x = tiles[i] >>> 16, z = tiles[i] & 65535;
			if (x >= width || z * width + x >= geometry.length) continue;
			short[] triangles = geometry[z * width + x];
			if (triangles == null) continue;
			int end = bytes + triangles.length * 2;
			if (end > data.length) data = Arrays.copyOf(data, Math.max(1024, end * 2));
			for (short index : triangles) {
				data[bytes++] = (byte) (bigEndian ? index >>> 8 : index);
				data[bytes++] = (byte) (bigEndian ? index : index >>> 8);
			}
		}
		return true;
	}

	int count() { return bytes / 2; }

	int draw(GlToolkit gl, GlGround ground) {
		if (ground.aClass177_15 == null || ground.hdMirrorColours() == null) return 0;
		if (pack(ground.tileVertexIndices, ground.anInt5262, gl.bigEndianess) && bytes > 0) {
			if (indices == null) indices = gl.method1955(bytes, false, data);
			else indices.method3657(data, bytes);
		}
		if (bytes == 0) return 0;
		gl.method1934(ground.hdMirrorColours(), null, null, ground.aClass177_15);
		gl.method1967(0, count(), indices);
		return count() / 3;
	}
}
