package com.jagex.game.runetek5.client.runelite;

import java.awt.Color;
import java.nio.ByteBuffer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL33;

/**
 * Real GPU check: draws a known overlay over a frame while the GL state looks
 * like the end of a game frame (fog, scissor, depth test, combine texturing,
 * extra texture units, a scaled texture matrix), then reads the pixels back.
 */
public final class OverlayGpuCheck {
	private static final int WIDTH = 100;
	private static final int HEIGHT = 70;

	private OverlayGpuCheck() {
	}

	public static void run() {
		int green = GL11.glGenTextures();
		int blue = GL11.glGenTextures();
		int rect = GL11.glGenTextures();
		int sampler = org.lwjgl.opengl.GL.getCapabilities().OpenGL33 ? GL33.glGenSamplers() : 0;
		int unpack = GL15.glGenBuffers();
		int previousActive = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		ByteBuffer pixel = ByteBuffer.allocateDirect(4);
		try {
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, green);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_REPEAT);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_REPEAT);
			upload(GL13.GL_TEXTURE0, GL11.GL_TEXTURE_2D, green, 0xff00ff00);
			GL13.glActiveTexture(GL13.GL_TEXTURE1);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, blue);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			upload(GL13.GL_TEXTURE1, GL11.GL_TEXTURE_2D, blue, 0xff0000ff);
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			GL11.glEnable(GL11.GL_TEXTURE_2D);
			GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, 0x8570);
			GL13.glActiveTexture(GL13.GL_TEXTURE1);
			GL11.glEnable(GL11.GL_TEXTURE_2D);
			GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, 0x8570);
			GL13.glActiveTexture(GL13.GL_TEXTURE0);

			GL11.glViewport(0, 0, WIDTH, HEIGHT);
			GL11.glClearColor(1, 0, 0, 1);
			GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
			GL11.glEnable(GL11.GL_FOG);
			GL11.glFogf(GL11.GL_FOG_START, -1000);
			GL11.glFogf(GL11.GL_FOG_END, 1000);
			GL11.glEnable(GL11.GL_SCISSOR_TEST);
			GL11.glScissor(0, 0, WIDTH, HEIGHT);
			GL11.glEnable(GL11.GL_DEPTH_TEST);
			GL11.glEnable(GL11.GL_ALPHA_TEST);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_ONE, GL11.GL_ZERO);
			// A live rectangular texture on unit 0, as scene texture draws leave.
			GL11.glBindTexture(0x84F5, rect);
			GL11.glTexParameteri(0x84F5, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(0x84F5, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			upload(0, 0x84F5, rect, 0xffffff00);
			GL11.glEnable(0x84F5);
			GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_MODULATE);
			GL11.glMatrixMode(GL11.GL_TEXTURE);
			GL11.glLoadIdentity();
			GL11.glScalef(4, 4, 1);
			GL11.glMatrixMode(GL11.GL_MODELVIEW);

			System.out.println("117 HD overlay GL max texture units="
					+ GL11.glGetInteger(0x84E2) + " rect=" + GL11.glIsEnabled(0x84F5));
			// Leave the unpack state a later client texture upload can leave behind:
			// a row length and skips that would read the wrong rows of the overlay.
			GL11.glPixelStorei(0x0CF2, 64);
			GL11.glPixelStorei(0x0CF3, 3);
			GL11.glPixelStorei(0x0CF4, 2);
			GL11.glPixelStorei(0x0CF5, 1);
			int beforeBlit = GL11.glGetError();
			if (beforeBlit != 0) {
				throw new AssertionError("Overlay setup GL error 0x" + Integer.toHexString(beforeBlit));
			}
			GL13.glActiveTexture(GL13.GL_TEXTURE1);
			if (sampler != 0) GL33.glBindSampler(0, sampler);
			GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, unpack);
			GL14.glBlendEquation(GL14.GL_FUNC_REVERSE_SUBTRACT);
			OverlayCompositor.resetForTest();
			int[] painted = OverlayCompositor.paintPass(WIDTH, HEIGHT, graphics -> {
				graphics.setColor(new Color(255, 0, 255, 255));
				graphics.fillRect(20, 20, 10, 10);
			});
			if (painted == null) {
				throw new AssertionError("Overlay pass painted nothing");
			}
			OverlayCompositor.blitForTest(WIDTH, HEIGHT, painted);
			int inside = read(pixel, 25, 25);
			int outside = read(pixel, 2, 2);
			if (inside != 0xffff00ff) {
				throw new AssertionError("Overlay pixel is 0x" + Integer.toHexString(inside)
						+ ", expected magenta 0xffff00ff");
			}
			if (outside != 0xffff0000) {
				throw new AssertionError("Frame outside overlay is 0x" + Integer.toHexString(outside)
						+ ", expected red 0xffff0000");
			}
			// A second pass at another place must draw only its own new region.
			int[] second = OverlayCompositor.paintPass(WIDTH, HEIGHT, graphics -> {
				graphics.setColor(new Color(0, 255, 255, 255));
				graphics.fillRect(60, 40, 8, 8);
			});
			OverlayCompositor.blitForTest(WIDTH, HEIGHT, second);
			int secondInside = read(pixel, 63, 43);
			int stillMagenta = read(pixel, 25, 25);
			if (secondInside != 0xff00ffff || stillMagenta != 0xffff00ff) {
				throw new AssertionError("Second overlay pass drew 0x" + Integer.toHexString(secondInside)
						+ " first became 0x" + Integer.toHexString(stillMagenta));
			}
			// The first magenta region now lies in the transparent gap between
			// two panels. Clear the framebuffer but keep the old overlay texture.
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			GL11.glClearColor(1, 0, 0, 1);
			GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
			int[] panels = OverlayCompositor.paintPass(WIDTH, HEIGHT, graphics -> {
				graphics.setColor(new Color(0, 0, 255, 128));
				graphics.fillRect(5, 5, 10, 10);
				graphics.fillRect(80, 50, 10, 10);
			});
			OverlayCompositor.blitForTest(WIDTH, HEIGHT, panels);
			if (read(pixel, 25, 25) != 0xffff0000 || read(pixel, 63, 43) != 0xffff0000
					|| (read(pixel, 7, 7) & 0xffffff) != 0x7f0080) {
				throw new AssertionError("Transparent overlay gap or half-alpha blend leaked");
			}
			if (GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING) != unpack
					|| GL11.glGetInteger(GL14.GL_BLEND_EQUATION) != GL14.GL_FUNC_REVERSE_SUBTRACT) {
				throw new AssertionError("Overlay did not restore upload and blend state");
			}
			int restoredActive = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
			if (restoredActive != GL13.GL_TEXTURE1) {
				throw new AssertionError("Active texture unit was not restored: " + restoredActive);
			}
			GL13.glActiveTexture(GL13.GL_TEXTURE1);
			int unit1Binding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			if (unit1Binding != blue) {
				throw new AssertionError("Unit 1 texture binding was not restored: " + unit1Binding);
			}
			if (!GL11.glIsEnabled(0x84F5) || !GL11.glIsEnabled(GL11.GL_TEXTURE_2D)) {
				throw new AssertionError("Texture targets were not restored");
			}
			if (GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D) != green) {
				throw new AssertionError("Unit 0 texture binding was not restored");
			}
			if (sampler != 0 && GL11.glGetInteger(GL33.GL_SAMPLER_BINDING) != sampler) {
				throw new AssertionError("Overlay did not restore the scene sampler");
			}
			if (GL11.glGetInteger(0x0CF2) != 64 || GL11.glGetInteger(0x0CF3) != 3
					|| GL11.glGetInteger(0x0CF4) != 2 || GL11.glGetInteger(0x0CF5) != 1) {
				throw new AssertionError("Unpack state was not restored");
			}
			if (!GL11.glIsEnabled(GL11.GL_TEXTURE_2D)) {
				throw new AssertionError("Unit 0 texturing was not restored");
			}
			int error = GL11.glGetError();
			if (error != 0) {
				throw new AssertionError("Overlay GL error 0x" + Integer.toHexString(error));
			}
			OverlayCompositor.resetForTest();
			System.out.println("117 HD overlay GPU check passed");
		} finally {
			GL14.glBlendEquation(GL14.GL_FUNC_ADD);
			GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, 0);
			GL15.glDeleteBuffers(unpack);
			if (sampler != 0) GL33.glDeleteSamplers(sampler);
			GL11.glPixelStorei(0x0CF2, 0);
			GL11.glPixelStorei(0x0CF3, 0);
			GL11.glPixelStorei(0x0CF4, 0);
			GL11.glPixelStorei(0x0CF5, 4);
			GL11.glDisable(GL11.GL_FOG);
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			GL11.glDisable(GL11.GL_DEPTH_TEST);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glMatrixMode(GL11.GL_TEXTURE);
			GL11.glLoadIdentity();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL13.glActiveTexture(GL13.GL_TEXTURE1);
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			GL11.glDisable(GL11.GL_TEXTURE_2D);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
			GL11.glDeleteTextures(green);
			GL11.glDeleteTextures(blue);
			GL11.glDeleteTextures(rect);
			GL13.glActiveTexture(previousActive);
		}
	}

	private static void upload(int unit, int target, int texture, int argb) {
		ByteBuffer data = ByteBuffer.allocateDirect(4 * 4 * 4);
		for (int i = 0; i < 16; i++) {
			data.putInt(argb);
		}
		data.flip();
		GL11.glTexImage2D(target, 0, GL11.GL_RGBA, 4, 4, 0, 0x80E1,
				GL11.GL_UNSIGNED_BYTE, data);
	}

	private static int read(ByteBuffer pixel, int x, int y) {
		pixel.clear();
		GL11.glReadPixels(x, HEIGHT - 1 - y, 1, 1, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixel);
		int r = pixel.get(0) & 255;
		int g = pixel.get(1) & 255;
		int b = pixel.get(2) & 255;
		int a = pixel.get(3) & 255;
		return (a << 24) | (r << 16) | (g << 8) | b;
	}
}
