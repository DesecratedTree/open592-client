varying float above;
varying vec4 colour;
varying vec2 surfaceUV;
varying vec3 world;
varying vec3 groundNormal;
varying float fogAmount;
uniform int surfaceMode;
uniform sampler2D surfaceTexture;
uniform int mirrorLit;
uniform float terrainScale;
uniform float surfaceGain;
#include "wet_ground.glsl"
uniform vec3 sunDir;
uniform vec3 modelSun;
uniform vec3 ambientColor;
uniform vec3 sunColor;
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

#include "point_light.glsl"
#include "light_grid.glsl"
#include "clouds.glsl"
#include "season_ground.glsl"
#include "scenery_snow.glsl"
#include "lightning.glsl"
#include "shadow_filter.glsl"

vec3 localLights(vec3 normal) {
	vec2 tile = world.xz / 128.0 - gridOrigin.xy;
	if (gridOrigin.z <= 0.0 || any(lessThan(tile, vec2(0.0))) || any(greaterThanEqual(tile, vec2(40.0))))
		return vec3(0.0);
	vec2 first = floor((tile - 1.0) / 8.0);
	vec2 blend = smoothstep(vec2(-1.0), vec2(1.0), tile - (first + 1.0) * 8.0);
	vec3 light = vec3(0.0);
	for (int j = 0; j < 4; j++) {
		float row, weight;
		vec4 mask = gridVisibility(tile, first, blend, j, row, weight);
		if (weight <= 0.0) continue;
		for (int i = 0; i < 4; i++) {
			if (mask[i] <= 0.0) continue;
			vec3 rgb;
			vec4 source = gridLight(row, i, rgb);
			vec3 delta = source.xyz - world;
			float d2 = dot(delta, delta);
			float diffuse = max(0.0, dot(normal, delta) * inversesqrt(max(d2, 0.0001)));
			light += weight * rgb * diffuse * hdAttenuation(d2, source.w);
		}
	}
	return light;
}

void main() {
	// Reconstruct in the original scene. Reflection reverses the winding.
	vec3 face = cross(dFdy(world), dFdx(world));
	vec4 surface = colour;
	if (surfaceMode == 2) surface *= texture2D(surfaceTexture, surfaceUV);
	if (above <= 0.0 || surface.a < 0.5) discard;
	vec3 rgb = surface.rgb;
	if (mirrorLit != 0) {
		vec3 n = dot(groundNormal, groundNormal) > 0.0001 ? groundNormal : face;
		n *= inversesqrt(max(dot(n,n), 0.000001));
		bool ground = terrainScale != 0.0;
		if (ground && n.y > 0.0) n = -n;
		if (ground) rgb *= 1.0 - groundMoisture(world, -n.y).x;
		if (ground) rgb = applySeasonGround(rgb, world, abs(n.y), seasonGround);
		else rgb = snowOnScenery(rgb, world, n);
		float diffuse = max(dot(n, ground ? -sunDir : modelSun), 0.0);
		vec3 light = ambientColor + sunColor * diffuse * shadowVisibility(world) * cloudLight(world, sunDir) + localLights(n)
				+ lightningGlow * (0.25 + 0.75 * abs(n.y));
		rgb = mix(gl_Fog.color.rgb, rgb * surfaceGain * light, fogAmount);
	}
	gl_FragData[0] = vec4(rgb, 1.0);
	// Only steep model faces at the clip plane disturb water. Leave banks to
	// the depth-based shore foam and reject horizontal decks and platforms.
	float contact = 0.0;
	if (terrainScale == 0.0 && above < 20.0) {
		float slope = abs(face.y) * inversesqrt(max(dot(face, face), 1e-12));
		contact = (1.0 - smoothstep(0.45, 0.9, slope)) * (1.0 - above / 20.0);
	}
	gl_FragData[1] = vec4(contact, 0.0, 0.0, 1.0);
}
