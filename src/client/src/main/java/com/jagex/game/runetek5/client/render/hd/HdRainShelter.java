package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.config.sequence.SeqTypeList;
import com.jagex.game.runetek5.deob.Class65;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import java.nio.ShortBuffer;
import java.util.Arrays;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Highest rain stop per tile, independent of the camera's roof removal and visibility masks. */
final class HdRainShelter {
	private static final int UNIT = GL13.GL_TEXTURE5;
	private static final int ROOF = 4, BRIDGE = 2;
	private static final int STOREY = 240;
	private Class65[] source;
	private byte[][][] flags;
	private int baseX, baseZ, texture, size;
	private ShortBuffer pixels;
	int tiles, uploads;

	static boolean covered(byte[][][] flags, int plane, int x, int z, boolean floor) {
		return plane > 0 && (floor || flag(flags, plane - 1, x, z, ROOF)
				|| plane == 1 && flag(flags, 1, x, z, BRIDGE));
	}

	private static boolean flag(byte[][][] flags, int plane, int x, int z, int bit) {
		if (flags == null || plane >= flags.length || flags[plane] == null || x >= flags[plane].length) return false;
		byte[] column = flags[plane][x];
		return column != null && z < column.length && (column[z] & bit) != 0;
	}

	static short encode(int y) {
		// Reserve zero for open sky. Native Y increases downwards.
		return (short) (Math.max(-32767, Math.min(32767, y)) + 32768);
	}

	void update(HdEnvironment env) {
		Class65[] ground = Class16_Sub1_Sub6.aClass65Array4;
		byte[][][] current = SeqTypeList.aByteArrayArrayArray2;
		if (ground == null || ground.length == 0 || !(ground[0] instanceof GlGround)) {
			source = null;
			flags = null;
			tiles = 0;
			return;
		}
		if (baseX == env.getRegionX() && baseZ == env.getRegionY() && flags == current
				&& Arrays.equals(source, ground)) return;
		baseX = env.getRegionX();
		baseZ = env.getRegionY();
		source = ground.clone();
		flags = current;
		int width = ground[0].anInt5262, height = ground[0].anInt5258;
		int side = 1;
		while (side < Math.max(width, height)) side *= 2;
		if (size != side) {
			size = side;
			pixels = BufferUtils.createShortBuffer(size * size * 4);
		}
		tiles = 0;
		pixels.clear();
		for (int z = 0; z < size; z++) {
			for (int x = 0; x < size; x++) {
				if (x >= width || z >= height || !writeTile(x, z)) {
					pixels.put((short) 0).put((short) 0).put((short) 0).put((short) 0);
				} else {
					tiles++;
				}
			}
		}
		pixels.flip();
		if (tiles > 0) upload();
	}

	private boolean writeTile(int x, int z) {
		// Bridge decks retain their original ground plane even when scene slots move down.
		for (int p = source.length; p > 0; p--) {
			Class65 upper = p < source.length ? source[p] : null;
			if (upper != null && (x >= upper.anInt5262 || z >= upper.anInt5258)) upper = null;
			short[] indices = upper instanceof GlGround
					? ((GlGround) upper).tileVertexIndices[z * upper.anInt5262 + x] : null;
			if (!covered(flags, p, x, z, indices != null && indices.length >= 3)) continue;
			Class65 surface = upper != null ? upper : source[p - 1];
			if (surface == null || x >= surface.anInt5262 || z >= surface.anInt5258) continue;
			// Roof flags on the last plane have no upper height grid.
			int lift = upper == null ? STOREY : 0;
			pixels.put(encode(surface.l(x, z) - lift)).put(encode(surface.l(x + 1, z) - lift));
			pixels.put(encode(surface.l(x, z + 1) - lift)).put(encode(surface.l(x + 1, z + 1) - lift));
			return true;
		}
		return false;
	}

	private void upload() {
		int old = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		try {
			if (texture == 0) texture = GL11.glGenTextures();
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA16, size, size, 0,
					GL11.GL_RGBA, GL11.GL_UNSIGNED_SHORT, pixels);
			uploads++;
		} finally {
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, old);
		}
	}

	int bind(HdProgram program) {
		return bind(program, tiles == 0 ? GL13.GL_TEXTURE0 : GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE));
	}

	int bind(HdProgram program, int active) {
		program.setShelter(tiles == 0 ? 0 : size);
		if (tiles == 0) return -1;
		GL13.glActiveTexture(UNIT);
		int old = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		GL13.glActiveTexture(active);
		return old;
	}

	static void restore(int old) {
		if (old >= 0) restore(old, GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE));
	}

	static void restore(int old, int active) {
		if (old < 0) return;
		GL13.glActiveTexture(UNIT);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, old);
		GL13.glActiveTexture(active);
	}

	void destroy() {
		if (texture != 0) GL11.glDeleteTextures(texture);
		texture = 0;
		source = null;
		flags = null;
		tiles = 0;
	}
}
