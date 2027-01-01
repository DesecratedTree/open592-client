#include "shelter.glsl"
uniform vec3 wetGround; // darkening, sheen, pooling

// Use the smooth slope before normal mapping so fine texture detail catches
// light without punching dry holes in the surface.
vec2 groundMoisture(vec3 worldPos, float up) {
	if (wetGround.x <= 0.0 || up <= 0.45) return vec2(0.0);
	if (sheltered(worldPos)) return vec2(0.0);
	return wetGround.xy * smoothstep(0.45, 0.95, up);
}
