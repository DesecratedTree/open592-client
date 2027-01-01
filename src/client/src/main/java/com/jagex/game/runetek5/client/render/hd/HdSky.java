package com.jagex.game.runetek5.client.render.hd;

import java.io.IOException;
import jaggl.OpenGL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

/** Outdoor background drawn after the native clear, before opaque and transparent geometry. */
final class HdSky {
	private final HdProgram program;
	final HdCloudShadows clouds = new HdCloudShadows();
	private final int right, down, forward;
	private final int[] viewport = new int[4];
	private int horizon;
	private float mode, drift;
	HdLightning lightning = HdLightning.NONE;
	int frames;

	HdSky() throws IOException, HdProgram.HdShaderException {
		program = HdProgram.compile(HdShaderSource.load(HdShaderSource.POST_VERTEX),
				HdShaderSource.load(HdShaderSource.SKY_FRAGMENT));
		right = program.uniform("skyRight");
		down = program.uniform("skyDown");
		forward = program.uniform("skyForward");
	}

	static boolean eligible(HdSettings.Sky sky, HdEnvironment.Kind kind, boolean customBackground) {
		return sky != HdSettings.Sky.NATIVE && kind == HdEnvironment.Kind.OUTDOOR && !customBackground;
	}

	// The cloud lattice repeats every 32 cells. Reduce the clock before converting to float.
	static float drift(long millis) {
		return Math.floorMod(millis, 1600000L) / 50000f;
	}

	void begin(HdSettings options, HdEnvironment env, boolean customBackground, int colour, long millis,
			HdLightning lightning) {
		mode = 0;
		clouds.strength = 0;
		this.lightning = lightning == null ? HdLightning.NONE : lightning;
		if (!eligible(options.sky, env.getKind(), customBackground)) return;
		horizon = colour;
		HdSkyLighting light = HdSkyLighting.select(options.sky, env.getKind(), customBackground);
		mode = light != null ? light.mode : options.sky == HdSettings.Sky.CLOUDY ? 2 : 1;
		drift = hasClouds() ? drift(millis) : 0;
	}

	private boolean hasClouds() {
		return mode == 2 || mode == HdSkyLighting.SUNSET.mode;
	}

	void draw(HdSettings options, HdEnvironment env, float[] camera, int focalX, int focalY,
			int x, int y, int width, int height) {
		if (mode == 0) return;
		GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
		if (focalX <= 0 || focalY <= 0 || x < 0 || y < 0 || width <= 0 || height <= 0
				|| x > viewport[2] - width || y > viewport[3] - height) {
			mode = 0;
			return;
		}
		if (hasClouds()) clouds.prepare(options, env, camera, drift);
		int previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_VIEWPORT_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		try {
			GL11.glViewport(viewport[0] + x, viewport[1] + viewport[3] - y - height, width, height);
			GL11.glDisable(GL11.GL_DEPTH_TEST);
			GL11.glDepthMask(false);
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glDisable(GL11.GL_STENCIL_TEST);
			GL11.glColorMask(true, true, true, false);
			program.bind();
			program.setLighting(options, env);
			program.setLightning(lightning);
			apply(program);
			// Inverse of the native camera rotation. The native pixel Y axis points down.
			axis(right, camera, 0, (float) width / focalX);
			axis(down, camera, 1, (float) height / focalY);
			axis(forward, camera, 2, 1);
			GL11.glBegin(GL11.GL_TRIANGLES);
			GL11.glVertex2f(-1, -1);
			GL11.glVertex2f(3, -1);
			GL11.glVertex2f(-1, 3);
			GL11.glEnd();
			frames++;
		} finally {
			OpenGL.glUseProgramObjectARB(previous);
			GL11.glPopAttrib();
		}
	}

	private void axis(int uniform, float[] m, int i, float scale) {
		program.uniform3f(uniform, m[i] * scale, m[i + 4] * scale, m[i + 8] * scale);
	}

	void apply(HdProgram target) {
		target.setAtmosphere(horizon, mode, drift);
		target.setClouds(clouds);
	}

	void destroy() {
		program.destroy();
	}
}
