uniform sampler2D terrainTex;
uniform vec3 sunDir;
uniform vec3 modelSun;
uniform vec3 sunColor;
uniform vec3 ambientColor;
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

varying vec4 vModelColor;
varying vec3 vModelNormal;
varying vec3 vModelWorldPos;
varying float vFogAmount;

#include "point_light.glsl"
vec3 pointLight(vec3 normal, vec3 worldPos, vec4 lightWorld, vec3 colour, float radius) {
	vec3 toLight = lightWorld.xyz - worldPos;
	float distSq = dot(toLight, toLight);
	float attenuation = hdAttenuation(distSq, radius);
	float ndl = max(dot(normal, toLight * inversesqrt(max(0.0001, distSq))), 0.0);
	return colour * (ndl * attenuation);
}

uniform vec2 sceneBase;
#include "clouds.glsl"
#include "shelter.glsl"
#include "scenery_snow.glsl"
#include "lightning.glsl"
#include "shadow_filter.glsl"

void main() {
	vec4 texel = scenerySnow.y > 0.5 ? vec4(1.0) : texture2D(terrainTex, gl_TexCoord[0].xy);
	vec3 surface = texel.rgb * vModelColor.rgb;
	if (scenerySnow.x > 0.0) {
		vec3 face = normalize(cross(dFdx(vModelWorldPos), dFdy(vModelWorldPos)));
		surface = snowOnScenery(surface, vModelWorldPos, face);
		if (scenerySnow.z > 0.5) {
			gl_FragColor = vec4(mix(gl_Fog.color.rgb, surface, clamp(vFogAmount, 0.0, 1.0)), texel.a * vModelColor.a);
			return;
		}
	}
	vec3 normal = normalize(vModelNormal);
	float diffuse = max(dot(normal, normalize(modelSun)), 0.0) * shadowVisibility(vModelWorldPos) * cloudLight(vModelWorldPos, sunDir);
	vec3 litByPoints = vec3(0.0);
	if (hdLightCount > 0) {
		litByPoints += pointLight(normal, vModelWorldPos, hdLightPos0, hdLightColour0, hdLightPos0.w);
	}
	if (hdLightCount > 1) {
		litByPoints += pointLight(normal, vModelWorldPos, hdLightPos1, hdLightColour1, hdLightPos1.w);
	}
	if (hdLightCount > 2) {
		litByPoints += pointLight(normal, vModelWorldPos, hdLightPos2, hdLightColour2, hdLightPos2.w);
	}
	if (hdLightCount > 3) {
		litByPoints += pointLight(normal, vModelWorldPos, hdLightPos3, hdLightColour3, hdLightPos3.w);
	}
	vec3 base = surface;
	vec3 lit = base * (ambientColor + sunColor * diffuse + litByPoints);
	lit += base * lightningGlow * (0.35 + 0.65 * abs(normal.y));
	vec3 colour = mix(gl_Fog.color.rgb, lit, clamp(vFogAmount, 0.0, 1.0));
	gl_FragColor = vec4(colour, texel.a * vModelColor.a);
}
