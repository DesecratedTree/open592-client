// Shared by the background and the reflected water ray. Native world Y points down.
uniform vec4 skyHorizon;
uniform float skyDrift;

float cloudHash(vec2 p) {
	p = mod(p, 32.0);
	vec3 q = fract(p.xyx * vec3(0.1031, 0.1030, 0.0973));
	q += dot(q, q.yzx + 33.33);
	return fract((q.x + q.y) * q.z);
}

float cloudNoise(vec2 p) {
	vec2 a = floor(p);
	vec2 f = fract(p);
	f = f * f * (3.0 - 2.0 * f);
	return mix(mix(cloudHash(a), cloudHash(a + vec2(1.0, 0.0)), f.x),
	           mix(cloudHash(a + vec2(0.0, 1.0)), cloudHash(a + 1.0), f.x), f.y);
}

vec3 atmosphere(vec3 ray) {
	// The finite map ends below the geometric horizon at normal camera pitches.
	// Continue the haze down to that boundary without changing the sun direction.
	float elevation = max(0.0, (0.34 - ray.y) / 1.34);
	vec3 horizon = skyHorizon.rgb;
	float light = clamp(dot(sunColor, vec3(0.3, 0.6, 0.1)), 0.0, 1.0);
	vec3 zenith = mix(vec3(0.08, 0.14, 0.25), vec3(0.24, 0.54, 0.86), light);
	vec3 sky = mix(horizon, zenith, 1.0 - exp(-4.5 * elevation));
	float facing = clamp(dot(ray, -sunDir), 0.0, 1.0);
	vec3 sun = sunColor * vec3(1.0, 0.94, 0.80);
	sky += sun * (0.18 * pow(facing, 12.0) + 0.42 * pow(facing, 190.0)
		+ smoothstep(0.9994, 0.99975, facing)) * smoothstep(0.0, 0.08, elevation);
	if (skyHorizon.w > 1.5 && elevation > 0.01) {
		// Flatten the perspective near the horizon to avoid high-frequency shimmer.
		vec2 p = ray.xz * vec2(1.35, 1.85) / (elevation + 0.2) + vec2(skyDrift, 0.0);
		float broad = cloudNoise(p);
		float detail = 0.26 * cloudNoise(p * 2.0 + 7.0) + 0.13 * cloudNoise(p * 4.0)
			+ 0.06 * cloudNoise(p * 8.0 + 3.0);
		float density = 0.55 * broad + detail;
		float cover = smoothstep(0.43, 0.72, density) * smoothstep(0.01, 0.18, elevation);
		vec3 cloud = mix(horizon * 0.75, vec3(0.97, 0.98, 1.0), light * (1.0 - 0.5 * broad));
		cloud += sun * pow(facing, 8.0) * (1.0 - cover) * 0.65;
		sky = mix(sky, cloud, cover * 0.93);
	}
	return sky;
}
