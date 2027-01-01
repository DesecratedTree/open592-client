#version 120
uniform sampler2D scene;
uniform sampler2D halo;
uniform vec2 stepUV;
uniform int stage;
uniform int bloom;
uniform int grade;
uniform int fxaa;
uniform vec3 colorAdjust; // saturation, contrast, brightness gamma
varying vec2 uv;

uniform sampler2D worldDepth;
uniform vec4 aoParams; // projection Z coefficients, focal length in pixels, strength
uniform int aoPairs;

float eyeDepth(float z) {
	return aoParams.y / (2.0 * z - 1.0 + aoParams.x);
}

uniform int dofSamples;
uniform vec4 dofParams; // max blur radius, focus distance, focus range
#include "depth_of_field.glsl"

// Opposing horizon angles cancel on a tilted plane. Only a concave
// neighbourhood darkens the receiver. Ignore distant foreground silhouettes.
float horizon(vec2 at, float centre, float span) {
	if (any(lessThan(at, vec2(0.0))) || any(greaterThanEqual(at, vec2(1.0)))) return 0.0;
	float z = texture2D(worldDepth, at).r;
	if (z >= 1.0) return 0.0;
	float dz = centre - eyeDepth(z);
	return dz * inversesqrt(span * span + dz * dz) * (1.0 - smoothstep(32.0, 96.0, abs(dz)));
}

float occlusion() {
	float z = texture2D(worldDepth, uv).r;
	if (z >= 1.0) return 1.0;
	float centre = eyeDepth(z);
	float pixels = aoParams.z / centre;
	float radius = min(24.0, 56.0 * pixels);
	if (radius < 1.0) return 1.0;
	float sum = 0.0;
	vec2 axis = vec2(1.0, 0.0);
	for (int i = 0; i < 8; i++) {
		if (i >= aoPairs) break;
		float t = (float(i) + 0.5) / float(aoPairs);
		vec2 tap = floor(axis * max(1.0, radius * t * t) + 0.5);
		vec2 offset = tap * stepUV;
		float span = max(0.01, length(tap) / pixels);
		float bend = horizon(uv + offset, centre, span) + horizon(uv - offset, centre, span);
		sum += max(0.0, bend - 0.08);
		axis = mat2(0.362375, 0.932032, -0.932032, 0.362375) * axis;
	}
	float amount = min(0.6, sum / float(aoPairs));
	return 1.0 - aoParams.w * smoothstep(1.0, 4.0, radius) * amount;
}

#include "shadow_depth.glsl"

uniform sampler2D sunDepth;
#include "clouds.glsl"
uniform vec3 cloudEye;
uniform vec3 cloudSun;
uniform vec3 cloudX;
uniform vec3 cloudY;
uniform vec3 cloudZ;
uniform int sunSteps;
uniform vec3 sunScatter;
uniform vec4 cameraRay;
uniform vec4 lightU;
uniform vec4 lightV;
uniform vec4 lightDepth;

uniform vec4 mistProfile;
uniform vec2 mistStrength; // density and transparent water presence

// Integral of a linear density ramp. The mist thins to zero three tiles
// above the ground and maintains constant density below the ground reference.
float mistIntegral(float h) {
	float t = clamp(h, 0.0, 384.0);
	return min(h, 0.0) + t * (1.0 - t / 768.0);
}

float groundMist() {
	float z = texture2D(worldDepth, uv).r;
	if (z >= 1.0 && mistStrength.y == 0.0) return 0.0;
	vec3 ray = vec3(uv * cameraRay.xy + cameraRay.zw, 1.0);
	float start = mistProfile.w;
	float slope = dot(ray, mistProfile.xyz);
	// Transparent water leaves the bed depth, or clear depth beyond the bed.
	// End those descending rays just below the ground reference so the edge
	// of the underwater mesh does not show through the mist.
	float depth = eyeDepth(min(z, 0.999999));
	if (mistStrength.y > 0.0 && slope < 0.0 && start > 0.0)
		depth = min(depth, (start + 64.0) / -slope);
	else if (z >= 1.0) return 0.0;
	float delta = slope * depth;
	float density = abs(delta) < 0.5 ? clamp(1.0 - start / 384.0, 0.0, 1.0)
		: (mistIntegral(start + delta) - mistIntegral(start)) / delta;
	float path = max(0.0, length(ray) * depth - 128.0);
	return 1.0 - exp(-mistStrength.x * max(0.0, density) * path / 1450.0);
}

