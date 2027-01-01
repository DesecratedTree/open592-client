#version 120
varying vec2 uv;
uniform vec3 skyRight;
uniform vec3 skyDown;
uniform vec3 skyForward;
uniform vec3 cloudEye;
uniform vec3 sunDir;
uniform vec3 sunColor;
#include "atmosphere.glsl"

void main() {
	vec3 ray = skyForward + (uv.x - 0.5) * skyRight + (0.5 - uv.y) * skyDown;
	gl_FragColor = vec4(atmosphere(normalize(ray), cloudEye), 1.0);
}
