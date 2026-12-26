package com.jagex.game.runetek5.client.console;
import com.jagex.game.runetek5.graphics.shader.Class210;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.config.material.texture.TextureType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.deob.Class249;
import com.jagex.game.runetek5.deob.Class60;
import com.jagex.game.runetek5.deob.RuntimeException_Sub1;
import com.jagex.game.runetek5.deob.Static441;
import com.jagex.game.runetek5.deob.Static449;
import com.jagex.game.runetek5.deob.client;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.toolkit.opengl.effect.BreakingWaterEffect;
import org.openrs2.deob.annotation.Pc;

final class GraphicsCommands {

	private GraphicsCommands() {
	}

	static boolean execute(String command) {
		if (command.equalsIgnoreCase("ot")) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean293 = !TextureOpBrightness.aClass50_Sub1_1.aBoolean293;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			PathingEntity.method4744();
			Static441.method5568("ot=" + TextureOpBrightness.aClass50_Sub1_1.aBoolean293);
			return true;
		}
		if (command.equalsIgnoreCase("gb")) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean289 = !TextureOpBrightness.aClass50_Sub1_1.aBoolean289;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			PathingEntity.method4744();
			Static441.method5568("gb=" + TextureOpBrightness.aClass50_Sub1_1.aBoolean289);
			return true;
		}
		@Pc(568) int shadows;
		if (command.startsWith("shadows")) {
			if (command.length() < 8) {
				Static441.method5568("Invalid shadows value");
				return true;
			}
			@Pc(558) String argument = command.substring(8);
			shadows = Class60.method1590(argument) ? ParticleProducerType.method3113(argument) : -1;
			if (shadows >= 0 && shadows <= 2) {
				TextureOpBrightness.aClass50_Sub1_1.method2852(Packet.anInt2973, shadows);
				TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
				RuntimeException_Sub1.aBoolean425 = false;
				PathingEntity.method4744();
				Static441.method5568("shadows=" + shadows);
				return true;
			}
			Static441.method5568("Invalid shadows value");
			return true;
		}
		if (command.startsWith("textures")) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean307 = !TextureOpBrightness.aClass50_Sub1_1.aBoolean307;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			Class16_Sub4_Sub2.method2149();
			PathingEntity.method4744();
			Static441.method5568("textures=" + TextureOpBrightness.aClass50_Sub1_1.aBoolean307);
			return true;
		}
		if (command.startsWith("setba")) {
			if (command.length() < 6) {
				Static441.method5568("Invalid buildarea value");
				return true;
			}
			int value = ParticleProducerType.method3113(command.substring(6));
			if (value >= 0 && value <= client.method898(BreakingWaterEffect.anInt1503)) {
				TextureOpBrightness.aClass50_Sub1_1.anInt3434 = value;
				TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
				RuntimeException_Sub1.aBoolean425 = false;
				Static441.method5568("maxbuildarea=" + TextureOpBrightness.aClass50_Sub1_1.anInt3434);
				return true;
			}
			Static441.method5568("Invalid buildarea value");
			return true;
		}
		if (command.startsWith("setparticles")) {
			if (command.length() < 13) {
				Static441.method5568("Invalid particles value");
				return true;
			}
			HashTable.method2673(ParticleProducerType.method3113(command.substring(13)));
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
			RuntimeException_Sub1.aBoolean425 = false;
			Static441.method5568("particles=" + TextureType.method3279());
			return true;
		}
		if (command.startsWith("rect_debug")) {
			if (command.length() < 10) {
				Static441.method5568("Invalid rect_debug value");
				return true;
			}
			GlGround.lastSentMouseX = ParticleProducerType.method3113(command.substring(10).trim());
			Static441.method5568("rect_debug=" + GlGround.lastSentMouseX);
			return true;
		}
		if (command.equalsIgnoreCase("qa_op_test")) {
			Class249.aBoolean626 = true;
			Static441.method5568("qa_op_test=" + Class249.aBoolean626);
			return true;
		}
		if (command.equalsIgnoreCase("clipcomponents")) {
			Static449.aBoolean688 = !Static449.aBoolean688;
			Static441.method5568("clipcomponents=" + Static449.aBoolean688);
			return true;
		}
		if (command.startsWith("bloom")) {
			@Pc(812) boolean bloomEnabled = MonoStereoData.aClass19_16.method4301();
			if (Class210.method4772(!bloomEnabled)) {
				if (!bloomEnabled) {
					Static441.method5568("Bloom enabled");
					return true;
				}
				Static441.method5568("Bloom disabled");
				return true;
			}
			Static441.method5568("Failed to enable bloom");
			return true;
		}
		return false;
	}
}
