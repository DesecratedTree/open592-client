package com.jagex.game.runetek5.sound;

import com.jagex.game.runetek5.deob.Resampler;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PcmResamplerTest {

	@Test
	void equalRatesPreserveTheBufferAndPositions() {
		PcmResampler converter = new PcmResampler(22050, 22050);
		byte[] samples = {1, 2};
		assertSame(samples, converter.convert(samples));
		assertEquals(2, converter.scaleLength(2));
		assertEquals(1, converter.scalePosition(1));
	}

	@Test
	void matchesOriginalFixedPointSamplesAndOffsets() {
		byte[] samples = {127, -128, 11, 42};
		Resampler down = new Resampler(22050, 11025);
		assertEquals(2, down.method5552(5));
		assertEquals(8, down.method5550(5));
		assertArrayEquals(new byte[] {-2, 3, -4, 6, -9, 16, 19, -22, 27, -12, 8, -5, 4, -3, 1, 0},
				down.method5551(samples));
		assertArrayEquals(new byte[] {0, 0, -5, 7, -8, 12, 127, 34, -128, -68, 55, -23, 61, 57,
				-16, 8, -8, 6, -4, 3, 0, 0}, new PcmResampler(22050, 48000).convert(samples));
		assertEquals(150, PcmResampler.rateDivisor(16000, 48000));
	}
}
