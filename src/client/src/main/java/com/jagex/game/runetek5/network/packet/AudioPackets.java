package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub38;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Huffman;
import com.jagex.game.runetek5.deob.Static411;
import com.jagex.game.runetek5.scene.tile.Class164;

final class AudioPackets {
	private AudioPackets() {
	}

	static void song(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2520();
		int local70 = packet.method2490();
		int local335 = packet.method2548();
		if (local335 == 65535) {
			local335 = -1;
		}
		Class4_Sub6_Sub38.method5456(local335, local70, local327);
	}

	static void jingle(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2493();
		int local70 = packet.method2515();
		if (local70 == 65535) {
			local70 = -1;
		}
		int local335 = packet.method2490();
		Static411.method5274(local335, local327, local70);
	}

	static void synth(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		if (local327 == 65535) {
			local327 = -1;
		}
		int local70 = packet.method2490();
		int local335 = packet.method2536();
		int local224 = packet.method2490();
		Huffman.method2934(local327, local70, local224, local335);
	}

	static void vorbis(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		if (local327 == 65535) {
			local327 = -1;
		}
		int local70 = packet.method2490();
		int local335 = packet.method2536();
		int local224 = packet.method2490();
		Class164.method3912(local70, local335, local327, local224);
	}

	static void stopVorbis() {
		Component.method5301();
	}
}
