uniform vec2 sceneBase;
uniform vec4 phase;
varying vec4 flowA;
varying vec4 flowB;
varying vec3 waterView;
varying vec3 eyePos;
varying vec2 surface;
varying vec4 tint;
varying vec3 waterPosition;
varying float depth;
varying float fog;

void main() {
	vec3 eye = (gl_ModelViewMatrix * gl_Vertex).xyz;
	// The scene view is rigid. Rotate back into the same axes as the native sky cube.
	eyePos = eye;
	waterView = -eye * gl_NormalMatrix;
	surface = sceneBase + gl_Vertex.xz / 128.0;
	// Constant across the draw. Keep trigonometry out of the fragment stage.
	flowA = vec4(cos(phase.xy), sin(phase.xy));
	flowB = vec4(cos(phase.zw), sin(phase.zw));
	tint = gl_Color;
	waterPosition = gl_Vertex.xyz;
	depth = gl_MultiTexCoord0.z;
	fog = clamp((gl_Fog.end + eye.z) * gl_Fog.scale, 0.0, 1.0);
	gl_Position = ftransform();
}
