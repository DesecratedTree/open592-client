package com.jagex.game.runetek5.config.flu;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.deob.FluType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FloorUnderlayTest {

	@Test
	void decodesGreenWithWeightedHueAndMissingTexture() {
		FluType underlay = new FluType();
		Packet data = new Packet(new byte[] {1, 0, -1, 0, 2, -1, -1, 3, 1, 0, 4, 0, 4});
		underlay.method4960(data);
		assertEquals(12, data.currentPosition);
		assertEquals(255, underlay.anInt6341);
		assertEquals(255, underlay.anInt6342);
		assertEquals(127, underlay.anInt6343);
		assertEquals(85, underlay.anInt6348);
		assertEquals(-1, underlay.anInt6345);
		assertEquals(256, underlay.anInt6353);
		assertFalse(underlay.aBoolean579);
	}
}
