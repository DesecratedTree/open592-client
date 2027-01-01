package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.deob.Class65;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;

/** Ground-relative height along an eye ray. Native world Y increases downwards. */
final class HdGroundMist {
	private final int profile, strength;
	private float yX, yY, yZ, altitude;
	private int amount;
	boolean transparentWater;
	int frames;

	HdGroundMist(HdProgram program) {
		profile = program.uniform("mistProfile");
		strength = program.uniform("mistStrength");
	}

	boolean ready() {
		return amount > 0;
	}

	void reset() {
		amount = 0;
		transparentWater = false;
	}

	static float cameraCoordinate(float[] view, int column) {
		return -(view[column] * view[12] + view[column + 1] * view[13] + view[column + 2] * view[14]);
	}

	void prepare(float[] view, HdEnvironment environment, int density) {
		Class65[] planes = Class16_Sub1_Sub6.aClass65Array4;
		int plane = environment.getPlane();
		if (planes == null || plane < 0 || plane >= planes.length || planes[plane] == null
				|| environment.getKind() != HdEnvironment.Kind.OUTDOOR) return;
		int ground = planes[plane].a((int) cameraCoordinate(view, 0), (int) cameraCoordinate(view, 8));
		setProfile(view, ground, density);
	}

	void setProfile(float[] view, int ground, int density) {
		altitude = ground - cameraCoordinate(view, 4);
		yX = -view[4];
		yY = -view[5];
		yZ = -view[6];
		amount = density;
	}

	void bind(HdProgram program, boolean hasDepth) {
		boolean active = hasDepth && ready();
		program.uniform2f(strength, active ? amount * 0.01f : 0, transparentWater ? 1 : 0);
		if (active) {
			program.uniform4f(profile, yX, yY, yZ, altitude);
			frames++;
		}
	}
}
