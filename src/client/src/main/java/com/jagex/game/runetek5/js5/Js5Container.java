package com.jagex.game.runetek5.js5;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.compression.GzipDecompressor;
import com.jagex.game.runetek5.core.compress.Static139;
import org.openrs2.deob.annotation.OriginalMember;

/** Decodes the 592 JS5 header and payload, ignoring any trailing version bytes. */
public final class Js5Container {
	private Js5Container() {
	}

	@OriginalMember(owner = "client!vh", name = "m", descriptor = "I")
	private static final int anInt6952 = 0;
	@OriginalMember(owner = "client!e", name = "i", descriptor = "Lclient!pp;")
	private static final GzipDecompressor aClass187_1 = new GzipDecompressor();

	public static byte[] decode(byte[] data) {
		Packet packet = new Packet(data);
		int compression = packet.method2490();
		int packedLength = readLength(packet);
		if (compression == 0) {
			byte[] unpacked = new byte[packedLength];
			packet.method2508(packedLength, unpacked);
			return unpacked;
		}

		int length = readLength(packet);
		byte[] unpacked = new byte[length];
		if (compression == 1) {
			Static139.bunzip(unpacked, length, data, packedLength);
		} else {
			aClass187_1.method4171(unpacked, packet);
		}
		return unpacked;
	}

	private static int readLength(Packet packet) {
		int length = packet.method2529();
		if (length < 0 || anInt6952 != 0 && length > anInt6952) {
			throw new RuntimeException();
		}
		return length;
	}
}
