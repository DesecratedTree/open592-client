package com.jagex.game.runetek5.client.render.hd;

/**
 * OSRS 117HD light emitters for the standard elemental spell graphics.
 *
 * <p>Values come from RLHD {@code scene/lights.json}: radius is in scene
 * units, colour is straight RGB and strength keeps the upstream scale. The
 * port's shader expects intensities near 1.0 at default strength, so
 * {@link #STRENGTH_SCALE} converts the upstream value at the emit boundary.
 * Offsets are {@code [right, up, forward]} in scene units.</p>
 */
final class HdSpellEmitters {

	static final float STRENGTH_SCALE = 0.1F;

	static final class Emitter {
		final int right, up, forward, colour, radius;
		final float strength;

		Emitter(int right, int up, int forward, int colour, int radius, float strength) {
			this.right = right;
			this.up = up;
			this.forward = forward;
			this.colour = colour;
			this.radius = radius;
			this.strength = strength;
		}
	}

	private static final Emitter[] NONE = new Emitter[0];

	// FIRE_STRIKE_TO_BLAST_CAST and FIRE_STRIKE_TO_BLAST_CAST_2.
	private static final Emitter FIRE_CAST = emit(0, 125, 50, 0xff0000, 225, 6.0F);
	private static final Emitter FIRE_CAST_2 = emit(0, 60, 50, 0xfc6e03, 110, 4.0F);
	private static final Emitter FIRE_STRIKE = emit(0, 0, 0, 0xff0000, 250, 4.2F);
	private static final Emitter FIRE_BOLT = emit(0, 0, 0, 0xff0000, 265, 7.0F);
	private static final Emitter FIRE_BOLT_2 = emit(0, -25, -25, 0xfc9403, 200, 6.0F);
	private static final Emitter FIRE_BOLT_IMPACT = emit(0, 100, 0, 0xff4600, 280, 7.0F);
	private static final Emitter FIRE_BLAST = emit(0, 0, 0, 0xff0000, 275, 8.8F);
	private static final Emitter FIRE_BLAST_2 = emit(0, -25, -25, 0xfc9403, 200, 6.0F);
	private static final Emitter FIRE_BLAST_IMPACT = emit(0, 100, 0, 0xff4600, 325, 8.8F);
	private static final Emitter FIRE_WAVE = emit(0, 0, 0, 0xff0000, 300, 10.0F);
	private static final Emitter FIRE_WAVE_2 = emit(0, -25, -50, 0xfc9403, 250, 8.0F);
	private static final Emitter FIRE_SURGE = emit(0, 0, 0, 0xff0000, 400, 13.8F);
	private static final Emitter FIRE_SURGE_2 = emit(0, 0, -25, 0xfc9403, 235, 8.0F);
	private static final Emitter FIRE_WAVE_SURGE_IMPACT = emit(0, 100, 0, 0xff4600, 425, 13.8F);

	// WATER_STRIKE_TO_BLAST_CAST, travel and impact entries.
	private static final Emitter WATER_CAST = emit(0, 125, 50, 0x008cff, 225, 8.0F);
	private static final Emitter WATER_STRIKE = emit(0, 0, 0, 0x008cff, 225, 7.5F);
	private static final Emitter WATER_BOLT = emit(0, 0, 0, 0x008cff, 250, 6.3F);
	private static final Emitter WATER_BOLT_IMPACT = emit(0, 100, 0, 0x0000ff, 280, 7.0F);
	private static final Emitter WATER_BLAST = emit(0, 0, 0, 0x008cff, 275, 8.8F);
	private static final Emitter WATER_BLAST_IMPACT = emit(0, 100, 0, 0x008cff, 300, 6.9F);
	private static final Emitter WATER_WAVE = emit(0, 0, 0, 0x008cff, 300, 10.0F);
	private static final Emitter WATER_SURGE = emit(0, 0, 0, 0x008cff, 400, 13.8F);
	private static final Emitter WATER_WAVE_SURGE_IMPACT = emit(0, 100, 0, 0x008cff, 400, 13.8F);

