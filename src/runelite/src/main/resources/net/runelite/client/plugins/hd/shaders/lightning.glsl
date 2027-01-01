// Shared by the sky, terrain, water and mirror passes. Zero glow means no strike.
uniform vec3 lightningGlow;
uniform vec4 lightningStrike; // flash, horizontal bolt direction x/z, signature

float lightningHash(float value) {
	return fract(sin(value * 12.9898 + lightningStrike.w * 78.233) * 43758.5453);
}

// Jagged bolt in the sky at the strike azimuth. Uses sky elevation and
// horizontal bearing so the bolt stays fixed under camera rotation.
float lightningBolt(vec3 ray) {
	float flash = lightningStrike.x;
	if (flash <= 0.0) {
		return 0.0;
	}
	vec2 heading = ray.xz;
	float length2 = dot(heading, heading);
	if (length2 <= 0.000001) {
		return 0.0;
	}
	heading *= inversesqrt(length2);
	vec2 strike = normalize(lightningStrike.yz + vec2(0.0001, 0.0001));
	float front = dot(heading, strike);
	if (front <= 0.0) {
		return 0.0;
	}
	float side = dot(heading, vec2(-strike.y, strike.x));
	float azimuth = atan(side, front);
	float elevation = clamp((0.34 - ray.y) / 1.34, 0.0, 1.0);
	if (elevation < 0.06 || elevation > 0.68) {
		return 0.0;
	}
	float steps = 7.0;
	float position = elevation * steps;
	float cell = floor(position);
	float across = fract(position);
	float a = lightningHash(cell) - 0.5;
	float b = lightningHash(cell + 1.0) - 0.5;
	float centre = mix(a, b, across) * (0.04 + 0.10 * elevation);
	float width = 0.0025 + 0.0055 * elevation;
	float line = 1.0 - smoothstep(width, width * 2.2, abs(azimuth - centre));
	float halo = 1.0 - smoothstep(width * 2.0, width * 8.0, abs(azimuth - centre));
	float ends = smoothstep(0.06, 0.14, elevation) * (1.0 - smoothstep(0.58, 0.68, elevation));
	return (line + halo * 0.16) * ends * flash;
}

vec3 applyLightning(vec3 sky, vec3 ray) {
	if (lightningStrike.x <= 0.0) {
		return sky;
	}
	float wash = 0.12 + 0.30 * max(0.0, 0.34 - ray.y);
	return sky + lightningGlow * (wash + lightningBolt(ray) * 2.6);
}
