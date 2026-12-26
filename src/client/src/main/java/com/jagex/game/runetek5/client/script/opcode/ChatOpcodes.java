package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.OpenGLArbTextureCubeMapGenerator;
import com.jagex.game.runetek5.cache.compression.GzipDecompressor;
import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.cache.node.MemoryPool;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.client.input.mouse.SimpleMouseLog;
import com.jagex.game.runetek5.client.script.ScriptChat;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.deob.Class149;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Class249;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub2;
import com.jagex.game.runetek5.deob.Class4_Sub21_Sub2;
import com.jagex.game.runetek5.deob.Class4_Sub25;
import com.jagex.game.runetek5.deob.Class4_Sub9;
import com.jagex.game.runetek5.deob.Class53;
import com.jagex.game.runetek5.deob.Class75;
import com.jagex.game.runetek5.deob.Static14;
import com.jagex.game.runetek5.deob.Static298;
import com.jagex.game.runetek5.deob.Static2;
import com.jagex.game.runetek5.deob.Static308;
import com.jagex.game.runetek5.deob.Static340;
import com.jagex.game.runetek5.deob.Static384;
import com.jagex.game.runetek5.deob.Static99;
import com.jagex.game.runetek5.entity.PositionedGfx;
import com.jagex.game.runetek5.graphics.JavaBillboardAttributes;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.gl.GlShadowMap;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.graphics.shader.Class210;
import com.jagex.game.runetek5.graphics.sprite.SpriteGL;
import com.jagex.game.runetek5.graphics.texture.Class48_Sub1;
import com.jagex.game.runetek5.preference.Preference;
import com.jagex.game.runetek5.scene.Class243;
import com.jagex.game.runetek5.scene.tile.Class16;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatchNode;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlVboElementsArrayBuffer;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ChatOpcodes {
	private ChatOpcodes() {
	}

	static void execute(int opcode) {
		int value;
		int second;
		String text;
		int third;
		String target;
		if (opcode == 5000) {
			intStack[intStackPtr++] = Static14.anInt189;
			return;
		}
		if (opcode == 5001) {
			intStackPtr -= 3;
			Static14.anInt189 = intStack[intStackPtr];
			Class4_Sub25.aClass104_2 = Static2.method6(intStack[intStackPtr + 1]);
			if (Class4_Sub25.aClass104_2 == null) {
				Class4_Sub25.aClass104_2 = Class53.aClass104_1;
			}
			SpriteGL.anInt6765 = intStack[intStackPtr + 2];
			PingWorker.method5476(GlVboElementsArrayBuffer.aClass215_88);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(Static14.anInt189);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(Class4_Sub25.aClass104_2.id);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(SpriteGL.anInt6765);
			return;
		}
		if (opcode == 5002) {
			stringStackPtr -= 2;
			text = stringStack[stringStackPtr];
			target = stringStack[stringStackPtr + 1];
			intStackPtr -= 2;
			second = intStack[intStackPtr];
			third = intStack[intStackPtr + 1];
			target = ScriptChat.truncateMessage(target);
			PingWorker.method5476(OpenGLArbTextureCubeMapGenerator.aClass215_42);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(JavaBillboardAttributes.method3856(text) + JavaBillboardAttributes.method3856(target) + 2);
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(text);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(second - 1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(third);
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(target);
			return;
		}
		if (opcode == 5003) {
			value = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptChat.stringAt(Class4_Sub1_Sub2.aStringArray2, value);
			return;
		}
		if (opcode == 5004) {
			value = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptChat.numberForLabel(Class4_Sub1_Sub2.aStringArray2, Static340.anIntArray411, value, -1);
			return;
		}
		if (opcode == 5005) {
			if (Class4_Sub25.aClass104_2 == null) {
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = Class4_Sub25.aClass104_2.id;
			return;
		}
		if (opcode == 5008 || opcode == 5021 || opcode == 5022) {
			text = stringStack[--stringStackPtr];
			sendPublicChat(text, opcode);
			return;
		}
		if (opcode == 5009) {
			stringStackPtr -= 2;
			text = stringStack[stringStackPtr];
			target = stringStack[stringStackPtr + 1];
			if (GlToolkit.activeChildCount != 0 || (!Class16.aBoolean628 || MemoryPool.aBoolean443) && !Static308.aBoolean486) {
				PingWorker.method5476(GzipDecompressor.aClass215_69);
				ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
				second = ParticleNode.aClass4_Sub12_Sub1_5.currentPosition;
				ParticleNode.aClass4_Sub12_Sub1_5.method2518(text);
				Class16_Sub1_Sub6.method5359(target, ParticleNode.aClass4_Sub12_Sub1_5);
				ParticleNode.aClass4_Sub12_Sub1_5.method2545(ParticleNode.aClass4_Sub12_Sub1_5.currentPosition - second);
				return;
			}
			return;
		}
		if (opcode == 5010) {
			value = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptChat.stringAt(Class210.aStringArray32, value);
			return;
		}
		if (opcode == 5011) {
			value = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptChat.stringAt(Class4_Sub21_Sub2.aStringArray15, value);
			return;
		}
		if (opcode == 5012) {
			value = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptChat.numberAt(MusicPatchNode.anIntArray294, value, -1);
			return;
		}
		if (opcode == 5015) {
			if (SceneEntities.localPlayer() == null || SceneEntities.localPlayer().aString43 == null) {
				text = Static2.aString1;
			} else {
				text = SceneEntities.localPlayer().method3428();
			}
			stringStack[stringStackPtr++] = text;
			return;
		}
		if (opcode == 5016) {
			intStack[intStackPtr++] = SpriteGL.anInt6765;
			return;
		}
		if (opcode == 5017) {
			intStack[intStackPtr++] = GlShadowMap.anInt6639;
			return;
		}
		if (opcode == 5018) {
			value = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptChat.numberForLabel(Class4_Sub1_Sub2.aStringArray2, Static340.anIntArray411, value, 0);
			return;
		}
		if (opcode == 5019) {
			value = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptChat.stringAt(MonoStereoData.aStringArray9, value);
			return;
		}
		if (opcode == 5020) {
			if (SceneEntities.localPlayer() == null || SceneEntities.localPlayer().aString43 == null) {
				text = Static2.aString1;
			} else {
				text = SceneEntities.localPlayer().method3432();
			}
			stringStack[stringStackPtr++] = text;
			return;
		}
		throw new IllegalStateException();
	}

	@OriginalMember(owner = "client!nr", name = "a", descriptor = "(Ljava/lang/String;I)V")
	private static void sendPublicChat(@OriginalArg(0) String string, @OriginalArg(1) int opcode) {
		if (GlToolkit.activeChildCount == 0 && (Class16.aBoolean628 && !MemoryPool.aBoolean443 || Static308.aBoolean486)) {
			return;
		}
		String local11 = string.toLowerCase();
		byte local13 = 0;
		if (local11.startsWith(Class48_Sub1.aClass83_101.method2267(0))) {
			local13 = 0;
			string = string.substring(Class48_Sub1.aClass83_101.method2267(0).length());
		} else if (local11.startsWith(Class244.aClass83_146.method2267(0))) {
			local13 = 1;
			string = string.substring(Class244.aClass83_146.method2267(0).length());
		} else if (local11.startsWith(Class4_Sub1_Sub11.aClass83_60.method2267(0))) {
			local13 = 2;
			string = string.substring(Class4_Sub1_Sub11.aClass83_60.method2267(0).length());
		} else if (local11.startsWith(HashTable.aClass83_64.method2267(0))) {
			local13 = 3;
			string = string.substring(HashTable.aClass83_64.method2267(0).length());
		} else if (local11.startsWith(SimpleMouseLog.aClass83_23.method2267(0))) {
			local13 = 4;
			string = string.substring(SimpleMouseLog.aClass83_23.method2267(0).length());
		} else if (local11.startsWith(Class249.aClass83_143.method2267(0))) {
			local13 = 5;
			string = string.substring(Class249.aClass83_143.method2267(0).length());
		} else if (local11.startsWith(PointEntity.aClass83_89.method2267(0))) {
			local13 = 6;
			string = string.substring(PointEntity.aClass83_89.method2267(0).length());
		} else if (local11.startsWith(Class243.aClass83_139.method2267(0))) {
			local13 = 7;
			string = string.substring(Class243.aClass83_139.method2267(0).length());
		} else if (local11.startsWith(PositionedGfx.aClass83_56.method2267(0))) {
			local13 = 8;
			string = string.substring(PositionedGfx.aClass83_56.method2267(0).length());
		} else if (local11.startsWith(Preference.aClass83_48.method2267(0))) {
			local13 = 9;
			string = string.substring(Preference.aClass83_48.method2267(0).length());
		} else if (local11.startsWith(Class75.aClass83_42.method2267(0))) {
			local13 = 10;
			string = string.substring(Class75.aClass83_42.method2267(0).length());
		} else if (local11.startsWith(Class4_Sub6_Sub22.aClass83_93.method2267(0))) {
			local13 = 11;
			string = string.substring(Class4_Sub6_Sub22.aClass83_93.method2267(0).length());
		} else if (NativeBillboardFace.anInt3423 != 0) {
			if (local11.startsWith(Class48_Sub1.aClass83_101.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 0;
				string = string.substring(Class48_Sub1.aClass83_101.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Class244.aClass83_146.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 1;
				string = string.substring(Class244.aClass83_146.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Class4_Sub1_Sub11.aClass83_60.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 2;
				string = string.substring(Class4_Sub1_Sub11.aClass83_60.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(HashTable.aClass83_64.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 3;
				string = string.substring(HashTable.aClass83_64.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(SimpleMouseLog.aClass83_23.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 4;
				string = string.substring(SimpleMouseLog.aClass83_23.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Class249.aClass83_143.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 5;
				string = string.substring(Class249.aClass83_143.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(PointEntity.aClass83_89.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 6;
				string = string.substring(PointEntity.aClass83_89.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Class243.aClass83_139.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 7;
				string = string.substring(Class243.aClass83_139.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(PositionedGfx.aClass83_56.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 8;
				string = string.substring(PositionedGfx.aClass83_56.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Preference.aClass83_48.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 9;
				string = string.substring(Preference.aClass83_48.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Class75.aClass83_42.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 10;
				string = string.substring(Class75.aClass83_42.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Class4_Sub6_Sub22.aClass83_93.method2267(NativeBillboardFace.anInt3423))) {
				local13 = 11;
				string = string.substring(Class4_Sub6_Sub22.aClass83_93.method2267(NativeBillboardFace.anInt3423).length());
			}
		}
		local11 = string.toLowerCase();
		byte local451 = 0;
		if (local11.startsWith(Class149.aClass83_96.method2267(0))) {
			local451 = 1;
			string = string.substring(Class149.aClass83_96.method2267(0).length());
		} else if (local11.startsWith(Static99.aClass83_39.method2267(0))) {
			local451 = 2;
			string = string.substring(Static99.aClass83_39.method2267(0).length());
		} else if (local11.startsWith(Static384.aClass83_131.method2267(0))) {
			local451 = 3;
			string = string.substring(Static384.aClass83_131.method2267(0).length());
		} else if (local11.startsWith(HashTable.aClass83_65.method2267(0))) {
			local451 = 4;
			string = string.substring(HashTable.aClass83_65.method2267(0).length());
		} else if (local11.startsWith(Static298.aClass83_112.method2267(0))) {
			local451 = 5;
			string = string.substring(Static298.aClass83_112.method2267(0).length());
		} else if (NativeBillboardFace.anInt3423 != 0) {
			if (local11.startsWith(Class149.aClass83_96.method2267(NativeBillboardFace.anInt3423))) {
				local451 = 1;
				string = string.substring(Class149.aClass83_96.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Static99.aClass83_39.method2267(NativeBillboardFace.anInt3423))) {
				local451 = 2;
				string = string.substring(Static99.aClass83_39.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Static384.aClass83_131.method2267(NativeBillboardFace.anInt3423))) {
				local451 = 3;
				string = string.substring(Static384.aClass83_131.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(HashTable.aClass83_65.method2267(NativeBillboardFace.anInt3423))) {
				local451 = 4;
				string = string.substring(HashTable.aClass83_65.method2267(NativeBillboardFace.anInt3423).length());
			} else if (local11.startsWith(Static298.aClass83_112.method2267(NativeBillboardFace.anInt3423))) {
				local451 = 5;
				string = string.substring(Static298.aClass83_112.method2267(NativeBillboardFace.anInt3423).length());
			}
		}
		PingWorker.method5476(Class4_Sub9.aClass215_10);
		ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
		int local646 = ParticleNode.aClass4_Sub12_Sub1_5.currentPosition;
		if (opcode == 5021) {
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(1);
		} else if (opcode == 5022) {
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(2);
		} else {
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
		}
		ParticleNode.aClass4_Sub12_Sub1_5.method2551(local13);
		ParticleNode.aClass4_Sub12_Sub1_5.method2551(local451);
		Class16_Sub1_Sub6.method5359(string, ParticleNode.aClass4_Sub12_Sub1_5);
		ParticleNode.aClass4_Sub12_Sub1_5.method2545(ParticleNode.aClass4_Sub12_Sub1_5.currentPosition - local646);
	}
}
