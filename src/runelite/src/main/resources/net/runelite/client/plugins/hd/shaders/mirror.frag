varying float above;
varying vec4 colour;
void main() {
	if (above <= 0.0 || colour.a < 0.5) discard;
	gl_FragColor = vec4(colour.rgb, 1.0);
}
