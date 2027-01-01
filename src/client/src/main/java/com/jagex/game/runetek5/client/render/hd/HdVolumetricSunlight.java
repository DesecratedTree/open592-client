package com.jagex.game.runetek5.client.render.hd;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Projects camera rays directly into the current shadow map, without a second scene pass. */
final class HdVolumetricSunlight {
	private final HdProgram program;
	private final int sampler, steps, tint, u, v, depth;
	private final float[] rows = new float[12];
	private int texture;
	HdCloudShadows clouds;
	private final int cloudSun, cloudX, cloudY, cloudZ;
	private float sunX, sunY, sunZ;
	private float red, green, blue;
	int frames;

	HdVolumetricSunlight(HdProgram program) {
		this.program = program;
		sampler = program.uniform("sunDepth");
		steps = program.uniform("sunSteps");
		tint = program.uniform("sunScatter");
		u = program.uniform("lightU");
		v = program.uniform("lightV");
		depth = program.uniform("lightDepth");
		cloudSun = program.uniform("cloudSun");
		cloudX = program.uniform("cloudX");
		cloudY = program.uniform("cloudY");
		cloudZ = program.uniform("cloudZ");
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

	void reset() { texture = 0; clouds = null; }
	boolean ready() { return texture != 0; }

	void prepare(float[] camera, HdShadowMap.ShadowView view, int map, HdEnvironment env, HdSettings options) {
		texture = map;
	sunX = view.getSunX();
	sunY = view.getSunY();
	sunZ = view.getSunZ();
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

	void bind(boolean hasDepth, HdSettings.Quality quality) {
		boolean active = hasDepth && ready();
		program.uniform1i(steps, active ? samples(quality) : 0);
		if (!active) return;
		program.setClouds(clouds);
		if (clouds != null && clouds.strength > 0) {
			float[] m = clouds.rotation;
			program.uniform3f(cloudSun, sunX, sunY, sunZ);
			program.uniform3f(cloudX, m[0], m[1], m[2]);
			program.uniform3f(cloudY, m[3], m[4], m[5]);
			program.uniform3f(cloudZ, m[6], m[7], m[8]);
		}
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
