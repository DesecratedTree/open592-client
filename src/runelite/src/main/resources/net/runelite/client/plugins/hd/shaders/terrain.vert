varying vec3 vTerrainPos;
varying vec3 vTerrainViewPos;
varying vec3 groundNormal;
uniform int hasGroundNormals;
uniform vec3 materialParams;
#ifndef NATIVE_GROUND
uniform sampler2D groundNormals;
#endif
uniform float nativeVariation;
uniform float terrainUvScale;
uniform vec2 sceneBase;
uniform int terrainRoleData;
varying vec4 vTerrainColor;
uniform int terrainLayerOrder;
varying vec2 vRole;
varying vec4 vShares;
varying float vFogAmount;
varying vec4 vLightView0;
varying vec4 vLightView1;
varying vec4 vLightView2;
varying vec4 vLightView3;
uniform vec4 hdLightPos0;
uniform vec4 hdLightPos1;
uniform vec4 hdLightPos2;
uniform vec4 hdLightPos3;

void main() {
	vec4 viewPosition = gl_ModelViewMatrix * gl_Vertex;
	vTerrainPos = gl_Vertex.xyz;
	vTerrainViewPos = viewPosition.xyz;
	groundNormal = hasGroundNormals != 0 ? gl_Normal : vec3(0.0);
	vTerrainColor = gl_Color;
	// Interpolate membership, never the discrete owner rank.
	vec2 role = terrainRoleData != 0 ? gl_MultiTexCoord1.xy : vec2(0.0);
	vRole = vec2(role.x, role.y < 0.0 ? 1.0 : 0.0);
	vec2 group = vec2(1.0 - role.x, role.x);
	float rank = float(terrainLayerOrder);
	vShares = vec4(role.y == rank ? group : vec2(0.0),
	               role.y <= rank ? group : vec2(0.0));
	vLightView0 = gl_ModelViewMatrix * vec4(hdLightPos0.xyz, 1.0);
	vLightView1 = gl_ModelViewMatrix * vec4(hdLightPos1.xyz, 1.0);
	vLightView2 = gl_ModelViewMatrix * vec4(hdLightPos2.xyz, 1.0);
	vLightView3 = gl_ModelViewMatrix * vec4(hdLightPos3.xyz, 1.0);
	gl_TexCoord[0] = gl_TextureMatrix[0] * gl_MultiTexCoord0;
	// Use the layer's native texture scale; fall back to one tile if a
	// caller leaves the uniform unset. Scene bases are whole tiles.
	float uvScale = terrainUvScale > 0.0 ? terrainUvScale : 128.0;
	// Reduce the origin before interpolation to keep UV precision. An
	// eight-tile scene shift is not a whole repeat at scale 192.
	vec2 phase = mod(sceneBase * 128.0, vec2(uvScale));
	if (materialParams.x > 0.0 || nativeVariation > 0.0)
		gl_TexCoord[0].xy = -(gl_Vertex.xz + phase) / uvScale;
	else
		gl_TexCoord[0].xy += phase / uvScale;
#ifndef NATIVE_GROUND
	if (nativeVariation > 0.0) {
		vec2 tile = floor(gl_Vertex.xz / 128.0);
		vec3 choice = texture2DLod(groundNormals, (tile + 8.5) / 256.0, 0.0).rgb;
		gl_TexCoord[0].zw = nativeVariation > 2.0 ? choice.rg : vec2(choice.b, 0.0);
	}
#endif
	gl_FogFragCoord = length(viewPosition.xyz);
	vFogAmount = clamp((gl_Fog.end + viewPosition.z) * gl_Fog.scale, 0.0, 1.0);
	gl_Position = ftransform();
}
