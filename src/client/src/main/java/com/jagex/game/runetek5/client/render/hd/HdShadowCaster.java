package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.deob.Class177;
import java.util.List;

/**
 * Retained reference to one shaded batch for the next frame's shadow pass.
 * The class keeps the batch's vertex/index buffers and its model-to-world
 * matrix so the same geometry can be drawn into the shadow map without
 * replaying scene logic.
 */
final class HdShadowCaster {

	private final long vertexRevision;

	private final long indexRevision;

	final Class177 vertices;

	final ArrayBufferGL indices;

	final int index;

	int count;

	final boolean terrain;
	boolean offscreen, tileCulled;
	Class177 colours, uv;
	int material = -1;
	boolean nativeOnly;
	private long colourRevision, uvRevision;

	void surface(Class177 colour, Class177 coordinates, int id) {
		material = id;
		colours = snapshot(colour);
		colourRevision = colours.anInterface11_7.contentRevision();
		if (id >= 0 && coordinates != null && coordinates.anInterface11_7 != null) {
			uv = snapshot(coordinates);
			uvRevision = uv.anInterface11_7.contentRevision();
		}
	}

	private static Class177 snapshot(Class177 layout) {
		return new Class177(layout.anInterface11_7, layout.aShort68, layout.aByte56, layout.aByte55);
	}
	final int radius, minY, maxY;

	final float[] worldMatrix;

	HdShadowCaster(Class177 vertices, ArrayBufferGL indices, int index, int count, float[] worldMatrix) {
		this(vertices, indices, index, count, worldMatrix, -1, 0, 0);
	}

	HdShadowCaster(Class177 vertices, ArrayBufferGL indices, int index, int count, float[] worldMatrix,
			int radius, int minY, int maxY) {
		this.radius = radius;
		this.minY = minY;
		this.maxY = maxY;
		// Model descriptors are mutable. Keep the original position layout and
		// backing store, and never replay an old range after a streaming upload.
		this.vertices = new Class177(vertices.anInterface11_7, vertices.aShort68,
				vertices.aByte56, vertices.aByte55);
		this.vertexRevision = vertices.anInterface11_7.contentRevision();
		this.indexRevision = indices.contentRevision();
		this.indices = indices;
		this.index = index;
		this.count = count;
		this.terrain = worldMatrix == null;
		this.worldMatrix = terrain ? HdShadowMap.identity() : worldMatrix;
	}

	boolean outside(HdShadowMap.ShadowView view) {
		if (terrain || radius < 0 || minY > maxY) return false;
		return outsideAxis(view, view.getRightX(), view.getRightY(), view.getRightZ(), view.getExtentX())
				|| outsideAxis(view, view.getUpX(), view.getUpY(), view.getUpZ(), view.getExtentY());
	}

	// Project the native bounding cylinder, including the model's rotation
	// and scale. Keep anything touching an edge or lacking trustworthy bounds.
	private boolean outsideAxis(HdShadowMap.ShadowView v, float x, float y, float z, float halfWidth) {
		float[] m = worldMatrix;
		float origin = x * (m[12] - v.getCentreX()) + y * (m[13] - v.getCentreY()) + z * (m[14] - v.getCentreZ());
		float a = x * m[0] + y * m[1] + z * m[2];
		float b = x * m[4] + y * m[5] + z * m[6];
		float c = x * m[8] + y * m[9] + z * m[10];
		float low = origin + Math.min(b * minY, b * maxY);
		float high = origin + Math.max(b * minY, b * maxY);
		float gap = Math.max(low, -high) - halfWidth;
		return gap > 0 && gap * gap > (float) radius * radius * (a * a + c * c);
	}

	// The depth pass ignores material changes. Join adjacent triangle ranges
	// only within one model submission and one immutable position layout.
	boolean append(Class177 positions, ArrayBufferGL elements, int start, int length, float[] transform) {
		if (terrain || transform != worldMatrix || indices != elements || index + count != start
				|| count % 3 != 0 || length % 3 != 0 || vertices.anInterface11_7 != positions.anInterface11_7
				|| vertices.aShort68 != positions.aShort68 || vertices.aByte56 != positions.aByte56
				|| vertices.aByte55 != positions.aByte55 || !isCurrent()) return false;
		count += length;
		return true;
	}

	private float distanceSquared(float x, float z) {
		if (terrain) return -1; // A single terrain layer spans the entire scene.
		float dx = worldMatrix[12] - x;
		float dz = worldMatrix[14] - z;
		return dx * dx + dz * dz;
	}

	// Resolve equal distances spatially so rotating the camera cannot
	// reorder neighbouring objects at the budget boundary.
	private static int compare(HdShadowCaster a, HdShadowCaster b, float x, float z) {
		int order = Float.compare(a.distanceSquared(x, z), b.distanceSquared(x, z));
		for (int i = 12; order == 0 && i <= 14; i++) {
			order = Float.compare(a.worldMatrix[i], b.worldMatrix[i]);
		}
		return order;
	}

	static int limit(List<HdShadowCaster> casters, int budget, float x, float z) {
		casters.removeIf(caster -> !caster.isCurrent());
		int excess = casters.size() - budget;
		if (excess <= 0) return 0;
		casters.sort((a, b) -> compare(a, b, x, z));
		casters.subList(budget, casters.size()).clear();
		return excess;
	}

	boolean positionsCurrent() {
		return vertices.anInterface11_7.contentRevision() == vertexRevision;
	}

	boolean isCurrent() {
		return positionsCurrent() && indices.contentRevision() == indexRevision
				&& (colours == null || colours.anInterface11_7.contentRevision() == colourRevision)
				&& (uv == null || uv.anInterface11_7.contentRevision() == uvRevision);
	}
}
