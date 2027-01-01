uniform sampler2D shelterMap;
uniform float shelterSize;

// Sample all four corners of one tile without leaking cover into its neighbours.
bool sheltered(vec3 world) {
	if (shelterSize <= 0.0) return false;
	vec2 tile = world.xz / 128.0;
	if (any(lessThan(tile, vec2(0.0))) || any(greaterThanEqual(tile, vec2(shelterSize)))) return false;
	vec4 corners = texture2D(shelterMap, (floor(tile) + 0.5) / shelterSize);
	if (corners.r == 0.0) return false;
	vec2 f = fract(tile);
	vec2 row = mix(corners.xz, corners.yw, f.x);
	float ceiling = mix(row.x, row.y, f.y) * 65535.0 - 32768.0;
	return world.y > ceiling + 1.0;
}
