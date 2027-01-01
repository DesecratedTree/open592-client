package com.jagex.game.runetek5.client.render.hd;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Projects camera rays directly into the current shadow map, without a second scene pass. */
final class HdVolumetricSunlight {
	private final HdProgram program;
	private final int sampler, steps, tint, ray, u, v, depth;
	private final float[] rows = new float[12];
	private int texture;
	private float red, green, blue;
	int frames;

	HdVolumetricSunlight(HdProgram program) {
		this.program = program;
		sampler = program.uniform("sunDepth");
		steps = program.uniform("sunSteps");
		tint = program.uniform("sunScatter");
		ray = program.uniform("cameraRay");
		u = program.uniform("lightU");
		v = program.uniform("lightV");
		depth = program.uniform("lightDepth");
	}

	static boolean enabled(HdSettings options, HdEnvironment.Kind kind) {
		return options.isEnabled() && options.volumetricSunlight > 0 && options.isShadows()
				&& options.getSunStrength() > 0 && kind == HdEnvironment.Kind.OUTDOOR;
	}

	static int samples(HdSettings.Quality quality) {
		switch (quality) {
			case PERFORMANCE: return 6;
			case HIGH: return 16;
			default: return 10;
		}
	}

	void reset() { texture = 0; }
	boolean ready() { return texture != 0; }

	void prepare(float[] camera, HdShadowMap.ShadowView view, int map, HdEnvironment env, HdSettings options) {
		texture = map;
		float strength = options.volumetricSunlight * 0.01f * options.getSunStrength() * 0.01f * env.getEffectiveSunScale();
		red = strength * env.getSunTintR();
		green = strength * env.getSunTintG();
		blue = strength * env.getSunTintB();
		project(rows, 0, camera, view, view.getRightX(), view.getRightY(), view.getRightZ(), view.getExtentX());
		project(rows, 4, camera, view, view.getUpX(), view.getUpY(), view.getUpZ(), view.getExtentY());
		project(rows, 8, camera, view, -view.getSunX(), -view.getSunY(), -view.getSunZ(), view.getDepthRange());
	}

	// Transform a world-space light axis into native camera space. The offset includes
	// the shadow grid's texel snapping, so the volume stays aligned with surface shadows.
	static void project(float[] out, int i, float[] m, HdShadowMap.ShadowView view,
			float x, float y, float z, float extent) {
		float scale = 0.5f / extent;
		out[i] = (m[0] * x + m[4] * y + m[8] * z) * scale;
		out[i + 1] = (m[1] * x + m[5] * y + m[9] * z) * scale;
		out[i + 2] = (m[2] * x + m[6] * y + m[10] * z) * scale;
		out[i + 3] = 0.5f - (out[i] * m[12] + out[i + 1] * m[13] + out[i + 2] * m[14])
				- scale * (x * view.getCentreX() + y * view.getCentreY() + z * view.getCentreZ());
	}

	void bind(boolean hasDepth, HdSettings.Quality quality, float[] p, int[] viewport,
			int left, int bottom, int width, int height) {
		boolean active = hasDepth && ready() && p[0] != 0;
		program.uniform1i(steps, active ? samples(quality) : 0);
		if (!active) return;
		// The world rectangle can be offset inside the toolkit viewport. Native Y points down.
		float sx = 2f / viewport[2], sy = 2f / viewport[3];
		program.uniform4f(ray, width * sx / p[0], -height * sy / p[5],
				((left - viewport[0]) * sx - 1 + p[8]) / p[0],
				-((bottom - viewport[1]) * sy - 1 + p[9]) / p[5]);
		upload(u, 0);
		upload(v, 4);
		upload(depth, 8);
		program.uniform3f(tint, red, green, blue);
		GL13.glActiveTexture(GL13.GL_TEXTURE3);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		program.uniform1i(sampler, 3);
		frames++;
	}

	private void upload(int location, int i) {
		program.uniform4f(location, rows[i], rows[i + 1], rows[i + 2], rows[i + 3]);
	}
}
