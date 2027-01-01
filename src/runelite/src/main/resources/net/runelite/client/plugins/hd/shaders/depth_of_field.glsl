// Depth-of-field resolve. Keeps near geometry sharp and softens distance.
vec3 depthOfField(vec3 centre) {
	if (dofSamples <= 0) return centre;
	float z = texture2D(worldDepth, uv).r;
	float depth = z >= 1.0 ? 4096.0 : eyeDepth(z);
	float amount = smoothstep(dofParams.y, dofParams.y + dofParams.z, depth);
	float radius = dofParams.x * amount;
	if (radius <= 0.0) return centre;
	vec3 total = centre;
	float weight = 1.0;
	float guard = max(64.0, depth * 0.15);
	for (int i = 0; i < DOF_MAX_SAMPLES; i++) {
		if (i >= dofSamples) break;
		float angle = float(i) * 2.39996323;
		float tapRadius = sqrt((float(i) + 0.5) / float(dofSamples)) * radius;
		vec2 offset = vec2(cos(angle), sin(angle)) * tapRadius * stepUV;
		vec2 at = clamp(uv + offset, vec2(0.0), vec2(1.0));
		float sampleZ = texture2D(worldDepth, at).r;
		float sampleDepth = sampleZ >= 1.0 ? 4096.0 : eyeDepth(sampleZ);
		// Do not pull a much nearer silhouette into the blurred background.
		float keep = sampleDepth + guard < depth ? 0.0 : 1.0;
		total += texture2D(scene, at).rgb * keep;
		weight += keep;
	}
	return total / weight;
}
