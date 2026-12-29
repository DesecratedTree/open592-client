package com.jagex.game.runetek5.client.render.hd;

import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL30;

/** One read-only snapshot before the first depth-water batch, never after HUD composition. */
final class HdWaterScene {
	private final int[] viewport = new int[4];
	private int fbo, colour, depth, width, height, format;
	private int left, bottom;
	private boolean attempted, ready;
	int captures;
	HdWaterMirror mirror;

	void begin() {
		attempted = ready = false;
		if (mirror != null) mirror.ready = false;
	}

	static boolean fits(int x, int y, int w, int h, int vw, int vh) {
		return x >= 0 && y >= 0 && w > 0 && h > 0 && w <= vw && h <= vh
				&& x <= vw - w && y <= vh - h && (long) w * h <= 8388608L;
	}

	boolean capture(int x, int y, int w, int h) {
		if (attempted) return ready;
		attempted = true;
		GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
		if (!fits(x, y, w, h, viewport[2], viewport[3])) return false;
		left = viewport[0] + x;
		bottom = viewport[1] + viewport[3] - y - h;
		int bits = GL11.glGetInteger(GL11.GL_DEPTH_BITS);
		if (bits != 24 && bits != 16) return false;
		int targetFormat = bits == 16 ? GL14.GL_DEPTH_COMPONENT16
				: GL11.glGetInteger(GL11.GL_STENCIL_BITS) > 0 ? GL30.GL_DEPTH24_STENCIL8 : GL14.GL_DEPTH_COMPONENT24;
		int draw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
		int read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
		int unit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		boolean scissor = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
		try {
			// Never resolve an old front buffer (including last frame's HUD).
			GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, draw);
			int source = GL11.glGetInteger(GL11.GL_READ_BUFFER);
			if (source == GL11.GL_NONE || source != GL11.glGetInteger(GL11.GL_DRAW_BUFFER)) return false;
			if (scissor) GL11.glDisable(GL11.GL_SCISSOR_TEST);
			if (w != width || h != height || format != targetFormat) {
				releaseTargets();
				fbo = GL30.glGenFramebuffers();
				GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo);
				colour = attach(w, h, GL11.GL_RGBA8, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE,
						GL30.GL_COLOR_ATTACHMENT0, GL11.GL_LINEAR);
				boolean packed = targetFormat == GL30.GL_DEPTH24_STENCIL8;
				depth = attach(w, h, targetFormat, packed ? GL30.GL_DEPTH_STENCIL : GL11.GL_DEPTH_COMPONENT,
						packed ? GL30.GL_UNSIGNED_INT_24_8 : GL11.GL_UNSIGNED_INT,
						GL30.GL_DEPTH_ATTACHMENT, GL11.GL_NEAREST);
				if (GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
					releaseTargets();
					return false;
				}
				width = w;
				height = h;
				format = targetFormat;
			}
			GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo);
			GL30.glBlitFramebuffer(left, bottom, left + w, bottom + h, 0, 0, w, h,
					GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT, GL11.GL_NEAREST);
			ready = true;
			captures++;
			return true;
		} finally {
			GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
			GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
			if (scissor) GL11.glEnable(GL11.GL_SCISSOR_TEST);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
			GL13.glActiveTexture(unit);
		}
	}

	static int attach(int w, int h, int format, int channels, int type, int attachment, int filter) {
		int texture = GL11.glGenTextures();
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, filter);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, filter);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
		GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, format, w, h, 0, channels, type, (ByteBuffer) null);
		GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER, attachment, GL11.GL_TEXTURE_2D, texture, 0);
		return texture;
	}

	void bind(HdProgram program) {
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, colour);
		GL13.glActiveTexture(GL13.GL_TEXTURE2);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, depth);
		program.waterBounds(left, bottom, width, height, viewport);
		if (mirror != null) mirror.bind(program);
	}

	void destroy() {
		begin();
		if (mirror != null) mirror.destroy();
		mirror = null;
		releaseTargets();
	}

	private void releaseTargets() {
		if (fbo != 0) GL30.glDeleteFramebuffers(fbo);
		if (colour != 0) GL11.glDeleteTextures(colour);
		if (depth != 0) GL11.glDeleteTextures(depth);
		fbo = colour = depth = width = height = format = 0;
	}
}
