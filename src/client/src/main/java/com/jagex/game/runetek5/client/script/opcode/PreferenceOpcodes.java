package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.cursor.CursorFeature;
import com.jagex.game.runetek5.JavaThreadResource;
import com.jagex.game.runetek5.OpenGLArbTextureCubeMapGenerator;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.cursor.CursorSettings;
import com.jagex.game.runetek5.client.script.ScriptDisplayOptions;
import com.jagex.game.runetek5.config.material.texture.TextureType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpSquareWaveform;
import com.jagex.game.runetek5.config.struct.StructTypeList;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class133;
import com.jagex.game.runetek5.deob.Class21;
import com.jagex.game.runetek5.deob.RuntimeException_Sub1;
import com.jagex.game.runetek5.deob.Static167;
import com.jagex.game.runetek5.deob.Static32;
import com.jagex.game.runetek5.deob.client;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.graphics.shader.Class210;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.sign.SignLink;
import com.jagex.game.runetek5.toolkit.opengl.effect.BreakingWaterEffect;
import jagex3.jagmisc.jagmisc;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class PreferenceOpcodes {
	private PreferenceOpcodes() {
	}

	static void set(int opcode) {
		int local157;
		boolean local1313;
		if (opcode == 6001) {
			local157 = ScriptDisplayOptions.clamp(intStack[--intStackPtr], 1, 4);
			TextureOpBrightness.aClass50_Sub1_1.anInt3436 = local157;
			PathingEntity.method4744();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6002) {
			TextureOpBrightness.aClass50_Sub1_1.method2859(ScriptDisplayOptions.isTrue(intStack[--intStackPtr]));
			PathingEntity.method4744();
			OpenGLArbTextureCubeMapGenerator.method3238();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6003) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean306 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			OpenGLArbTextureCubeMapGenerator.method3238();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6005) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean305 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			PathingEntity.method4744();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6006) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean296 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			MonoStereoData.aClass19_16.setShrinkTextures(!TextureOpBrightness.aClass50_Sub1_1.aBoolean296);
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6007) {
			TextureOpBrightness.aClass50_Sub1_1.anInt3433 = intStack[--intStackPtr];
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6008) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean295 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6009) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean293 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			PathingEntity.method4744();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6010) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean302 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6011) {
			local157 = ScriptDisplayOptions.inRangeOrDefault(intStack[--intStackPtr], 0, 2, 0);
			TextureOpBrightness.aClass50_Sub1_1.method2852(Packet.anInt2973, local157);
			PathingEntity.method4744();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6012) {
			TextureOpBrightness.aClass50_Sub1_1.method2855(ScriptDisplayOptions.isTrue(intStack[--intStackPtr]), Packet.anInt2973);
			Class16_Sub4_Sub2.method2149();
			Class133.method3355();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6014) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean294 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			PathingEntity.method4744();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6015) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean298 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			PathingEntity.method4744();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6016) {
			local157 = ScriptDisplayOptions.inRangeOrDefault(intStack[--intStackPtr], 0, 2, 0);
			TextureOpBrightness.aClass50_Sub1_1.anInt3440 = local157;
			ParticleList.method3551(Packet.anInt2973);
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			return;
		}
		if (opcode == 6017) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean291 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			Static167.method2740();
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6018) {
			local157 = ScriptDisplayOptions.clamp(intStack[--intStackPtr], 0, 127);
			TextureOpBrightness.aClass50_Sub1_1.anInt3448 = local157;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6019) {
			local157 = ScriptDisplayOptions.clamp(intStack[--intStackPtr], 0, 255);
			if (local157 != TextureOpBrightness.aClass50_Sub1_1.anInt3439) {
				if (TextureOpBrightness.aClass50_Sub1_1.anInt3439 == 0 && JavaThreadResource.mapBuildLevel != -1) {
					Static32.method625(local157, JavaThreadResource.mapBuildLevel, TextureCombinerOp.aClass76_54);
					TextureOpSquareWaveform.aBoolean666 = false;
				} else if (local157 == 0) {
					StructTypeList.method1986();
					TextureOpSquareWaveform.aBoolean666 = false;
				} else {
					Class21.method522(local157);
				}
				TextureOpBrightness.aClass50_Sub1_1.anInt3439 = local157;
			}
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6020) {
			local157 = ScriptDisplayOptions.clamp(intStack[--intStackPtr], 0, 127);
			TextureOpBrightness.aClass50_Sub1_1.anInt3449 = local157;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6021) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean309 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			OpenGLArbTextureCubeMapGenerator.method3238();
			return;
		}
		if (opcode == 6023) {
			local157 = ScriptDisplayOptions.clamp(intStack[--intStackPtr], 0, 2);
			local1313 = false;
			if (BreakingWaterEffect.anInt1503 < 96) {
				local157 = 0;
				local1313 = true;
			}
			HashTable.method2673(local157);
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			intStack[intStackPtr++] = local1313 ? 0 : 1;
			return;
		}
		if (opcode == 6024) {
			local157 = ScriptDisplayOptions.inRangeOrDefault(intStack[--intStackPtr], 0, 2, 0);
			TextureOpBrightness.aClass50_Sub1_1.anInt3442 = local157;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			return;
		}
		if (opcode == 6025) {
			local157 = ScriptDisplayOptions.inRangeOrDefault(intStack[--intStackPtr], 0, client.method898(BreakingWaterEffect.anInt1503), 0);
			TextureOpBrightness.aClass50_Sub1_1.anInt3434 = local157;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6027) {
			local157 = ScriptDisplayOptions.inRangeOrDefault(intStack[--intStackPtr], 0, 1, 0);
			Class210.method4772(ScriptDisplayOptions.isTrue(local157));
			return;
		}
		if (opcode == 6028) {
			CursorFeature.setFromScript(ScriptDisplayOptions.isNonZero(intStack[--intStackPtr]));
			return;
		}
		if (opcode == 6029) {
			TextureOpBrightness.aClass50_Sub1_1.anInt3433 = intStack[--intStackPtr];
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			return;
		}
		if (opcode == 6030) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean289 = ScriptDisplayOptions.isNonZero(intStack[--intStackPtr]);
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			PathingEntity.method4744();
			return;
		}
		if (opcode == 6031) {
			local157 = ScriptDisplayOptions.inRangeOrDefault(intStack[--intStackPtr], 0, 3, 2);
			ParticleList.method3551(local157);
			return;
		}
		if (opcode == 6032) {
			local157 = ScriptDisplayOptions.inRangeOrDefault(intStack[--intStackPtr], 0, 3, 2);
			TextureOpBrightness.aClass50_Sub1_1.anInt3445 = local157;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6033) {
			local157 = ScriptDisplayOptions.inRangeOrDefault(intStack[--intStackPtr], 0, 4, 2);
			TextureOpBrightness.aClass50_Sub1_1.anInt3437 = local157;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			return;
		}
		if (opcode == 6034) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean307 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			Class16_Sub4_Sub2.method2149();
			RuntimeException_Sub1.aBoolean425 = false;
			return;
		}
		if (opcode == 6035) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean308 = ScriptDisplayOptions.isTrue(intStack[--intStackPtr]);
			PathingEntity.method4744();
			OpenGLArbTextureCubeMapGenerator.method3238();
			return;
		}
		throw new IllegalStateException();
	}

	static void get(int opcode) {
		if (opcode == 6101) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3436;
			return;
		}
		if (opcode == 6102) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.method2857(Packet.anInt2973) ? 1 : 0;
			return;
		}
		if (opcode == 6103) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean306 ? 1 : 0;
			return;
		}
		if (opcode == 6105) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean305 ? 1 : 0;
			return;
		}
		if (opcode == 6106) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean296 ? 1 : 0;
			return;
		}
		if (opcode == 6107) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3433;
			return;
		}
		if (opcode == 6108) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean295 ? 1 : 0;
			return;
		}
		if (opcode == 6109) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean293 ? 1 : 0;
			return;
		}
		if (opcode == 6110) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean302 ? 1 : 0;
			return;
		}
		if (opcode == 6111) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.method2850(Packet.anInt2973);
			return;
		}
		if (opcode == 6112) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.method2854(Packet.anInt2973) ? 1 : 0;
			return;
		}
		if (opcode == 6114) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean294 ? 1 : 0;
			return;
		}
		if (opcode == 6115) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean298 ? 1 : 0;
			return;
		}
		if (opcode == 6116) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3440;
			return;
		}
		if (opcode == 6117) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean291 ? 1 : 0;
			return;
		}
		if (opcode == 6118) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3448;
			return;
		}
		if (opcode == 6119) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3439;
			return;
		}
		if (opcode == 6120) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3449;
			return;
		}
		if (opcode == 6121) {
			intStack[intStackPtr++] = MonoStereoData.aClass19_16.supportsAntiAliasing() ? 1 : 0;
			return;
		}
		if (opcode == 6123) {
			intStack[intStackPtr++] = TextureType.method3279();
			return;
		}
		if (opcode == 6124) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3442;
			return;
		}
		if (opcode == 6125) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3434;
			return;
		}
		if (opcode == 6126) {
			intStack[intStackPtr++] = MonoStereoData.aClass19_16.method4252() ? 1 : 0;
			return;
		}
		if (opcode == 6127) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean300 ? 1 : 0;
			return;
		}
		if (opcode == 6128) {
			intStack[intStackPtr++] = CursorSettings.isEnabled() ? 1 : 0;
			return;
		}
		if (opcode == 6129) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3433;
			return;
		}
		if (opcode == 6130) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean289 ? 1 : 0;
			return;
		}
		if (opcode == 6131) {
			intStack[intStackPtr++] = Packet.anInt2973;
			return;
		}
		if (opcode == 6132) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3445;
			return;
		}
		if (opcode == 6133) {
			intStack[intStackPtr++] = SignLink.anInt1987 == 1 || SignLink.anInt1987 == 4 ? 1 : 0;
			return;
		}
		if (opcode == 6134) {
			intStack[intStackPtr++] = client.method898(BreakingWaterEffect.anInt1503);
			return;
		}
		if (opcode == 6135) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.anInt3437;
			return;
		}
		if (opcode == 6136) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean307 ? 1 : 0;
			return;
		}
		if (opcode == 6137) {
			boolean local5679 = true;
			try {
				local5679 = jagmisc.getTotalPhysicalMemory() > 268435456L;
			} catch (Throwable local5689) {
			}
			intStack[intStackPtr++] = local5679 ? 1 : 0;
			return;
		}
		throw new IllegalStateException();
	}

	static void toggle(int opcode) {
		if (opcode == 6600) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean303 = intStack[--intStackPtr] == 1;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			return;
		}
		if (opcode == 6601) {
			intStack[intStackPtr++] = TextureOpBrightness.aClass50_Sub1_1.aBoolean303 ? 1 : 0;
			return;
		}
		throw new IllegalStateException();
	}
}
