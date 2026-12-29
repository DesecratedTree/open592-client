package com.jagex.game.runetek5.client.render.hd;

import java.nio.FloatBuffer;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

/** Plane-local light data on unit four, leaving the native texture units untouched. */
final class HdLightAtlas {
	private final int[] textures = new int[4];
	private final float[][] previous = new float[4][];
	private final FloatBuffer upload = BufferUtils.createFloatBuffer(HdLightGrid.SIZE * HdLightGrid.SIZE * 4);
	int uploads, reused;

	void draw(HdProgram program, HdLightGrid grid, int plane, int strength, Runnable geometry) {
		int unit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		GL13.glActiveTexture(GL13.GL_TEXTURE4);
		int old = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		try {
			boolean create = textures[plane] == 0;
			if (create) textures[plane] = GL11.glGenTextures();
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, textures[plane]);
			if (create) {
				GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
				GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
				GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL30.GL_RGBA32F, HdLightGrid.SIZE, HdLightGrid.SIZE,
						0, GL11.GL_RGBA, GL11.GL_FLOAT, (FloatBuffer) null);
			}
			if (grid.dirty && !create && java.util.Arrays.equals(previous[plane], grid.pixels)) {
				grid.dirty = false;
				reused++;
			}
			if (create || grid.dirty) {
				upload.clear();
				upload.put(grid.pixels);
				upload.flip();
				GL11.glTexSubImage2D(GL11.GL_TEXTURE_2D, 0, 0, 0, HdLightGrid.SIZE, HdLightGrid.SIZE,
						GL11.GL_RGBA, GL11.GL_FLOAT, upload);
				if (previous[plane] == null) previous[plane] = new float[grid.pixels.length];
				System.arraycopy(grid.pixels, 0, previous[plane], 0, grid.pixels.length);
				grid.dirty = false;
				uploads++;
			}
			GL13.glActiveTexture(unit);
			program.setLightGrid(grid.originX, grid.originZ, strength * 0.01F);
			geometry.run();
		} finally {
			GL13.glActiveTexture(GL13.GL_TEXTURE4);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, old);
			GL13.glActiveTexture(unit);
			program.setLightGrid(0, 0, 0);
		}
	}

	void destroy() {
		for (int i = 0; i < textures.length; i++) {
			if (textures[i] != 0) GL11.glDeleteTextures(textures[i]);
			textures[i] = 0;
			previous[i] = null;
		}
	}
}
