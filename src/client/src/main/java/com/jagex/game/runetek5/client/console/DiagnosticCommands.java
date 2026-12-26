package com.jagex.game.runetek5.client.console;

import com.jagex.game.runetek5.client.script.ClientScriptEngine;

import com.jagex.game.runetek5.cache.compression.GzipDecompressor;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.cache.node.lru.ParticleEffector;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub1;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.deob.FluType;
import com.jagex.game.runetek5.client.window.GameCanvas;
import com.jagex.game.runetek5.deob.Static277;
import com.jagex.game.runetek5.deob.Static441;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.toolkit.opengl.effect.BreakingWaterEffect;

final class DiagnosticCommands {

	private DiagnosticCommands() {
	}

	static boolean execute(String command) {
		if (command.startsWith("pc")) {
			PingWorker.method5476(GzipDecompressor.aClass215_69);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
			int start = ParticleNode.aClass4_Sub12_Sub1_5.currentPosition;
			int separator = command.indexOf(" ", 4);
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(command.substring(3, separator));
			Class16_Sub1_Sub6.method5359(command.substring(separator), ParticleNode.aClass4_Sub12_Sub1_5);
			ParticleNode.aClass4_Sub12_Sub1_5.method2545(ParticleNode.aClass4_Sub12_Sub1_5.currentPosition - start);
			return true;
		}
		if (command.equals("heap")) {
			Static441.method5568("Heap: " + BreakingWaterEffect.anInt1503 + "MB");
			return true;
		}
		if (command.equals("savevarcs")) {
			Class190.method4216();
			Static441.method5568("perm varcs saved");
			return true;
		}
		if (command.equals("scramblevarcs")) {
			for (int index = 0; index < ParticleEffector.WALL_ROTATION_FLAGS.length; index++) {
				if (Class16_Sub1_Sub1.aBooleanArray3[index]) {
					ParticleEffector.WALL_ROTATION_FLAGS[index] = (int) (Math.random() * 99999.0D);
					if (Math.random() > 0.5D) {
						ParticleEffector.WALL_ROTATION_FLAGS[index] *= -1;
					}
				}
			}
			Class190.method4216();
			Static441.method5568("perm varcs scrambled");
			return true;
		}
		if (command.equals("showcolmap")) {
			GlFramebuffer.aBoolean424 = true;
			Static277.method3932();
			Static441.method5568("colmap is shown");
			return true;
		}
		if (command.equals("hidecolmap")) {
			GlFramebuffer.aBoolean424 = false;
			Static277.method3932();
			Static441.method5568("colmap is hidden");
			return true;
		}
		if (command.equals("resetcache")) {
			Class244.method5485();
			Static441.method5568("Caches reset");
			return true;
		}
		if (command.equals("profilecpu")) {
			Static441.method5568(FluType.method4958() + "ms");
			return true;
		}
		if (command.startsWith("cpuusage")) {
			int value = Integer.parseInt(command.substring(9));
			if (value >= 0 && value <= 4) {
				TextureOpBrightness.aClass50_Sub1_1.anInt3437 = value;
			}
			Static441.method5568("cpuusage=" + TextureOpBrightness.aClass50_Sub1_1.anInt3437);
			return true;
		}
		if (command.startsWith("getclientvarpbit")) {
			int value = Integer.parseInt(command.substring(17));
			Static441.method5568("varpbit=" + Class4_Sub6_Sub24.aClass114_1.getVarBitValue(value));
			return true;
		}
		if (command.startsWith("getclientvarp")) {
			int value = Integer.parseInt(command.substring(14));
			Static441.method5568("varp=" + Class4_Sub6_Sub24.aClass114_1.getVarValueInt(value));
			return true;
		}
		if (command.startsWith("csprofileclear")) {
			ClientScriptEngine.profileClear();
			return true;
		}
		if (command.startsWith("csprofileoutputc")) {
			ClientScriptEngine.profileOutput();
			return true;
		}
		if (command.startsWith("csprofileoutputt")) {
			ClientScriptEngine.profileOutput();
			return true;
		}
		if (command.startsWith("texsize")) {
			int value = Integer.parseInt(command.substring(8));
			MonoStereoData.aClass19_16.setTextureSize(value);
			return true;
		}
		if (command.equals("soundstreamcount")) {
			Static441.method5568("Active streams: " + GameCanvas.aClass4_Sub15_Sub2_2.count());
			return true;
		}
		return false;
	}
}
