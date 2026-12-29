package com.jagex.game.runetek5.client.render.hd;

import java.nio.charset.StandardCharsets;

import jaggl.OpenGL;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;

/**
 * Owns one compiled GLSL program and its cached uniform locations.
 *
 * <p>Uses the same ARB shader-object entry points as the client's other GLSL
 * effects, so it works on the legacy 2.1 context macOS creates as well as the
 * compatibility contexts on Windows and Linux.</p>
 */
final class HdProgram {

	private static final int VERTEX_SHADER = 35633;

	private static final int FRAGMENT_SHADER = 35632;

	private static final int COMPILE_STATUS = 35713;

	private static final int LINK_STATUS = 35714;

	private static final int INFO_LOG_LENGTH = 35716;

	private final long handle;

	private final int terrainTextureLocation;
	private final int groundNormals, materialParams, nativeVariation, sceneBase, pathOverlay;
	private final int terrainUvScale;
	private final int terrainLayerOrder, terrainRoleData;

	private final int normalStrengthLocation;

	private final int texelSizeLocation;
	private final int hasGroundNormalsLocation;
	private final int modelSunLocation;
	private final int phaseLocation;
	private final int flatTint;
	private final int mirrorColour, mirrorHeight, nativeLightPass;
	private HdPointLights uploadedLights;
	private int uploadedStrength = -1;
	private final int skyLocation, sceneColour, sceneDepth, waterRect, waterViewport;
	private final int hasSkyLocation;

	private final int sunDirectionLocation;

	private final int sunColourLocation;

	private final int ambientColourLocation;

	private final int lightCountLocation;

	private final int[] lightPositionLocation = new int[HdPointLights.MAX_LIGHTS];

	private final int[] lightColourLocation = new int[HdPointLights.MAX_LIGHTS];

	private final int gridOrigin, gridAtlas;
	private final int shadowMapLocation;

	private final int shadowEnabledLocation;

	private final int shadowRightLocation;

	private final int shadowUpLocation;

	private final int shadowCentreLocation;

	private final int shadowExtentXLocation;

	private final int shadowExtentYLocation;

	private final int shadowDepthRangeLocation;

	private final int shadowDepthBiasLocation;

	private final int shadowStrengthLocation;

	private final int modelRow0Location;

	private final int modelRow1Location;

	private final int modelRow2Location;

	private HdProgram(long handle) {
		this.handle = handle;
		groundNormals = uniform("groundNormals");
		materialParams = uniform("materialParams");
		nativeVariation = uniform("nativeVariation");
		sceneBase = uniform("sceneBase");
		pathOverlay = uniform("pathOverlay");
		terrainUvScale = uniform("terrainUvScale");
		terrainLayerOrder = uniform("terrainLayerOrder");
		terrainRoleData = uniform("terrainRoleData");
		this.terrainTextureLocation = OpenGL.glGetUniformLocationARB(handle, "terrainTex");
		this.normalStrengthLocation = OpenGL.glGetUniformLocationARB(handle, "normalStrength");
		this.hasGroundNormalsLocation = OpenGL.glGetUniformLocationARB(handle, "hasGroundNormals");
		this.modelSunLocation = OpenGL.glGetUniformLocationARB(handle, "modelSun");
		flatTint = uniform("flatTint");
		this.phaseLocation = OpenGL.glGetUniformLocationARB(handle, "phase");
		nativeLightPass = uniform("nativeLightPass");
		mirrorColour = uniform("mirrorColour");
		mirrorHeight = uniform("mirrorHeight");
		sceneColour = uniform("sceneColour");
		sceneDepth = uniform("sceneDepth");
		waterRect = uniform("waterRect");
		waterViewport = uniform("waterViewport");
		this.skyLocation = OpenGL.glGetUniformLocationARB(handle, "skyCube");
		this.hasSkyLocation = OpenGL.glGetUniformLocationARB(handle, "hasSky");
		this.texelSizeLocation = OpenGL.glGetUniformLocationARB(handle, "texelSize");
		this.sunDirectionLocation = OpenGL.glGetUniformLocationARB(handle, "sunDir");
		this.sunColourLocation = OpenGL.glGetUniformLocationARB(handle, "sunColor");
		this.ambientColourLocation = OpenGL.glGetUniformLocationARB(handle, "ambientColor");
		this.lightCountLocation = OpenGL.glGetUniformLocationARB(handle, "hdLightCount");
		for (int index = 0; index < HdPointLights.MAX_LIGHTS; index++) {
			this.lightPositionLocation[index] = OpenGL.glGetUniformLocationARB(handle, "hdLightPos" + index);
			this.lightColourLocation[index] = OpenGL.glGetUniformLocationARB(handle, "hdLightColour" + index);
		}
		gridOrigin = uniform("gridOrigin");
		gridAtlas = uniform("gridAtlas");
		this.shadowMapLocation = OpenGL.glGetUniformLocationARB(handle, "shadowMap");
		this.shadowEnabledLocation = OpenGL.glGetUniformLocationARB(handle, "shadowEnabled");
		this.shadowRightLocation = OpenGL.glGetUniformLocationARB(handle, "shadowRight");
		this.shadowUpLocation = OpenGL.glGetUniformLocationARB(handle, "shadowUp");
		this.shadowCentreLocation = OpenGL.glGetUniformLocationARB(handle, "shadowCentre");
		this.shadowExtentXLocation = OpenGL.glGetUniformLocationARB(handle, "shadowExtentX");
		this.shadowExtentYLocation = OpenGL.glGetUniformLocationARB(handle, "shadowExtentY");
		this.shadowDepthRangeLocation = OpenGL.glGetUniformLocationARB(handle, "shadowDepthRange");
		this.shadowDepthBiasLocation = OpenGL.glGetUniformLocationARB(handle, "shadowDepthBias");
		this.shadowStrengthLocation = OpenGL.glGetUniformLocationARB(handle, "shadowStrength");
		this.modelRow0Location = OpenGL.glGetUniformLocationARB(handle, "modelRow0");
		this.modelRow1Location = OpenGL.glGetUniformLocationARB(handle, "modelRow1");
		this.modelRow2Location = OpenGL.glGetUniformLocationARB(handle, "modelRow2");
	}

