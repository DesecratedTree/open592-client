package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub9;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;

final class VariablePackets {
	private VariablePackets() {
	}

	static void integer(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2548();
		int local70 = packet.method2538();
		int local335 = packet.method2511();
		if (GLBillowTextureData.method4415(local327)) {
			Class190.method4221(local70, local335);
		}
	}

	static void smallVarbit(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2515();
		int local70 = packet.method2511();
		Class4_Sub6_Sub24.aClass114_1.method2828(local70, local327);
	}

	static void smallVarp(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2491();
		int local70 = packet.method2538();
		Class4_Sub6_Sub24.aClass114_1.updateVarp(local70, local327);
	}

	static void largeVarbit(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		int local70 = packet.method2490();
		Class4_Sub6_Sub24.aClass114_1.method2828(local70, local327);
	}

	static void largeVarp(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		byte local3451 = packet.method2507();
		Class4_Sub6_Sub24.aClass114_1.updateVarp(local327, local3451);
	}

	static void reset() {
		Class4_Sub6_Sub24.aClass114_1.reset();
		HookRequest.anInt5255 += 32;
	}

	static void shortString(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2548();
		String local210 = packet.method2537();
		int local335 = packet.method2536();
		if (GLBillowTextureData.method4415(local335)) {
			Class4_Sub1_Sub9.method2569(local210, local327);
		}
	}

	static void longString(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2548();
		String local210 = packet.method2537();
		int local335 = packet.method2548();
		if (GLBillowTextureData.method4415(local327)) {
			Class4_Sub1_Sub9.method2569(local210, local335);
		}
	}

	static void smallInteger(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2515();
		int local70 = packet.method2536();
		byte local6007 = packet.method2534();
		if (GLBillowTextureData.method4415(local327)) {
			Class190.method4221(local70, local6007);
		}
	}
}
