uniform sampler2D contactMap;
uniform float contactPhase;

// Filter within one half of the atlas, including taps near the seam.
vec2 mirrorUV(vec2 uv, float page) {
	float inset = 0.5 / MIRROR_SIZE;
	return vec2((clamp(uv.x, inset, 1.0 - inset) + page) * 0.5, uv.y);
}

float objectFoam(vec2 uv, float page, float swell, float footprint) {
	if (footprint >= 0.25) return 0.0;
	// Expand the contact strip slightly around the sides of narrow supports.
	vec2 dx = vec2(1.25 / MIRROR_SIZE, 0.0);
	float centre = texture2D(contactMap, mirrorUV(uv, page)).r;
	float sides = max(texture2D(contactMap, mirrorUV(uv + dx, page)).r,
	                  texture2D(contactMap, mirrorUV(uv - dx, page)).r);
	float ends = max(texture2D(contactMap, mirrorUV(uv + dx.yx, page)).r,
	                 texture2D(contactMap, mirrorUV(uv - dx.yx, page)).r);
	float proximity = max(centre, 0.78 * max(sides, ends));
	if (proximity <= 0.0) return 0.0;

	// The crest moves away from the support while the inner foam persists.
	float froth = cloudNoise(surface * 14.0 + flowA.xy * 2.0) - 0.5;
	float distanceFromEdge = 1.0 - proximity + froth * 0.23;
	float crest = sin(9.0 * distanceFromEdge - contactPhase + swell);
	float wash = smoothstep(0.16, 0.90, proximity + 0.12 * swell + 0.3 * froth);
	float band = smoothstep(0.45, 1.0, crest) * smoothstep(0.0, 0.3, proximity);
	return (0.86 * wash + 0.50 * band) * (1.0 - smoothstep(0.08, 0.25, footprint));
}