	// EARTH_STRIKE_TO_BLAST_CAST, wave/surge casts, travel and impact entries.
	private static final Emitter EARTH_CAST = emit(0, 125, 50, 0x00ff00, 225, 7.0F);
	private static final Emitter EARTH_WAVE_CAST = emit(0, 175, 50, 0x00ff00, 275, 10.0F);
	private static final Emitter EARTH_SURGE_CAST_LEFT = emit(80, 175, 50, 0x00ff00, 225, 13.8F);
	private static final Emitter EARTH_SURGE_CAST_RIGHT = emit(-80, 175, 50, 0x00ff00, 225, 13.8F);
	private static final Emitter EARTH_SURGE_CAST_MIDDLE = emit(0, 175, 100, 0x00ff00, 275, 13.8F);
	private static final Emitter EARTH_STRIKE = emit(0, 0, 0, 0x00ff00, 250, 3.6F);
	private static final Emitter EARTH_BOLT = emit(0, 0, 0, 0x00ff00, 250, 5.6F);
	private static final Emitter EARTH_BOLT_IMPACT = emit(0, 100, 0, 0x00ff00, 280, 7.0F);
	private static final Emitter EARTH_BLAST = emit(0, 0, 0, 0x00ff00, 275, 6.9F);
	private static final Emitter EARTH_BLAST_IMPACT = emit(0, 100, 0, 0x00ff00, 300, 6.9F);
	private static final Emitter EARTH_WAVE = emit(0, 0, 0, 0x00ff00, 300, 8.8F);
	private static final Emitter EARTH_SURGE = emit(0, 0, 0, 0x00ff00, 400, 12.5F);
	private static final Emitter EARTH_WAVE_SURGE_IMPACT = emit(0, 100, 0, 0x00ff00, 400, 12.5F);

	private static final Emitter[] FIRE_CAST_EMITTERS = {FIRE_CAST, FIRE_CAST_2};
	private static final Emitter[] FIRE_BOLT_EMITTERS = {FIRE_BOLT, FIRE_BOLT_2};
	private static final Emitter[] FIRE_BLAST_EMITTERS = {FIRE_BLAST, FIRE_BLAST_2};
	private static final Emitter[] FIRE_WAVE_EMITTERS = {FIRE_WAVE, FIRE_WAVE_2};
	private static final Emitter[] FIRE_SURGE_EMITTERS = {FIRE_SURGE, FIRE_SURGE_2};
	private static final Emitter[] WATER_CAST_EMITTERS = {WATER_CAST};
	private static final Emitter[] WATER_BOLT_IMPACT_EMITTERS = {WATER_BOLT_IMPACT};
	private static final Emitter[] WATER_BLAST_IMPACT_EMITTERS = {WATER_BLAST_IMPACT};
	private static final Emitter[] WATER_WAVE_SURGE_IMPACT_EMITTERS = {WATER_WAVE_SURGE_IMPACT};
	private static final Emitter[] EARTH_CAST_EMITTERS = {EARTH_CAST};
	private static final Emitter[] EARTH_WAVE_CAST_EMITTERS = {EARTH_WAVE_CAST};
	private static final Emitter[] EARTH_SURGE_CAST_EMITTERS = {EARTH_SURGE_CAST_LEFT, EARTH_SURGE_CAST_RIGHT,
			EARTH_SURGE_CAST_MIDDLE};
	private static final Emitter[] EARTH_BOLT_IMPACT_EMITTERS = {EARTH_BOLT_IMPACT};
	private static final Emitter[] EARTH_BLAST_IMPACT_EMITTERS = {EARTH_BLAST_IMPACT};
	private static final Emitter[] EARTH_WAVE_SURGE_IMPACT_EMITTERS = {EARTH_WAVE_SURGE_IMPACT};

