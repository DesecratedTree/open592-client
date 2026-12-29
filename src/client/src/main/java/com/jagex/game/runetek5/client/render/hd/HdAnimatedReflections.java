package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.deob.Class177;
import java.util.ArrayList;
import java.util.List;

/** Scene models draw after water. Retain one pose until the next water pass. */
final class HdAnimatedReflections {
	static final class Pose {
		final HdShadowCaster mesh;
		private final long revision;

		Pose(HdShadowCaster mesh, Class177 colour) {
			this.mesh = mesh;
			mesh.colours = new Class177(colour.anInterface11_7, colour.aShort68, colour.aByte56, colour.aByte55);
			revision = colour.anInterface11_7.contentRevision();
		}

		boolean current() {
			return mesh.isCurrent() && mesh.colours.anInterface11_7.contentRevision() == revision;
		}
	}

	List<Pose> active = new ArrayList<>();
	private List<Pose> pending = new ArrayList<>();

	void advance(boolean continuous) {
		List<Pose> old = active;
		active = pending;
		pending = old;
		pending.clear();
		if (!continuous) active.clear();
	}

	void clear() {
		active.clear();
		pending.clear();
	}

	void add(HdShadowStreams streams, Class177 vertices, Class177 colours, ArrayBufferGL indices,
			int start, int count, float[] matrix, int radius, int minY, int maxY) {
		if (vertices == null || colours == null || colours.anInterface11_7 == null || count <= 0
				|| pending.size() >= HdShadowStreams.SLOTS) return;
		Class177 retained = streams.retained(vertices);
		if (retained == vertices) return;
		Class177 colour = streams.retained(colours);
		HdShadowCaster mesh = new HdShadowCaster(retained, indices, start, count, matrix, radius, minY, maxY);
		pending.add(new Pose(mesh, colour));
	}
}
