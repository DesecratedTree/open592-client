package com.jagex.game.runetek5.client.render.hd;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

/** Optional depth attachment on the existing world resolve, owned by that target. */
final class HdAmbientOcclusion {
	private int texture, format;

	static int depthFormat(int bits, int stencilBits) {
		if (bits == 16 && stencilBits == 0) return GL14.GL_DEPTH_COMPONENT16;
		if (bits != 24) return 0;
		return stencilBits == 0 ? GL14.GL_DEPTH_COMPONENT24 : GL30.GL_DEPTH24_STENCIL8;
	}

	static int pairs(HdSettings.Quality quality) {
		switch (quality) {
			case PERFORMANCE: return 3;
			case HIGH: return 8;
			default: return 5;
		}
	}

	static boolean perspective(float[] matrix) {
		return matrix[11] == -1 && matrix[14] < 0 && matrix[10] <= -1 && matrix[5] != 0;
	}

	// Called with the world framebuffer bound for drawing, before the colour resolve.
	boolean prepare(int w, int h, int requested) {
		if (format != requested) {
			if (texture != 0) {
				GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, 0, 0);
				destroy();
			}
			format = requested;
			if (requested != 0) {
				boolean packed = requested == GL30.GL_DEPTH24_STENCIL8;
				texture = HdWaterScene.attach(w, h, requested, packed ? GL30.GL_DEPTH_STENCIL : GL11.GL_DEPTH_COMPONENT,
						packed ? GL30.GL_UNSIGNED_INT_24_8 : GL11.GL_UNSIGNED_INT, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_NEAREST);
				if (GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
					GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL11.GL_TEXTURE_2D, 0, 0);
					GL11.glDeleteTextures(texture);
					texture = 0; // Remember unsupported formats until the source changes.
				}
			}
		}
		return texture != 0;
	}

	void bind() {
		GL13.glActiveTexture(GL13.GL_TEXTURE2);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
	}

	long bytes(int w, int h) {
		return texture == 0 ? 0 : (long) w * h * (format == GL14.GL_DEPTH_COMPONENT16 ? 2 : 4);
	}

	void destroy() {
		if (texture != 0) GL11.glDeleteTextures(texture);
		texture = format = 0;
	}
}
