// Extra sun or moon path on rippled water. xy is sun/moon strength, zero is off.
uniform vec4 waterSpecular;

// Approximate cloud cover at the reflected celestial body for Cloudy and Sunset.
float celestialCloudCover(vec3 origin, vec3 sun, float mode) {
	if (mode < 1.5 || mode > 3.5) return 0.0;
	vec3 ray = -sun;
	float elevation = max(0.0, (0.34 - ray.y) / 1.34);
	vec2 p = cloudField.z > 0.0 ? cloudPosition(origin, ray)
		: ray.xz * vec2(1.35, 1.85) / (elevation + 0.2) + vec2(skyDrift, 0.0);
	float broad = cloudNoise(p);
	float density = cloudDensity(p, broad);
	return smoothstep(0.43, 0.72, density) * smoothstep(0.01, 0.18, elevation);
}

vec3 waterSpecularReflection(vec3 ray, vec3 sun, vec3 directSun, float crest, vec3 origin) {
	float sunStrength = waterSpecular.x;
	float moonStrength = waterSpecular.y;
	if (sunStrength <= 0.0 && moonStrength <= 0.0) return vec3(0.0);
	float alignment = max(dot(ray, -sun), 0.0);
	if (alignment <= 0.0) return vec3(0.0);
	float moon = moonStrength > 0.0 ? 1.0 : 0.0;
	float strength = max(sunStrength, moonStrength);
	// Sun is a tight warm core. The moon uses a wider, softer cool path.
	float corePower = mix(300.0, 120.0, moon);
	float pathPower = mix(24.0, 8.0, moon);
	float pathScale = mix(0.32, 0.55, moon);
	float core = pow(alignment, corePower);
	float path = pow(alignment, pathPower) * pathScale;
	float sparkle = mix(0.72, 1.0, smoothstep(-0.08, 0.22, crest));
	vec3 tint = mix(vec3(1.0, 0.94, 0.82), vec3(0.78, 0.89, 1.0), moon);
	float cover = celestialCloudCover(origin, sun, skyHorizon.w);
	float visible = 1.0 - 0.82 * cover;
	return directSun * tint * ((core + path) * sparkle * strength * visible);
}
