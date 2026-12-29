// Hermite falloff reaches zero with zero slope at the scene radius.
float hdAttenuation(float distSq, float radius) {
	float remaining = max(0.0, 1.0 - distSq / max(radius * radius, 0.0001));
	return remaining * remaining * (3.0 - 2.0 * remaining);
}
