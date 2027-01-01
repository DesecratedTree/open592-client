uniform samplerCube skyCube;
uniform sampler2D mirrorColour;
uniform vec2 mirrorHeight;
varying vec3 waterPosition;
uniform int hdLightCount;
uniform vec4 hdLightPos0;
uniform vec3 hdLightColour0;
uniform vec4 hdLightPos1;
uniform vec3 hdLightColour1;
uniform vec4 hdLightPos2;
uniform vec3 hdLightColour2;
uniform vec4 hdLightPos3;
uniform vec3 hdLightColour3;
#include "point_light.glsl"
#include "light_grid.glsl"

vec3 waterLight(vec4 light, vec3 colour, vec3 n, vec3 ray) {
	vec3 delta = light.xyz - waterPosition;
	float d2 = dot(delta, delta);
	if (d2 >= light.w * light.w) return vec3(0.0);
	vec3 dir = delta * inversesqrt(max(d2, 0.0001));
	float diffuse = max(dot(n, dir), 0.0);
	float highlight = pow(max(dot(ray, dir), 0.0), 48.0);
	return colour * hdAttenuation(d2, light.w) * diffuse * (0.35 + highlight);
}
uniform sampler2D sceneColour;
uniform sampler2D sceneDepth;
uniform vec4 waterRect;
uniform vec4 waterViewport;
varying vec3 eyePos;
uniform int hasSky;
varying vec4 flowA;
varying vec4 flowB;
uniform vec3 flatTint;
uniform vec3 sunDir;
uniform vec3 sunColor;
uniform vec3 ambientColor;
varying vec3 waterView;
varying vec2 surface;
varying vec4 tint;
varying float depth;
varying float fog;

// Interpolate random slopes on a skewed triangular lattice. Rotating the
// shorter swells keeps the reflection from tracing a regular crosshatch.
vec2 randomSlope(vec2 cell) {
	vec3 p = fract(cell.xyx * vec3(0.1031, 0.11369, 0.13787));
	p += dot(p, p.yzx + 19.19);
	return fract((p.xx + p.yz) * p.zy) * 2.0 - 1.0;
}

vec2 swell(vec2 p) {
	vec2 cell = floor(p + (p.x + p.y) * 0.3660254);
	vec2 a = p - cell + (cell.x + cell.y) * 0.2113249;
	vec2 axis = a.x > a.y ? vec2(1, 0) : vec2(0, 1);
	vec2 b = a - axis + 0.2113249;
	vec2 c = a - 0.5773503;
	vec3 w = max(vec3(0.5) - vec3(dot(a,a), dot(b,b), dot(c,c)), 0.0);
	w *= w;
	return (randomSlope(cell) * w.x + randomSlope(cell + axis) * w.y
		+ randomSlope(cell + 1.0) * w.z) / (w.x + w.y + w.z);
}

bool insideScene(vec2 uv) {
	vec2 edge = min(uv, 1.0 - uv) * waterRect.zw;
	return min(edge.x, edge.y) >= 0.5;
}

// Compare in eye units so a distant wall behind a ray is not a hit.
vec3 reflectScene(vec3 sky, vec3 direction) {
	float distanceAlong = 32.0;
	for (int i = 0; i < 12; i++) {
		vec3 samplePos = eyePos + direction * distanceAlong;
		vec4 clip = gl_ProjectionMatrix * vec4(samplePos, 1.0);
		if (clip.w <= 0.0) break;
		vec2 ndc = clip.xy / clip.w;
		vec2 pixel = waterViewport.xy + (ndc * 0.5 + 0.5) * waterViewport.zw;
		vec2 uv = (pixel - waterRect.xy) / waterRect.zw;
		if (!insideScene(uv)) break;
		float z = texture2D(sceneDepth, uv).r;
		vec4 hit = gl_ProjectionMatrixInverse * vec4(ndc, z * 2.0 - 1.0, 1.0);
		float gap = hit.z / hit.w - samplePos.z;
		if (z < 1.0 && gap >= 0.0) {
			float confidence = 1.0 - smoothstep(8.0, 32.0 + 0.25 * distanceAlong, gap);
			vec2 edge = min(uv, 1.0 - uv);
			confidence *= smoothstep(0.0, 0.06, min(edge.x, edge.y));
			return mix(sky, texture2D(sceneColour, uv).rgb, confidence * 0.8);
		}
		distanceAlong *= 1.42;
	}
	return sky;
}

#include "atmosphere.glsl"

#include "shelter.glsl"
uniform vec2 rainRipples;

