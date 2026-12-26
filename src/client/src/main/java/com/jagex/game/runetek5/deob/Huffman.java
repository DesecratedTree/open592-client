package com.jagex.game.runetek5.deob;
import com.jagex.game.runetek5.graphics.map.worldmap.Class4_Sub3;
import com.jagex.game.runetek5.scene.Class243;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub23;

import com.jagex.game.runetek5.scene.tile.Class16_Sub3;

import com.jagex.game.runetek5.scene.tile.Class16;

import com.jagex.game.runetek5.JavaThreadResource;
import com.jagex.game.runetek5.LegacyMouseManager;
import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.client.runelite.GameStateHook;
import com.jagex.game.runetek5.config.idktype.IDKTypeList;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteTypeList;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.param.ParamTypeList;
import com.jagex.game.runetek5.config.sequence.PathingEntitySequence;
import com.jagex.game.runetek5.encoding.HuffmanCodec;
import com.jagex.game.runetek5.entity.pathingentity.player.PlayerAppearance;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.toolkit.opengl.EffectManagerGL;
import com.jagex.game.runetek5.toolkit.opengl.OpenGLTextureCache;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;
import com.jagex.game.runetek5.tools.Isaac;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;

@OriginalClass("client!ji")
public final class Huffman {
	private final HuffmanCodec codec;

	@OriginalMember(owner = "client!ji", name = "<init>", descriptor = "([B)V")
	public Huffman(@OriginalArg(0) byte[] arg0) {
		codec = new HuffmanCodec(arg0);
	}

	@OriginalMember(owner = "client!ji", name = "a", descriptor = "([BI[BIII)I")
	public int method2933(@OriginalArg(0) byte[] arg0, @OriginalArg(1) int arg1, @OriginalArg(2) byte[] arg2, @OriginalArg(4) int arg3, @OriginalArg(5) int arg4) {
		return codec.decode(arg0, arg4, arg2, arg1, arg3);
	}

	@OriginalMember(owner = "client!ji", name = "a", descriptor = "([BIBI[BI)I")
	public int method2935(@OriginalArg(0) byte[] arg0, @OriginalArg(1) int arg1, @OriginalArg(3) int arg2, @OriginalArg(4) byte[] arg3, @OriginalArg(5) int arg4) {
		return codec.encode(arg0, arg2, arg4, arg3, arg1);
	}

	@OriginalMember(owner = "client!ji", name = "g", descriptor = "[I")
	public static final int[] anIntArray233 = new int[14];

	@OriginalMember(owner = "client!ji", name = "h", descriptor = "Lclient!gk;")
	public static final Class83 aClass83_74 = new Class83("K", "T", "K", "K");

	@OriginalMember(owner = "client!ji", name = "m", descriptor = "I")
	public static int anInt3559 = 0;

	@OriginalMember(owner = "client!ji", name = "n", descriptor = "Lclient!bg;")
	public static final Class22 aClass22_159 = new Class22(16, -1);

	@OriginalMember(owner = "client!ji", name = "o", descriptor = "I")
	public static int anInt3560 = 0;

