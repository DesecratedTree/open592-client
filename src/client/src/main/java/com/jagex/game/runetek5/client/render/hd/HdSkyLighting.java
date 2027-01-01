package com.jagex.game.runetek5.client.render.hd;

/** Direction, horizon and linear light colours shared by outdoor HD passes. */
enum HdSkyLighting {
	SUNSET(3, 0xE59571, 1f, 0.21f, 0.24f, 1.20f, 0.65f, 0.33f, 0.94f, 0.76f, 0.80f),
	MOONLIGHT(4, 0x344B70, 1f, 0.38f, -0.27f, 0.26f, 0.40f, 0.66f, 0.41f, 0.53f, 0.76f);

	final int mode, horizon;
	final float x, y, z, red, green, blue, ambientR, ambientG, ambientB;

	HdSkyLighting(int mode, int horizon, float x, float y, float z, float red, float green, float blue,
			float ambientR, float ambientG, float ambientB) {
		this.mode = mode;
		this.horizon = horizon;
		float length = (float) Math.sqrt(x * x + y * y + z * z);
		this.x = x / length;
		this.y = y / length;
		this.z = z / length;
		this.red = red;
		this.green = green;
		this.blue = blue;
		this.ambientR = ambientR;
		this.ambientG = ambientG;
		this.ambientB = ambientB;
	}

	static HdSkyLighting select(HdSettings.Sky sky, HdEnvironment.Kind kind, boolean customBackground) {
		if (!HdSky.eligible(sky, kind, customBackground)) return null;
		switch (sky) {
		case SUNSET: return SUNSET;
		case MOONLIGHT: return MOONLIGHT;
		default: return null;
		}
	}

	int fog(int override) {
		return override == HdSettings.NATIVE_FOG ? horizon : override;
	}
}
