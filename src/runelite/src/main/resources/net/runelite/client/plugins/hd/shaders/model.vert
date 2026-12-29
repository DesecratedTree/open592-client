varying vec4 vModelColor;
varying vec3 vModelNormal;
varying vec3 vModelWorldPos;
varying float vFogAmount;
uniform vec4 modelRow0;
uniform vec4 modelRow1;
uniform vec4 modelRow2;

void main() {
	vec4 viewPosition = gl_ModelViewMatrix * gl_Vertex;
	// Light positions and the directional sun are in scene space. Rotate
	// the normal by the model transform only, independent of camera yaw.
	vModelNormal = normalize(vec3(dot(modelRow0.xyz, gl_Normal),
		dot(modelRow1.xyz, gl_Normal), dot(modelRow2.xyz, gl_Normal)));
	vec4 localPos = vec4(gl_Vertex.xyz, 1.0);
	vModelWorldPos = vec3(dot(modelRow0, localPos), dot(modelRow1, localPos),
		dot(modelRow2, localPos));
	vModelColor = gl_Color;
	gl_TexCoord[0] = gl_TextureMatrix[0] * gl_MultiTexCoord0;
	gl_FogFragCoord = length(viewPosition.xyz);
	vFogAmount = clamp((gl_Fog.end + viewPosition.z) * gl_Fog.scale, 0.0, 1.0);
	gl_Position = gl_ModelViewProjectionMatrix * gl_Vertex;
}
