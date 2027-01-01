// x = accumulation, y = vertex colour only, z = baked native lighting.
uniform vec3 scenerySnow;

vec3 snowOnScenery(vec3 base, vec3 world, vec3 normal) {
	// Native heights decrease upwards. Keep undersides and trunks clear.
	float up = -normal.y;
	if (scenerySnow.x <= 0.0 || up <= 0.12 || sheltered(world)) return base;
	vec2 p = world.xz / 128.0 + mod(sceneBase, 32.0);
	float grain = cloudNoise(p * 1.5 + world.y / 192.0);
	float slope = smoothstep(0.12, 0.68, up + (grain - 0.5) * 0.28);
	float amount = smoothstep(0.0, 0.95, scenerySnow.x * 1.35 + grain * 0.55 - 0.55);
	vec3 powder = vec3(0.86, 0.92, 1.0) * (0.72 + 0.16 * grain + 0.12 * up);
	return mix(base, powder, slope * amount);
}
