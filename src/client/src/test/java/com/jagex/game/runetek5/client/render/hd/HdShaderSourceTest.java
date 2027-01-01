package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD packaged shader resources")
class HdShaderSourceTest {

	@Test
	@DisplayName("terrain vertex shader loads and passes the fixed-function inputs")
	void terrainVertex_shouldLoad() throws IOException {
		String source = HdShaderSource.load(HdShaderSource.TERRAIN_VERTEX);
		assertTrue(source.contains("ftransform()"));
		assertTrue(source.contains("gl_Fog"));
		assertTrue(source.contains("gl_MultiTexCoord0"));
	}

	@Test
	@DisplayName("terrain fragment shader loads and computes directional lighting")
	void terrainFragment_shouldLoad() throws IOException {
		String source = HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT);
		assertTrue(source.contains("uniform vec3 sunDir"));
		assertTrue(source.contains("uniform vec3 ambientColor"));
		assertTrue(source.contains("gl_FragColor"));
	}

	@Test
	@DisplayName("ground coverage comes from native layers and continuous UVs")
	void terrainFragmentUsesActualMaterial() throws IOException {
		String source = HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT);
		assertTrue(source.contains("float weight = vTerrainColor.a"));
		assertTrue(source.contains("texel.a * weight"));
		assertTrue(source.contains("uniform float texelSize"));
		assertTrue(!source.contains("partnerTex") && !source.contains("floor(uv)"));
	}

	@Test
	@DisplayName("grass and dirt interpolate world-seeded vertex choices")
	void terrainFragmentVariesNativeTiles() throws IOException {
		String source = HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT);
		assertTrue(source.contains("uniform float nativeVariation"));
		String vertex = HdShaderSource.load(HdShaderSource.TERRAIN_VERTEX);
		assertTrue(vertex.contains("texture2DLod(groundNormals") && vertex.contains("gl_TexCoord[0].zw"));
		assertTrue(vertex.contains("uniform float terrainUvScale"));
		assertTrue(vertex.contains("gl_TexCoord[0].xy = -(gl_Vertex.xz + phase) / uvScale"));
		assertTrue(vertex.contains("terrainUvScale > 0.0 ? terrainUvScale : 128.0"));
		assertTrue(vertex.contains("gl_MultiTexCoord1.x"));
		assertTrue(vertex.contains("terrainRoleData"));
		assertTrue(vertex.contains("terrainLayerOrder"));
		assertTrue(source.contains("dot(vShares.xy, scale) / cumulative"));
		assertTrue(source.contains("clamp(2.0 * overlayWeight - 1.0"));
		assertTrue(source.contains("surfaceColour(uv)") && source.contains("gl_TexCoord[0].zw"));
		String water = HdShaderSource.load(HdShaderSource.WATER_FRAGMENT);
		assertTrue(water.contains("uniform vec3 flatTint"));
		assertTrue(water.contains("if (flatSurface) alpha = tint.a;"));
		assertTrue(water.contains("float crest = flatSurface ? 0.0 : dot(ripple, sunFlat);"));
		assertTrue(water.contains("crestLight"));
	}

	@Test
	void objectFoamUsesUndistortedContactAtlas() throws IOException {
		String mirror = HdShaderSource.load(HdShaderSource.MIRROR_FRAGMENT);
		String water = HdShaderSource.load(HdShaderSource.WATER_FRAGMENT);
		assertTrue(mirror.contains("gl_FragData[0]") && mirror.contains("gl_FragData[1]"));
		assertTrue(mirror.contains("terrainScale == 0.0") && mirror.contains("above <"));
		assertTrue(water.contains("#define MIRROR_SIZE " + HdWaterMirror.SIZE + ".0"));
		assertTrue(water.contains("texture2D(contactMap, mirrorUV("));
		int contact = water.indexOf("contactFoam = objectFoam(");
		assertTrue(contact >= 0 && contact < water.indexOf("uv += (gl_NormalMatrix"));
	}

	@Test
	@DisplayName("model shaders load and use vertex normals, colour and fog")
	void modelShaders_shouldLoad() throws IOException {
		String vertex = HdShaderSource.load(HdShaderSource.MODEL_VERTEX);
		String fragment = HdShaderSource.load(HdShaderSource.MODEL_FRAGMENT);
		assertTrue(vertex.contains("dot(modelRow0.xyz, gl_Normal)"));
		assertTrue(vertex.contains("gl_Color"));
		assertTrue(vertex.contains("gl_MultiTexCoord0"));
		assertTrue(vertex.contains("gl_Fog"));
		assertTrue(fragment.contains("uniform sampler2D terrainTex"));
		assertTrue(fragment.contains("uniform vec3 sunDir"));
		assertTrue(fragment.contains("uniform vec3 ambientColor"));
		assertTrue(fragment.contains("vModelNormal"));
		assertTrue(fragment.contains("gl_FragColor"));
	}

	@Test
	@DisplayName("terrain and model shaders add bounded native point lights")
	void shaders_shouldContainPointLights() throws IOException {
		String terrainVertex = HdShaderSource.load(HdShaderSource.TERRAIN_VERTEX);
		String terrainFragment = HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT);
		String modelVertex = HdShaderSource.load(HdShaderSource.MODEL_VERTEX);
		String modelFragment = HdShaderSource.load(HdShaderSource.MODEL_FRAGMENT);
		for (String source : new String[] {terrainVertex, terrainFragment, modelFragment}) {
			assertTrue(source.contains("hdLightPos0"));
			assertTrue(source.contains("hdLightPos3"));
		}
		assertTrue(terrainVertex.contains("vLightView0"));
		assertTrue(modelVertex.contains("vModelWorldPos"));
		assertTrue(terrainFragment.contains("uniform int hdLightCount"));
		assertTrue(terrainFragment.contains("hdLightColour3"));
		assertTrue(modelFragment.contains("uniform int hdLightCount"));
		assertTrue(modelFragment.contains("pointLight(normal, vModelWorldPos, hdLightPos0"));
		assertTrue(terrainFragment.contains("pointLight("));
		assertTrue(modelFragment.contains("pointLight("));
	}

	@Test
	@DisplayName("shadow shaders and terrain/model shadow sampling load")
	void shadowShaders_shouldLoad() throws IOException {
		String vertex = HdShaderSource.load(HdShaderSource.SHADOW_VERTEX);
		String fragment = HdShaderSource.load(HdShaderSource.SHADOW_FRAGMENT);
		assertTrue(vertex.contains("shadowRight"));
		assertTrue(vertex.contains("shadowDepthRange"));
		assertTrue(vertex.contains("gl_ModelViewMatrix"));
		assertTrue(fragment.contains("packDepth24"));
		assertTrue(fragment.contains("gl_FragColor"));
		String terrain = HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT);
		String model = HdShaderSource.load(HdShaderSource.MODEL_FRAGMENT);
		String modelVertex = HdShaderSource.load(HdShaderSource.MODEL_VERTEX);
		for (String source : new String[] {terrain, model}) {
			assertTrue(source.contains("uniform sampler2D shadowMap"));
			assertTrue(source.contains("shadowVisibility("));
			assertTrue(source.contains("shadowDepthBias"));
		}
		assertTrue(terrain.contains("shadowVisibility(vTerrainPos)"));
		assertTrue(model.contains("shadowVisibility(vModelWorldPos)"));
		assertTrue(modelVertex.contains("vModelWorldPos"));
		assertTrue(modelVertex.contains("modelRow0"));
	}

	@Test
	@DisplayName("lightning include lights the sky and world passes")
	void lightningShadersShouldLoad() throws IOException {
		String terrain = HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT);
		String model = HdShaderSource.load(HdShaderSource.MODEL_FRAGMENT);
		String water = HdShaderSource.load(HdShaderSource.WATER_FRAGMENT);
		String mirror = HdShaderSource.load(HdShaderSource.MIRROR_FRAGMENT);
		String sky = HdShaderSource.load(HdShaderSource.SKY_FRAGMENT);
		for (String source : new String[] {terrain, model, water, mirror, sky}) {
			assertTrue(source.contains("uniform vec3 lightningGlow"));
			assertTrue(source.contains("uniform vec4 lightningStrike"));
			assertTrue(!source.contains("#include \"lightning.glsl\""));
		}
		assertTrue(sky.contains("applyLightning("));
		assertTrue(sky.contains("lightningBolt("));
		assertTrue(water.contains("applyLightning("));
		assertTrue(terrain.contains("lightningGlow *"));
		assertTrue(model.contains("lightningGlow *"));
		assertTrue(water.contains("lightningGlow *"));
		assertTrue(mirror.contains("lightningGlow *"));
	}

	@Test
	@DisplayName("water specular include adds the sun and moon reflection path")
	void waterSpecularShadersShouldLoad() throws IOException {
		String water = HdShaderSource.load(HdShaderSource.WATER_FRAGMENT);
		assertTrue(water.contains("uniform vec4 waterSpecular"));
		assertTrue(water.contains("waterSpecularReflection("));
		assertTrue(water.contains("celestialCloudCover("));
		assertTrue(water.contains("waterSpecular.x > 0.0 || waterSpecular.y > 0.0"));
		assertTrue(!water.contains("#include \"water_specular.glsl\""));
		String include = HdShaderSource.load("net/runelite/client/plugins/hd/shaders/water_specular.glsl");
		assertTrue(include.contains("waterSpecularReflection"));
	}

	@Test
	@DisplayName("seasonal ground include adds snow and autumn blending to terrain and reflections")
	void seasonGroundShadersShouldLoad() throws IOException {
		String terrain = HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT);
		String mirror = HdShaderSource.load(HdShaderSource.MIRROR_FRAGMENT);
		for (String source : new String[] {terrain, mirror}) {
			assertTrue(source.contains("uniform vec2 seasonGround"));
			assertTrue(source.contains("applySeasonGround("));
			assertTrue(source.contains("cloudNoise("));
			assertTrue(!source.contains("#include \"season_ground.glsl\""));
		}
		assertTrue(terrain.contains("applySeasonGround(texel.rgb, vTerrainPos, groundUp, seasonGround)"));
		assertTrue(mirror.contains("applySeasonGround(rgb, world, abs(n.y), seasonGround)"));
		String include = HdShaderSource.load("net/runelite/client/plugins/hd/shaders/season_ground.glsl");
		assertTrue(include.contains("vec3 applySeasonGround("));
	}

	@Test
	@DisplayName("depth of field include softens the composed scene using world depth")
	void depthOfFieldShadersShouldLoad() throws IOException {
		String post = HdShaderSource.load(HdShaderSource.POST_FRAGMENT);
		assertTrue(post.contains("uniform int dofSamples"));
		assertTrue(post.contains("uniform vec4 dofParams"));
		assertTrue(post.contains("#define DOF_MAX_SAMPLES " + HdDepthOfField.MAX_SAMPLES));
		assertTrue(post.contains("if (dofSamples > 0) c = depthOfField(c);"));
		assertTrue(!post.contains("#include \"depth_of_field.glsl\""));
		String include = HdShaderSource.load("net/runelite/client/plugins/hd/shaders/depth_of_field.glsl");
		assertTrue(include.contains("vec3 depthOfField(vec3 centre)"));
		assertTrue(include.contains("eyeDepth(z)"));
		assertTrue(include.contains("smoothstep(dofParams.y, dofParams.y + dofParams.z, depth)"));
		assertTrue(include.contains("for (int i = 0; i < DOF_MAX_SAMPLES; i++)"));
		assertTrue(include.contains("if (radius <= 0.0) return centre;"));
		assertTrue(include.contains("texture2D(worldDepth, at)"));
	}

	@Test
	@DisplayName("color adjustments scale saturation, contrast and brightness gamma")
	void colorAdjustShadersShouldLoad() throws IOException {
		String post = HdShaderSource.load(HdShaderSource.POST_FRAGMENT);
		assertTrue(post.contains("uniform vec3 colorAdjust"));
		assertTrue(post.contains("vec3 rgbToHsv(vec3 c)"));
		assertTrue(post.contains("vec3 hsvToRgb(vec3 hsv)"));
		assertTrue(post.contains("hsv.y *= colorAdjust.x"));
		assertTrue(post.contains("hsv.z = 0.5 + (hsv.z - 0.5) * colorAdjust.y"));
		assertTrue(post.contains("if (colorAdjust.z == 1.0) return c;"));
		assertTrue(post.contains("c = adjustColor(c);"));
		assertTrue(post.contains("correctGamma(compensate(c))"));
	}

	@Test
	@DisplayName("missing shader resources fail with a clear message")
	void load_shouldThrowForMissingResource() {
		IOException error = assertThrows(IOException.class,
			() -> HdShaderSource.load("net/runelite/client/plugins/hd/shaders/missing.glsl"));
		assertTrue(error.getMessage().contains("Missing shader resource"));
	}
}
