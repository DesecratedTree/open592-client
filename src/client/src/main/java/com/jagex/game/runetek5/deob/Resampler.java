package com.jagex.game.runetek5.deob;

import com.jagex.game.runetek5.client.window.Static458;
import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.graphics.texture.Class79;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub16;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub7;

import com.jagex.game.runetek5.botdetection.ReflectionCheck;
import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.cache.node.lru.StructType;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.client.loading.loader.Js5GroupLoader;
import com.jagex.game.runetek5.config.bas.BasType;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpColorGradient;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.graphics.JavaBillboardAttributes;
import com.jagex.game.runetek5.graphics.gl.GlCubeTexture;
import com.jagex.game.runetek5.graphics.model.GlModel;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.js5.Js5ResourceProvider;
import com.jagex.game.runetek5.sound.PcmResampler;
import com.jagex.game.runetek5.sound.jagtheora.MidiPcmStream;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import com.jagex.game.runetek5.toolkit.opengl.EffectManagerGL;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;

@OriginalClass("client!wd")
public final class Resampler {

	private final PcmResampler converter;

	@OriginalMember(owner = "client!wd", name = "<init>", descriptor = "(II)V")
	public Resampler(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1) {
		converter = new PcmResampler(arg0, arg1);
	}

	@OriginalMember(owner = "client!wd", name = "a", descriptor = "(IB)I")
	public int method5550(@OriginalArg(0) int arg0) {
		return converter.scalePosition(arg0);
	}

	@OriginalMember(owner = "client!wd", name = "a", descriptor = "([BI)[B")
	public byte[] method5551(@OriginalArg(0) byte[] arg0) {
		return converter.convert(arg0);
	}

	@OriginalMember(owner = "client!wd", name = "a", descriptor = "(II)I")
	public int method5552(@OriginalArg(1) int arg0) {
		return converter.scaleLength(arg0);
	}

	@OriginalMember(owner = "client!wd", name = "i", descriptor = "Lclient!gk;")
	public static final Class83 aClass83_148 = new Class83("Loading - please wait.", "Ladevorgang - bitte warte.", "Chargement en cours. Veuillez patienter.", "Carregando. Aguarde.");

	@OriginalMember(owner = "client!wd", name = "l", descriptor = "Z")
	public static boolean aBoolean676 = true;

	@OriginalMember(owner = "client!wd", name = "a", descriptor = "(IIII)V")
	public static void method5547(@OriginalArg(1) int arg0, @OriginalArg(2) int arg1, @OriginalArg(3) int arg2) {
		ParticleNode.aClass4_Sub12_Sub1_5.method2531(arg0);
		ParticleNode.aClass4_Sub12_Sub1_5.method2494(arg1);
		ParticleNode.aClass4_Sub12_Sub1_5.method2494(arg2);
	}

	@OriginalMember(owner = "client!wd", name = "a", descriptor = "(IIIIIIB)V")
	public static void method5548(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(2) int arg2, @OriginalArg(3) int arg3, @OriginalArg(4) int arg4, @OriginalArg(5) int arg5) {
		@Pc(11) int local11 = Js5GroupLoader.method4519(GlCubeTexture.anInt3256, arg0, Model.anInt6287);
		@Pc(17) int local17 = Js5GroupLoader.method4519(GlCubeTexture.anInt3256, arg5, Model.anInt6287);
		@Pc(23) int local23 = Js5GroupLoader.method4519(Class36.anInt2656, arg2, ItemType.anInt6186);
		@Pc(29) int local29 = Js5GroupLoader.method4519(Class36.anInt2656, arg3, ItemType.anInt6186);
		@Pc(38) int local38 = Js5GroupLoader.method4519(GlCubeTexture.anInt3256, arg0 + arg4, Model.anInt6287);
		@Pc(47) int local47 = Js5GroupLoader.method4519(GlCubeTexture.anInt3256, arg5 - arg4, Model.anInt6287);
		for (@Pc(49) int local49 = local11; local49 < local38; local49++) {
			BasType.method3640(local23, arg1, local29, Class4_Sub6_Sub7.anIntArrayArray21[local49]);
		}
		for (@Pc(69) int local69 = local17; local69 > local47; local69--) {
			BasType.method3640(local23, arg1, local29, Class4_Sub6_Sub7.anIntArrayArray21[local69]);
		}
		@Pc(92) int local92 = Js5GroupLoader.method4519(Class36.anInt2656, arg2 + arg4, ItemType.anInt6186);
		@Pc(101) int local101 = Js5GroupLoader.method4519(Class36.anInt2656, arg3 - arg4, ItemType.anInt6186);
		for (@Pc(111) int local111 = local38; local111 <= local47; local111++) {
			@Pc(117) int[] local117 = Class4_Sub6_Sub7.anIntArrayArray21[local111];
			BasType.method3640(local23, arg1, local92, local117);
			BasType.method3640(local101, arg1, local29, local117);
		}
	}

