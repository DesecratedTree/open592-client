package com.jagex.game.runetek5.js5;

import com.jagex.game.runetek5.deob.TileMessage;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.zip.GZIPOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class Js5ContainerTest {
	private static final byte[] CONTENT = "open592".getBytes(StandardCharsets.US_ASCII);

	private static byte[] container(int compression, byte[] packed) {
		ByteBuffer buffer = ByteBuffer.allocate(packed.length + (compression == 0 ? 5 : 9) + 2);
		buffer.put((byte) compression).putInt(packed.length);
		if (compression != 0) {
			buffer.putInt(CONTENT.length);
		}
		return buffer.put(packed).putShort((short) 42).array();
	}

	@Test
	void uncompressedAndHeaderlessBzipIgnoreVersionTrailer() {
		assertArrayEquals(CONTENT, Js5Container.decode(container(0, CONTENT)));
		// bzip2 -1 on the ASCII fixture with the four-byte BZh1 prefix removed.
		byte[] packed = Base64.getDecoder().decode("MUFZJlNZTBLgxgAAAomAEiACAcAAIAAhk0wIYBP7JcLuSKcKEgmCXBjA");
		assertArrayEquals(CONTENT, TileMessage.method5680(container(1, packed)));
		assertArrayEquals(CONTENT, Js5Container.decode(container(1, packed)));
	}

	@Test
	void gzipDecoderCanBeReusedAcrossContainers() throws IOException {
		ByteArrayOutputStream out = new ByteArrayOutputStream();
		try (GZIPOutputStream gzip = new GZIPOutputStream(out)) {
			gzip.write(CONTENT);
		}
		assertArrayEquals(CONTENT, Js5Container.decode(container(2, out.toByteArray())));
		assertArrayEquals(CONTENT, Js5Container.decode(container(2, out.toByteArray())));
	}

	@Test
	void rejectsNegativeLengthsBeforeAllocation() {
		assertThrowsExactly(RuntimeException.class, () -> Js5Container.decode(new byte[]{0, -1, -1, -1, -1}));
		assertThrowsExactly(RuntimeException.class, () -> Js5Container.decode(new byte[]{1, 0, 0, 0, 0, -1, -1, -1, -1}));
	}
}