vec3 scatteredSunlight() {
	float z = texture2D(worldDepth, uv).r;
	vec3 ray = vec3(uv * cameraRay.xy + cameraRay.zw, 1.0);
	float rayLength = length(ray);
	float distanceToSurface = z >= 1.0 ? 4096.0 : min(4096.0, eyeDepth(z) * rayLength);
	ray /= rayLength;
	vec3 origin = vec3(lightU.w, lightV.w, lightDepth.w);
	vec3 slope = vec3(dot(lightU.xyz, ray), dot(lightV.xyz, ray), dot(lightDepth.xyz, ray));
	// Stable interleaved sampling breaks up bands without moving the pattern each frame.
	float jitter = fract(52.982 * fract(dot(gl_FragCoord.xy, vec2(0.06711056, 0.00583715))));
	float stride = distanceToSurface / float(sunSteps);
	float lit = 0.0;
	for (int i = 0; i < 16; i++) {
		if (i >= sunSteps) break;
		vec3 p = origin + slope * ((float(i) + jitter) * stride);
		vec2 edge = abs(2.0 * p.xy - 1.0);
		float fade = 1.0 - smoothstep(0.9, 1.0, max(edge.x, edge.y));
		float blocked = shadowTest(texture2D(sunDepth, p.xy), p.z - 0.00025);
		lit += 1.0 - fade * blocked;
	}
	float facing = max(0.0, -dot(normalize(lightDepth.xyz), ray));
	float phase = 0.55 + 1.45 * pow(facing, 6.0);
	// One midpoint sample attenuates the shaft without re-evaluating clouds at every step.
	if (cloudField.z > 0.0) {
		vec3 worldRay = vec3(dot(cloudX, ray), dot(cloudY, ray), dot(cloudZ, ray));
		lit *= cloudLight(cloudEye + worldRay * (0.5 * distanceToSurface), cloudSun);
	}
	return sunScatter * (lit / float(sunSteps)) * phase * (1.0 - exp(-distanceToSurface * 0.00009));
}

float luma(vec3 c) {
	return dot(c, vec3(0.299, 0.587, 0.114));
}

// Brightness, saturation and contrast follow the upstream output transform:
// HSV saturation and value scaling, then a gamma curve for brightness.
vec3 rgbToHsv(vec3 c) {
	float maximum = max(max(c.r, c.g), c.b);
	float minimum = min(min(c.r, c.g), c.b);
	float delta = maximum - minimum;
	float hue = 0.0;
	if (delta > 0.0) {
		if (maximum == c.r) hue = mod((c.g - c.b) / delta, 6.0);
		else if (maximum == c.g) hue = (c.b - c.r) / delta + 2.0;
		else hue = (c.r - c.g) / delta + 4.0;
	}
	float saturation = maximum > 0.0 ? delta / maximum : 0.0;
	return vec3(hue / 6.0, saturation, maximum);
}

vec3 hsvToRgb(vec3 hsv) {
	float chroma = hsv.z * hsv.y;
	float h = fract(hsv.x) * 6.0;
	float x = chroma * (1.0 - abs(mod(h, 2.0) - 1.0));
	vec3 rgb;
	if (h < 1.0) rgb = vec3(chroma, x, 0.0);
	else if (h < 2.0) rgb = vec3(x, chroma, 0.0);
	else if (h < 3.0) rgb = vec3(0.0, chroma, x);
	else if (h < 4.0) rgb = vec3(0.0, x, chroma);
	else if (h < 5.0) rgb = vec3(x, 0.0, chroma);
	else rgb = vec3(chroma, 0.0, x);
	return rgb + (hsv.z - chroma);
}

vec3 adjustColor(vec3 c) {
	if (colorAdjust.x == 1.0 && colorAdjust.y == 1.0) return c;
	vec3 hsv = rgbToHsv(clamp(c, 0.0, 1.0));
	hsv.y *= colorAdjust.x;
	hsv.z = 0.5 + (hsv.z - 0.5) * colorAdjust.y;
	return clamp(hsvToRgb(hsv), 0.0, 1.0);
}

