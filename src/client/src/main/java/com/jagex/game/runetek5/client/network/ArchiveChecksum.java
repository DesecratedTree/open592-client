package com.jagex.game.runetek5.client.network;

import com.jagex.game.runetek5.deob.Static179;

/** JS5 checksums cover a prefix, excluding any trailing group version. */
public final class ArchiveChecksum {

	private ArchiveChecksum() {
	}

	public static int crc32(byte[] data, int length) {
		return Static179.method2846(0, data, length);
	}
}
