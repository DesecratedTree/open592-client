package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.cache.node.GlGroundLayer;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.texture.OpenGl2DTexture;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Shares the main pass lighting and resident materials without loading textures during replay. */
final class HdMirrorLighting {
	private final HdProgram program;
	float rainIntensity, freshSnow, sceneryDepth;
	HdFootprints footprints;
	HdSeasonTheme season = HdSeasonTheme.NONE;
	private final int lit, scale, smooth, mode, gain;

	HdMirrorLighting(HdProgram program) {
		this.program = program;
		lit = program.uniform("mirrorLit");
		scale = program.uniform("terrainScale");
		smooth = program.uniform("smoothGround");
		mode = program.uniform("surfaceMode");
		gain = program.uniform("surfaceGain");
	}

	void begin(HdShadowMap.ShadowView view, int depth) {
		program.uniform1i(lit, 1);
		program.setShadow(view);
		if (view != null) {
			GL13.glActiveTexture(GL13.GL_TEXTURE2);
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, depth);
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
		}
	}

	void reset() {
		program.uniform1i(lit, 0);
		program.setScenerySnow(0, false, false);
		program.setLightGrid(0, 0, 0);
		program.setShadow(null);
		models();
	}

	void models() {
		program.uniform1i(smooth, 0);
		program.uniform1f(scale, 0);
		program.uniform1f(gain, 1);
		program.setSeasonGround(0F, 0F);
	}

	void ground(GlToolkit gl, GlGroundLayer layer, HdGroundTextures pack, boolean normals) {
		int texture = 0;
		float repeat = 128, multiplier = 1;
		int id = -1;
		HdGroundTextures.Material replacement = null;
		if (layer != null) {
			id = layer.anInt1647;
			replacement = pack == null ? null : HdGroundTextures.material(id);
			repeat = HdTerrainMaterial.uvScale(layer.textureScale);
			if (replacement != null) {
				texture = pack.colourTexture(replacement);
				multiplier = replacement.gain;
				repeat = -repeat;
			} else {
				OpenGl2DTexture nativeTexture = gl.textureCache.residentTexture(id);
				if (nativeTexture != null) texture = nativeTexture.method4186();
				if (HdTerrainMaterial.variants(id, pack != null) > 0) repeat = -repeat;
			}
		}
		if (texture != 0) GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		program.uniform1i(mode, texture == 0 ? 0 : 2);
		program.setWetGround(layer == null ? -1 : layer.anInt1647, rainIntensity);
		program.uniform1f(gain, multiplier);
		program.uniform1f(scale, repeat);
		program.uniform1i(smooth, normals ? 1 : 0);
		boolean dirt = HdTerrainMaterial.isDirt(id);
		if (program.setSeasonGround(season, freshSnow, id, replacement, dirt)) {
			program.setFootprints(footprints, layer == null ? 0 : layer.hdPlane());
		}
	}
}
