package com.jagex.game.runetek5.sound;

import org.openrs2.deob.annotation.OriginalMember;

/** 14-tap signed PCM conversion with the original 592 fixed-point rounding. */
public final class PcmResampler {
	@OriginalMember(owner = "client!wd", name = "a", descriptor = "I")
	private int anInt7171;

	@OriginalMember(owner = "client!wd", name = "m", descriptor = "[[I")
	private int[][] anIntArrayArray60;

	@OriginalMember(owner = "client!wd", name = "f", descriptor = "I")
	private int anInt7176;

	public PcmResampler(int inputRate, int outputRate) {
		if (inputRate != outputRate) {
			int divisor = rateDivisor(inputRate, outputRate);
			int input = inputRate / divisor;
			int output = outputRate / divisor;
			this.anInt7171 = output;
			this.anIntArrayArray60 = new int[input][14];
			this.anInt7176 = input;
			for (int phase = 0; phase < input; phase++) {
				int[] filter = this.anIntArrayArray60[phase];
				double center = (double) phase / (double) input + 6.0D;
				int tap = (int) Math.floor(center + 1.0D - 7.0D);
				if (tap < 0) {
					tap = 0;
				}
				int end = (int) Math.ceil(center + 7.0D);
				if (end > 14) {
					end = 14;
				}
				double ratio = (double) output / (double) input;
				while (end > tap) {
					double angle = ((double) tap - center) * 3.141592653589793D;
					double weight = ratio;
					if (angle < -1.0E-4D || angle > 1.0E-4D) {
						weight = ratio * (Math.sin(angle) / angle);
					}
					weight *= Math.cos(((double) tap - center) * 0.2243994752564138D) * 0.46D + 0.54D;
					filter[tap] = (int) Math.floor(weight * 65536.0D + 0.5D);
					tap++;
				}
			}
		}
	}

	public static int rateDivisor(int input, int output) {
		// The 592 mixer uses its base rate for outputs above 22050 Hz.
		if (output > 22050) {
			input = output;
			output = 22050;
		}
		while (output != 0) {
			int remainder = input % output;
			input = output;
			output = remainder;
		}
		return input;
	}

	public int scalePosition(int position) {
		return anIntArrayArray60 == null ? position : scaleLength(position) + 6;
	}

	public int scaleLength(int length) {
		return anIntArrayArray60 == null ? length : (int) ((long) length * anInt7171 / anInt7176);
	}

	public byte[] convert(byte[] samples) {
		if (anIntArrayArray60 == null) {
			return samples;
		}
		int[] mixed = new int[scaleLength(samples.length) + 14];
		int offset = 0;
		int phase = 0;
		for (byte sample : samples) {
			int[] filter = anIntArrayArray60[phase];
			for (int tap = 0; tap < 14; tap++) {
				mixed[offset + tap] += filter[tap] * sample;
			}
			phase += anInt7171;
			int advance = phase / anInt7176;
			offset += advance;
			phase -= advance * anInt7176;
		}
		byte[] result = new byte[mixed.length];
		for (int i = 0; i < mixed.length; i++) {
			int rounded = (mixed[i] + 32768) >> 16;
			result[i] = (byte) Math.max(-128, Math.min(127, rounded));
		}
		return result;
	}
}
