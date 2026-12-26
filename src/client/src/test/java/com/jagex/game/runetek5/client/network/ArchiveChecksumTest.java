package com.jagex.game.runetek5.client.network;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ArchiveChecksumTest {

	@Test
	void checksumsOnlyRequestedPrefix() {
		byte[] data = "123456789suffix".getBytes(StandardCharsets.US_ASCII);
		assertEquals(0, ArchiveChecksum.crc32(data, 0));
		assertEquals(0xCBF43926, ArchiveChecksum.crc32(data, 9));
	}
}
