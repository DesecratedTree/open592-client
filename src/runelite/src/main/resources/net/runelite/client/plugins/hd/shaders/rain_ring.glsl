uniform vec2 rainRipples;

// Stagger overlapping grids to avoid aligned impacts. Rings stay inside
// their cells and fade before each new impact.
vec3 rainRing(vec2 p, float time) {
	vec2 cell = floor(p);
	float cycle = time + cloudHash(cell);
	float age = fract(cycle);
	// Pick a new centre and size on each impact. Wrap with the 100-cycle frame clock.
	vec2 key = cell + mod(floor(cycle), 100.0) * vec2(3.0, 7.0);
	float seed = cloudHash(key + 4.0);
	if (seed > rainRipples.x) return vec3(0.0);
	vec2 centre = vec2(0.5) + 0.46 * (vec2(cloudHash(key + 13.0), cloudHash(key + 19.0)) - 0.5);
	vec2 delta = fract(p) - centre;
	float radius = length(delta);
	float size = 0.14 + 0.09 * cloudHash(key + 23.0);
	float wave = (radius - 0.014 - age * size) / 0.026;
	float ring = max(0.0, 1.0 - wave * wave) * (1.0 - age) * smoothstep(0.0, 0.08, age);
	return vec3(delta / max(radius, 0.001) * wave * ring, ring);
}
