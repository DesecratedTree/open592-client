// The map stores packed depth. Compare each nearest sample before filtering.
float occluded(vec2 pixel, float receiver) {
	vec4 sampleColor = texture2D(shadowMap, pixel / SHADOW_SIZE);
	vec3 bytes = floor(sampleColor.rgb * 255.0 + 0.5);
	float stored = dot(bytes, vec3(1.0, 1.0 / 255.0, 1.0 / 65025.0)) / 255.0;
	return sampleColor.a > 0.5 && stored < receiver ? 1.0 : 0.0;
}

// Quadratic B-spline weights meet continuously at each texel boundary.
vec3 weights(float offset) {
	vec2 side = vec2(0.5 - offset, 0.5 + offset);
	side = 0.5 * side * side;
	return vec3(side.x, 0.75 - offset * offset, side.y);
}

float shadowVisibility(vec3 worldPos) {
	if (shadowEnabled == 0) return 1.0;
	vec3 rel = worldPos - shadowCentre;
	vec2 ndc = vec2(dot(rel, shadowRight) / shadowExtentX, dot(rel, shadowUp) / shadowExtentY);
	float edge = max(abs(ndc.x), abs(ndc.y));
	if (edge >= 1.0) return 1.0;
	vec2 pixel = (ndc * 0.5 + 0.5) * SHADOW_SIZE;
	vec2 centre = floor(pixel) + 0.5;
	vec3 wx = weights(pixel.x - centre.x);
	vec3 wy = weights(pixel.y - centre.y);
	float depth = dot(rel, -sunDir) / shadowDepthRange * 0.5 + 0.5 - shadowDepthBias;
	float shadow = 0.0;
	for (int j = 0; j < 3; ++j) {
		vec2 row = centre + vec2(0.0, float(j) - 1.0);
		vec3 taps = vec3(occluded(row - vec2(1, 0), depth), occluded(row, depth),
				occluded(row + vec2(1, 0), depth));
		shadow += wy[j] * dot(wx, taps);
	}
	return 1.0 - shadowStrength * shadow * (1.0 - smoothstep(0.9, 1.0, edge));
}
