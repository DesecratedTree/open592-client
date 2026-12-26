package com.jagex.game.runetek5.client.loading;
import com.jagex.game.runetek5.graphics.texture.Class4_Sub10;
import com.jagex.game.runetek5.graphics.texture.water.Static267;
import com.jagex.game.runetek5.graphics.shader.Class225;

import com.jagex.game.runetek5.ByteArrayWrapper;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.cache.node.lru.ParticleEffector;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.config.material.texture.ColorImageCache;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.param.ParamTypeList;
import com.jagex.game.runetek5.config.particle.ParticleType;
import com.jagex.game.runetek5.config.quickchat.QuickChatCategoryType;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationType;
import com.jagex.game.runetek5.core.compress.BzipDecompressor;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub1;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.deob.Class193;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.deob.Class230;
import com.jagex.game.runetek5.deob.Class36;
import com.jagex.game.runetek5.deob.Class4_Sub14;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.deob.Class4_Sub23;
import com.jagex.game.runetek5.deob.Class4_Sub25;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub16;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub26;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub31;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub8;
import com.jagex.game.runetek5.deob.Class60;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.graphics.loginscreen.Class78_Sub1;
import com.jagex.game.runetek5.deob.Class95_Sub2;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.deob.Huffman;
import com.jagex.game.runetek5.deob.Static148;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.deob.Static209;
import com.jagex.game.runetek5.deob.Static391;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBlend;
import com.jagex.game.runetek5.deob.TileLighting;
import com.jagex.game.runetek5.entity.EntityNode;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.js5.NamedFileReference;
import com.jagex.game.runetek5.js5.request.RequestManager;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.scene.ground.Ground;
import com.jagex.game.runetek5.sound.player.PcmPlayer;
import com.jagex.game.runetek5.toolkit.opengl.GlRenderList;
import com.jagex.game.runetek5.tools.Isaac;
import java.util.function.Consumer;
import org.openrs2.deob.annotation.Pc;

final class LoginLoading {

	private LoginLoading() {
	}

	static void loadSprites() {
		int loaded = Class95_Sub2.method5014(GlGround.aClass76_60);
		int required = Class78_Sub1.method3176();
		if (loaded < required) {
			Shadow.aString53 = EntityNode.aClass83_153.method2267(NativeBillboardFace.anInt3423) + loaded * 100 / required + "%";
			GlFramebuffer.anInt4590 = 70;
		} else {
			Class4_Sub6_Sub8.method1700(GlGround.aClass76_60, MonoStereoData.aClass19_16);
			Class193.method4387(PingWorker.aClass57Array18);
			Shadow.aString53 = Static391.aClass83_132.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 130;
			GlFramebuffer.anInt4590 = 70;
		}
	}

	static void loadWordpack() {
		if (Class60.aClass76_23.method2123("", "huffman")) {
			@Pc(1252) Huffman huffman = new Huffman(Class60.aClass76_23.method2109("huffman", ""));
			Class4_Sub6_Sub16.method3074(huffman);
			Shadow.aString53 = ParticleNode.aClass83_88.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 75;
			Static1.anInt5 = 140;
		} else {
			Shadow.aString53 = GlRenderList.aClass83_29.method2267(NativeBillboardFace.anInt3423) + "0%";
			GlFramebuffer.anInt4590 = 75;
		}
	}

	static void loadInterfaces() {
		if (TileLighting.aClass76_50.method2116()) {
			Shadow.aString53 = Class225.aClass83_130.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 150;
			GlFramebuffer.anInt4590 = 80;
		} else {
			Shadow.aString53 = Class222.aClass83_127.method2267(NativeBillboardFace.anInt3423) + TileLighting.aClass76_50.method2112() + "%";
			GlFramebuffer.anInt4590 = 80;
		}
	}

	static void loadInterfaceScripts() {
		if (TextureOpBlend.aClass76_45.method2116()) {
			Shadow.aString53 = NamedFileReference.aClass83_138.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 160;
			GlFramebuffer.anInt4590 = 82;
		} else {
			Shadow.aString53 = Class64_Sub1.aClass83_35.method2267(NativeBillboardFace.anInt3423) + TextureOpBlend.aClass76_45.method2112() + "%";
			GlFramebuffer.anInt4590 = 82;
		}
	}

