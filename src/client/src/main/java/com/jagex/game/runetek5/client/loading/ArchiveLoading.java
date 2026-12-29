package com.jagex.game.runetek5.client.loading;
import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.graphics.texture.Class4_Sub10;
import com.jagex.game.runetek5.graphics.texture.Class6_Sub2;
import com.jagex.game.runetek5.graphics.shader.Class267;

import com.jagex.game.runetek5.ByteArrayWrapper;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.config.bas.BasType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTexture;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.param.ParamTypeList;
import com.jagex.game.runetek5.config.staticelements.StaticElements;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub1;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5;
import com.jagex.game.runetek5.deob.Class170;
import com.jagex.game.runetek5.scene.light.Class191;
import com.jagex.game.runetek5.deob.Class193;
import com.jagex.game.runetek5.deob.Class208;
import com.jagex.game.runetek5.deob.Class230;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Class36;
import com.jagex.game.runetek5.graphics.texture.Class48;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub6_Sub2;
import com.jagex.game.runetek5.deob.Class4_Sub23;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub12;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub4;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub7;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.deob.Class60;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.scene.render.Class70_Sub2;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.deob.Static107;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.deob.Static209;
import com.jagex.game.runetek5.deob.Static283;
import com.jagex.game.runetek5.deob.Static312;
import com.jagex.game.runetek5.deob.Static366;
import com.jagex.game.runetek5.deob.Static391;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBlend;
import com.jagex.game.runetek5.deob.TileLighting;
import com.jagex.game.runetek5.entity.pathingentity.EasedAngle;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.NativeLibraries;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.js5.request.RequestManager;
import com.jagex.game.runetek5.client.config.LaunchConfig;
import com.jagex.game.runetek5.client.network.ArchiveLayout;
import com.jagex.game.runetek5.scene.CollisionMap;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.tools.Isaac;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;
import java.util.function.Consumer;
import org.openrs2.deob.annotation.Pc;

final class ArchiveLoading {

	private ArchiveLoading() {
	}

	static void prepareMemory() {
		@Pc(47) Runtime runtime = Runtime.getRuntime();
		int usedKb = (int) ((runtime.totalMemory() - runtime.freeMemory()) / 1024L);
		@Pc(60) long now = Class168.now();
		if (Class16_Sub1_Sub1.aLong17 == 0L) {
			Class16_Sub1_Sub1.aLong17 = now;
		}
		if (usedKb > 16384 && now - Class16_Sub1_Sub1.aLong17 < 5000L) {
			if (now - StaticElements.aLong190 > 1000L) {
				System.gc();
				StaticElements.aLong190 = now;
			}
			Shadow.aString53 = Static107.aClass83_40.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 5;
		} else {
			Shadow.aString53 = Shadow.aClass83_111.method2267(NativeBillboardFace.anInt3423);
			Static1.anInt5 = 10;
			GlFramebuffer.anInt4590 = 5;
		}
	}

	static void createCollisionMaps() {
		for (int plane = 0; plane < 4; plane++) {
			PlayerVarDomain.aClass213Array1[plane] = Class267.method5622(Static283.anInt5187, GLBillowTextureData.anInt5666);
		}
		Shadow.aString53 = Class4_Sub1_Sub11.aClass83_61.method2267(NativeBillboardFace.anInt3423);
		GlFramebuffer.anInt4590 = 10;
		Static1.anInt5 = 20;
	}

