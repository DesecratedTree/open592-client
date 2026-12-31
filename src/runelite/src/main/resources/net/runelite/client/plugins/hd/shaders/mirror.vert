uniform vec4 originAndPlane;
uniform vec4 modelRow0;
uniform vec4 modelRow1;
uniform vec4 modelRow2;
uniform vec2 surfaceScroll;
uniform vec2 sceneBase;
uniform float terrainScale;
uniform int smoothGround;
varying vec3 world;
varying vec3 groundNormal;
varying float fogAmount;
varying float above;
varying vec4 colour;
varying vec2 surfaceUV;
void main() {
	vec3 p = vec3(dot(modelRow0, gl_Vertex), dot(modelRow1, gl_Vertex),
	              dot(modelRow2, gl_Vertex)) + originAndPlane.xyz;
	// Native Y increases downward. Clip the actual object at the waterline.
	world = p;
	groundNormal = smoothGround != 0 ? gl_Normal : vec3(0.0);
	above = originAndPlane.w - p.y;
	p.y = originAndPlane.w + above;
	vec4 eye = gl_ModelViewMatrix * vec4(p, 1.0);
	gl_Position = gl_ProjectionMatrix * eye;
	fogAmount = clamp((gl_Fog.end + eye.z) * gl_Fog.scale, 0.0, 1.0);
	colour = gl_Color;
	surfaceUV = gl_MultiTexCoord0.xy + surfaceScroll;
	if (terrainScale != 0.0) {
		float scale = abs(terrainScale);
		surfaceUV = (world.xz + mod(sceneBase * 128.0, vec2(scale))) / terrainScale;
	}
}
