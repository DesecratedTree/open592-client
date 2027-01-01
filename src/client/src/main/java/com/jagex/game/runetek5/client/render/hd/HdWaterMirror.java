package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.deob.Class65;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import java.io.IOException;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;

/** A pair of independently cleared planar views in one colour and depth atlas. */
final class HdWaterMirror {
	static final int SIZE = 384;
	private final HdProgram program;
	private final HdSilhouette silhouette;
	private final HdMirrorLighting lighting;
	private final int origin;
	private int fbo, depth, texture, contact, plane;
	boolean ready;
	int terrainTriangles, draws, hiddenDraws, animated, entities, culled, secondPasses;
	private int first, second;
	private final float[] projection = new float[16], view = new float[16];
	private final float[] identity = HdShadowMap.identity();
	private final HdMirrorFrustum frustum = new HdMirrorFrustum();

	HdWaterMirror() throws IOException, HdProgram.HdShaderException {
		program = HdProgram.compile(HdShaderSource.load(HdShaderSource.MIRROR_VERTEX),
				HdShaderSource.load(HdShaderSource.MIRROR_FRAGMENT));
		silhouette = new HdSilhouette(program);
		lighting = new HdMirrorLighting(program);
		origin = program.uniform("originAndPlane");
	}

	private void allocate() {
		fbo = GL30.glGenFramebuffers();
		GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo);
		texture = HdWaterScene.attach(SIZE * 2, SIZE, GL11.GL_RGBA8, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE,
				GL30.GL_COLOR_ATTACHMENT0, GL11.GL_LINEAR);
		// Record near-water geometry in the same depth-tested draw as the reflection.
		contact = HdWaterScene.attach(SIZE * 2, SIZE, GL30.GL_R8, GL11.GL_RED, GL11.GL_UNSIGNED_BYTE,
				GL30.GL_COLOR_ATTACHMENT1, GL11.GL_LINEAR);
		GL20.glDrawBuffers(new int[]{GL30.GL_COLOR_ATTACHMENT0, GL30.GL_COLOR_ATTACHMENT1});
		depth = GL30.glGenRenderbuffers();
		GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, depth);
		GL30.glRenderbufferStorage(GL30.GL_RENDERBUFFER, org.lwjgl.opengl.GL14.GL_DEPTH_COMPONENT24, SIZE * 2, SIZE);
		GL30.glFramebufferRenderbuffer(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_DEPTH_ATTACHMENT, GL30.GL_RENDERBUFFER, depth);
		if (GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
			throw new IllegalStateException("Incomplete planar reflection target");
		}
	}

	boolean needs(HdWaterLevels levels) {
		return !ready || second == HdWaterLevels.NONE
				&& (levels.first != first || levels.second != HdWaterLevels.NONE);
	}

	void render(HdWaterLevels levels, GlToolkit gl, HdStaticScene scene, HdAnimatedReflections animation,
			HdRenderer renderer, HdSettings settings, HdEnvironment environment, HdGroundTextures pack) {
		scene.prepareMirror();
		GL11.glGetFloatv(GL11.GL_PROJECTION_MATRIX, projection);
		GL11.glGetFloatv(GL11.GL_MODELVIEW_MATRIX, view);
		renderLevel(levels.first, gl, scene, animation, renderer, settings, environment, pack);
		renderLevel(levels.second, gl, scene, animation, renderer, settings, environment, pack);
	}

	private void renderLevel(int height, GlToolkit gl, HdStaticScene scene, HdAnimatedReflections animation,
			HdRenderer renderer, HdSettings settings, HdEnvironment environment, HdGroundTextures pack) {
		if (height == HdWaterLevels.NONE || ready && (first == height || second != HdWaterLevels.NONE)) return;
		frustum.set(projection, view, height);
		render(height, () -> {
			renderer.prepareMirrorLighting(lighting, program);
			Class65[] planes = Class16_Sub1_Sub6.aClass65Array4;
			int start = 0;
			for (int p = 0; p < scene.ground.length; p++) {
				int end = start;
				while (end < scene.objects.size() && scene.objects.get(end).plane == p) end++;
				final int planeIndex = p, from = start, to = end;
				start = end;
				boolean actors = p == environment.getPlane() && !animation.active.isEmpty();
				if (from == to && scene.ground[p].size() == 0 && !actors) continue;
				renderer.drawMirrorLayer(program, p, () -> {
					transform(identity);
					place(0, 0, 0);
					if (planes != null && planeIndex < planes.length && planes[planeIndex] instanceof GlGround) {
						GlGround ground = (GlGround) planes[planeIndex];
						program.setSceneLighting(settings, environment, gl, ground.aClass177_16 == null);
						terrainTriangles += scene.ground[planeIndex].draw(gl, ground, lighting, pack);
					}
					lighting.models();
					silhouette.beginModels();
					program.setSceneLighting(settings, environment, gl, false);
					for (int i = from; i < to; i++) {
						HdShadowCaster object = scene.objects.get(i);
						if (!object.isCurrent() || clipped(object)) continue;
						float[] m = object.worldMatrix;
						place(m[12], m[13], m[14]);
						draw(gl, object);
						if (object.tileCulled) hiddenDraws++;
					}
					if (!actors) return;
					place(0, 0, 0);
					for (HdAnimatedReflections.Pose pose : animation.active) {
						if (!pose.current() || clipped(pose.mesh)) continue;
						transform(pose.mesh.worldMatrix);
						draw(gl, pose.mesh);
						animated++;
						if (pose.entity) entities++;
					}
				});
			}
		});
	}

	private boolean clipped(HdShadowCaster object) {
		if (!frustum.outside(object.worldMatrix, object.radius, object.minY, object.maxY)) return false;
		culled++;
		return true;
	}

	private void draw(GlToolkit gl, HdShadowCaster object) {
		if (lighting.sceneryDepth > 0) {
			boolean accepts = object.snowReceiver && HdSnow.acceptsScenery(gl, object.material, object.uv != null);
			program.setScenerySnow(accepts ? lighting.sceneryDepth : 0, false, false);
		}
		silhouette.bind(gl, object);
		gl.method1967(object.index, object.count, object.indices);
		draws++;
	}

	void transform(float[] matrix) {
		program.setModelTransform(matrix);
	}

	void place(float x, float y, float z) {
		program.uniform4f(origin, x, y, z, plane);
	}

	void render(int height, Runnable geometry) {
		int draw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
		int rb = GL11.glGetInteger(GL30.GL_RENDERBUFFER_BINDING);
		int previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
		int unit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		GL11.glPushAttrib(GL11.GL_ALL_ATTRIB_BITS);
		try {
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			if (fbo == 0) allocate();
			GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo);
			int left = ready ? SIZE : 0;
			GL11.glViewport(left, 0, SIZE, SIZE);
			GL11.glEnable(GL11.GL_SCISSOR_TEST);
			GL11.glScissor(left, 0, SIZE, SIZE);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glDisable(GL11.GL_STENCIL_TEST);
			GL11.glEnable(GL11.GL_DEPTH_TEST);
			GL11.glDepthFunc(GL11.GL_LEQUAL);
			GL11.glDepthMask(true);
			GL11.glColorMask(true, true, true, true);
			GL11.glClearColor(0, 0, 0, 0);
			GL11.glClearDepth(1);
			GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
			program.bind();
			silhouette.begin();
			lighting.reset();
			program.setModelTransform(identity);
			plane = height;
			geometry.run();
			if (ready) {
				second = height;
				secondPasses++;
			} else {
				first = height;
				second = HdWaterLevels.NONE;
				ready = true;
			}
		} finally {
			GL20.glUseProgram(previous);
			GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
			GL30.glBindRenderbuffer(GL30.GL_RENDERBUFFER, rb);
			GL11.glPopAttrib();
			GL13.glActiveTexture(unit);
		}
	}

	void bind(HdProgram water) {
		if (!ready) return;
		GL13.glActiveTexture(GL13.GL_TEXTURE3);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		GL13.glActiveTexture(GL13.GL_TEXTURE6);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, contact);
		water.mirrorPlanes(first, second);
	}

	void destroy() {
		program.destroy();
		if (fbo != 0) GL30.glDeleteFramebuffers(fbo);
		if (depth != 0) GL30.glDeleteRenderbuffers(depth);
		if (texture != 0) GL11.glDeleteTextures(texture);
		if (contact != 0) GL11.glDeleteTextures(contact);
	}
}