	@OriginalMember(owner = "client!wd", name = "a", descriptor = "(Ljava/lang/String;I)V")
	public static void method5549(@OriginalArg(0) String arg0) {
		if (arg0 == null) {
			return;
		}
		if (arg0.startsWith("*")) {
			arg0 = arg0.substring(1);
		}
		@Pc(20) String local20 = Class79.method4868(arg0);
		if (local20 == null) {
			return;
		}
		for (@Pc(25) int local25 = 0; local25 < Component.anInt6823; local25++) {
			@Pc(31) String local31 = GLBillowTextureData.aStringArray27[local25];
			if (local31.startsWith("*")) {
				local31 = local31.substring(1);
			}
			local31 = Class79.method4868(local31);
			if (local31 != null && local31.equals(local20)) {
				Component.anInt6823--;
				for (@Pc(55) int local55 = local25; local55 < Component.anInt6823; local55++) {
					GLBillowTextureData.aStringArray27[local55] = GLBillowTextureData.aStringArray27[local55 + 1];
					Static102.aStringArray7[local55] = Static102.aStringArray7[local55 + 1];
					Class4_Sub1_Sub17.aStringArray26[local55] = Class4_Sub1_Sub17.aStringArray26[local55 + 1];
					GpuPointLight.aStringArray11[local55] = GpuPointLight.aStringArray11[local55 + 1];
					EffectManagerGL.aBooleanArray20[local55] = EffectManagerGL.aBooleanArray20[local55 + 1];
				}
				Class4_Sub1_Sub9.anInt3027 = MusicPatch.anInt5640;
				PingWorker.method5476(TextureOpColorGradient.aClass215_19);
				ParticleNode.aClass4_Sub12_Sub1_5.method2551(JavaBillboardAttributes.method3856(arg0));
				ParticleNode.aClass4_Sub12_Sub1_5.method2518(arg0);
				break;
			}
		}
	}

	@OriginalMember(owner = "client!wd", name = "a", descriptor = "(BLjava/lang/String;)V")
	public static void method5553(@OriginalArg(1) String arg0) {
		ReflectionCheck.aString13 = arg0;
		if (Class126.aClass66_4.anApplet1 == null) {
			return;
		}
		try {
			@Pc(18) String local18 = Class126.aClass66_4.anApplet1.getParameter("cookieprefix");
			@Pc(23) String local23 = Class126.aClass66_4.anApplet1.getParameter("cookiehost");
			@Pc(38) String local38 = local18 + "settings=" + arg0 + "; version=1; path=/; domain=" + local23;
			if (arg0.length() == 0) {
				local38 = local38 + "; Expires=Thu, 01-Jan-1970 00:00:00 GMT; Max-Age=0";
			} else {
				local38 = local38 + "; Expires=" + GlModel.method2805(Class168.now() + 94608000000L) + "; Max-Age=" + 94608000L;
			}
			Static458.method2592("document.cookie=\"" + local38 + "\"", Class126.aClass66_4.anApplet1);
		} catch (@Pc(87) Throwable local87) {
		}
	}

	@OriginalMember(owner = "client!wd", name = "a", descriptor = "(Lclient!fs;Lclient!dv;Lclient!fs;Lclient!fs;B)Z")
	public static boolean method5554(@OriginalArg(0) Js5ResourceProvider arg0, @OriginalArg(1) MidiPcmStream arg1, @OriginalArg(2) Js5ResourceProvider arg2, @OriginalArg(3) Js5ResourceProvider arg3) {
		Class4_Sub6_Sub16.aClass76_43 = arg3;
		StructType.aClass76_75 = arg2;
		FluType.aClass76_85 = arg0;
		MapSpriteType.aClass4_Sub15_Sub1_1 = arg1;
		return true;
	}
}
