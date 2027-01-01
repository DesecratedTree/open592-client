package com.jagex.game.runetek5.client.render.hd;

import jaggl.OpenGL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

/** Transparent surface draw at the native ground layer's position in the scene. */
final class HdWater {
	private HdWater() {
	}

	// Cache 592 overlays 5, 6 and 103 use flat water. Overlays 188 and
	// 195 also select it when the depth mesh is unavailable.
	static boolean flat(int material, int effect, int coordinates) {
		if (effect == 2) return material == 1 || material == 137 || material == 174;
		return coordinates == 2 && effect == 4 && (material == 669 || material == 651 || material == 671);
	}

	static boolean eligible(int material, int effect, boolean underwater, int coordinates) {
		if (underwater || (coordinates != 2 && coordinates != 3)) return false;
		return flat(material, effect, coordinates)
				|| coordinates == 3 && (effect == 4 || effect == 8 || effect == 9);
	}

	/** Flat water uses the measured 592 tile average instead of the repeating tile. */
	static int flatTint(int material) {
		switch (material) {
		case 137: case 651: return 0x579780;
		case 174: case 671: return 0x92bac1;
		default: return 0x7f94b2;
		}
	}

	// Wrap each layer independently before converting the frame clock to float.
	static float phase(long millis, int seconds) {
		long period = seconds * 1000L;
		return (float) (Math.floorMod(millis, period) * (Math.PI * 2.0 / period));
	}

	static void draw(HdProgram program, HdSettings settings, HdEnvironment environment,
			long millis, boolean nativeReflection, boolean flat, int material, Runnable geometry) {
		draw(program, settings, environment, millis, nativeReflection, flat, material, null, geometry);
	}

	static void draw(HdProgram program, HdSettings settings, HdEnvironment environment,
			long millis, boolean nativeReflection, boolean flat, int material, HdWaterScene scene, Runnable geometry) {
		draw(program, settings, environment, millis, nativeReflection, flat, material, scene, HdPointLights.NONE, geometry);
	}

	static void draw(HdProgram program, HdSettings settings, HdEnvironment environment, long millis,
			boolean nativeReflection, boolean flat, int material, HdWaterScene scene, HdPointLights lights, Runnable geometry) {
		int previous = GL11.glGetInteger(0x8B8D);
		int unit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
				| (scene == null ? 0 : GL11.GL_TEXTURE_BIT));
		try {
			// ReflectiveRipplingWaterEffect supplies its environment on unit 1.
			// Never create or replace toolkit textures during a layer draw.
			boolean sky = false;
			if (nativeReflection) {
				GL13.glActiveTexture(GL13.GL_TEXTURE1);
				sky = GL11.glIsEnabled(GL13.GL_TEXTURE_CUBE_MAP)
						&& GL11.glGetInteger(GL13.GL_TEXTURE_BINDING_CUBE_MAP) != 0;
				GL13.glActiveTexture(unit);
			}
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			if (!flat) GL11.glDepthMask(false);
			program.bind();
			program.setWater(millis, sky, flat, material);
			program.setCaustics(HdCaustics.strength(settings, environment, flat, scene != null));
			program.setLighting(settings, environment);
			program.setPointLights(lights, settings.pointLightStrength);
			if (scene != null) {
				scene.bind(program);
				GL13.glActiveTexture(unit);
			}
			geometry.run();
		} finally {
			OpenGL.glUseProgramObjectARB(previous);
			GL13.glActiveTexture(unit);
			GL11.glPopAttrib();
		}
	}
}
