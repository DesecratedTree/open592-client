package com.jagex.game.runetek5.client.render.hd;

/**
 * Pure timing and selection of outdoor lightning flashes.
 *
 * <p>Strikes are derived from the region and the wall clock in fixed 1.5 s
 * slots, so every frame of a strike agrees without carry-over state. A strike
 * fits fully inside its slot: three decaying pulses light the sky and scene
 * for 360 ms, followed by silence. Rain and the Lightning slider gate it, and
 * interiors, underwater views and disabled settings never flash.</p>
 */
final class HdLightning {
	static final int SLOT_MILLIS = 1500;
	static final int STRIKE_MILLIS = 420;
	static final int MIN_STRIKE_GAP_MILLIS = 1200;
	static final long REPEAT_MILLIS = 3_600_000L;
	static final float TINT_R = 0.78F;
	static final float TINT_G = 0.86F;
	static final float TINT_B = 1.00F;

	private static final float[] PULSE_START = {0F, 120F, 250F};
	private static final float[] PULSE_PEAK = {1.00F, 0.55F, 0.38F};
	private static final float ATTACK_MILLIS = 10F;
	private static final float PULSE_MILLIS = 110F;
	private static final float STRIKE_CHANCE = 0.65F;

	static final HdLightning NONE = new HdLightning(0F, 1F, 0F, 0F);

	final float flash;
	final float dirX;
	final float dirZ;
	final float seed;

	private HdLightning(float flash, float dirX, float dirZ, float seed) {
		this.flash = flash;
		this.dirX = dirX;
		this.dirZ = dirZ;
		this.seed = seed;
	}

	static boolean eligible(HdSettings settings, HdEnvironment environment) {
		return settings != null && environment != null && settings.isEnabled()
				&& settings.lightning > 0 && settings.rain > 0
				&& environment.getKind() == HdEnvironment.Kind.OUTDOOR;
	}

	static HdLightning select(HdSettings settings, HdEnvironment environment, long millis) {
		if (!eligible(settings, environment)) {
			return NONE;
		}
		long local = Math.floorMod(millis, REPEAT_MILLIS);
		long slot = local / SLOT_MILLIS;
		float amount = settings.lightning * 0.01F;
		float chance = STRIKE_CHANCE * amount;
		int hash = hash(environment.getRegionX(), environment.getRegionY(), (int) slot);
		if (unit(hash) >= chance) {
			return NONE;
		}
		long slotStart = slot * SLOT_MILLIS;
		float start = unit(hash(hash, 7, 0)) * (SLOT_MILLIS - STRIKE_MILLIS);
		long slotsPerHour = REPEAT_MILLIS / SLOT_MILLIS;
		long previousSlot = (slot + slotsPerHour - 1) % slotsPerHour;
		int previousHash = hash(environment.getRegionX(), environment.getRegionY(), (int) previousSlot);
		if (unit(previousHash) < chance) {
			float previousStart = unit(hash(previousHash, 7, 0)) * (SLOT_MILLIS - STRIKE_MILLIS);
			if (SLOT_MILLIS + start - previousStart < MIN_STRIKE_GAP_MILLIS) {
				return NONE;
			}
		}
		float time = (local - slotStart) - start;
		if (time < 0F || time >= STRIKE_MILLIS) {
			return NONE;
		}
		float envelope = envelope(time);
		if (envelope <= 0F) {
			return NONE;
		}
		float flash = envelope * (0.35F + 0.65F * amount);
		float angle = unit(hash(hash, 13, 0)) * (float) (Math.PI * 2.0);
		float dirX = (float) Math.cos(angle);
		float dirZ = (float) Math.sin(angle);
		float length = (float) Math.sqrt(dirX * dirX + dirZ * dirZ);
		return new HdLightning(flash, dirX / length, dirZ / length, unit(hash(hash, 19, 0)));
	}

	/** Three bounded flashes with a smooth rise and quadratic decay to zero. */
	static float envelope(float millis) {
		if (millis < 0F || millis >= STRIKE_MILLIS) {
			return 0F;
		}
		float value = 0F;
		for (int i = 0; i < PULSE_START.length; i++) {
			float pulse = pulse(millis - PULSE_START[i], PULSE_PEAK[i]);
			if (pulse > value) {
				value = pulse;
			}
		}
		return value;
	}

	private static float pulse(float x, float peak) {
		if (x <= 0F || x >= PULSE_MILLIS) {
			return 0F;
		}
		if (x < ATTACK_MILLIS) {
			return peak * (x / ATTACK_MILLIS);
		}
		float decay = 1F - (x - ATTACK_MILLIS) / (PULSE_MILLIS - ATTACK_MILLIS);
		return peak * decay * decay;
	}

	private static int hash(int a, int b, int c) {
		int value = a * 0x9E3779B1 ^ b * 0x85EBCA77 ^ c * 0xC2B2AE3D;
		value ^= value >>> 16;
		value *= 0x7FEB352D;
		value ^= value >>> 15;
		value *= 0x846CA68B;
		return value ^ (value >>> 16);
	}

	private static float unit(int hash) {
		return (hash >>> 8) / 16777216.0F;
	}
}