	static HdProgram compile(String vertexSource, String fragmentSource) throws HdShaderException {
		long vertex = 0L;
		long fragment = 0L;
		long program = 0L;
		try {
			vertex = compileShader(VERTEX_SHADER, vertexSource, "vertex");
			fragment = compileShader(FRAGMENT_SHADER, fragmentSource, "fragment");
			program = OpenGL.glCreateProgramObjectARB();
			OpenGL.glAttachObjectARB(program, vertex);
			OpenGL.glAttachObjectARB(program, fragment);
			OpenGL.glLinkProgramARB(program);
			int[] parameter = new int[2];
			OpenGL.glGetObjectParameterivARB(program, LINK_STATUS, parameter, 0);
			if (parameter[0] == 0) {
				throw new HdShaderException("117 HD shader link failed: " + infoLog(program));
			}
			OpenGL.glDetachObjectARB(program, vertex);
			OpenGL.glDetachObjectARB(program, fragment);
			HdProgram result = new HdProgram(program);
			program = 0L;
			return result;
		} catch (RuntimeException error) {
			throw new HdShaderException("117 HD shader setup failed: " + error);
		} catch (LinkageError error) {
			throw new HdShaderException("117 HD shader setup failed: " + error);
		} finally {
			if (fragment != 0L) {
				OpenGL.glDeleteObjectARB(fragment);
			}
			if (vertex != 0L) {
				OpenGL.glDeleteObjectARB(vertex);
			}
			if (program != 0L) {
				OpenGL.glDeleteObjectARB(program);
			}
		}
	}

	private static long compileShader(int type, String source, String label) throws HdShaderException {
		long shader = OpenGL.glCreateShaderObjectARB(type);
		if (shader == 0L) {
			throw new HdShaderException("117 HD could not create the " + label + " shader object");
		}
		OpenGL.glShaderSourceARB(shader, source);
		OpenGL.glCompileShaderARB(shader);
		int[] parameter = new int[2];
		OpenGL.glGetObjectParameterivARB(shader, COMPILE_STATUS, parameter, 0);
		if (parameter[0] == 0) {
			String log = infoLog(shader);
			OpenGL.glDeleteObjectARB(shader);
			throw new HdShaderException("117 HD " + label + " shader compile failed: " + log);
		}
		return shader;
	}

	private static String infoLog(long object) {
		int[] parameter = new int[2];
		OpenGL.glGetObjectParameterivARB(object, INFO_LOG_LENGTH, parameter, 0);
		int length = parameter[1];
		if (length <= 1) {
			return "(no compiler log)";
		}
		byte[] bytes = new byte[length];
		OpenGL.glGetInfoLogARB(object, length, parameter, 0, bytes, 0);
		String log = new String(bytes, StandardCharsets.ISO_8859_1).trim();
		return log.length() == 0 ? "(empty compiler log)" : log;
	}