	@OriginalMember(owner = "client!ji", name = "a", descriptor = "(BI)V")
	public static void method2932(@OriginalArg(1) int arg0) {
		if (arg0 == VertexDeclarationComponent.anInt6667) {
			return;
		}
		if (VertexDeclarationComponent.anInt6667 == 0) {
			Class4_Sub6_Sub23.method3676();
		}
		if (arg0 == 40) {
			Class145_Sub1.method5617();
		}
		if (arg0 != 40 && IDKTypeList.aClass11_6 != null) {
			IDKTypeList.aClass11_6.method138();
			IDKTypeList.aClass11_6 = null;
		}
		if (VertexDeclarationComponent.anInt6667 == 25 || VertexDeclarationComponent.anInt6667 == 28) {
			Isaac.aClass76_20.loadType = 2;
			Class36.aClass76_29.loadType = 2;
			Class4_Sub43.aClass76_99.loadType = 2;
			ParamTypeList.aClass76_87.loadType = 2;
			Static391.aClass76_91.loadType = 2;
			Class230.aClass76_90.loadType = 2;
			WorldMapElement.aClass76_16.loadType = 2;
		}
		if (arg0 == 25 || arg0 == 28) {
			PathingEntitySequence.anInt5144 = 0;
			KeyRecordEntry.anInt448 = 1;
			PlayerAppearance.anInt883 = 0;
			TextureOpIrregularBricks.lastMiscUpdateTick = 0;
			Terrain.anInt7298 = 1;
			Class4_Sub7.method633(true);
			Isaac.aClass76_20.loadType = 1;
			Class36.aClass76_29.loadType = 1;
			Class4_Sub43.aClass76_99.loadType = 1;
			ParamTypeList.aClass76_87.loadType = 1;
			Static391.aClass76_91.loadType = 1;
			Class230.aClass76_90.loadType = 1;
			WorldMapElement.aClass76_16.loadType = 1;
		}
		if (arg0 == 25 || arg0 == 10) {
			Class30.method744();
		}
		if (arg0 == 5) {
			MapSpriteTypeList.method5592(MonoStereoData.aClass19_16, GlGround.aClass76_60);
		} else {
			LegacyMouseManager.method4834();
		}
		@Pc(135) boolean local135 = arg0 == 5 || arg0 == 10 || arg0 == 28;
		@Pc(148) boolean local148 = VertexDeclarationComponent.anInt6667 == 5 || VertexDeclarationComponent.anInt6667 == 10 || VertexDeclarationComponent.anInt6667 == 28;
		if (local135 != local148) {
			if (local135) {
				JavaThreadResource.mapBuildLevel = EffectManagerGL.anInt6866;
				if (TextureOpBrightness.aClass50_Sub1_1.anInt3439 == 0) {
					Class16_Sub3.method724();
				} else {
					Class243.method5258(TextureOpBrightness.aClass50_Sub1_1.anInt3439, TextureCombinerOp.aClass76_54, EffectManagerGL.anInt6866);
				}
				MECType.aClass255_2.writeLoggedIn(false);
			} else {
				Class16_Sub3.method724();
				MECType.aClass255_2.writeLoggedIn(true);
			}
		}
		if (arg0 == 25 || arg0 == 28 || arg0 == 40) {
			MonoStereoData.aClass19_16.method4281();
		}
		VertexDeclarationComponent.anInt6667 = arg0;
		GameStateHook.post(arg0);
	}

	@OriginalMember(owner = "client!ji", name = "a", descriptor = "(IIIII)V")
	public static void method2934(@OriginalArg(0) int arg0, @OriginalArg(2) int arg1, @OriginalArg(3) int arg2, @OriginalArg(4) int arg3) {
		if (TextureOpBrightness.aClass50_Sub1_1.anInt3448 != 0 && arg1 != 0 && Class16.anInt6886 < 50 && arg0 != -1) {
			OpenGLTextureCache.aClass269Array1[Class16.anInt6886++] = new Class269((byte) 1, arg0, arg1, arg3, arg2, 0);
		}
	}

	@OriginalMember(owner = "client!ji", name = "b", descriptor = "(I)Lclient!aq;")
	public static Class4_Sub3 method2937() {
		if (Static148.worldMapCategories == null || Static308.aClass63_1 == null) {
			return null;
		}
		for (@Pc(16) Class4_Sub3 local16 = (Class4_Sub3) Static308.aClass63_1.method1612(); local16 != null; local16 = (Class4_Sub3) Static308.aClass63_1.method1612()) {
			@Pc(24) MECType local24 = Static148.MECTYPE_LIST.method4124(local16.anInt234);
			if (local24 != null && local24.aBoolean448 && local24.method3778(Static148.PLAYER_VAR_PROVIDER)) {
				return local16;
			}
		}
		return null;
	}

	@OriginalMember(owner = "client!ji", name = "a", descriptor = "(IIIIIII)I")
	public static int method2938(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(2) int arg2, @OriginalArg(3) int arg3, @OriginalArg(5) int arg4, @OriginalArg(6) int arg5) {
		@Pc(3) int local3 = arg1 & 0x3;
		if ((arg4 & 0x1) == 1) {
			@Pc(16) int local16 = arg5;
			arg5 = arg2;
			arg2 = local16;
		}
		if (local3 == 0) {
			return arg0;
		} else if (local3 == 1) {
			return arg3;
		} else if (local3 == 2) {
			return 1 + 7 - arg5 - arg0;
		} else {
			return 1 + 7 - arg2 - arg3;
		}
	}
}
