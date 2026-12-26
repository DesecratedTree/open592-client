package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.cache.node.PingRequest;
import com.jagex.game.runetek5.client.script.ClientScriptEngine;
import com.jagex.game.runetek5.config.enumtype.EnumType;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpSquareWaveform;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationType;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationTypeList;
import com.jagex.game.runetek5.deob.Class180;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub36;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.Class62;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.deob.Static211;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import com.jagex.game.runetek5.scene.Class4_Sub37;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;

final class InterfacePackets {
	private InterfacePackets() {
	}

	static void runCloseListeners() {
		if (EnumType.anInt5766 != -1) {
			Class4_Sub37.method4165(EnumType.anInt5766, 0);
		}
	}

	static void openRoot(Class4_Sub12_Sub1 packet) {
		int local224;
		int local327 = packet.method2490();
		int local70 = packet.method2538();
		int local335 = packet.method2538();
		if (GLBillowTextureData.method4415(local70)) {
			if (local327 == 2) {
				TextureOpSquareWaveform.method5520();
			}
			EnumType.anInt5766 = local335;
			LocalRequester.method5439(local335);
			SpotAnimationTypeList.method4422(false);
			ClientScriptEngine.runInterfaceOnLoad(EnumType.anInt5766);
			for (local224 = 0; local224 < 100; local224++) {
				PingRequest.aBooleanArray21[local224] = true;
			}
		}
	}

	static void serverTriggers(Class4_Sub12_Sub1 packet) {
		int local228;
		int local1190;
		int local327 = packet.method2536();
		int local70 = packet.method2536();
		int local335 = packet.method2536();
		int local224 = packet.method2536();
		if (GLBillowTextureData.method4415(local327) && Class4_Sub36.aClass247ArrayArray2[local70] != null) {
			for (local228 = local335; local228 < local224; local228++) {
				local1190 = packet.method2493();
				if (local228 < Class4_Sub36.aClass247ArrayArray2[local70].length && Class4_Sub36.aClass247ArrayArray2[local70][local228] != null) {
					Class4_Sub36.aClass247ArrayArray2[local70][local228].serverTriggers = local1190;
				}
			}
		}
	}

	static void openSub(Class4_Sub12_Sub1 packet) {
		Class4_Sub43 local1576;
		int local327 = packet.method2489();
		int local70 = packet.method2548();
		int local335 = packet.method2529();
		int local224 = packet.method2538();
		if (GLBillowTextureData.method4415(local70)) {
			local1576 = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) local335);
			if (local1576 != null) {
				Class62.method1606(local224 != local1576.anInt6979, local1576, false);
			}
			IdkType.method4092(local224, local327, false, local335);
		}
	}

	static void accessMask(Class4_Sub12_Sub1 packet) {
		int local1190;
		long local2311;
		GlRectangleTexture local2329;
		GlRectangleTexture local2317;
		int local327 = packet.method2515();
		if (local327 == 65535) {
			local327 = -1;
		}
		int local70 = packet.method2510();
		int local335 = packet.method2536();
		int local224 = packet.method2529();
		int local228 = packet.method2538();
		if (local228 == 65535) {
			local228 = -1;
		}
		if (GLBillowTextureData.method4415(local335)) {
			for (local1190 = local327; local1190 <= local228; local1190++) {
				local2311 = ((long) local224 << 32) + (long) local1190;
				local2317 = (GlRectangleTexture) Static211.aClass102_18.method2700(local2311);
				if (local2317 != null) {
					local2329 = new GlRectangleTexture(local70, local2317.anInt5110);
					local2317.method5684();
				} else if (local1190 == -1) {
					local2329 = new GlRectangleTexture(local70, ParticleBinaryTree.method5121(local224).aClass4_Sub33_2.anInt5110);
				} else {
					local2329 = new GlRectangleTexture(local70, -1);
				}
				Static211.aClass102_18.method2703(local2311, local2329);
			}
		}
	}

	static void setMode(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2489();
		int local70 = packet.method2515();
		if (GLBillowTextureData.method4415(local70)) {
			SpotAnimationType.anInt4991 = local327;
		}
	}

	static void targetParameter(Class4_Sub12_Sub1 packet) {
		int local1190;
		long local2311;
		GlRectangleTexture local2329;
		GlRectangleTexture local2317;
		int local327 = packet.method2536();
		if (local327 == 65535) {
			local327 = -1;
		}
		int local70 = packet.method2548();
		int local335 = packet.method2511();
		int local224 = packet.method2538();
		int local228 = packet.method2536();
		if (local228 == 65535) {
			local228 = -1;
		}
		if (GLBillowTextureData.method4415(local70)) {
			for (local1190 = local228; local1190 <= local327; local1190++) {
				local2311 = ((long) local335 << 32) + ((long) local1190);
				local2317 = (GlRectangleTexture) Static211.aClass102_18.method2700(local2311);
				if (local2317 != null) {
					local2329 = new GlRectangleTexture(local2317.anInt5105, local224);
					local2317.method5684();
				} else if (local1190 == -1) {
					local2329 = new GlRectangleTexture(ParticleBinaryTree.method5121(local335).aClass4_Sub33_2.anInt5105, local224);
				} else {
					local2329 = new GlRectangleTexture(0, local224);
				}
				Static211.aClass102_18.method2703(local2311, local2329);
			}
		}
	}

	static void closeSub(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		int local70 = packet.method2529();
		if (GLBillowTextureData.method4415(local327)) {
			Class4_Sub43 local5751 = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) local70);
			if (local5751 != null) {
				Class62.method1606(true, local5751, false);
			}
			if (Class180.aClass247_16 != null) {
				Class4_Sub12_Sub1.method1142(Class180.aClass247_16);
				Class180.aClass247_16 = null;
			}
		}
	}

	static void moveSub(Class4_Sub12_Sub1 packet) {
		Class4_Sub43 local1576;
		int local327 = packet.method2511();
		int local70 = packet.method2510();
		int local335 = packet.method2538();
		if (GLBillowTextureData.method4415(local335)) {
			Class4_Sub43 local6126 = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) local70);
			local1576 = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) local327);
			if (local1576 != null) {
				Class62.method1606(local6126 == null || local1576.anInt6979 != local6126.anInt6979, local1576, false);
			}
			if (local6126 != null) {
				local6126.method5684();
				MusicPatch.aClass102_29.method2703((long) local327, local6126);
			}
			com.jagex.game.runetek5.config.rsinterface.Component local6164 = ParticleBinaryTree.method5121(local70);
			if (local6164 != null) {
				Class4_Sub12_Sub1.method1142(local6164);
			}
			local6164 = ParticleBinaryTree.method5121(local327);
			if (local6164 != null) {
				Class4_Sub12_Sub1.method1142(local6164);
				Class95_Sub3_Sub1.method4998(local6164, true);
			}
			if (EnumType.anInt5766 != -1) {
				Class4_Sub37.method4165(EnumType.anInt5766, 1);
			}
		}
	}
}
