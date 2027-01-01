uniform sampler2D shelterMap;
uniform float shelterSize;

// Evaluate each roof separately. A zero texel means open sky, not a height.
bool coveredAt(vec2 cell, vec2 tile, float y) {
	if (any(lessThan(cell, vec2(0.0))) || any(greaterThanEqual(cell, vec2(shelterSize)))) return false;
	vec4 corners = texture2D(shelterMap, (cell + 0.5) / shelterSize);
	if (corners.r == 0.0) return false;
	vec2 f = clamp(tile - cell, 0.0, 1.0);
	vec2 row = mix(corners.xz, corners.yw, f.x);
	float ceiling = mix(row.x, row.y, f.y) * 65535.0 - 32768.0;
	return y > ceiling + 1.0;
}

bool sheltered(vec3 world) {
	if (shelterSize <= 0.0) return false;
	vec2 tile = world.xz / 128.0;
	return coveredAt(floor(tile), tile, world.y);
}
