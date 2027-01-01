#version 120
uniform vec4 rainOffset;
uniform vec3 rainRight;
uniform vec3 rainDown;
uniform vec3 rainForward;
uniform vec4 rainLens;
uniform vec2 rainClip;
uniform vec2 flurry;
varying vec2 corner;
varying float opacity;
uniform vec3 rainEye;
varying vec3 dropPosition;

void main() {
	float seed = abs(gl_Vertex.w);
	vec3 p = mod(gl_Vertex.xyz + rainOffset.xyz + 2048.0, 4096.0) - 2048.0;
	corner = gl_MultiTexCoord0.xy;
	// Reject distant and inactive quads before calculating wind sway.
	if (seed > rainOffset.w || dot(p, p) > 2048.0 * 2048.0) {
		gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
		opacity = 0.0;
		return;
	}
	if (flurry.x > 0.0) {
		float spin = flurry.y + seed * 431.0;
		p.xz += vec2(sin(spin), cos(2.0 * spin)) * (12.0 + 20.0 * fract(seed * 719.0));
	}
	float d = length(p);
	if (d > 2000.0 || d < 90.0) {
		gl_Position = vec4(2.0, 2.0, 2.0, 1.0);
		opacity = 0.0;
		return;
	}
	float tail = gl_Vertex.w < 0.0 ? 1.0 : 0.0;
	float size = 0.7 + 0.6 * fract(seed * 1597.0);
	p -= vec3(-0.08, 1.0, 0.04) * tail * min(24.0 * size, d * 0.032);
	// Toolkit camera Y and Z flip when converted to OpenGL eye coordinates.
	dropPosition = p + rainEye;
	vec3 eye = vec3(dot(p, rainRight), -dot(p, rainDown), -dot(p, rainForward));
	gl_Position = vec4(eye.xy * rainLens.xy + eye.z * rainLens.zw,
		eye.z * rainClip.x + rainClip.y, -eye.z);
	float fade = smoothstep(90.0, 260.0, d) * (1.0 - smoothstep(1050.0, 2000.0, d));
	if (flurry.x > 0.0) {
		gl_Position.xy += corner * abs(rainLens.xy) * size * min(2.8, d * 0.005);
		opacity = fade * 0.92;
		return;
	}
	opacity = fade * (1.0 - tail) * (0.28 + 0.12 * rainOffset.w) * size;
}
