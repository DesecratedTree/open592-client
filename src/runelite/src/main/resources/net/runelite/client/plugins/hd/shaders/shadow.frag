uniform vec3 sunDir;
uniform vec3 shadowRight;
uniform vec3 shadowUp;
uniform vec3 shadowCentre;
uniform float shadowExtentX;
uniform float shadowExtentY;
uniform float shadowDepthRange;
varying float vShadowDepth;
uniform int surfaceMode;
uniform sampler2D surfaceTexture;
varying vec2 surfaceUV;
varying float opacity;

vec3 packDepth24(float depth) {
	float scaled = clamp(depth, 0.0, 0.9999999) * 255.0;
	float r = floor(scaled);
	float g = floor((scaled - r) * 255.0);
	float b = floor(((scaled - r) * 255.0 - g) * 255.0);
	return vec3(r, g, b) / 255.0;
}

void main() {
	float alpha = surfaceMode == 0 ? 1.0 : opacity;
	if (surfaceMode == 2) alpha *= texture2D(surfaceTexture, surfaceUV).a;
	if (alpha < 0.5) discard;
	gl_FragColor = vec4(packDepth24(vShadowDepth), 1.0);
}