	int uniform(String name) {
		return OpenGL.glGetUniformLocationARB(handle, name);
	}

	void bind() {
		OpenGL.glUseProgramObjectARB(this.handle);
		if (this.terrainTextureLocation >= 0) {
			OpenGL.glUniform1iARB(this.terrainTextureLocation, 0);
		}
		if (this.shadowMapLocation >= 0) {
			OpenGL.glUniform1iARB(this.shadowMapLocation, 2);
		}
	}

	void mirrorPlanes(float first, float second) {
		OpenGL.glUniform2fARB(mirrorHeight, first, second);
	}

	void waterBounds(int x, int y, int width, int height, int[] viewport) {
		OpenGL.glUniform4fARB(waterRect, x, y, width, height);
		OpenGL.glUniform4fARB(waterViewport, viewport[0], viewport[1], viewport[2], viewport[3]);
	}

	void setWater(long millis, boolean hasSky, boolean flat, int material) {
		// Flat water vertex colours are desaturated by the material provider.
		// Use the measured native tile averages, without its repeating pattern.
		int rgb = HdWater.flatTint(material);
		float scale = flat ? 1f / 255f : 0f;
		OpenGL.glUniform3fARB(flatTint, (rgb >> 16) * scale, (rgb >> 8 & 255) * scale, (rgb & 255) * scale);
		OpenGL.glUniform4fARB(this.phaseLocation, HdWater.phase(millis, 28), HdWater.phase(millis, 24),
				HdWater.phase(millis, 21), HdWater.phase(millis, 50));
		OpenGL.glUniform1iARB(mirrorColour, 3);
		mirrorPlanes(-1000000f, -1000000f);
		OpenGL.glUniform1iARB(sceneColour, 0);
		OpenGL.glUniform1iARB(sceneDepth, 2);
		OpenGL.glUniform4fARB(waterRect, 0, 0, 0, 0);
		OpenGL.glUniform1iARB(this.skyLocation, 1);
		OpenGL.glUniform1iARB(this.hasSkyLocation, hasSky ? 1 : 0);
	}

	void setTerrainMaterial(float normalStrength, float texelSize, boolean hasNormals) {
		setTerrainMaterial(normalStrength, texelSize, hasNormals, null, 0, false, false);
	}

	void setTerrainMaterial(float normalStrength, float texelSize, boolean hasNormals,
			HdGroundTextures.Material material, int variants, boolean path) {
		setTerrainMaterial(normalStrength, texelSize, hasNormals, material, variants, path, false);
	}

	void setTerrainMaterial(float normalStrength, float texelSize, boolean hasNormals,
			HdGroundTextures.Material material, int variants, boolean path, boolean dirt) {
		setTerrainMaterial(normalStrength, texelSize, hasNormals, material, variants, path, dirt, 128.0F);
	}

	void setTerrainMaterial(float normalStrength, float texelSize, boolean hasNormals,
			HdGroundTextures.Material material, int variants, boolean path, boolean dirt, float uvScale) {
		setTerrainMaterial(normalStrength, texelSize, hasNormals, material, variants, path, dirt,
				uvScale, 0, false);
	}

	void setTerrainMaterial(float normalStrength, float texelSize, boolean hasNormals,
			HdGroundTextures.Material material, int variants, boolean path, boolean dirt, float uvScale,
			int layerOrder, boolean roleData) {
		OpenGL.glUniform1iARB(groundNormals, 1);
		if (terrainUvScale >= 0) {
			OpenGL.glUniform1fARB(terrainUvScale, HdTerrainMaterial.uvScale(uvScale));
		}
		if (terrainLayerOrder >= 0) {
			OpenGL.glUniform1iARB(terrainLayerOrder, layerOrder);
		}
		if (terrainRoleData >= 0) {
			OpenGL.glUniform1iARB(terrainRoleData, roleData ? 1 : 0);
		}
		// Both upstream dirt variants share the same gloss and reflectance.
		if (material != null) {
			OpenGL.glUniform3fARB(materialParams, material.gain, material.strength, material.gloss);
		} else if (dirt) {
			OpenGL.glUniform3fARB(materialParams, 0, 0.13F, 18);
		} else {
			OpenGL.glUniform3fARB(materialParams, 0, 0, 1);
		}
		if (nativeVariation >= 0) {
			OpenGL.glUniform1fARB(nativeVariation, variants);
			OpenGL.glUniform1iARB(pathOverlay, path ? 1 : 0);
		}
		OpenGL.glUniform1iARB(this.hasGroundNormalsLocation, hasNormals ? 1 : 0);
		if (this.normalStrengthLocation >= 0) {
			OpenGL.glUniform1fARB(this.normalStrengthLocation, normalStrength);
		}
		if (this.texelSizeLocation >= 0) {
			OpenGL.glUniform1fARB(this.texelSizeLocation, texelSize);
		}
	}

