uniform vec3 sunDir;
uniform vec3 shadowRight;
uniform vec3 shadowUp;
uniform vec3 shadowCentre;
uniform float shadowExtentX;
uniform float shadowExtentY;
uniform float shadowDepthRange;
varying float vShadowDepth;
uniform vec2 surfaceScroll;
varying vec2 surfaceUV;
varying float opacity;

void main() {
	surfaceUV = gl_MultiTexCoord0.xy + surfaceScroll;
	opacity = gl_Color.a;
	vec3 world = (gl_ModelViewMatrix * gl_Vertex).xyz;
	vec3 rel = world - shadowCentre;
	float u = dot(rel, shadowRight) / shadowExtentX * 0.5 + 0.5;
	float v = dot(rel, shadowUp) / shadowExtentY * 0.5 + 0.5;
	float depth = dot(rel, -sunDir) / shadowDepthRange * 0.5 + 0.5;
	vShadowDepth = depth;
	gl_Position = vec4(u * 2.0 - 1.0, v * 2.0 - 1.0, depth * 2.0 - 1.0, 1.0);
}
