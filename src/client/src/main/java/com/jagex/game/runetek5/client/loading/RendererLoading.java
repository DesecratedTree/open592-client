package com.jagex.game.runetek5.client.loading;

import com.jagex.game.runetek5.Js5TextureSource;
import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.cache.node.StringNode;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.client.input.mouse.SimpleMouseLog;
import com.jagex.game.runetek5.config.loctype.LocTypeList;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTexture;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTile;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class149;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub8;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class9_Sub3;
import com.jagex.game.runetek5.deob.Huffman;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.deob.Static209;
import com.jagex.game.runetek5.deob.Static363;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.model.GlModel;
import com.jagex.game.runetek5.graphics.model.particle.EmissiveTriangle;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.scene.ground.Ground;
import com.jagex.game.runetek5.sound.jagtheora.MidiPcmStream;
import com.jagex.game.runetek5.toolkit.opengl.effect.CubeMapSpecularEffect;

final class RendererLoading {

	private RendererLoading() {
	}

	static void prepareSound() {
		Class9_Sub3.method1354();
		Shadow.aString53 = Class186.aClass83_114.method2267(NativeBillboardFace.anInt3423);
		GlFramebuffer.anInt4590 = 30;
		Static1.anInt5 = 60;
	}

	static void loadCoreFonts() {
		int loaded = Terrain.method5632(Static209.aClass76_48, GlGround.aClass76_60);
		int required = PointEntity.method3302();
		if (loaded < required) {
			Shadow.aString53 = CubeMapSpecularEffect.aClass83_67.method2267(NativeBillboardFace.anInt3423) + loaded * 100 / required + "%";
			GlFramebuffer.anInt4590 = 35;
		} else {
			Shadow.aString53 = Ground.aClass83_151.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 70;
			GlFramebuffer.anInt4590 = 35;
		}
	}

	static void loadTitleScreen() {
		int loaded = Class4_Sub6_Sub8.method1701(GlGround.aClass76_60);
		int required = Static395.method5165();
		if (required > loaded) {
			Shadow.aString53 = Static363.aClass83_123.method2267(NativeBillboardFace.anInt3423) + loaded * 100 / required + "%";
			GlFramebuffer.anInt4590 = 40;
		} else {
			Shadow.aString53 = Static363.aClass83_122.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 80;
			GlFramebuffer.anInt4590 = 40;
		}
	}

	static void loadTextures() {
		if (Shadow.aClass76_61.method2116()) {
			MidiPcmStream.anInterface7_3 = new Js5TextureSource(Shadow.aClass76_61, TextureOpTexture.aClass76_44, GlGround.aClass76_60);
			Shadow.aString53 = SimpleMouseLog.aClass83_22.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 45;
			Static1.anInt5 = 90;
		} else {
			Shadow.aString53 = GlModel.aClass83_71.method2267(NativeBillboardFace.anInt3423) + Shadow.aClass76_61.method2112() + "%";
			GlFramebuffer.anInt4590 = 45;
		}
	}

	static void announceRenderer() {
		Shadow.aString53 = Class149.aClass83_95.method2267(NativeBillboardFace.anInt3423);
		GlFramebuffer.anInt4590 = 50;
		Static1.anInt5 = 95;
	}

	static void startRenderer() {
		if (TextureOpBrightness.aClass50_Sub1_1.aBoolean297) {
			TextureOpBrightness.aClass50_Sub1_1.anInt3442 = 0;
			TextureOpBrightness.aClass50_Sub1_1.anInt3447 = 1;
			TextureOpBrightness.aClass50_Sub1_1.anInt3440 = 0;
			TextureOpBrightness.aClass50_Sub1_1.anInt3445 = 0;
			TextureOpBrightness.aClass50_Sub1_1.anInt3434 = 0;
		}
		TextureOpBrightness.aClass50_Sub1_1.aBoolean297 = true;
		TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
		LocTypeList.method5561(false, TextureOpBrightness.aClass50_Sub1_1.anInt3445);
		Shadow.aString53 = TextureOpTile.aClass83_126.method2267(NativeBillboardFace.anInt3423);
		GlFramebuffer.anInt4590 = 55;
		Static1.anInt5 = 100;
	}

	static void loadTitleResources() {
		EmissiveTriangle.method696(MonoStereoData.aClass19_16, GlGround.aClass76_60, Static209.aClass76_48);
		Shadow.aString53 = StringNode.aClass83_109.method2267(NativeBillboardFace.anInt3423);
		GlFramebuffer.anInt4590 = 60;
		Huffman.method2932(5);
		Static1.anInt5 = 110;
	}
}
