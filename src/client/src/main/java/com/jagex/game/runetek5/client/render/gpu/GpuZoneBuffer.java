package com.jagex.game.runetek5.client.render.gpu;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.toolkit.opengl.buffer.AbstractArbBufferGL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL15;

/** Owned by one mesh/material batch. Binding and disposal use the toolkit's VBO lifecycle. */
public final class GpuZoneBuffer extends AbstractArbBufferGL implements ArrayBufferGL {
	private final GpuZoneRanges ranges;

	GpuZoneBuffer(GlToolkit gl, GpuZoneRanges ranges, byte[] initial) {
		super(gl, GL15.GL_ELEMENT_ARRAY_BUFFER, initial, ranges.bytes(), true);
		this.ranges = ranges;
		GpuController.uploaded(ranges.bytes(), true);
	}

	void refresh(byte[][] data, int[] lengths, boolean[] pending) {
		ranges.prepare(lengths);
		for (int z = 0; z < lengths.length; z++) {
			if (!pending[z]) continue;
			updateRange(ranges.start(z), data[z], lengths[z]);
			GpuController.uploaded(lengths[z], true);
			GpuController.zoneUploaded();
			pending[z] = false;
		}
	}

	public int count() { return ranges.total(); }

	public void draw(int first, int count) {
		if (first != 0 || count != ranges.total()) throw new IllegalArgumentException("Partial terrain batch");
		ranges.draw();
	}

	@Override protected void setAsActiveBuffer() { toolkit.method1970(this); }
	@Override public int getId() { return id; }
	@Override public long getAddress() { return 0L; }
	@Override public int getStride() { return GL11.GL_UNSIGNED_SHORT; }
	@Override public void method3657(byte[] data, int length) {
		throw new UnsupportedOperationException("Use zone updates");
	}
}
