package com.jagex.game.runetek5.client.render.hd;

import java.nio.ByteBuffer;

import jaggl.OpenGL;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/**
 * Draws the fixed 117 HD fixture through the active terrain and model programs
 * into an offscreen RGBA renderbuffer, then restores the GL state it touched.
 */
final class HdFixtureRenderer {

	private static final int FRAMEBUFFER = 0x8D40;
	private static final int RENDERBUFFER = 0x8D41;
	private static final int COLOR_ATTACHMENT0 = 0x8CE0;
	private static final int RGBA8 = 0x8058;
	private static final int FRAMEBUFFER_COMPLETE = 0x8CD5;
	private static final int READ_BUFFER = 0x0C02;
	private static final int PACK_ALIGNMENT = 0x0D05;
	private static final int ARRAY_BUFFER = 0x8892;
	private static final int ELEMENT_ARRAY_BUFFER = 0x8893;
	private static final int ARRAY_BUFFER_BINDING = 0x8894;
	private static final int ELEMENT_ARRAY_BUFFER_BINDING = 0x8895;
	private static final int FRAMEBUFFER_BINDING = 0x8CA6;
	private static final int RENDERBUFFER_BINDING = 0x8CA7;
	private static final int ACTIVE_TEXTURE = 0x84E0;
	private static final int CURRENT_PROGRAM = 0x8B8D;
	private static final int MATRIX_MODE = 0x0BA0;
	private static final int VIEWPORT = 0x0BA2;
	private static final int TEXTURE_BINDING_2D = 0x8069;

	private HdFixtureRenderer() {
	}

