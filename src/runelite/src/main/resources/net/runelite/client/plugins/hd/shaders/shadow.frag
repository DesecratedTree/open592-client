uniform vec3 sunDir;
uniform vec3 shadowRight;
uniform vec3 shadowUp;
uniform vec3 shadowCentre;
uniform float shadowExtentX;
uniform float shadowExtentY;
uniform float shadowDepthRange;
varying float vShadowDepth;

vec3 packDepth24(float depth) {
	float scaled = clamp(depth, 0.0, 0.9999999) * 255.0;
	float r = floor(scaled);
	float g = floor((scaled - r) * 255.0);
	float b = floor(((scaled - r) * 255.0 - g) * 255.0);
	return vec3(r, g, b) / 255.0;
}

void main() {
	gl_FragColor = vec4(packDepth24(vShadowDepth), 1.0);
}
