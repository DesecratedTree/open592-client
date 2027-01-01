#version 120
varying float opacity;
varying vec3 dropPosition;
#include "shelter.glsl"
void main() {
	if (sheltered(dropPosition)) discard;
	gl_FragColor = vec4(0.78, 0.87, 0.96, opacity);
}