	static void registerArchives() {
		if (Class64_Sub1.aClass159_1 == null) {
			Class64_Sub1.aClass159_1 = new RequestManager(MECType.aClass255_2, Class70_Sub2.aClass254_3);
		}
		if (Class64_Sub1.aClass159_1.method3814()) {
			Static395.aClass76_92 = RequestManager.method3820(false, 0, true);
			Class193.aClass76_69 = RequestManager.method3820(false, 1, true);
			Isaac.aClass76_20 = RequestManager.method3820(false, 2, true);
			TileLighting.aClass76_50 = RequestManager.method3820(false, 3, true);
			Class4_Sub6_Sub4.aClass76_19 = RequestManager.method3820(false, 4, true);
			Class4_Sub10.aClass76_27 = RequestManager.method3820(true, 5, true);
			TextureCombinerOp.aClass76_54 = RequestManager.method3820(true, 6, false);
			CollisionMap.aClass76_82 = RequestManager.method3820(false, 7, true);
			GlGround.aClass76_60 = RequestManager.method3820(false, 8, true);
			TextureOpTexture.aClass76_44 = RequestManager.method3820(false, 9, true);
			Class60.aClass76_23 = RequestManager.method3820(false, 10, true);
			Class170.aClass76_55 = RequestManager.method3820(false, 11, true);
			TextureOpBlend.aClass76_45 = RequestManager.method3820(false, 12, true);
			Static209.aClass76_48 = RequestManager.method3820(false, 13, true);
			Static312.aClass76_66 = RequestManager.method3820(false, 14, false);
			Class208.aClass76_79 = RequestManager.method3820(false, 15, true);
			Class4_Sub43.aClass76_99 = RequestManager.method3820(false, 16, true);
			Class36.aClass76_29 = RequestManager.method3820(false, 17, true);
			ParamTypeList.aClass76_87 = RequestManager.method3820(false, 18, true);
			Static391.aClass76_91 = RequestManager.method3820(false, 19, true);
			Class230.aClass76_90 = RequestManager.method3820(false, 20, true);
			WorldMapElement.aClass76_16 = RequestManager.method3820(false, 21, true);
			SpotAnimation.aClass76_17 = RequestManager.method3820(false, 22, true);
			Class4_Sub23.aClass76_39 = RequestManager.method3820(true, 23, true);
			Class48.aClass76_70 = RequestManager.method3820(false, 24, true);
			ByteArrayWrapper.aClass76_11 = RequestManager.method3820(false, 25, true);
			Shadow.aClass76_61 = RequestManager.method3820(true, 26, true);
			Class16_Sub1_Sub6.aClass76_98 = RequestManager.method3820(false, 27, true);
			Class6_Sub2.aClass76_2 = RequestManager.method3820(true, 28, true);
			Static366.aClass76_83 = RequestManager.method3820(false, 29, true);
			if (ArchiveLayout.optionalMissing(ArchiveLayout.NATIVE_ARCHIVE,
					Class64_Sub1.aClass159_1.archiveCount(), LaunchConfig.majulaProtocol())) {
				Static366.aClass76_100 = null;
				Class16_Sub4_Sub2.aClass143_Sub1Array1[ArchiveLayout.NATIVE_ARCHIVE] = null;
			} else {
				Static366.aClass76_100 = RequestManager.method3820(false, ArchiveLayout.NATIVE_ARCHIVE, true);
			}
			Shadow.aString53 = Class191.aClass83_117.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 15;
			Static1.anInt5 = 25;
		} else {
			Shadow.aString53 = Class4_Sub7.aClass83_18.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 12;
		}
	}

	static void prepareNatives() {
		// Index 30 is registered above; install and load its natives before
		// the other indexes and before any toolkit is created.
		if (NativeLibraries.prepare()) {
			try {
				NativeLibraries.load("jaclib");
			} catch (Throwable ignored) {
				// GlToolkit reports the missing native and falls back.
			}
			Shadow.aString53 = Class191.aClass83_117.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 18;
			Static1.anInt5 = 30;
		} else {
			Shadow.aString53 = Class4_Sub7.aClass83_18.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 16;
		}
	}

	static void checkUpdates() {
		int percent = 0;
		for (int archive = 0; archive < ArchiveLayout.DESKTOP_ARCHIVE_COUNT; archive++) {
			boolean omitted = ArchiveLayout.optionalMissing(archive, Class64_Sub1.aClass159_1.archiveCount(), LaunchConfig.majulaProtocol());
			int progress = omitted ? 100 : Class16_Sub4_Sub2.aClass143_Sub1Array1[archive].indexLoadPercentage();
			percent += ArchiveLayout.weightedProgress(progress, BasType.anIntArray307[archive]);
		}
		if (percent == 100) {
			Shadow.aString53 = Class16_Sub5.aClass83_135.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 20;
			Class4_Sub6_Sub12.method2373(GlGround.aClass76_60);
			Class4_Sub1_Sub6_Sub2.method3346(GlGround.aClass76_60);
			Static1.anInt5 = 40;
		} else {
			if (percent != 0) {
				Shadow.aString53 = Class4_Sub6_Sub7.aClass83_37.method2267(NativeBillboardFace.anInt3423) + percent + "%";
			}
			GlFramebuffer.anInt4590 = 20;
		}
	}

	static void loadDefaults(Consumer<byte[]> decodeDefaults) {
		if (Class6_Sub2.aClass76_2.method2116()) {
			decodeDefaults.accept(Class6_Sub2.aClass76_2.method2122(1));
			Shadow.aString53 = Class244.aClass83_145.method2267(NativeBillboardFace.anInt3423);
			GlFramebuffer.anInt4590 = 25;
			Static1.anInt5 = 50;
		} else {
			Shadow.aString53 = EasedAngle.aClass83_27.method2267(NativeBillboardFace.anInt3423) + Class6_Sub2.aClass76_2.method2112() + "%";
			GlFramebuffer.anInt4590 = 25;
		}
	}
}
