package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ElementsBufferGL;
import com.jagex.game.runetek5.cache.node.GlGroundLayer;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;

import jaclib.memory.NativeBuffer;
import jaclib.memory.Stream;

/**
 * Stores the overlay/underlay role of each ground corner and vertex for the
 * opt-in 117 HD terrain blend. Terrain marks overlay corners while building
 * tile arrays; GlGround records them per tile, uploads role and owner rank
 * for shader interpolation, and keeps the native layer key/sort order intact.
 */
public final class HdGroundRoles {
	private final int width;
	private final int length;
	private int[] cornerRoles;
	private byte[][] tileRoles;
	private float[] vertexRoles;
	private Class177 coordinates;

	public HdGroundRoles(int width, int length) {
		this.width = width;
		this.length = length;
		this.tileRoles = new byte[width * length][];
	}

	public void setCornerRoles(int[] roles) {
		this.cornerRoles = roles;
	}

	public boolean cornerOverlay(int index) {
		return this.cornerRoles != null && index >= 0 && index < this.cornerRoles.length
				&& this.cornerRoles[index] != 0;
	}

	public void storeTileRoles(int tileX, int tileZ) {
		if (this.cornerRoles == null || tileX < 0 || tileZ < 0 || tileX >= this.width
				|| tileZ >= this.length) {
			return;
		}
		byte[] roles = new byte[this.cornerRoles.length];
		for (int corner = 0; corner < roles.length; corner++) {
			roles[corner] = this.cornerRoles[corner] != 0 ? (byte) 1 : 0;
		}
		this.tileRoles[tileX * this.length + tileZ] = roles;
	}

	public void clearCornerRoles() {
		this.cornerRoles = null;
	}

	public boolean tileOverlay(int tileX, int tileZ, int corner) {
		if (this.tileRoles == null || tileX < 0 || tileZ < 0 || tileX >= this.width
				|| tileZ >= this.length) {
			return false;
		}
		byte[] roles = this.tileRoles[tileX * this.length + tileZ];
		return roles != null && corner >= 0 && corner < roles.length && roles[corner] != 0;
	}

	public void beginVertices(int maxVertices) {
		this.vertexRoles = maxVertices <= 0 ? null : new float[maxVertices];
		this.coordinates = null;
	}

	public void setVertex(int vertex, boolean overlay) {
		if (this.vertexRoles != null && vertex >= 0 && vertex < this.vertexRoles.length) {
			this.vertexRoles[vertex] = overlay ? 1.0F : 0.0F;
		}
	}

	public void finishVertices(GlToolkit toolkit, int vertexCount, GlGroundLayer[] owners, GlGroundLayer[] layers) {
		this.tileRoles = null;
		if (toolkit == null || toolkit.aNativeHeap2 == null || this.vertexRoles == null
				|| vertexCount <= 0) {
			this.vertexRoles = null;
			this.coordinates = null;
			return;
		}
		// Rank only opaque shader-compatible owners. A native effect or missing
		// corner makes the whole triangle fall back to native alpha.
		for (int i = 0; i < layers.length; i++) {
			GlGroundLayer layer = layers[i];
			int id = layer.anInt1647;
			MaterialType m = id < 0 || toolkit.materialProvider == null ? null : toolkit.materialProvider.getMetrics(id);
			layer.hdOrder = m != null && HdMaterialMap.isShadeableTerrain(id, layer.anInt1640,
					layer.waterDepth, m.aBoolean640, m.aByte89, m.aByte91, m.aByte93) ? i : -1;
		}
		int count = Math.min(vertexCount, this.vertexRoles.length);
		NativeBuffer buffer = toolkit.aNativeHeap2.a(count * 8);
		Stream stream = new Stream(buffer);
		for (int vertex = 0; vertex < count; vertex++) {
			float rank = owners[vertex] == null ? -1 : owners[vertex].hdOrder;
			if (toolkit.bigEndianess) {
				stream.a(this.vertexRoles[vertex]);
				stream.a(rank);
			} else {
				stream.b(this.vertexRoles[vertex]);
				stream.b(rank);
			}
		}
		stream.b();
		ElementsBufferGL elements = toolkit.method1902(buffer, stream.a(), 8);
		this.coordinates = new Class177(elements, 5126, 2, 0);
		this.vertexRoles = null;
	}

	public Class177 coordinates() {
		return this.coordinates;
	}

	public void reset() {
		this.cornerRoles = null;
		this.tileRoles = null;
		this.vertexRoles = null;
		this.coordinates = null;
	}
}
