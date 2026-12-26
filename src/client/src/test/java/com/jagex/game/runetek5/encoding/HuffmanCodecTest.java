package com.jagex.game.runetek5.encoding;

import com.jagex.game.runetek5.deob.Huffman;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HuffmanCodecTest {

	@Test
	void originalMethodsUseExclusiveEndsAndReturnEncodedByteCounts() {
		Huffman codec = new Huffman(new byte[] {1, 2, 2});
		byte[] source = {7, 0, 1, 2, 0, 1, 2, 7};
		byte[] encoded = {9, 0, 0, 9};
		assertEquals(2, codec.method2935(source, 1, 1, encoded, 7));
		// 0 10 11 0 10 11
		assertArrayEquals(new byte[] {9, 0x5a, (byte) 0xc0, 9}, encoded);
		byte[] decoded = {7, 0, 0, 0, 0, 0, 0, 7};
		assertEquals(2, codec.method2933(encoded, 1, decoded, 7, 1));
		assertArrayEquals(source, decoded);
		assertEquals(0, codec.method2933(encoded, 0, decoded, 0, 1));
	}

	@Test
	void handlesEveryByteAndMissingCodes() {
		byte[] lengths = new byte[256];
		java.util.Arrays.fill(lengths, (byte) 8);
		HuffmanCodec codec = new HuffmanCodec(lengths);
		byte[] data = new byte[256];
		for (int i = 0; i < data.length; i++) {
			data[i] = (byte) i;
		}
		byte[] output = new byte[256];
		assertEquals(256, codec.encode(data, 0, 256, output, 0));
		assertArrayEquals(data, output);
		HuffmanCodec sparse = new HuffmanCodec(new byte[] {0, 1});
		assertThrows(RuntimeException.class, () -> sparse.encode(data, 0, 1, output, 0));
	}
}
