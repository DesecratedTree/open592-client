uniform vec2 seasonGround;

// Shared by the main terrain pass and the planar ground reflection pass.
vec3 applySeasonGround(vec3 colour, vec3 worldPos, float groundUp, vec2 season) {
	if (season.y > 0.0) {
		vec3 dry = colour * vec3(1.28, 1.08, 0.68) + vec3(0.045, 0.025, 0.0);
		colour = mix(colour, dry, clamp(season.y * 0.70, 0.0, 1.0));
	}
	if (season.x > 0.0) {
		float grain = cloudNoise(worldPos.xz / 128.0) * 0.58
			+ cloudNoise(worldPos.xz / 43.0 + 5.0) * 0.42;
		float slope = smoothstep(0.35, 0.84, groundUp);
		float pockets = smoothstep(0.34, 0.68, grain + (groundUp - 0.8) * 0.75);
		float snow = clamp(season.x * pockets * slope, 0.0, 1.0);
		vec3 snowColour = vec3(0.82, 0.88, 0.95) * (0.82 + 0.18 * grain);
		colour = mix(colour, snowColour, snow);
	}
	return colour;
}
