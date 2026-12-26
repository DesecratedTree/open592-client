package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.client.camera.CameraTransition;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBoxBlur;
import com.jagex.game.runetek5.core.compress.BzipDecompressor;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class95_Sub3;
import com.jagex.game.runetek5.deob.Static105;
import com.jagex.game.runetek5.entity.grounditem.ObjStackEntity;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2_Sub3;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatchNode;
import com.jagex.game.runetek5.toolkit.opengl.GlParticleRenderer;

final class CameraPackets {
	private CameraPackets() {
	}

	static void angles(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		int local70 = packet.method2538();
		int local335 = packet.method2548();
		if (GLBillowTextureData.method4415(local327)) {
			MusicPatchNode.method3451(local335, local70);
		}
	}

	static void reset(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		if (GLBillowTextureData.method4415(local327)) {
			GlParticleRenderer.method913();
		}
	}

	static void lookAt(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		int local70 = packet.method2490();
		int local335 = packet.method2490();
		int local224 = packet.method2536() << 0;
		int local228 = packet.method2490();
		int local1190 = packet.method2490();
		if (GLBillowTextureData.method4415(local327)) {
			Class189.method4175(local1190, local224, local335, local228, local70);
		}
	}

	static void resetSmooth(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		if (GLBillowTextureData.method4415(local327)) {
			CameraTransition.begin();
		}
	}

	static void moveTo(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		int local70 = packet.method2490();
		int local335 = packet.method2490();
		int local224 = packet.method2536() << 0;
		int local228 = packet.method2490();
		int local1190 = packet.method2490();
		if (GLBillowTextureData.method4415(local327)) {
			Class16_Sub2_Sub3.method3596(local224, true, local1190, local335, local70, local228);
		}
	}

	static void shake(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		int local70 = packet.method2490();
		int local335 = packet.method2490();
		int local224 = packet.method2490();
		int local228 = packet.method2490();
		int local1190 = packet.method2536();
		if (GLBillowTextureData.method4415(local327)) {
			TextureOpBoxBlur.aBooleanArray17[local70] = true;
			Static105.anIntArray161[local70] = local335;
			ObjStackEntity.anIntArray46[local70] = local224;
			BzipDecompressor.anIntArray65[local70] = local228;
			Class95_Sub3.anIntArray486[local70] = local1190;
		}
	}
}