// Stagger overlapping grids to avoid aligned impacts. Rings stay inside
// their cells and fade before each new impact.
vec3 rainRing(vec2 p, float time) {
	vec2 cell = floor(p);
	float cycle = time + cloudHash(cell);
	float age = fract(cycle);
	// Pick a new centre and size on each impact. Wrap with the 100-cycle frame clock.
	vec2 key = cell + mod(floor(cycle), 100.0) * vec2(3.0, 7.0);
	float seed = cloudHash(key + 4.0);
	if (seed > rainRipples.x) return vec3(0.0);
	vec2 centre = vec2(0.5) + 0.46 * (vec2(cloudHash(key + 13.0), cloudHash(key + 19.0)) - 0.5);
	vec2 delta = fract(p) - centre;
	float radius = length(delta);
	float size = 0.14 + 0.09 * cloudHash(key + 23.0);
	float wave = (radius - 0.014 - age * size) / 0.026;
	float ring = max(0.0, 1.0 - wave * wave) * (1.0 - age) * smoothstep(0.0, 0.08, age);
	return vec3(delta / max(radius, 0.001) * wave * ring, ring);
}

void main() {
	float footprint = max(length(dFdx(surface)), length(dFdy(surface)));
	// A slower, wider flow field bends all three wave bands. Different
	// directions and periods prevent the crests from locking to one grid.
	vec2 flow = swell(surface / 15.0 + flowB.yw);
	vec2 anchor = surface + flow * 0.38;
	vec2 broad = swell(anchor.yx * 0.77 - flowA.xz);
	mat2 rotate = mat2(0.8, 0.6, -0.6, 0.8);
	vec2 mid = swell(rotate * anchor * vec2(1.75, 3.4) + broad * 0.38 + flowA.yw * 1.8);
	vec2 ripple = broad * 0.078 + mid * (0.064 * (1.0 - smoothstep(0.09, 0.32, footprint)));
	if (footprint < 0.14) {
		vec2 fine = swell(anchor * vec2(8.1, 5.7) + mid * 0.55 + rotate * flowB.xz * 3.7);
		ripple += fine * (0.043 * (1.0 - smoothstep(0.035, 0.14, footprint)));
	}
	float rainGlint = 0.0;
	if (rainRipples.x > 0.0 && footprint < 0.08 && !sheltered(waterPosition)) {
		vec3 rings = rainRing(surface * 1.25, rainRipples.y)
			+ rainRing(rotate * surface * 1.75 + 0.5, rainRipples.y + 0.37);
		float strength = (0.55 + 0.45 * rainRipples.x) * (1.0 - smoothstep(0.016, 0.065, footprint));
		ripple += rings.xy * strength * 0.27;
		rainGlint = rings.z * strength * 0.25;
	}
	ripple *= 1.0 - smoothstep(0.35, 1.25, footprint);
	vec3 n = normalize(vec3(ripple.x, -1.0, ripple.y));
	vec3 view = normalize(waterView);
	vec3 ray = reflect(-view, n);
	float edge = 1.0 - clamp(abs(dot(view, n)), 0.0, 1.0);
	float fresnel = mix(0.12, 1.0, edge * edge);
	vec3 sky = mix(gl_Fog.color.rgb, vec3(0.29, 0.53, 0.79), clamp(-ray.y, 0.0, 1.0));
	if (skyHorizon.w > 0.5) {
		// Distant sky detail integrates across more wavelets than nearby scenery.
		vec3 skyNormal = normalize(vec3(ripple.x * 0.32, -1.0, ripple.y * 0.32));
		sky = atmosphere(reflect(-view, skyNormal), waterPosition);
	}
	else if (hasSky != 0) sky = textureCube(skyCube, ray).rgb;
	bool resolved = waterRect.z > 0.0 && flatTint.r == 0.0;
	if (waterRect.z > 0.0) {
		// Use screen-space hits only behind gaps in the planar view.
		if (resolved) sky = reflectScene(sky, gl_NormalMatrix * ray);
		vec2 separation = abs(vec2(waterPosition.y) - mirrorHeight);
		if (min(separation.x, separation.y) < 1.0) {
			vec2 uv = (gl_FragCoord.xy - waterViewport.xy) / waterViewport.zw;
			uv += (gl_NormalMatrix * vec3(ripple.x, 0.0, ripple.y)).xy * 0.045;
			if (insideScene(uv)) {
				// Clamp to the inner texel centres before addressing the atlas.
				uv.x = (clamp(uv.x, 0.5 / 384.0, 1.0 - 0.5 / 384.0)
				        + (separation.y < separation.x ? 1.0 : 0.0)) * 0.5;
				vec4 mirrored = texture2D(mirrorColour, uv);
				// Linear filtering against transparent black premultiplies RGB.
				sky = sky * (1.0 - mirrored.a * 0.72) + mirrored.rgb * 0.72;
			}
		}
	}
	float glint = pow(max(dot(ray, -sunDir), 0.0), 96.0);
	bool flatSurface = flatTint.r > 0.0;
	float coverage = smoothstep(0.0, 24.0, depth);
	float deep = smoothstep(4.0, 160.0, depth);
	float foam = (1.0 - smoothstep(0.0, 18.0, depth)) * smoothstep(0.1, 1.5, broad.x + mid.y);
	vec3 body = mix(tint.rgb, tint.rgb * vec3(0.35, 0.64, 0.82), deep);
	if (flatSurface) {
		foam = 0.0;
		body = tint.rgb * flatTint;
	}
	vec3 directSun = sunColor * cloudLight(waterPosition, sunDir);
	vec3 light = ambientColor + directSun * max(sunDir.y, 0.0);
	// Light the procedural slopes from the sun direction so crests stay
	// visible from overhead views that have no sky cube to distort.
	vec2 sunFlat = normalize(sunDir.xz + vec2(1e-4));
	float crest = flatSurface ? 0.0 : dot(ripple, sunFlat);
	vec3 crestLight = vec3(1.0) + crest * vec3(1.4, 1.3, 1.05);
	vec3 colour = mix(body * light * crestLight, sky * (1.0 + crest * 1.2), fresnel) + directSun * glint;
	if (gridOrigin.z > 0.0) {
		vec2 tile = waterPosition.xz / 128.0 - gridOrigin.xy;
		if (all(greaterThanEqual(tile, vec2(0.0))) && all(lessThan(tile, vec2(40.0)))) {
			vec2 first = floor((tile - 1.0) / 8.0);
			vec2 blend = smoothstep(vec2(-1.0), vec2(1.0), tile - (first + 1.0) * 8.0);
			for (int j = 0; j < 4; j++) {
				float row, weight;
				vec4 mask = gridVisibility(tile, first, blend, j, row, weight);
				if (weight <= 0.0) continue;
				for (int i = 0; i < 4; i++) {
					if (mask[i] <= 0.0) continue;
					vec3 rgb;
					vec4 source = gridLight(row, i, rgb);
					colour += weight * waterLight(source, rgb, n, ray);
				}
			}
		}
	} else {
		if (hdLightCount > 0) colour += waterLight(hdLightPos0, hdLightColour0, n, ray);
		if (hdLightCount > 1) colour += waterLight(hdLightPos1, hdLightColour1, n, ray);
		if (hdLightCount > 2) colour += waterLight(hdLightPos2, hdLightColour2, n, ray);
		if (hdLightCount > 3) colour += waterLight(hdLightPos3, hdLightColour3, n, ray);
	}
	colour = mix(colour, vec3(0.87, 0.95, 0.98), min(1.0, foam * 0.6 + rainGlint));
	float alpha = tint.a * coverage * clamp(0.32 + 0.38 * deep + fresnel * 0.30 + foam * 0.25, 0.0, 1.0);
	if (flatSurface) alpha = tint.a;
	// Darken every water path, including flat water, foam and fog mix.
	colour = mix(gl_Fog.color.rgb, colour, fog) * 0.85;
	if (resolved && coverage > 0.0) {
		vec2 uv = (gl_FragCoord.xy - waterRect.xy) / waterRect.zw;
		vec2 offset = (gl_NormalMatrix * vec3(ripple.x, 0.0, ripple.y)).xy;
		// The tile depth can be large even where a submerged ramp reaches
		// the surface. Fade displacement over the last 32 local units.
		float bed = texture2D(sceneDepth, uv).r;
		vec2 ndc = (gl_FragCoord.xy - waterViewport.xy) / waterViewport.zw * 2.0 - 1.0;
		vec4 floorEye = gl_ProjectionMatrixInverse * vec4(ndc, bed * 2.0 - 1.0, 1.0);
		float travel = bed < 1.0 && abs(floorEye.w) > 1e-6 ? eyePos.z - floorEye.z / floorEye.w : 0.0;
		offset *= smoothstep(0.0, 32.0, travel);
		vec2 bent = uv + offset * min(40.0, max(depth, 0.0)) / waterRect.zw;
		// Reject offsets crossing the bank or a foreground object. Keep
		// coverage separate so transparent shoreline pixels stay transparent.
		float bottomDepth = insideScene(bent) ? texture2D(sceneDepth, bent).r : 1.0;
		if (bottomDepth < 1.0 && bottomDepth > gl_FragCoord.z) {
			float opacity = alpha / max(coverage * tint.a, 0.0001);
			colour = mix(texture2D(sceneColour, bent).rgb, colour, opacity);
			alpha = coverage * tint.a;
		}
	}
	gl_FragColor = vec4(colour, alpha);
}
