package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ElementsBufferGL;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlElementsArrayBuffer;

/** Position uploads shared between animated models can be overwritten within a frame. */
final class HdShadowStreams {
	static final int SLOTS = 64;
	static final int MAX_BYTES = 128 * 1024;
	private final ElementsBufferGL[] copies = new ElementsBufferGL[SLOTS];
	private int used;
	private ElementsBufferGL source;
	private long revision;

	static boolean fits(int slot, int size, int stride) {
		return slot < SLOTS && size > 0 && size <= MAX_BYTES && stride >= 12 && size % stride == 0;
	}

	// Each slot belongs to a single submission until the next shadow pass.
	// Native client arrays avoid GPU readback or changing the current VBO.
	void capture(GlToolkit gl, ElementsBufferGL buffer, byte[] bytes, int size, int stride) {
		source = null;
		if (!fits(used, size, stride)) return;
		if (copies[used] == null) {
			copies[used] = new GlElementsArrayBuffer(gl, stride, bytes, size);
		} else {
			copies[used].method5184(size, stride, bytes);
		}
		used++;
		source = buffer;
		revision = buffer.contentRevision();
	}

	Class177 retained(Class177 layout) {
		if (source == null || layout.anInterface11_7 != source || source.contentRevision() != revision) {
			return layout;
		}
		return new Class177(copies[used - 1], layout.aShort68, layout.aByte56, layout.aByte55);
	}

	void endModel() {
		source = null;
	}

	void afterReplay() {
		source = null;
		used = 0;
	}

	void clear() {
		afterReplay();
		java.util.Arrays.fill(copies, null);
	}
}
