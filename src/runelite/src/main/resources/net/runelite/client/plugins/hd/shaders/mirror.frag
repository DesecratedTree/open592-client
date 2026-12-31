varying float above;
varying vec4 colour;
uniform int surfaceMode;
uniform sampler2D surfaceTexture;
varying vec2 surfaceUV;
void main() {
	vec4 surface = colour;
	if (surfaceMode == 2) surface *= texture2D(surfaceTexture, surfaceUV);
	if (above <= 0.0 || surface.a < 0.5) discard;
	gl_FragColor = vec4(surface.rgb, 1.0);
}
