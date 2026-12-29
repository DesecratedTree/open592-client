package com.jagex.game.runetek5.client.render.hd;

import java.awt.Canvas;
import java.awt.EventQueue;
import java.awt.Frame;
import java.nio.ByteBuffer;
import jaggl.OpenGL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.EXTFramebufferObject;

/** Check activation before any fixture can save an already corrupted framebuffer binding. */
public final class HdActivationCheck {
	public static void main(String[] args) throws Exception {
		Frame window = new Frame("117 HD activation check");
		Canvas canvas = new Canvas();
		EventQueue.invokeAndWait(() -> {
			window.add(canvas);
			window.setSize(192, 160);
			window.setVisible(true);
		});
		OpenGL gl = new OpenGL();
		try {
			gl.init(canvas, 8, 8, 8, 24, 0, 0);
			if (!gl.attach()) {
				throw new AssertionError("Could not attach jaggl");
			}
			check(gl);
		} finally {
			gl.detach();
			gl.release();
			EventQueue.invokeAndWait(window::dispose);
		}
	}

	private static void check(OpenGL gl) throws Exception {
		HdProgram terrain = HdProgram.compile(HdShaderSource.load(HdShaderSource.TERRAIN_VERTEX),
				HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT));
		HdProgram model = HdProgram.compile(HdShaderSource.load(HdShaderSource.MODEL_VERTEX),
				HdShaderSource.load(HdShaderSource.MODEL_FRAGMENT));
		int texture = GL11.glGenTextures();
		ByteBuffer pixel = ByteBuffer.allocateDirect(4);
		try {
			for (int cycle = 0; cycle < 10; cycle++) {
				int unit = GL13.GL_TEXTURE0 + cycle % 3;
				GL13.glActiveTexture(unit);
				GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
				HdShadowPass pass = HdShadowPass.create();
				try {
					checkBindings(unit, texture);
					HdFixture.Result result = HdFixtureRenderer.render(terrain, model, pass);
					HdFixture.verifyShadowEffect("terrain", result.terrainUnlit, result.terrainShadowed);
					HdFixture.verifyShadowEffect("model", result.modelUnlit, result.modelShadowed);
					checkSoftEdge(result.terrainUnlit, result.terrainShadowed);
					checkSoftEdge(result.modelUnlit, result.modelShadowed);
					checkBindings(unit, texture);
					// Alternate colours on the actual back buffer while shadows are live.
					GL11.glClearColor(cycle % 2, 0, 0, 1);
					GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
					GL11.glReadPixels(1, 1, 1, 1, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixel);
					if ((pixel.get(0) & 255) != (cycle % 2) * 255) {
						throw new AssertionError("Back buffer did not update on cycle " + cycle);
					}
					gl.swapBuffers();
				} finally {
					pass.destroy();
				}
				checkBindings(unit, texture);
				int error = GL11.glGetError();
				if (error != GL11.GL_NO_ERROR) {
					throw new AssertionError("GL error 0x" + Integer.toHexString(error));
				}
			}
			HdPostCheck.run();
			HdSurfaceCheck.run(terrain);
			com.jagex.game.runetek5.client.runelite.OverlayGpuCheck.run();
			System.out.println("117 HD activation passed 10 cycles with back-buffer updates and shadow pixels");
		} finally {
			GL11.glDeleteTextures(texture);
			model.destroy();
			terrain.destroy();
		}
	}

	private static void checkSoftEdge(byte[] lit, byte[] shaded) {
		int max = 0;
		for (int i = 0; i < lit.length; i += 4) {
			max = Math.max(max, (lit[i] & 255) - (shaded[i] & 255));
		}
		int partial = 0;
		for (int i = 0; i < lit.length; i += 4) {
			int delta = (lit[i] & 255) - (shaded[i] & 255);
			if (delta > 1 && delta < max - 1) partial++;
		}
		if (partial == 0) throw new AssertionError("No filtered shadow edge");
	}

	private static void checkBindings(int unit, int texture) {
		if (GL11.glGetInteger(EXTFramebufferObject.GL_RENDERBUFFER_BINDING_EXT) != 0) {
			throw new AssertionError("Shadow depth renderbuffer still bound");
		}
		int target = GL11.glGetInteger(EXTFramebufferObject.GL_FRAMEBUFFER_BINDING_EXT);
		int bound = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		if (target != 0 || bound != texture || GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE) != unit) {
			throw new AssertionError("Expected window framebuffer 0 and texture " + texture
					+ ", got framebuffer " + target + " and texture " + bound);
		}
	}
}
