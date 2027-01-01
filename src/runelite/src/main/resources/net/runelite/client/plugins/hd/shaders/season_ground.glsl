uniform vec2 seasonGround;
uniform vec3 snowLayer; // fresh depth, material capacity, vertex-colour-only layer
uniform vec2 sceneBase;
float snowCoverage;
uniform int trackCount;
uniform vec4 trackBounds;
uniform vec4 tracks[24]; // world XZ, direction scaled by remaining life

float bootPrint(vec2 p) {
	if (any(lessThan(p, trackBounds.xy)) || any(greaterThan(p, trackBounds.zw))) return 0.0;
	float depth = 0.0;
	for (int i = 0; i < 24; i++) {
		if (i >= trackCount) break;
		vec2 delta = p - tracks[i].xy;
		if (dot(delta, delta) > 484.0) continue;
		float life = length(tracks[i].zw);
		vec2 dir = tracks[i].zw / max(life, 0.001);
		float side = dot(delta, vec2(-dir.y, dir.x));
		float along = dot(delta, dir);
		vec2 toe = vec2(side / 8.0, (along - 6.0) / 12.0);
		vec2 heel = vec2(side / 7.0, (along + 12.0) / 5.5);
		float sole = min(dot(toe, toe), dot(heel, heel));
		depth = max(depth, (1.0 - smoothstep(0.55, 1.30, sole)) * smoothstep(0.0, 0.85, life));
	}
	return depth;
}

// Blend exposure between tile centres. Keep solid cover dry and break up
// straight roof edges with the same stationary grain as the snow.
float snowExposure(vec3 world, float grain) {
	if (shelterSize <= 0.0) return 1.0;
	vec2 tile = world.xz / 128.0;
	vec2 cell = floor(tile - 0.5);
	vec2 f = tile - 0.5 - cell;
	float a = float(coveredAt(cell, tile, world.y));
	float b = float(coveredAt(cell + vec2(1.0, 0.0), tile, world.y));
	float c = float(coveredAt(cell + vec2(0.0, 1.0), tile, world.y));
	float d = float(coveredAt(cell + 1.0, tile, world.y));
	float cover = mix(mix(a, b, f.x), mix(c, d, f.x), f.y);
	return 1.0 - smoothstep(0.10, 0.78, cover + (grain - 0.5) * 0.18);
}

// Shared by the main terrain pass and the planar ground reflection pass.
vec3 applySeasonGround(vec3 colour, vec3 worldPos, float groundUp, vec2 season) {
	snowCoverage = 0.0;
	if (season.y > 0.0) {
		vec3 dry = colour * vec3(1.28, 1.08, 0.68) + vec3(0.045, 0.025, 0.0);
		colour = mix(colour, dry, clamp(season.y * 0.70, 0.0, 1.0));
	}
	if (season.x <= 0.0 && snowLayer.x <= 0.0) return colour;
	if (groundUp <= 0.35) return colour;
	// Both noise octaves repeat over 32 world tiles, even when the scene rebases.
	vec2 tile = worldPos.xz / 128.0 + mod(sceneBase, 32.0);
	float grain = cloudNoise(tile) * 0.58 + cloudNoise(tile * 3.0 + 5.0) * 0.42;
	float slope = smoothstep(0.35, 0.84, groundUp) * snowExposure(worldPos, grain);
	float winter = season.x * smoothstep(0.05, 0.42, grain + (groundUp - 0.8) * 0.75);
	// Fill scattered patches first, then connect them into a blanket.
	float fresh = smoothstep(0.0, 0.42, snowLayer.x * 1.35 + grain * 0.82 - 0.82);
	float capacity = mix(snowLayer.y, 1.0, snowLayer.x);
	snowCoverage = clamp(mix(winter, capacity, fresh) * slope, 0.0, 1.0);
	vec3 snowColour = vec3(0.86, 0.92, 1.0) * (0.88 + 0.12 * grain);
	if (trackCount > 0 && snowCoverage > 0.0) {
		snowColour *= 1.0 - vec3(0.46, 0.39, 0.32) * bootPrint(worldPos.xz + sceneBase * 128.0);
	}
	return mix(colour, snowColour, snowCoverage);
}
