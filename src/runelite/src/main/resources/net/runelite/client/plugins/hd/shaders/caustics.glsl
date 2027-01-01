uniform float causticStrength;
uniform sampler2D shadowMap;
uniform int shadowEnabled;
uniform vec3 shadowRight;
uniform vec3 shadowUp;
uniform vec3 shadowCentre;
uniform float shadowExtentX;
uniform float shadowExtentY;
uniform float shadowDepthRange;
uniform float shadowDepthBias;
uniform float shadowStrength;
#include "shadow_filter.glsl"

// Distort the cell boundaries with the surface waves. The two nearest
// moving sites focus light along the line where their distances meet.
float causticRidge(vec2 tile, float footprint) {
	vec2 p = tile * 1.75 + 0.32 * swell(tile * 1.5 + flowA.xw);
	vec2 cell = floor(p);
	vec2 f = fract(p);
	vec2 nearest = vec2(9.0);
	for (int y = -1; y <= 1; y++) {
		for (int x = -1; x <= 1; x++) {
			vec2 offset = vec2(float(x), float(y));
			vec2 seed = randomSlope(cell + offset);
			vec2 motion = vec2(dot(seed, flowB.xz), dot(seed, flowA.yw));
			vec2 delta = offset + 0.5 + 0.28 * motion - f;
			float d = dot(delta, delta);
			nearest = vec2(min(nearest.x, d), min(nearest.y, max(nearest.x, d)));
		}
	}
	float gap = sqrt(nearest.y) - sqrt(nearest.x);
	return 1.0 - smoothstep(0.0, 0.14 + footprint, gap);
}

vec3 illuminateBed(vec3 bedColour, vec2 bent, float bottomDepth, vec3 sunlight, float footprint) {
	if (footprint >= 0.11 || fog <= 0.0) return bedColour;
	// Reconstruct the actual refracted sample, including viewport offsets.
	vec2 pixel = waterRect.xy + bent * waterRect.zw;
	vec2 ndc = (pixel - waterViewport.xy) / waterViewport.zw * 2.0 - 1.0;
	vec4 bedEye = gl_ProjectionMatrixInverse * vec4(ndc, bottomDepth * 2.0 - 1.0, 1.0);
	if (abs(bedEye.w) < 1e-6) return bedColour;
	vec3 delta = (bedEye.xyz / bedEye.w - eyePos) * gl_NormalMatrix;
	// Native Y increases downwards. Ignore banks and deep, opaque water.
	float depthFade = smoothstep(2.0, 32.0, delta.y) * (1.0 - smoothstep(96.0, 320.0, delta.y));
	if (depthFade <= 0.0) return bedColour;

	// Trace the refracted sunlight back to the surface (air/water ratio 0.75).
	vec3 lightRay = refract(sunDir, vec3(0.0, -1.0, 0.0), 0.75);
	vec2 tile = surface + (delta.xz - lightRay.xz * delta.y / max(lightRay.y, 0.01)) / 128.0;
	float ridge = causticRidge(tile, footprint);
	if (ridge <= 0.0) return bedColour;
	float energy = causticStrength * depthFade * fog * max(sunDir.y, 0.0)
		* (1.0 - smoothstep(0.025, 0.11, footprint)) * shadowVisibility(waterPosition + delta);
	return bedColour * (1.0 + vec3(1.4, 1.9, 2.0) * sunlight * (ridge * energy));
}
