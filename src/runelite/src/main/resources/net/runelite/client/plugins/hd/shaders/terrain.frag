uniform sampler2D terrainTex;
uniform vec3 sunDir;
uniform vec3 sunColor;
uniform vec3 ambientColor;
uniform sampler2D groundNormals;
uniform vec3 materialParams; // colour gain, specular strength and gloss
uniform float nativeVariation;
uniform int pathOverlay;
uniform int terrainRoleData;
uniform float normalStrength;
uniform float texelSize;
uniform int hdLightCount;
uniform vec4 hdLightPos0;
uniform vec4 hdLightPos1;
uniform vec4 hdLightPos2;
uniform vec4 hdLightPos3;
uniform vec3 hdLightColour0;
uniform vec3 hdLightColour1;
uniform vec3 hdLightColour2;
uniform vec3 hdLightColour3;
uniform sampler2D shadowMap;
uniform int shadowEnabled;
uniform vec3 shadowRight;
uniform vec3 shadowUp;
uniform vec3 shadowCentre;
uniform float shadowExtentX;
uniform float shadowExtentY;
uniform float shadowDepthRange;
uniform float shadowDepthBias;
uniform float shadowStrength;

varying vec3 vTerrainPos;
varying vec3 vTerrainViewPos;
varying vec3 groundNormal;
varying vec4 vTerrainColor;
varying vec2 vRole;
varying vec4 vShares;
varying float vFogAmount;
varying vec4 vLightView0;
varying vec4 vLightView1;
varying vec4 vLightView2;
varying vec4 vLightView3;

float luminance(vec3 colour) {
	return dot(colour, vec3(0.299, 0.587, 0.114));
}

// Continuous UVs for every sample keep mip selection independent of
// which variant won at a vertex. Upstream GRASS_1 and VARIED_DIRT both
// have three entries, so every world corner selects one of three views
// and the triangle interpolates the three texture samples.
vec4 surfaceColour(vec2 uv) {
	vec4 base = texture2D(terrainTex, uv);
	if (nativeVariation == 0.0) return base;
	vec2 w = gl_TexCoord[0].zw;
	vec4 a = texture2D(terrainTex, vec2(uv.y, -uv.x) + vec2(0.37, 0.61));
	vec4 mixed = base * (1.0 - w.x - w.y) + a * w.x;
	if (nativeVariation > 2.0) {
		mixed += texture2D(terrainTex, vec2(-uv.y, uv.x) + vec2(0.73, 0.19)) * w.y;
	}
	return mixed;
}

#include "atmosphere.glsl"

#include "shadow_filter.glsl"

#include "wet_ground.glsl"
#include "season_ground.glsl"
#include "puddles.glsl"
float rainSheen;

float highlight(vec3 eye, vec3 incident, vec3 normal) {
	if ((materialParams.y <= 0.0 && rainSheen <= 0.0) || dot(incident, normal) <= 0.0) return 0.0;
	float alignment = clamp(dot(eye, reflect(-incident, normal)), 0.0, 1.0);
	float dry = materialParams.y > 0.0 ? materialParams.y * pow(alignment, materialParams.z) : 0.0;
	return rainSheen > 0.0 ? dry + rainSheen * pow(alignment, 32.0) : dry;
}

#include "point_light.glsl"
#include "light_grid.glsl"
uniform int nativeLightPass;
vec3 pointLight(vec3 normal, vec3 viewPos, vec4 lightView, vec3 colour, float radius) {
	vec3 toLight = lightView.xyz - viewPos;
	float distSq = dot(toLight, toLight);
	float attenuation = hdAttenuation(distSq, radius);
	if (attenuation <= 0.0) return vec3(0.0);
	vec3 direction = toLight * inversesqrt(max(0.0001, distSq));
	// The native additive mesh already supplies direct diffuse. Add only
	// a soft indirect tint to the albedo there, plus the material highlight.
	float cosine = dot(normal, direction);
	float ndl = nativeLightPass != 0 ? 0.35 * max(0.0, 0.5 + 0.5 * cosine) : max(cosine, 0.0);
	return colour * ((ndl + highlight(normalize(-viewPos), direction, normal)) * attenuation);
}

