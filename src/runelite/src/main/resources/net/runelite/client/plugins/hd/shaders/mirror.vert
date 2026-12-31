uniform vec4 originAndPlane;
uniform vec4 modelRow0;
uniform vec4 modelRow1;
uniform vec4 modelRow2;
varying float above;
varying vec4 colour;
varying vec2 surfaceUV;
void main() {
	vec3 p = vec3(dot(modelRow0, gl_Vertex), dot(modelRow1, gl_Vertex),
	              dot(modelRow2, gl_Vertex)) + originAndPlane.xyz;
	// Native Y increases downward. Clip the actual object at the waterline.
	above = originAndPlane.w - p.y;
	p.y = originAndPlane.w + above;
	gl_Position = gl_ModelViewProjectionMatrix * vec4(p, 1.0);
	colour = gl_Color;
	surfaceUV = gl_MultiTexCoord0.xy;
}
