uniform int wakeCount;
uniform vec4 wakes[WAKE_LIMIT]; // scene position and normalized age

// A short train of expanding crests follows the path taken by each actor.
// Return a slope for reflections/refraction and a crest for white water.
vec3 actorWakes(float footprint) {
	vec3 result = vec3(0.0);
	if (wakeCount == 0 || footprint >= 0.15) return result;
	for (int i = 0; i < WAKE_LIMIT; i++) {
		if (i >= wakeCount) break;
		vec3 delta = waterPosition - wakes[i].xyz;
		float d2 = dot(delta.xz, delta.xz);
		if (abs(delta.y) >= 1.0 || d2 > 16384.0) continue;
		float age = wakes[i].w;
		float radius = sqrt(d2);
		float wave = (radius - 10.0 - age * 96.0) / (8.0 + 9.0 * age);
		float rim = max(0.0, 1.0 - wave * wave);
		float fade = smoothstep(0.0, 0.06, age) * (1.0 - age);
		result.xy += delta.xz / max(radius, 1.0) * (wave * rim * fade);
		result.z = max(result.z, rim * rim * fade);
	}
	return result * (1.0 - smoothstep(0.04, 0.15, footprint));
}
