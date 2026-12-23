package com.jagex.game.runetek5.client.bootstrap;

import com.jagex.game.runetek5.FixedFunctionSpecularPass;
import com.jagex.game.runetek5.botdetection.ReflectionCheck;
import com.jagex.game.runetek5.cache.node.lru.StructType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTexture;
import com.jagex.game.runetek5.config.midi.SoundBankCache;
import com.jagex.game.runetek5.deob.Class105;
import com.jagex.game.runetek5.deob.Class16_Sub2;
import com.jagex.game.runetek5.deob.Class16_Sub4_Sub3;
import com.jagex.game.runetek5.deob.Class173;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class204;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.deob.Class4_Sub29;
import com.jagex.game.runetek5.deob.Class70_Sub2;
import com.jagex.game.runetek5.deob.Class95;
import com.jagex.game.runetek5.deob.SpotAnimation;
import com.jagex.game.runetek5.deob.Static107;
import com.jagex.game.runetek5.deob.Static73;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.gl.GlCubeTexture;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.graphics.shader.Texture3DShaderGL;
import com.jagex.game.runetek5.js5.request.Js5ResourceRequest;
import java.util.function.Function;

/** Applies the two legacy launch protocols before the shell creates its canvas. */
public final class StartupParameters {

	private StartupParameters() {
	}

	public static void standalone(String[] args) {
		if (args.length != 4) {
			Class186.method4159("argument count");
		}
		Static107.anInt2335 = Integer.parseInt(args[0]);
		GlToolkit.aClass219_2 = SoundBankCache.MODE_WHERE_WTQA;
		if (args[1].equals("live")) {
			Class95.aClass117_9 = Js5ResourceRequest.aClass117_4;
		} else if (args[1].equals("rc")) {
			Class95.aClass117_9 = Class204.aClass117_6;
		} else if (args[1].equals("wip")) {
			Class95.aClass117_9 = Texture3DShaderGL.aClass117_1;
		} else {
			Class186.method4159("modewhat");
		}
		NativeBillboardFace.anInt3423 = Static73.method1357(args[2]);
		if (NativeBillboardFace.anInt3423 == -1) {
			if (args[2].equals("english")) {
				NativeBillboardFace.anInt3423 = 0;
			} else if (args[2].equals("german")) {
				NativeBillboardFace.anInt3423 = 1;
			} else {
				Class186.method4159("language");
			}
		}
		Class70_Sub2.aBoolean591 = false;
		Class105.aBoolean607 = false;
		if (args[3].equals("game0")) {
			DynamicWall.aClass121_3 = TextureOpTexture.aClass121_1;
		} else if (args[3].equals("game1")) {
			DynamicWall.aClass121_3 = FixedFunctionSpecularPass.WRITE_PING;
		} else {
			Class186.method4159("game");
		}
		Model.aBoolean573 = true;
		Class4_Sub29.aBoolean423 = true;
		ReflectionCheck.aString13 = "";
		ModelNormalsGL.anInt4373 = 0;
		GlCubeTexture.anInt3259 = 0;
		StructType.anInt5940 = DynamicWall.aClass121_3.anInt3570;
	}

	public static void applet(Function<String, String> parameter) {
		Static107.anInt2335 = Integer.parseInt(parameter.apply("worldid"));
		GlToolkit.aClass219_2 = Class190.method4222(Integer.parseInt(parameter.apply("modewhere")));
		if (!Class16_Sub4_Sub3.method3034(GlToolkit.aClass219_2) && Class222.aClass219_6 != GlToolkit.aClass219_2) {
			GlToolkit.aClass219_2 = Class222.aClass219_6;
		}
		Class95.aClass117_9 = Class173.method3983(Integer.parseInt(parameter.apply("modewhat")));
		if (Class95.aClass117_9 != Texture3DShaderGL.aClass117_1 && Class95.aClass117_9 != Class204.aClass117_6 && Class95.aClass117_9 != Js5ResourceRequest.aClass117_4) {
			Class95.aClass117_9 = Js5ResourceRequest.aClass117_4;
		}
		NativeBillboardFace.anInt3423 = optionalInt(parameter, "lang");
		Class105.aBoolean607 = "1".equals(parameter.apply("objecttag"));
		Class70_Sub2.aBoolean591 = "1".equals(parameter.apply("js"));
		Class183.aBoolean484 = "1".equals(parameter.apply("advert"));
		DynamicWall.aClass121_3 = "1".equals(parameter.apply("game"))
				? FixedFunctionSpecularPass.WRITE_PING : TextureOpTexture.aClass121_1;
		GlCubeTexture.anInt3259 = optionalInt(parameter, "affid");
		Class16_Sub2.aString45 = parameter.apply("quiturl");
		ReflectionCheck.aString13 = parameter.apply("settings");
		if (ReflectionCheck.aString13 == null) {
			ReflectionCheck.aString13 = "";
		}
		// An absent country leaves the current value intact.
		String country = parameter.apply("country");
		if (country != null) {
			ModelNormalsGL.anInt4373 = parseOrZero(country);
		}
		int colour = Integer.parseInt(parameter.apply("colourid"));
		StructType.anInt5940 = colourIndex(colour, SpotAnimation.aColorArray3.length);
		if (Integer.parseInt(parameter.apply("sitesettings_member")) == 1) {
			Model.aBoolean573 = true;
			Class4_Sub29.aBoolean423 = true;
		}
	}

	static int optionalInt(Function<String, String> parameter, String key) {
		try {
			return Integer.parseInt(parameter.apply(key));
		} catch (Exception ignored) {
			return 0;
		}
	}

	static int parseOrZero(String value) {
		try {
			return Integer.parseInt(value);
		} catch (NumberFormatException ignored) {
			return 0;
		}
	}

	static int colourIndex(int value, int paletteSize) {
		return value >= 0 && value < paletteSize ? value : 0;
	}
}
