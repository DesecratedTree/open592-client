package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ElementsBufferGL;
import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlElementsArrayBuffer;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;

/** Position uploads shared between animated models can be overwritten within a frame. */
final class HdShadowStreams {
	static final int SLOTS = 64;
	static final int MAX_BYTES = 128 * 1024;
	private final ElementsBufferGL[] copies = new ElementsBufferGL[SLOTS];
	private int used;
	private final ElementsBufferGL[] sources = new ElementsBufferGL[SLOTS];
	private final long[] revisions = new long[SLOTS];
	private int modelStart;
	private final ArrayBufferGL[] indexCopies = new ArrayBufferGL[SLOTS];
	private int indicesUsed;
	private ArrayBufferGL indexSource;
	private long indexRevision;

	static boolean fits(int slot, int size, int stride) {
		return stride >= 12 && fitsLayout(slot, size, stride);
	}

	static boolean fitsLayout(int slot, int size, int stride) {
		return slot >= 0 && slot < SLOTS && size > 0 && size <= MAX_BYTES && stride >= 4 && size % stride == 0;
	}

	// Each slot belongs to a single submission until the next shadow pass.
	// Native client arrays avoid GPU readback or changing the current VBO.
	void capture(GlToolkit gl, ElementsBufferGL buffer, byte[] bytes, int size, int stride, boolean entity) {
		if (!(entity ? fitsLayout(used, size, stride) : fits(used, size, stride))) return;
		if (copies[used] == null) {
			copies[used] = new GlElementsArrayBuffer(gl, stride, bytes, size);
		} else {
			copies[used].method5184(size, stride, bytes);
		}
		sources[used] = buffer;
		revisions[used++] = buffer.contentRevision();
	}

	Class177 retained(Class177 layout) {
		for (int i = used - 1; i >= modelStart; i--) {
			if (layout.anInterface11_7 == sources[i] && sources[i].contentRevision() == revisions[i]) {
				return new Class177(copies[i], layout.aShort68, layout.aByte56, layout.aByte55);
			}
		}
		return layout;
	}

	void captureIndices(GlToolkit gl, ArrayBufferGL buffer, byte[] bytes, int size) {
		indexSource = null;
		if (indicesUsed >= SLOTS || size <= 0 || size > MAX_BYTES || size % 6 != 0) return;
		if (indexCopies[indicesUsed] == null) indexCopies[indicesUsed] = new Class64_Sub1(gl, 5123, bytes, size);
		else indexCopies[indicesUsed].method3657(bytes, size);
		indicesUsed++;
		indexSource = buffer;
		indexRevision = buffer.contentRevision();
	}

	ArrayBufferGL retainedIndices(ArrayBufferGL buffer) {
		return buffer == indexSource && buffer.contentRevision() == indexRevision ? indexCopies[indicesUsed - 1] : buffer;
	}

	void endModel() {
		modelStart = used;
		indexSource = null;
	}

	void afterReplay() {
		java.util.Arrays.fill(sources, 0, used, null);
		used = modelStart = indicesUsed = 0;
		indexSource = null;
	}

	void clear() {
		afterReplay();
		java.util.Arrays.fill(copies, null);
		java.util.Arrays.fill(indexCopies, null);
	}
}
