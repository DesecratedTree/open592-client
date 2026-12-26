package com.jagex.game.runetek5.vardomain;

import com.jagex.game.runetek5.buffer.Packet;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class PersistedVariablesTest {

	@Test
	void exactRecordsFilterIndicesAndRestrictedValues() {
		for (byte version : new byte[] {0, 1}) {
			Packet packet = new Packet(new byte[] {version, 0, 5,
					0, 0, 0, 0, 0, 9, 0, 1, 0, 0, 0, 5,
					0, 2, -1, -1, -1, -1, 0, 2, 0, 0, 0, 2,
					-1, -1, 0, 0, 0, 7});
			int[] values = {3, 4, 5};
			PersistedVariables.read(packet, values, new boolean[] {true, false, true}, id -> id == 2);
			assertArrayEquals(new int[] {9, 4, -1}, values);
			assertEquals(packet.buffer.length, packet.currentPosition);
		}
	}

	@Test
	void invalidFileStopsAtFirstInvalidHeaderField() {
		byte[][] cases = {{}, {0}, {1, 0}, {2, 0, 0}, {1, 0, 1}, {0, 0, 0, 1}};
		int[] positions = {0, 1, 1, 1, 3, 3};
		for (int i = 0; i < cases.length; i++) {
			Packet packet = new Packet(cases[i]);
			int[] values = {7};
			PersistedVariables.read(packet, values, new boolean[] {true}, id -> false);
			assertEquals(positions[i], packet.currentPosition);
			assertEquals(7, values[0]);
		}
	}
}