	static void loadAdditionalFonts() {
		if (Static209.aClass76_48.method2116()) {
			Shadow.aString53 = ParticleBinaryTree.aClass83_134.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 170;
			GlFramebuffer.anInt4590 = 85;
		} else {
			Shadow.aString53 = ParticleBinaryTree.aClass83_134.method2267(NativeBillboardFace.anInt3423) + Static209.aClass76_48.method2112() + "%";
			GlFramebuffer.anInt4590 = 85;
		}
	}

	static void loadWorldMap() {
		if (Class4_Sub23.aClass76_39.method2103("details")) {
			Static148.method4514(Class4_Sub23.aClass76_39, ByteArrayWrapper.aClass124_2, Class4_Sub6_Sub22.aClass192_2, Static267.aClass262_2, Class4_Sub6_Sub31.aClass182_4, Class4_Sub14.aClass265_2, Class4_Sub6_Sub24.aClass114_1);
			Shadow.aString53 = MECType.aClass83_103.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 180;
			GlFramebuffer.anInt4590 = 89;
		} else {
			Shadow.aString53 = QuickChatCategoryType.aClass83_106.method2267(NativeBillboardFace.anInt3423) + Class4_Sub23.aClass76_39.method2113("details") + "%";
			GlFramebuffer.anInt4590 = 87;
		}
	}

	static void loadWorldList(Consumer<String> showError) {
		int result = Class4_Sub18.method2035();
		if (result == -1) {
			Shadow.aString53 = Class4_Sub6_Sub26.aClass83_108.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 90;
		} else if (worldListFull(result)) {
			showError.accept("worldlistfull");
			Huffman.method2932(1000);
		} else if (Class64_Sub1.aBoolean176) {
			Shadow.aString53 = Class16_Sub4_Sub2.aClass83_44.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 190;
			GlFramebuffer.anInt4590 = 90;
		} else {
			showError.accept("worldlistio_" + result);
			Huffman.method2932(1000);
		}
	}

	static void prepareLogin() {
		RequestManager.aStringArray20 = new String[Class4_Sub25.aClass197_1.anInt5738];
		Class16_Sub1_Sub1.aBooleanArray3 = new boolean[Ground.aClass93_4.anInt2890];
		ParticleEffector.WALL_ROTATION_FLAGS = new int[Ground.aClass93_4.anInt2890];
		for (int index = 0; index < Ground.aClass93_4.anInt2890; index++) {
			if (Ground.aClass93_4.method2430(index).anInt6668 == 0) {
				Class16_Sub1_Sub1.aBooleanArray3[index] = true;
				SpotAnimationType.anInt4998++;
			}
			ParticleEffector.WALL_ROTATION_FLAGS[index] = -1;
		}
		PcmPlayer.method2068();
		ColorImageCache.anInt4755 = TileLighting.aClass76_50.method2099("loginscreen");
		Class4_Sub10.aClass76_27.method2128(false);
		TextureCombinerOp.aClass76_54.method2128(true);
		GlGround.aClass76_60.method2128(true);
		Static209.aClass76_48.method2128(true);
		Class60.aClass76_23.method2128(true);
		TileLighting.aClass76_50.method2128(true);
		Isaac.aClass76_20.loadType = 2;
		ParticleType.aBoolean10 = true;
		Class36.aClass76_29.loadType = 2;
		Class4_Sub43.aClass76_99.loadType = 2;
		ParamTypeList.aClass76_87.loadType = 2;
		Static391.aClass76_91.loadType = 2;
		Class230.aClass76_90.loadType = 2;
		WorldMapElement.aClass76_16.loadType = 2;
		Class120.method4107(TextureOpBrightness.aClass50_Sub1_1.anInt3447, -1, -1, false);
		Shadow.aString53 = BzipDecompressor.aClass83_30.method2267(NativeBillboardFace.anInt3423);
		GlFramebuffer.anInt4590 = 95;
		Static1.anInt5 = 200;
	}

	static void finish() {
		Class95_Sub3_Sub1.method4994(true);
	}

	static boolean worldListFull(int result) {
		return result == 7 || result == 9;
	}
}