	// GlToolkit.method1961 publishes sunBrightness as ambient fill. Keep the
	// native light axis for model normals (592 heights increase downwards).
	void setSceneLighting(HdSettings settings, HdEnvironment env, GlToolkit gl, boolean prelit) {
		// GlGround already bakes lighting into colours when normals are absent.
		// Keep a small directional contribution for relief without multiplying
		// the baked light by the scene brightness a second time.
		float direct = prelit ? 0.25F : gl.aFloat73;
		float fill = prelit ? 1.0F - direct * env.getSunY() : gl.sunBrightness;
		setLighting(settings, env, direct, fill, gl.sunDirection[1] < 0 ? -1.0F : 1.0F);
	}

	void setLighting(HdSettings settings, HdEnvironment environment) {
		setLighting(settings, environment, 0.75F, 0.30F, 1.0F);
	}

	private void setLighting(HdSettings settings, HdEnvironment environment, float direct, float fill, float sign) {
		HdEnvironment env = environment == null ? HdEnvironment.DEFAULT : environment;
		if (sceneBase >= 0) OpenGL.glUniform2fARB(sceneBase, env.getRegionX(), env.getRegionY());
		float sun = settings.getSunStrength() / 100.0F * direct * env.getEffectiveSunScale();
		float ambient = settings.getAmbientStrength() / 100.0F * fill * env.getEffectiveAmbientScale();
		if (this.modelSunLocation >= 0) {
			OpenGL.glUniform3fARB(this.modelSunLocation, sign * env.getSunX(), sign * env.getSunY(), sign * env.getSunZ());
		}
		if (this.sunDirectionLocation >= 0) {
			OpenGL.glUniform3fARB(this.sunDirectionLocation, env.getSunX(), env.getSunY(), env.getSunZ());
		}
		if (this.sunColourLocation >= 0) {
			OpenGL.glUniform3fARB(this.sunColourLocation, sun * env.getSunTintR(),
				sun * env.getSunTintG(), sun * env.getSunTintB());
		}
		if (this.ambientColourLocation >= 0) {
			OpenGL.glUniform3fARB(this.ambientColourLocation, ambient * env.getAmbientTintR(),
				ambient * env.getAmbientTintG(), ambient * env.getAmbientTintB());
		}
	}

	void setLightGrid(int x, int z, float gain) {
		if (gridAtlas >= 0) OpenGL.glUniform1iARB(gridAtlas, 4);
		if (gridOrigin >= 0) OpenGL.glUniform3fARB(gridOrigin, x, z, gain);
	}

	void setNativeLightPass(boolean enabled) {
		if (nativeLightPass >= 0) OpenGL.glUniform1iARB(nativeLightPass, enabled ? 1 : 0);
	}

	void setPointLights(HdPointLights lights) {
		setNativeLightPass(false);
		setPointLights(lights, 100);
	}

	void setPointLights(HdPointLights lights, int strength) {
		if (uploadedLights == lights && uploadedStrength == strength) return;
		uploadedLights = lights;
		uploadedStrength = strength;
		float gain = strength * 0.01F;
		int count = lights == null ? 0 : lights.getCount();
		if (this.lightCountLocation >= 0) {
			OpenGL.glUniform1iARB(this.lightCountLocation, count);
		}
		// All three fragment programs gate each slot by hdLightCount.
		for (int index = 0; index < count; index++) {
			if (this.lightPositionLocation[index] >= 0) {
				OpenGL.glUniform4fARB(this.lightPositionLocation[index],
					lights.getX(index),
					lights.getY(index),
					lights.getZ(index),
					lights.getRadius(index));
			}
			if (this.lightColourLocation[index] >= 0) {
				OpenGL.glUniform3fARB(this.lightColourLocation[index],
					lights.getColourR(index) * gain,
					lights.getColourG(index) * gain,
					lights.getColourB(index) * gain);
			}
		}
	}

