float shadowTest(vec4 sampleColor, float receiver) {
	vec3 bytes = floor(sampleColor.rgb * 255.0 + 0.5);
	float stored = dot(bytes, vec3(1.0, 1.0 / 255.0, 1.0 / 65025.0)) / 255.0;
	return sampleColor.a > 0.5 && stored < receiver ? 1.0 : 0.0;
}
