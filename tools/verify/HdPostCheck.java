package com.jagex.game.runetek5.client.render.hd;

import java.nio.ByteBuffer;
import java.util.Arrays;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/** Pixel and state checks in the activation check's real compatibility context. */
final class HdPostCheck {
	private static final ByteBuffer PIXEL = ByteBuffer.allocateDirect(4);

	private static int red(int x, int y) {
		GL11.glReadPixels(x, y, 1, 1, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, PIXEL);
		return PIXEL.get(0) & 255;
	}

	private static HdSettings options(boolean bloom, boolean grade, boolean aa, HdSettings.Quality quality) {
		return new HdSettings(true, false, false, false, false, 100, 100, false, bloom, grade, aa, quality);
	}

	static void run() throws Exception {
		HdPostProcess post = new HdPostProcess();
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		try {
			int[] viewport = {3, 2, 96, 96};
			GL11.glViewport(3, 2, 96, 96);
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			GL11.glClearColor(0.75f, 0.2f, 0.3f, 1);
			GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
			int before = red(20, 20);
			GL11.glEnable(GL11.GL_SCISSOR_TEST);
			GL11.glScissor(43, 42, 16, 16);
			GL11.glClearColor(1, 1, 1, 1);
			GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
			int unit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
			int texture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
			post.render(8, 8, 80, 80, options(false, true, false, null));
			if (red(20, 20) <= before || red(9, 20) != before) throw new AssertionError("Grade bounds");
			int neighbour = red(41, 50);
			post.render(8, 8, 80, 80, options(true, false, false, null));
			if (red(41, 50) <= neighbour || red(9, 20) != before) throw new AssertionError("Bloom falloff");
			int[] after = new int[4];
			GL11.glGetIntegerv(GL11.GL_VIEWPORT, after);
			if (!Arrays.equals(viewport, after) || !GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)
					|| GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE) != unit
					|| GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D) != texture
					|| GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM) != 0
					|| GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING) != 0
					|| GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING) != 0) {
				throw new AssertionError("Post state leak");
			}
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			GL11.glClearColor(0, 0, 0, 1);
			GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
			GL11.glEnable(GL11.GL_SCISSOR_TEST);
			for (int i = 0; i < 80; i++) {
				GL11.glScissor(11, 10 + i, 12 + i / 2, 1);
				GL11.glClearColor(1, 1, 1, 1);
				GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
			}
			post.render(8, 8, 80, 80, options(false, false, true, null));
			int softened = 0;
			for (int i = 4; i < 76; i++) {
				for (int x = 22; x <= 23; x++) {
					int channel = red(x + i / 2, 10 + i);
					if (channel > 0 && channel < 255) softened++;
				}
			}
			if (softened < 24) throw new AssertionError("FXAA diagonal " + softened);
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			benchmark(post);
			int error = GL11.glGetError();
			if (error != 0) throw new AssertionError("Post GL error " + Integer.toHexString(error));
			System.out.println("117 HD post passed, softened=" + softened + " " + post.summary());
		} finally {
			post.destroy();
			GL11.glPopAttrib();
		}
	}

	private static void benchmark(HdPostProcess post) {
		int fbo = GL30.glGenFramebuffers();
		int buffer = GL30.glGenRenderbuffers();
		try {
			GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo);
			// A missing attachment must leave the caller in charge, without a blit.
			String original = post.summary();
			post.render(0, 0, 80, 80, options(true, true, true, null));
			if (!original.equals(post.summary())) throw new AssertionError("Incomplete target was used");
			GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, buffer);
			int samples = Math.min(4, GL11.glGetInteger(GL30.GL_MAX_SAMPLES));
			GL30.glRenderbufferStorageMultisample(GL30.GL_RENDERBUFFER, samples, GL11.GL_RGBA8, 1280, 720);
			GL30.glFramebufferRenderbuffer(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0,
					GL30.GL_RENDERBUFFER, buffer);
			if (GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
				throw new AssertionError("MSAA fixture");
			}
			GL11.glViewport(0, 0, 1280, 720);
			for (HdSettings.Quality quality : HdSettings.Quality.values()) {
				HdSettings all = options(true, true, true, quality);
				GL11.glClearColor(0.8f, 0.5f, 0.25f, 1);
				GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
				for (int i = 0; i < 30; i++) post.render(0, 0, 1280, 720, all);
				GL11.glFinish();
				long start = System.nanoTime();
				for (int i = 0; i < 60; i++) post.render(0, 0, 1280, 720, all);
				GL11.glFinish();
				System.out.println("117 HD 720p " + samples + "x MSAA " + quality + " ms/pass="
						+ (System.nanoTime() - start) / 60000000.0 + " " + post.summary());
				if (GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING) != fbo
						|| GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING) != 0) {
					throw new AssertionError("Split FBO bindings");
				}
			}
		} finally {
			GL30.glBindFramebuffer(GL30.GL_FRAMEBUFFER, 0);
			GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, 0);
			GL30.glDeleteFramebuffers(fbo);
			GL30.glDeleteRenderbuffers(buffer);
		}
	}
}
