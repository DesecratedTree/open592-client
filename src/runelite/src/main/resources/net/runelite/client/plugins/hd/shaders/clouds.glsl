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

// xy is the wrapped map origin plus wind, z is direct-light attenuation.
uniform vec3 cloudField;

vec2 cloudPosition(vec3 world, vec3 direction) {
	float elevation = max(0.0, (0.34 - direction.y) / 1.34);
	vec2 offset = direction.xz * vec2(1.35, 1.85) / (elevation + 0.2);
	return cloudField.xy + world.xz * CLOUD_SCALE + offset * max(0.0, 1.0 + world.y / 3072.0);
}

float cloudBroad(vec2 p, float broad) {
	return 0.55 * broad + 0.26 * cloudNoise(p * 2.0 + 7.0);
}

float cloudDensity(vec2 p, float broad) {
	return cloudBroad(p, broad) + 0.13 * cloudNoise(p * 4.0)
		+ 0.06 * cloudNoise(p * 8.0 + 3.0);
}

float cloudLight(vec3 world, vec3 sun) {
	if (cloudField.z <= 0.0) return 1.0;
	vec2 p = cloudPosition(world, -sun);
	// Average the two smallest octaves to soften the penumbra.
	float density = cloudBroad(p, cloudNoise(p)) + 0.095;
	return 1.0 - cloudField.z * smoothstep(0.39, 0.73, density);
}
