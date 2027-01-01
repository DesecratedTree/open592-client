package com.jagex.game.runetek5.client.render.hd;

import java.io.IOException;
import java.util.List;

import jaggl.OpenGL;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.EXTFramebufferObject;

import com.jagex.game.runetek5.client.render.hd.HdProgram.HdShaderException;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;

/**
 * Owns the single directional depth-map shadow target and draws retained
 * casters into it. Depth is packed into the colour channels so the pass needs
 * only the framebuffer capability already used by the fixture, not a depth
 * texture sampler.
 */
final class HdShadowPass {

	private static final int FRAMEBUFFER = 0x8D40;
	private static final int COLOR_ATTACHMENT0 = 0x8CE0;
	private static final int FRAMEBUFFER_COMPLETE = 0x8CD5;
	private static final int FRAMEBUFFER_BINDING = 0x8CA6;
	private static final int CURRENT_PROGRAM = 0x8B8D;
	private static final int MATRIX_MODE = 0x0BA0;
	private static final int RENDERBUFFER = 0x8D41;
	private static final int READ_BUFFER = 0x0C02;
	private static final int PACK_ALIGNMENT = 0x0D05;

	private final HdProgram program;
	private final HdSilhouette silhouette;

	private final int framebuffer;

	private final int texture;

	private final int depthBuffer;

	private HdShadowPass(HdProgram program, int framebuffer, int texture, int depthBuffer) {
		this.depthBuffer = depthBuffer;
		this.program = program;
		silhouette = new HdSilhouette(program);
		this.framebuffer = framebuffer;
		this.texture = texture;
	}

