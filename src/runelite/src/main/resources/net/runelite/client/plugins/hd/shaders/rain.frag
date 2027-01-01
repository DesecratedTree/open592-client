#version 120
uniform vec2 flurry;
varying vec2 corner;
varying float opacity;
varying vec3 dropPosition;
#include "shelter.glsl"
void main() {
	if (sheltered(dropPosition)) discard;
	if (flurry.x > 0.0) {
		float alpha = opacity * (1.0 - smoothstep(0.08, 1.0, dot(corner, corner)));
		gl_FragColor = vec4(0.92, 0.96, 1.0, alpha);
		return;
	}
	gl_FragColor = vec4(0.78, 0.87, 0.96, opacity);
}