	static HdFixture.Result render(HdProgram terrainProgram, HdProgram modelProgram,
			HdShadowPass shadowPass) {
		int width = HdFixture.WIDTH;
		int height = HdFixture.HEIGHT;
		int previousProgram = GL11.glGetInteger(CURRENT_PROGRAM);
		int previousFramebuffer = GL11.glGetInteger(FRAMEBUFFER_BINDING);
		int previousRenderbuffer = GL11.glGetInteger(RENDERBUFFER_BINDING);
		int previousActiveTexture = GL11.glGetInteger(ACTIVE_TEXTURE);
		int previousMatrixMode = GL11.glGetInteger(MATRIX_MODE);
		int previousReadBuffer = GL11.glGetInteger(READ_BUFFER);
		int previousPackAlignment = GL11.glGetInteger(PACK_ALIGNMENT);
		int previousArrayBuffer = GL11.glGetInteger(ARRAY_BUFFER_BINDING);
		int previousElementBuffer = GL11.glGetInteger(ELEMENT_ARRAY_BUFFER_BINDING);
		int[] previousViewport = new int[4];
		GL11.glGetIntegerv(GL11.GL_VIEWPORT, previousViewport);

		OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
		int previousBinding0 = GL11.glGetInteger(TEXTURE_BINDING_2D);
		boolean previousEnabled0 = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
		OpenGL.glActiveTexture(GL13.GL_TEXTURE1);
		int previousBinding1 = GL11.glGetInteger(TEXTURE_BINDING_2D);
		boolean previousEnabled1 = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
		OpenGL.glActiveTexture(GL13.GL_TEXTURE2);
		int previousBinding2 = GL11.glGetInteger(TEXTURE_BINDING_2D);
		boolean previousEnabled2 = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
		OpenGL.glActiveTexture(previousActiveTexture);

		boolean previousVertexArray = GL11.glIsEnabled(GL11.GL_VERTEX_ARRAY);
		boolean previousNormalArray = GL11.glIsEnabled(GL11.GL_NORMAL_ARRAY);
		boolean previousColorArray = GL11.glIsEnabled(GL11.GL_COLOR_ARRAY);
		boolean previousTexCoordArray = GL11.glIsEnabled(GL11.GL_TEXTURE_COORD_ARRAY);

		int whiteTexture = 0;
		int framebuffer = 0;
		int renderbuffer = 0;
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		try {
			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glPushMatrix();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glPushMatrix();
			// Texture matrices are per unit. The fixture always uses unit zero.
			OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
			GL11.glMatrixMode(GL11.GL_TEXTURE);
			GL11.glPushMatrix();

			int[] textures = new int[1];
			OpenGL.glGenTextures(1, textures, 0);
			whiteTexture = textures[0];
			OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, whiteTexture);
			OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
			OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
			byte[] white = new byte[] {(byte) 255, (byte) 255, (byte) 255, (byte) 255};
			OpenGL.glTexImage2Dub(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, 1, 1, 0, GL11.GL_RGBA,
					GL11.GL_UNSIGNED_BYTE, white, 0);
			OpenGL.glEnable(GL11.GL_TEXTURE_2D);

			int[] buffers = new int[1];
			OpenGL.glGenRenderbuffersEXT(1, buffers, 0);
			renderbuffer = buffers[0];
			OpenGL.glBindRenderbufferEXT(RENDERBUFFER, renderbuffer);
			OpenGL.glRenderbufferStorageEXT(RENDERBUFFER, RGBA8, width, height);
			OpenGL.glGenFramebuffersEXT(1, buffers, 0);
			framebuffer = buffers[0];
			OpenGL.glBindFramebufferEXT(FRAMEBUFFER, framebuffer);
			OpenGL.glFramebufferRenderbufferEXT(FRAMEBUFFER, COLOR_ATTACHMENT0, RENDERBUFFER, renderbuffer);
			int status = OpenGL.glCheckFramebufferStatusEXT(FRAMEBUFFER);
			if (status != FRAMEBUFFER_COMPLETE) {
				throw new IllegalStateException("117 HD fixture framebuffer incomplete: 0x"
						+ Integer.toHexString(status));
			}
			GL11.glReadBuffer(COLOR_ATTACHMENT0);
			OpenGL.glViewport(0, 0, width, height);

			GL11.glDisable(GL11.GL_DEPTH_TEST);
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			GL11.glDisable(GL11.GL_LIGHTING);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glDisableClientState(GL11.GL_VERTEX_ARRAY);
			GL11.glDisableClientState(GL11.GL_NORMAL_ARRAY);
			GL11.glDisableClientState(GL11.GL_COLOR_ARRAY);
			GL11.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
			OpenGL.glBindBufferARB(ARRAY_BUFFER, 0);
			OpenGL.glBindBufferARB(ELEMENT_ARRAY_BUFFER, 0);

			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glLoadIdentity();
			OpenGL.glOrtho(-1.0D, 1.0D, -1.0D, 1.0D, 1.0D, 10.0D);
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glLoadIdentity();
			GL11.glMatrixMode(GL11.GL_TEXTURE);
			GL11.glLoadIdentity();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glShadeModel(GL11.GL_SMOOTH);
			OpenGL.glFogi(GL11.GL_FOG_MODE, GL11.GL_LINEAR);
			OpenGL.glFogf(GL11.GL_FOG_START, 100.0F);
			OpenGL.glFogf(GL11.GL_FOG_END, 1000.0F);
			OpenGL.glFogfv(GL11.GL_FOG_COLOR, new float[] {0.0F, 0.0F, 0.0F, 1.0F}, 0);

			HdPointLights lights = HdFixture.lights();
			byte[] terrainUnlit = drawPass(terrainProgram, true, HdFixture.SETTINGS_LIGHTS_OFF,
					HdPointLights.NONE, width, height, null);
			byte[] terrainLit = drawPass(terrainProgram, true, HdFixture.SETTINGS_LIGHTS_ON,
					lights, width, height, null);
			byte[] modelUnlit = drawPass(modelProgram, false, HdFixture.SETTINGS_LIGHTS_OFF,
					HdPointLights.NONE, width, height, null);
			byte[] modelLit = drawPass(modelProgram, false, HdFixture.SETTINGS_LIGHTS_ON,
					lights, width, height, null);
			byte[] terrainShadowed = terrainUnlit;
			byte[] modelShadowed = modelUnlit;
			boolean shadows = false;
			if (shadowPass != null) {
				HdShadowMap.ShadowView shadowView = HdFixture.shadowView();
				shadowPass.renderFixture(HdFixture.SHADOW_CASTER_QUAD, shadowView);
				OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
				OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, whiteTexture);
				OpenGL.glEnable(GL11.GL_TEXTURE_2D);
				OpenGL.glActiveTexture(GL13.GL_TEXTURE2);
				OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, shadowPass.getTexture());
				OpenGL.glEnable(GL11.GL_TEXTURE_2D);
				OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
				terrainShadowed = drawPass(terrainProgram, true, HdFixture.SETTINGS_LIGHTS_OFF,
						HdPointLights.NONE, width, height, shadowView);
				modelShadowed = drawPass(modelProgram, false, HdFixture.SETTINGS_LIGHTS_OFF,
						HdPointLights.NONE, width, height, shadowView);
				shadows = true;
			}
			return new HdFixture.Result(terrainUnlit, terrainLit, modelUnlit, modelLit,
					terrainShadowed, modelShadowed, shadows);
		} finally {
			OpenGL.glUseProgramObjectARB(previousProgram);
			OpenGL.glBindFramebufferEXT(FRAMEBUFFER, previousFramebuffer);
			OpenGL.glBindRenderbufferEXT(RENDERBUFFER, previousRenderbuffer);
			if (framebuffer != 0) {
				OpenGL.glDeleteFramebuffersEXT(1, new int[] {framebuffer}, 0);
			}
			if (renderbuffer != 0) {
				OpenGL.glDeleteRenderbuffersEXT(1, new int[] {renderbuffer}, 0);
			}
			if (whiteTexture != 0) {
				OpenGL.glDeleteTextures(1, new int[] {whiteTexture}, 0);
			}
			GL11.glReadBuffer(previousReadBuffer);
			OpenGL.glViewport(previousViewport[0], previousViewport[1], previousViewport[2], previousViewport[3]);
			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glPopMatrix();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glPopMatrix();
			OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
			GL11.glMatrixMode(GL11.GL_TEXTURE);
			GL11.glPopMatrix();
			GL11.glMatrixMode(previousMatrixMode);
			OpenGL.glBindBufferARB(ARRAY_BUFFER, previousArrayBuffer);
			OpenGL.glBindBufferARB(ELEMENT_ARRAY_BUFFER, previousElementBuffer);
			if (previousVertexArray) {
				GL11.glEnableClientState(GL11.GL_VERTEX_ARRAY);
			}
			if (previousNormalArray) {
				GL11.glEnableClientState(GL11.GL_NORMAL_ARRAY);
			}
			if (previousColorArray) {
				GL11.glEnableClientState(GL11.GL_COLOR_ARRAY);
			}
			if (previousTexCoordArray) {
				GL11.glEnableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
			}
			GL11.glPopAttrib();
			OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
			OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, previousBinding0);
			restoreTextureEnabled(previousEnabled0);
			OpenGL.glActiveTexture(GL13.GL_TEXTURE1);
			OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, previousBinding1);
			restoreTextureEnabled(previousEnabled1);
			OpenGL.glActiveTexture(GL13.GL_TEXTURE2);
			OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, previousBinding2);
			restoreTextureEnabled(previousEnabled2);
			OpenGL.glActiveTexture(previousActiveTexture);
			GL11.glPixelStorei(PACK_ALIGNMENT, previousPackAlignment);
		}
	}

	private static void restoreTextureEnabled(boolean enabled) {
		if (enabled) {
			OpenGL.glEnable(GL11.GL_TEXTURE_2D);
		} else {
			OpenGL.glDisable(GL11.GL_TEXTURE_2D);
		}
	}

	private static byte[] drawPass(HdProgram program, boolean terrain, HdSettings settings,
			HdPointLights lights, int width, int height, HdShadowMap.ShadowView shadowView) {
		OpenGL.glClearColor(0.05F, 0.05F, 0.05F, 1.0F);
		OpenGL.glClear(GL11.GL_COLOR_BUFFER_BIT);
		program.bind();
		program.setLighting(settings, HdFixture.ENVIRONMENT);
		program.setLightning(HdLightning.NONE);
		program.setSeasonGround(0F, 0F);
		if (terrain) {
			program.setTerrainMaterial(0.0F, 0.0F, false);
		} else {
			program.setModelTransform(HdShadowMap.identity());
		}
		program.setShadow(shadowView);
		program.setPointLights(lights);
		GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
		GL11.glBegin(GL11.GL_QUADS);
		drawVertex(terrain, -1.0F, -1.0F, 0.0F, 0.0F);
		drawVertex(terrain, 1.0F, -1.0F, 1.0F, 0.0F);
		drawVertex(terrain, 1.0F, 1.0F, 1.0F, 1.0F);
		drawVertex(terrain, -1.0F, 1.0F, 0.0F, 1.0F);
		GL11.glEnd();
		GL11.glFinish();
		ByteBuffer pixels = ByteBuffer.allocateDirect(width * height * 4);
		GL11.glPixelStorei(PACK_ALIGNMENT, 1);
		GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
		byte[] result = new byte[width * height * 4];
		pixels.get(result);
		return result;
	}

	private static void drawVertex(boolean terrain, float x, float y, float u, float v) {
		if (!terrain) {
			GL11.glNormal3f(0.0F, 0.0F, 1.0F);
		}
		GL11.glTexCoord2f(u, v);
		GL11.glVertex3f(x, y, -2.0F);
	}
}
