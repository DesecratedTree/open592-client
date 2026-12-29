varying float above;
varying vec3 colour;
void main() {
	if (above <= 0.0) discard;
	gl_FragColor = vec4(colour, 1.0);
}
