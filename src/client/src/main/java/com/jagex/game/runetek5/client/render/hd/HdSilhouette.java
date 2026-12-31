package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.texture.OpenGl2DTexture;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Shared vertex opacity and native texture coverage for shadow and mirror replay. */
final class HdSilhouette {
	private final HdProgram program;
	private final int mode, sampler, scroll;

	HdSilhouette(HdProgram program) {
		this.program = program;
		scroll = program.uniform("surfaceScroll");
		mode = program.uniform("surfaceMode");
		sampler = program.uniform("surfaceTexture");
	}

	void begin() {
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, 0);
		program.uniform1i(sampler, 0);
		program.uniform1i(mode, 0);
	}

	static float phase(int millis, boolean small) {
		int period = (small ? 64 : 128) * 50;
		return (millis % period) / (float) period;
	}

	void bind(GlToolkit gl, HdShadowCaster mesh) {
		OpenGl2DTexture texture = mesh.uv == null ? null : gl.textureCache.residentTexture(mesh.material);
		boolean textured = texture != null && texture.method4186() != 0;
		if (textured) {
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture.method4186());
			com.jagex.game.runetek5.config.material.MaterialType metrics =
					gl.materialProvider == null ? null : gl.materialProvider.getMetrics(mesh.material);
			if (metrics == null) program.uniform2f(scroll, 0, 0);
			else {
				float time = phase(gl.anInt2274, metrics.isSmall);
				program.uniform2f(scroll, metrics.aByte93 * time, metrics.aByte91 * time);
			}
		}
		program.uniform1i(mode, textured ? 2 : mesh.colours != null ? 1 : 0);
		gl.method1934(mesh.colours, null, textured ? mesh.uv : null, mesh.vertices);
	}
}
