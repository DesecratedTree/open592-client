package com.jagex.game.runetek5.core.datastruct;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

class Static459Test {
	@Test
	void overlappingCopiesPreserveSourceAcrossUnrolledLoopBoundary() {
		for (int length : new int[]{0, 1, 7, 8, 9, 16, 17}) {
			for (int from = 0; from <= 1; from++) {
				int to = 1 - from;
				byte[] bytes = new byte[20];
				String[] objects = new String[20];
				for (int i = 0; i < bytes.length; i++) {
					bytes[i] = (byte) i;
					objects[i] = Integer.toString(i);
				}
				byte[] expectedBytes = bytes.clone();
				String[] expectedObjects = objects.clone();
				System.arraycopy(bytes, from, expectedBytes, to, length);
				System.arraycopy(objects, from, expectedObjects, to, length);
				Static459.copy(bytes, from, bytes, to, length);
				Static459.copy(objects, from, objects, to, length);
				assertArrayEquals(expectedBytes, bytes);
				assertArrayEquals(expectedObjects, objects);
			}
		}
	}
}
