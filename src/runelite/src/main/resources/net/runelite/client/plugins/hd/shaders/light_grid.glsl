uniform sampler2D gridAtlas;
uniform vec3 gridOrigin;

// Each zone owns a 10x10 mask including a one-tile apron. Sample the
// actual receiver in every contributing zone so blending never crosses walls.
vec4 gridVisibility(vec2 tile, vec2 first, vec2 blend, int corner, out float row, out float weight) {
	vec2 side = vec2(mod(float(corner), 2.0), floor(float(corner) * 0.5));
	vec2 weights = mix(1.0 - blend, blend, side);
	weight = weights.x * weights.y;
	vec2 zone = first + side;
	if (weight <= 0.0 || any(lessThan(zone, vec2(0.0))) || any(greaterThan(zone, vec2(4.0))))
		return vec4(0.0);
	row = zone.y * 5.0 + zone.x;
	vec2 address = floor(tile) - zone * 8.0 + 1.0 + zone * 10.0;
	return texture2D(gridAtlas, (address + 0.5) / 64.0);
}

vec4 gridLight(float row, int slot, out vec3 colour) {
	vec2 uv = vec2(50.5 + 2.0 * float(slot), row + 0.5) / 64.0;
	colour = texture2D(gridAtlas, uv + vec2(1.0 / 64.0, 0.0)).rgb * gridOrigin.z;
	return texture2D(gridAtlas, uv);
}