vec3 correctGamma(vec3 c) {
	if (colorAdjust.z == 1.0) return c;
	return pow(clamp(c, 0.0, 1.0), vec3(colorAdjust.z));
}

// Estimate the edge tangent from diagonal luminance. Keep samples inside
// the local contrast range to avoid dark lines around small details.
vec3 smoothEdge(vec3 centre) {
	vec2 d = stepUV;
	float a = luma(texture2D(scene, uv - d).rgb);
	float b = luma(texture2D(scene, uv + vec2(d.x, -d.y)).rgb);
	float c = luma(texture2D(scene, uv + vec2(-d.x, d.y)).rgb);
	float e = luma(texture2D(scene, uv + d).rgb);
	float lo = min(luma(centre), min(min(a,b), min(c,e)));
	float hi = max(luma(centre), max(max(a,b), max(c,e)));
	if (hi - lo < max(0.03125, hi * 0.125)) return centre;
	vec2 dir = vec2(c + e - a - b, a + c - b - e);
	float noise = max((a+b+c+e) / 32.0, 0.0078125);
	dir = clamp(dir / (min(abs(dir.x), abs(dir.y)) + noise), -6.0, 6.0) * d;
	vec3 inner = 0.5 * (texture2D(scene, uv - dir / 6.0).rgb + texture2D(scene, uv + dir / 6.0).rgb);
	vec3 outer = inner * 0.5 + 0.25 * (texture2D(scene, uv - dir * 0.5).rgb + texture2D(scene, uv + dir * 0.5).rgb);
	float value = luma(outer);
	return value < lo || value > hi ? inner : outer;
}

vec3 highlight(vec2 p) {
	vec3 c = texture2D(scene, p).rgb;
	return c * smoothstep(0.68, 0.96, luma(c));
}

uniform int colorMode;
uniform float intensity;

// Factor the LMS projection error into a dot product and two correction
// coefficients per mode. This avoids inverting a matrix per fragment.
vec3 compensate(vec3 rgb) {
	if (colorMode == 0) return rgb;
	vec3 axis = vec3(10.965764, -10.965693, 0.0000148313);
	vec2 gain = vec2(0.04641258, 0.05629582);
	if (colorMode == 2) {
		axis = vec3(-5.419351, 5.419371, 0.00000396);
		gain = vec2(-0.03733376, -0.09547470);
	} else if (colorMode == 3) {
		axis = vec3(4.341479, -4.341537, -0.00000644);
		gain = vec2(-0.03190996, 0.77521615);
	}
	return rgb + vec3(0.0, gain * (intensity * dot(axis, rgb)));
}

void main() {
	if (stage == 1) {
		vec2 d = stepUV * 0.25;
		vec2 r = vec2(d.x, -d.y);
		gl_FragColor = vec4((highlight(uv-d) + highlight(uv+d) + highlight(uv-r) + highlight(uv+r)) * 0.25, 1.0);
		return;
	}
	if (stage == 2) {
		vec2 p = stepUV * 1.384615;
		vec2 q = stepUV * 3.230769;
		vec3 blur = texture2D(scene, uv).rgb * 0.227027;
		blur += (texture2D(scene, uv+p).rgb + texture2D(scene, uv-p).rgb) * 0.316216;
		blur += (texture2D(scene, uv+q).rgb + texture2D(scene, uv-q).rgb) * 0.070270;
		gl_FragColor = vec4(blur, 1.0);
		return;
	}
	vec4 raw = texture2D(scene, uv);
	vec3 c = raw.rgb;
	if (fxaa != 0) c = smoothEdge(c);
	if (dofSamples > 0) c = depthOfField(c);
	if (aoPairs > 0) c *= occlusion();
	if (mistStrength.x > 0.0) c = mix(c, gl_Fog.color.rgb, groundMist());
	if (sunSteps > 0) c += (1.0 - c) * min(scatteredSunlight(), vec3(0.65));
	if (bloom != 0) c += texture2D(halo, uv).rgb * 0.25 * (1.0 - c);
	if (grade != 0) {
		c = mix(vec3(luma(c)), c, 1.09);
		c += 0.18 * c * (1.0 - c) * (2.0 * c - 1.0);
	}
	c = adjustColor(c);
	gl_FragColor = vec4(correctGamma(compensate(c)), raw.a);
}
