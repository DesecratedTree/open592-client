#include "rain_ring.glsl"
uniform vec2 sceneBase;

vec3 reflectPuddle(vec3 lit, vec3 incident, float up, float footprint) {
	// Only shallow grades hold standing water. Fade before individual pools
	// get smaller than a few pixels, especially near the horizon.
	float strength = smoothstep(0.974, 0.999, up) * (1.0 - smoothstep(0.045, 0.12, footprint));
	if (strength <= 0.0) return lit;

	// All noise frequencies repeat over 32 tiles, including the impact grid.
	// Apply the base before sampling so moving the scene never moves a pool.
	vec2 tile = vTerrainPos.xz / 128.0 + mod(sceneBase, 32.0);
	float basin = 0.72 * cloudNoise(tile) + 0.28 * cloudNoise(tile * 4.0 + 5.0);
	float edge = mix(0.88, 0.57, wetGround.z);
	float width = 0.035 + footprint * 0.65;
	strength *= smoothstep(edge - width, edge + width, basin) * smoothstep(0.0, 0.35, wetGround.z);
	if (strength <= 0.0) return lit;

	vec3 ring = vec3(0.0);
	if (footprint < 0.04 && rainRipples.x > 0.0) {
		ring = rainRing(tile * 2.0, rainRipples.y) * (1.0 - smoothstep(0.01, 0.04, footprint));
	}
	vec3 n = normalize(vec3(ring.x * 0.23, -1.0, ring.y * 0.23));
	vec3 ray = reflect(incident, n);
	float grazing = 1.0 - clamp(-dot(incident, n), 0.0, 1.0);
	float fresnel = 0.15 + 0.55 * grazing * grazing;
	vec3 sky = gl_Fog.color.rgb;
	if (skyHorizon.w > 0.5) sky = atmosphere(ray, vTerrainPos);
	return mix(lit, sky + ring.z * 0.35, strength * fresnel);
}
