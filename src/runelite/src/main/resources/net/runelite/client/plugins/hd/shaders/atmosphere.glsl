// Shared by the background and the reflected water ray. Native world Y points down.
uniform vec4 skyHorizon;
uniform float skyDrift;

#include "clouds.glsl"
#include "moonlight.glsl"
#include "lightning.glsl"

vec3 atmosphere(vec3 ray, vec3 origin) {
	// The finite map ends below the geometric horizon at normal camera pitches.
	// Continue the haze down to that boundary without changing the sun direction.
	float elevation = max(0.0, (0.34 - ray.y) / 1.34);
	vec3 horizon = skyHorizon.rgb;
	float light = clamp(dot(sunColor, vec3(0.3, 0.6, 0.1)), 0.0, 1.0);
	vec3 zenith = mix(vec3(0.08, 0.14, 0.25), vec3(0.24, 0.54, 0.86), light);
	vec3 sky = mix(horizon, zenith, 1.0 - exp(-4.5 * elevation));
	float facing = clamp(dot(ray, -sunDir), 0.0, 1.0);
	if (skyHorizon.w == 4.0) return applyLightning(moonlitSky(ray, horizon, elevation, facing), ray);
	bool sunset = skyHorizon.w == 3.0;
	if (sunset) {
		vec3 dusk = mix(vec3(0.56, 0.31, 0.43), vec3(0.12, 0.14, 0.34), smoothstep(0.15, 0.85, elevation));
		sky = mix(horizon, dusk, smoothstep(0.0, 0.62, elevation));
		sky += vec3(0.44, 0.24, 0.06) * pow(facing, 5.0) * smoothstep(0.0, 0.24, elevation);
	}
	vec3 sun = sunColor * vec3(1.0, 0.94, 0.80);
	sky += sun * (0.18 * pow(facing, 12.0) + 0.42 * pow(facing, 190.0)
		+ smoothstep(0.9994, 0.99975, facing)) * smoothstep(0.0, 0.08, elevation);
	if (skyHorizon.w > 1.5 && elevation > 0.01) {
		// Flatten the perspective near the horizon to avoid high-frequency shimmer.
		vec2 p = ray.xz * vec2(1.35, 1.85) / (elevation + 0.2) + vec2(skyDrift, 0.0);
		if (cloudField.z > 0.0) p = cloudPosition(origin, ray);
		float broad = cloudNoise(p);
		float density = cloudDensity(p, broad);
		float cover = smoothstep(0.43, 0.72, density) * smoothstep(0.01, 0.18, elevation);
		vec3 cloud = mix(horizon * 0.75, vec3(0.97, 0.98, 1.0), light * (1.0 - 0.5 * broad));
		if (sunset) {
			cloud = mix(vec3(0.30, 0.19, 0.32), vec3(1.0, 0.58, 0.31),
				(1.0 - broad) * (0.4 + 0.6 * facing));
		}
		cloud += sun * pow(facing, 8.0) * (1.0 - cover) * 0.65;
		sky = mix(sky, cloud, cover * 0.93);
	}
	return applyLightning(sky, ray);
}
