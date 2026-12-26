package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub4;
import com.jagex.game.runetek5.config.sequence.SeqTypeList;
import com.jagex.game.runetek5.deob.Class120_Sub1;
import com.jagex.game.runetek5.deob.Class149;
import com.jagex.game.runetek5.deob.Class154;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.deob.Static14;
import com.jagex.game.runetek5.graphics.texture.Class6;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.toolkit.opengl.GlParticleRenderer;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlVboElementsArrayBuffer;

final class ComponentPackets {
	private ComponentPackets() {
	}

	static void scrollPosition(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2491();
		int local70 = packet.method2536();
		int local335 = packet.method2536();
		if (GLBillowTextureData.method4415(local70)) {
			Class149.method3562(local327, local335);
		}
	}

	static void playerHead(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2510();
		int local70 = packet.method2536();
		if (GLBillowTextureData.method4415(local70)) {
			GlParticleRenderer.method914(3, local327, -1, -1);
		}
	}

	static void playerModel(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2491();
		int local70 = packet.method2529();
		int local335 = packet.method2536();
		int local224 = packet.method2548();
		if (GLBillowTextureData.method4415(local335)) {
			GlParticleRenderer.method914(5, local327, local224, local70);
		}
	}

	static void animation(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2548();
		int local70 = packet.method2509();
		int local335 = packet.method2510();
		if (GLBillowTextureData.method4415(local327)) {
			Class4_Sub18.method2033(local70, local335);
		}
	}

	static void secondaryModel(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2538();
		if (local327 == 65535) {
			local327 = -1;
		}
		int local70 = packet.method2529();
		int local335 = packet.method2548();
		if (GLBillowTextureData.method4415(local335)) {
			SeqTypeList.method1399(local327, local70);
		}
	}

	static void item(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2538();
		int local70 = packet.method2548();
		if (local70 == 65535) {
			local70 = -1;
		}
		int local335 = packet.method2529();
		int local224 = packet.method2491();
		if (GLBillowTextureData.method4415(local327)) {
			Class16_Sub4_Sub2.method2150(local224, local335, local70);
			ItemType local3326 = Terrain.aClass206_3.method4703(local70);
			Class64_Sub1.method1652(local224, local3326.anInt6122, local3326.anInt6133, local3326.anInt6137);
			Class4_Sub6_Sub4.method1274(local3326.anInt6152, local3326.lb, local224, local3326.anInt6135);
		}
	}

	static void appearance(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2538();
		int local70 = packet.method2515();
		int local335 = packet.method2536();
		int local224 = packet.method2548();
		int local228 = packet.method2491();
		if (GLBillowTextureData.method4415(local224)) {
			GlParticleRenderer.method914(7, local228, local70 | local335 << 16, local327);
		}
	}

	static void modelAngles(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2548();
		int local70 = packet.method2548();
		int local335 = packet.method2529();
		int local224 = packet.method2538();
		int local228 = packet.method2536();
		if (GLBillowTextureData.method4415(local327)) {
			Class64_Sub1.method1652(local335, local228, local224, local70);
		}
	}

	static void model(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2538();
		int local70 = packet.method2515();
		if (local70 == 65535) {
			local70 = -1;
		}
		int local335 = packet.method2510();
		if (GLBillowTextureData.method4415(local327)) {
			GlParticleRenderer.method914(1, local335, local70, -1);
		}
	}

	static void localPlayer(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2529();
		int local70 = packet.method2548();
		if (GLBillowTextureData.method4415(local70)) {
			GlParticleRenderer.method914(5, local327, Class6.anInt5452, 0);
		}
	}

	static void text(Class4_Sub12_Sub1 packet) {
		String local813 = packet.method2537();
		int local70 = packet.method2536();
		int local335 = packet.method2510();
		if (GLBillowTextureData.method4415(local70)) {
			SeqTypeList.method1398(local813, local335);
		}
	}

	static void colour(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2529();
		int local70 = packet.method2536();
		int local335 = packet.method2538();
		if (GLBillowTextureData.method4415(local335)) {
			Static14.method145(local327, local70);
		}
	}

	static void sprite(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		int local70 = packet.method2510();
		int local335 = packet.method2548();
		if (GLBillowTextureData.method4415(local327)) {
			Class16_Sub2.method3585(local335, local70);
		}
	}

	static void position(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2535();
		int local70 = packet.method2529();
		int local335 = packet.method2535();
		int local224 = packet.method2515();
		if (GLBillowTextureData.method4415(local224)) {
			GlVboElementsArrayBuffer.method5189(local70, local335, local327);
		}
	}

	static void hidden(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2489();
		int local70 = packet.method2510();
		int local335 = packet.method2548();
		if (GLBillowTextureData.method4415(local335)) {
			Class154.method3686(local327, local70);
		}
	}

	static void npcHead(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2511();
		int local70 = packet.method2536();
		int local335 = packet.method2548();
		if (local335 == 65535) {
			local335 = -1;
		}
		if (GLBillowTextureData.method4415(local70)) {
			GlParticleRenderer.method914(2, local327, local335, -1);
		}
	}

	static void packedValue(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2515();
		int local70 = packet.method2515();
		int local335 = packet.method2529();
		int local224 = packet.method2515();
		if (GLBillowTextureData.method4415(local327)) {
			Class120_Sub1.method4114(local335, local70 + (local224 << 16));
		}
	}
}