	static HdShadowPass create() throws IOException, HdShaderException {
		// Activation runs inside an existing scene. Leaving our FBO bound sends
		// every subsequent frame (including the UI) to the shadow texture.
		int previousFramebuffer = GL11.glGetInteger(FRAMEBUFFER_BINDING);
		int previousDepth = GL11.glGetInteger(EXTFramebufferObject.GL_RENDERBUFFER_BINDING_EXT);
		int previousTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		try {
			return allocate();
		} finally {
			OpenGL.glBindFramebufferEXT(FRAMEBUFFER, previousFramebuffer);
			OpenGL.glBindRenderbufferEXT(RENDERBUFFER, previousDepth);
			OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, previousTexture);
		}
	}

	private static HdShadowPass allocate() throws IOException, HdShaderException {
		HdProgram program = HdProgram.compile(HdShaderSource.load(HdShaderSource.SHADOW_VERTEX),
				HdShaderSource.load(HdShaderSource.SHADOW_FRAGMENT));
		int[] textures = new int[1];
		OpenGL.glGenTextures(1, textures, 0);
		int texture = textures[0];
		if (texture == 0) {
			program.destroy();
			throw new HdShaderException("117 HD could not create the shadow map texture");
		}
		int framebuffer = 0;
		int depth = 0;
		try {
			OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, texture);
			OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
			OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL11.GL_CLAMP);
			OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL11.GL_CLAMP);
			// The first render clears the target. Avoid staging an empty 4 MiB array.
			GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, HdShadowMap.SIZE,
					HdShadowMap.SIZE, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, (java.nio.ByteBuffer) null);
			int[] buffers = new int[1];
			OpenGL.glGenFramebuffersEXT(1, buffers, 0);
			framebuffer = buffers[0];
			OpenGL.glBindFramebufferEXT(FRAMEBUFFER, framebuffer);
			OpenGL.glFramebufferTexture2DEXT(FRAMEBUFFER, COLOR_ATTACHMENT0, GL11.GL_TEXTURE_2D,
					texture, 0);
			// The colour attachment stores packed depth for sampling. A separate
			// depth test makes the closest caster win regardless of batch order.
			depth = EXTFramebufferObject.glGenRenderbuffersEXT();
			OpenGL.glBindRenderbufferEXT(RENDERBUFFER, depth);
			OpenGL.glRenderbufferStorageEXT(RENDERBUFFER, 0x81A6, HdShadowMap.SIZE, HdShadowMap.SIZE);
			OpenGL.glFramebufferRenderbufferEXT(FRAMEBUFFER, EXTFramebufferObject.GL_DEPTH_ATTACHMENT_EXT,
					RENDERBUFFER, depth);
			int status = OpenGL.glCheckFramebufferStatusEXT(FRAMEBUFFER);
			if (status != FRAMEBUFFER_COMPLETE) {
				throw new HdShaderException("117 HD shadow framebuffer incomplete: 0x"
						+ Integer.toHexString(status));
			}
			return new HdShadowPass(program, framebuffer, texture, depth);
		} catch (RuntimeException | HdShaderException | LinkageError error) {
			program.destroy();
			if (depth != 0) {
				EXTFramebufferObject.glDeleteRenderbuffersEXT(depth);
			}
			if (framebuffer != 0) {
				OpenGL.glDeleteFramebuffersEXT(1, new int[] {framebuffer}, 0);
			}
			OpenGL.glDeleteTextures(1, new int[] {texture}, 0);
			throw new HdShaderException("117 HD shadow setup failed: " + error);
		}
	}

	/** Renders retained casters into the shadow map, then restores GL state. */
	int render(List<HdShadowCaster> casters, HdShadowMap.ShadowView view, GlToolkit gl) {
		int rendered = 0;
		int previousProgram = GL11.glGetInteger(CURRENT_PROGRAM);
		int previousFramebuffer = GL11.glGetInteger(FRAMEBUFFER_BINDING);
		int previousMatrixMode = GL11.glGetInteger(MATRIX_MODE);
		int previousReadBuffer = GL11.glGetInteger(READ_BUFFER);
		int previousPackAlignment = GL11.glGetInteger(PACK_ALIGNMENT);
		int[] previousViewport = new int[4];
		GL11.glGetIntegerv(GL11.GL_VIEWPORT, previousViewport);
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		try {
			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glPushMatrix();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glPushMatrix();
			beginShadowTarget();
			this.program.bind();
			this.program.setShadowPass(view);
			silhouette.begin();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			boolean culling = true; // beginShadowTarget enables back-face culling.
			float[] lastMatrix = null;
			for (int index = 0; index < casters.size(); index++) {
				HdShadowCaster caster = casters.get(index);
				if (!caster.isCurrent()) {
					continue;
				}
				if (caster.worldMatrix != lastMatrix) {
					OpenGL.glLoadMatrixf(caster.worldMatrix, 0);
					lastMatrix = caster.worldMatrix;
				}
				if (culling != (caster.colours == null)) {
					culling = caster.colours == null;
					if (culling) GL11.glEnable(GL11.GL_CULL_FACE);
					else GL11.glDisable(GL11.GL_CULL_FACE);
				}
				silhouette.bind(gl, caster);
				gl.method1967(caster.index, caster.count, caster.indices);
				rendered++;
			}
			return rendered;
		} finally {
			OpenGL.glUseProgramObjectARB(previousProgram);
			OpenGL.glBindFramebufferEXT(FRAMEBUFFER, previousFramebuffer);
			GL11.glReadBuffer(previousReadBuffer);
			OpenGL.glViewport(previousViewport[0], previousViewport[1], previousViewport[2],
					previousViewport[3]);
			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glPopMatrix();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glPopMatrix();
			GL11.glMatrixMode(previousMatrixMode);
			GL11.glPopAttrib();
			GL11.glPixelStorei(PACK_ALIGNMENT, previousPackAlignment);
		}
	}

	/** Renders overlapping caster quads for the opt-in fixture check. */
	void renderFixture(float[][] quad, HdShadowMap.ShadowView view) {
		int previousProgram = GL11.glGetInteger(CURRENT_PROGRAM);
		int previousFramebuffer = GL11.glGetInteger(FRAMEBUFFER_BINDING);
		int previousMatrixMode = GL11.glGetInteger(MATRIX_MODE);
		int[] previousViewport = new int[4];
		GL11.glGetIntegerv(GL11.GL_VIEWPORT, previousViewport);
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		try {
			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glPushMatrix();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glPushMatrix();
			beginShadowTarget();
			this.program.bind();
			this.program.setShadowPass(view);
			silhouette.begin();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glLoadIdentity();
			GL11.glBegin(GL11.GL_QUADS);
			for (int index = 0; index < quad.length; index++) {
				float[] point = quad[index];
				GL11.glVertex3f(point[0], point[1], point[2]);
			}
			// A second caster behind the receiver must not overwrite the first.
			for (float[] point : quad) {
				GL11.glVertex3f(point[0] - 7 * view.getSunX(), point[1] - 7 * view.getSunY(),
						point[2] - 7 * view.getSunZ());
			}
			GL11.glEnd();
			GL11.glFinish();
		} finally {
			OpenGL.glUseProgramObjectARB(previousProgram);
			OpenGL.glBindFramebufferEXT(FRAMEBUFFER, previousFramebuffer);
			OpenGL.glViewport(previousViewport[0], previousViewport[1], previousViewport[2],
					previousViewport[3]);
			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glPopMatrix();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glPopMatrix();
			GL11.glMatrixMode(previousMatrixMode);
			GL11.glPopAttrib();
		}
	}

	private void beginShadowTarget() {
		OpenGL.glBindFramebufferEXT(FRAMEBUFFER, this.framebuffer);
		OpenGL.glViewport(0, 0, HdShadowMap.SIZE, HdShadowMap.SIZE);
		GL11.glEnable(GL11.GL_DEPTH_TEST);
		GL11.glDepthMask(true);
		GL11.glDepthFunc(GL11.GL_LESS);
		GL11.glDepthRange(0.0, 1.0);
		GL11.glClearDepth(1.0);
		GL11.glDisable(GL11.GL_DITHER);
		GL11.glColorMask(true, true, true, true);
		GL11.glDisable(GL11.GL_BLEND);
		GL11.glDisable(GL11.GL_ALPHA_TEST);
		GL11.glDisable(GL11.GL_LIGHTING);
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
		GL11.glDisable(GL11.GL_TEXTURE_2D);
		GL11.glEnable(GL11.GL_CULL_FACE);
		GL11.glCullFace(GL11.GL_BACK);
		OpenGL.glClearColor(0.0F, 0.0F, 0.0F, 0.0F);
		OpenGL.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
	}

	int getTexture() {
		return this.texture;
	}

	void destroy() {
		if (this.framebuffer != 0) {
			try {
				OpenGL.glDeleteFramebuffersEXT(1, new int[] {this.framebuffer}, 0);
				EXTFramebufferObject.glDeleteRenderbuffersEXT(this.depthBuffer);
			} catch (RuntimeException error) {
				// The context may already be gone; nothing left to free.
			}
		}
		if (this.texture != 0) {
			try {
				OpenGL.glDeleteTextures(1, new int[] {this.texture}, 0);
			} catch (RuntimeException error) {
				// The context may already be gone; nothing left to free.
			}
		}
		this.program.destroy();
	}
}