	/** Sets the shadow sampling uniforms for a terrain or model draw. */
	void setShadow(HdShadowMap.ShadowView view) {
		if (this.shadowEnabledLocation >= 0) {
			OpenGL.glUniform1iARB(this.shadowEnabledLocation, view == null ? 0 : 1);
		}
		if (view == null) {
			return;
		}
		if (this.shadowRightLocation >= 0) {
			OpenGL.glUniform3fARB(this.shadowRightLocation, view.getRightX(), view.getRightY(),
					view.getRightZ());
		}
		if (this.shadowUpLocation >= 0) {
			OpenGL.glUniform3fARB(this.shadowUpLocation, view.getUpX(), view.getUpY(), view.getUpZ());
		}
		if (this.shadowCentreLocation >= 0) {
			OpenGL.glUniform3fARB(this.shadowCentreLocation, view.getCentreX(), view.getCentreY(),
					view.getCentreZ());
		}
		if (this.shadowExtentXLocation >= 0) {
			OpenGL.glUniform1fARB(this.shadowExtentXLocation, view.getExtentX());
		}
		if (this.shadowExtentYLocation >= 0) {
			OpenGL.glUniform1fARB(this.shadowExtentYLocation, view.getExtentY());
		}
		if (this.shadowDepthRangeLocation >= 0) {
			OpenGL.glUniform1fARB(this.shadowDepthRangeLocation, view.getDepthRange());
		}
		if (this.shadowDepthBiasLocation >= 0) {
			OpenGL.glUniform1fARB(this.shadowDepthBiasLocation, HdShadowMap.DEPTH_BIAS);
		}
		if (this.shadowStrengthLocation >= 0) {
			OpenGL.glUniform1fARB(this.shadowStrengthLocation, HdShadowMap.STRENGTH);
		}
	}

	/** Sets the shadow-map pass projection uniforms. */
	void setShadowPass(HdShadowMap.ShadowView view) {
		if (this.sunDirectionLocation >= 0) {
			OpenGL.glUniform3fARB(this.sunDirectionLocation, view.getSunX(), view.getSunY(),
					view.getSunZ());
		}
		if (this.shadowRightLocation >= 0) {
			OpenGL.glUniform3fARB(this.shadowRightLocation, view.getRightX(), view.getRightY(),
					view.getRightZ());
		}
		if (this.shadowUpLocation >= 0) {
			OpenGL.glUniform3fARB(this.shadowUpLocation, view.getUpX(), view.getUpY(), view.getUpZ());
		}
		if (this.shadowCentreLocation >= 0) {
			OpenGL.glUniform3fARB(this.shadowCentreLocation, view.getCentreX(), view.getCentreY(),
					view.getCentreZ());
		}
		if (this.shadowExtentXLocation >= 0) {
			OpenGL.glUniform1fARB(this.shadowExtentXLocation, view.getExtentX());
		}
		if (this.shadowExtentYLocation >= 0) {
			OpenGL.glUniform1fARB(this.shadowExtentYLocation, view.getExtentY());
		}
		if (this.shadowDepthRangeLocation >= 0) {
			OpenGL.glUniform1fARB(this.shadowDepthRangeLocation, view.getDepthRange());
		}
	}

	/** Sets model-to-world rows for model shadow sampling from a column-major matrix. */
	void setModelTransform(float[] matrix) {
		if (matrix == null || matrix.length < 16) {
			return;
		}
		if (this.modelRow0Location >= 0) {
			OpenGL.glUniform4fARB(this.modelRow0Location, matrix[0], matrix[4], matrix[8], matrix[12]);
		}
		if (this.modelRow1Location >= 0) {
			OpenGL.glUniform4fARB(this.modelRow1Location, matrix[1], matrix[5], matrix[9], matrix[13]);
		}
		if (this.modelRow2Location >= 0) {
			OpenGL.glUniform4fARB(this.modelRow2Location, matrix[2], matrix[6], matrix[10], matrix[14]);
		}
	}

	void unbind(long previousProgram) {
		OpenGL.glUseProgramObjectARB(previousProgram);
	}

	void destroy() {
		if (this.handle != 0L) {
			try {
				OpenGL.glDeleteObjectARB(this.handle);
			} catch (RuntimeException error) {
				// The context may already be gone during shutdown; nothing left to free.
			}
		}
	}

	/** Compile or link failure with the driver's log included. */
	static final class HdShaderException extends Exception {
		HdShaderException(String message) {
			super(message);
		}
	}
}