	// Additional local profiles use the same strength units as the elemental lights.
	private static final Emitter[] AIR_CAST = {emit(0, 80, 0, 0xbedfff, 220, 6)};
	private static final Emitter[] AIR_TRAVEL = {emit(0, 0, 0, 0xb2eaff, 275, 8)};
	private static final Emitter[] AIR_IMPACT = {emit(0, 64, 0, 0xd1edff, 300, 9)};
	private static final Emitter[] ROOTS = {emit(0, 35, 0, 0x98ef76, 240, 7)};
	private static final Emitter[] STORM = {emit(0, 60, 0, 0xc7c2ff, 320, 10)};

	private HdSpellEmitters() {
	}

	private static Emitter emit(int right, int up, int forward, int colour, int radius, float strength) {
		return new Emitter(right, up, forward, colour, radius, strength);
	}

	/** Projectile (travel) emitters for a 592 ModernSpellScript projectile graphic. */
	static Emitter[] projectile(int id) {
		switch (id) {
		case 100: return new Emitter[] {FIRE_STRIKE};
		case 127: return FIRE_BOLT_EMITTERS;
		case 130: return FIRE_BLAST_EMITTERS;
		case 156: return FIRE_WAVE_EMITTERS;
		case 1465: return FIRE_SURGE_EMITTERS;
		case 91: case 118: case 133: case 159: case 1456: return AIR_TRAVEL;
		case 178: return ROOTS;
		case 1019: return STORM;
		case 94: return new Emitter[] {WATER_STRIKE};
		case 121: return new Emitter[] {WATER_BOLT};
		case 136: return new Emitter[] {WATER_BLAST};
		case 162: return new Emitter[] {WATER_WAVE};
		case 1459: return new Emitter[] {WATER_SURGE};
		case 97: return new Emitter[] {EARTH_STRIKE};
		case 124: return new Emitter[] {EARTH_BOLT};
		case 139: return new Emitter[] {EARTH_BLAST};
		case 165: return new Emitter[] {EARTH_WAVE};
		case 1462: return new Emitter[] {EARTH_SURGE};
		default: return NONE;
		}
	}

	/** Graphics-object (cast and impact) emitters for a 592 spell graphic ID. */
	static Emitter[] graphic(int id) {
		switch (id) {
		case 90: case 117: case 132: case 158: case 1455: return AIR_CAST;
		case 92: case 119: case 134: case 160: case 1457: return AIR_IMPACT;
		case 177: case 179: case 180: case 181: case 77: return ROOTS;
		case 457: case 1019: case 76: return STORM;
		case 99: case 126: case 129: case 155: case 1464: return FIRE_CAST_EMITTERS;
		case 101: return NONE;
		case 128: return new Emitter[] {FIRE_BOLT_IMPACT};
		case 131: return new Emitter[] {FIRE_BLAST_IMPACT};
		case 78: case 157: case 1466: return new Emitter[] {FIRE_WAVE_SURGE_IMPACT};
		case 93: case 120: case 135: case 161: case 1458: return WATER_CAST_EMITTERS;
		case 95: return NONE;
		case 122: return WATER_BOLT_IMPACT_EMITTERS;
		case 137: return WATER_BLAST_IMPACT_EMITTERS;
		case 163: case 1460: return WATER_WAVE_SURGE_IMPACT_EMITTERS;
		case 96: case 123: case 138: return EARTH_CAST_EMITTERS;
		case 98: return NONE;
		case 164: return EARTH_WAVE_CAST_EMITTERS;
		case 1461: return EARTH_SURGE_CAST_EMITTERS;
		case 125: return EARTH_BOLT_IMPACT_EMITTERS;
		case 140: return EARTH_BLAST_IMPACT_EMITTERS;
		case 166: case 1463: return EARTH_WAVE_SURGE_IMPACT_EMITTERS;
		default: return NONE;
		}
	}
}
