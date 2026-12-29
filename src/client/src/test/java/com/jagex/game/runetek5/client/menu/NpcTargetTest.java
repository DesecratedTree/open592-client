package com.jagex.game.runetek5.client.menu;

import com.jagex.game.runetek5.buffer.Packet;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class NpcTargetTest {
	@Test
	void writesOpen592NpcTargetInServerFieldOrder() {
		Packet packet = new Packet(new byte[11]);
		NpcTarget.write(packet, (192 << 16) | 25, 0x1234, 0, 0, false);
		assertEquals(34, NpcTarget.OPCODE.method4926());
		assertArrayEquals(new byte[]{0, 0, (byte) 192, 0, 25, 52, 18, (byte) 128, 0, 0, 0}, packet.buffer);
	}

	@Test
	void writesMajulaNpcTargetInStock592FieldOrder() {
		Packet packet = new Packet(new byte[11]);
		NpcTarget.write(packet, 0x01020304, 0x1234, 0x5678, 0x1A2B, true, true);
		assertEquals(33, NpcTarget.opcode(true).method4926());
		assertEquals(34, NpcTarget.opcode(false).method4926());
		assertEquals(11, packet.currentPosition);
		assertArrayEquals(new byte[]{0x12, (byte) 0xB4, (byte) 0xAB, 0x1A, 1, 2, 3, 4, (byte) 0xF8, 0x56, 1}, packet.buffer);
	}
}