void main() {
	vec2 uv = gl_TexCoord[0].xy;
	// GlGround supplies one layer per contributing material and interpolated coverage.
	vec4 texel = snowLayer.z > 0.5 ? vec4(1.0) : surfaceColour(uv);
	// Match the native smooth height field wherever available.
	vec3 face = cross(dFdx(vTerrainPos), dFdy(vTerrainPos));
	vec3 normal = normalize(dot(groundNormal, groundNormal) > 0.0001 ? groundNormal : face);
	if (normal.y < 0.0) {
		normal = -normal;
	}
	float groundUp = normal.y;
	vec2 moisture = groundMoisture(vTerrainPos, groundUp);
	texel.rgb *= 1.0 - moisture.x;
	rainSheen = moisture.y;
	if (normalStrength > 0.0 || materialParams.x > 0.0) {
		vec2 slope;
		if (materialParams.x > 0.0) {
			texel.rgb *= materialParams.x;
			vec3 mapped = texture2D(groundNormals, uv).xyz * 2.0 - 1.0;
			slope = mapped.xy / max(0.25, mapped.z);
		} else {
			// Preserve continuous UV derivatives for mip selection at tile boundaries.
			float heightLeft = luminance(surfaceColour(uv + vec2(-texelSize, 0.0)).rgb);
			float heightRight = luminance(surfaceColour(uv + vec2(texelSize, 0.0)).rgb);
			float heightDown = luminance(surfaceColour(uv + vec2(0.0, -texelSize)).rgb);
			float heightUp = luminance(surfaceColour(uv + vec2(0.0, texelSize)).rgb);
			slope = vec2(heightLeft - heightRight, heightDown - heightUp);
		}
		vec3 tangent = abs(normal.x) > 0.9
			? normalize(cross(normal, vec3(0.0, 0.0, 1.0)))
			: normalize(vec3(1.0, 0.0, 0.0) - normal * normal.x);
		vec3 bitangent = normalize(cross(normal, tangent));
		if (materialParams.x > 0.0 || nativeVariation > 0.0) slope.x = -slope.x;
		normal = normalize(normal + (tangent * slope.x + bitangent * slope.y) * (materialParams.x > 0.0 ? 1.0 : normalStrength));
	}
	texel.rgb = applySeasonGround(texel.rgb, vTerrainPos, groundUp, seasonGround);
	rainSheen *= 1.0 - snowCoverage;
	// 592 heights increase downwards. The sun and ground normal above
	// are both flipped, so reverse the view axis for the same convention.
	vec3 eye = normalize(vTerrainViewPos * gl_NormalMatrix);
	vec3 sun = normalize(sunDir);
	float diffuse = max(dot(normal, sun), 0.0);
	float direct = (diffuse + highlight(eye, sun, normal)) * shadowVisibility(vTerrainPos) * cloudLight(vTerrainPos, sunDir);
	vec3 viewNormal = normalize(cross(dFdx(vTerrainViewPos), dFdy(vTerrainViewPos)));
	if (dot(viewNormal, -vTerrainViewPos) < 0.0) {
		viewNormal = -viewNormal;
	}
	if ((materialParams.y > 0.0 && hdLightCount > 0) || rainSheen > 0.0) {
		viewNormal = normalize(gl_NormalMatrix * -normal);
	}
	vec3 litByPoints = vec3(0.0);
	if (gridOrigin.z > 0.0) {
		vec2 tile = vTerrainPos.xz / 128.0 - gridOrigin.xy;
		if (all(greaterThanEqual(tile, vec2(0.0))) && all(lessThan(tile, vec2(40.0)))) {
			vec2 first = floor((tile - 1.0) / 8.0);
			vec2 blend = smoothstep(vec2(-1.0), vec2(1.0), tile - (first + 1.0) * 8.0);
			for (int j = 0; j < 4; j++) {
				float row, weight;
				vec4 mask = gridVisibility(tile, first, blend, j, row, weight);
				if (weight <= 0.0) continue;
				for (int i = 0; i < 4; i++) {
					if (mask[i] <= 0.0) continue;
					vec3 rgb;
					vec4 source = gridLight(row, i, rgb);
					litByPoints += weight * pointLight(viewNormal, vTerrainViewPos, gl_ModelViewMatrix * vec4(source.xyz, 1.0), rgb, source.w);
				}
			}
		}
	} else {
		if (hdLightCount > 0) {
			litByPoints += pointLight(viewNormal, vTerrainViewPos, vLightView0, hdLightColour0, hdLightPos0.w);
		}
		if (hdLightCount > 1) {
			litByPoints += pointLight(viewNormal, vTerrainViewPos, vLightView1, hdLightColour1, hdLightPos1.w);
		}
		if (hdLightCount > 2) {
			litByPoints += pointLight(viewNormal, vTerrainViewPos, vLightView2, hdLightColour2, hdLightPos2.w);
		}
		if (hdLightCount > 3) {
			litByPoints += pointLight(viewNormal, vTerrainViewPos, vLightView3, hdLightColour3, hdLightPos3.w);
		}
	}
	vec3 base = texel.rgb * vTerrainColor.rgb;
	// Snow replaces the native green/brown tint but retains baked shade.
	if (snowCoverage > 0.0) {
		float shade = clamp(0.72 + 0.36 * luminance(vTerrainColor.rgb), 0.72, 1.0);
		base = texel.rgb * mix(vTerrainColor.rgb, vec3(shade), snowCoverage);
	}
	// Legacy terrain colours include baked shade. A local source illuminates
	// the underlying material even where the directional light cannot reach.
	vec3 lit = base * (ambientColor + sunColor * direct) + texel.rgb * litByPoints;
	lit += base * lightningGlow * (0.25 + 0.75 * groundUp);
	if (wetGround.z > 0.0) {
		vec2 footprint = fwidth(vTerrainPos.xz) / 128.0;
		if (moisture.x > 0.0) lit = mix(reflectPuddle(lit, eye, groundUp, max(footprint.x, footprint.y)), lit, snowCoverage);
	}
	vec3 colour = mix(gl_Fog.color.rgb, lit, clamp(vFogAmount, 0.0, 1.0));
	float weight = vTerrainColor.a;
	if (terrainRoleData == 0) {
		if (pathOverlay != 0) weight = clamp(2.0 * weight - 1.0, 0.0, 1.0);
	} else if (vRole.y <= 0.0) {
		float overlayWeight = clamp(vRole.x, 0.0, 1.0);
		float mixWeight = clamp(2.0 * overlayWeight - 1.0, 0.0, 1.0);
		// Normalize each group once. Above the midpoint (1-mix)/(1-O) = 2.
		vec2 scale = vec2(1.0 / max(1.0 - overlayWeight, 0.5),
		                  mixWeight / max(overlayWeight, 0.5));
		// Source-over needs this material's share divided by the total
		// through this draw, including both roles of a shared material.
		float cumulative = dot(vShares.zw, scale);
		weight = cumulative > 0.0 ? clamp(dot(vShares.xy, scale) / cumulative, 0.0, 1.0) : 0.0;
	}
	gl_FragColor = vec4(colour, texel.a * weight);
}
