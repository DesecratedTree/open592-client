// Stereographic projection keeps the star field stationary under camera rotation.
float stars(vec3 ray) {
	vec2 p = ray.xz * (98.0 / (1.0 - min(ray.y, 0.0)));
	vec2 cell = floor(p);
	float seed = cloudHash(cell);
	if (seed < 0.90) return 0.0;
	vec2 centre = 0.25 + 0.5 * vec2(cloudHash(cell + 9.0), cloudHash(cell + 17.0));
	vec2 delta = fract(p) - centre;
	return (1.0 - smoothstep(0.0, 0.026, dot(delta, delta))) * (0.28 + 5.0 * (seed - 0.90));
}

vec3 moonlitSky(vec3 ray, vec3 horizon, float elevation, float facing) {
	vec3 zenith = vec3(0.018, 0.035, 0.10);
	vec3 sky = mix(horizon, zenith, smoothstep(0.0, 0.75, elevation));
	float visible = smoothstep(0.13, 0.39, elevation);
	sky += vec3(0.85, 0.92, 1.0) * stars(ray) * visible;
	vec3 moon = vec3(0.82, 0.90, 1.0);
	sky += moon * (0.09 * pow(facing, 12.0) + 0.26 * pow(facing, 240.0));
	if (facing > 0.9982) {
		vec3 rel = ray + sunDir;
		vec2 uv = vec2(dot(rel, normalize(vec3(sunDir.z, 0.0, -sunDir.x))), rel.y);
		float maria = cloudNoise(uv * 65.0) * 0.18 + cloudNoise(uv * 170.0) * 0.10;
		sky = mix(sky, moon * (1.12 - maria), smoothstep(0.9982, 0.9985, facing));
	}
	return sky;
}
