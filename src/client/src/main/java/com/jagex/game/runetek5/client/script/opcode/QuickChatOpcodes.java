package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.QuickChatPhrase;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.client.script.ScriptQuickChat;
import com.jagex.game.runetek5.config.quickchat.QuickChatCategoryType;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageType;
import com.jagex.game.runetek5.deob.CacheableNodeByteArray;
import com.jagex.game.runetek5.deob.Class120_Sub1;
import com.jagex.game.runetek5.deob.Class145_Sub1;
import com.jagex.game.runetek5.deob.Static47;
import com.jagex.game.runetek5.graphics.gl.GlShadowMap;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.map.worldmap.Class4_Sub41;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.preference.Preference;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class QuickChatOpcodes {
	private QuickChatOpcodes() {
	}

	static void execute(int opcode) {
		int local157;
		boolean local1313;
		int local89;
		String local75;
		int local192;
		if (opcode == 5050) {
			local157 = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = GlShadowMap.aClass62_1.method1607(local157).aString49;
			return;
		}
		QuickChatCategoryType category;
		if (opcode == 5051) {
			local157 = intStack[--intStackPtr];
			category = GlShadowMap.aClass62_1.method1607(local157);
			intStack[intStackPtr++] = ScriptQuickChat.length(category.anIntArray326);
			return;
		}
		if (opcode == 5052) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = GlShadowMap.aClass62_1.method1607(local157).anIntArray326[local192];
			return;
		}
		if (opcode == 5053) {
			local157 = intStack[--intStackPtr];
			category = GlShadowMap.aClass62_1.method1607(local157);
			intStack[intStackPtr++] = ScriptQuickChat.length(category.anIntArray325);
			return;
		}
		if (opcode == 5054) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = GlShadowMap.aClass62_1.method1607(local157).anIntArray325[local192];
			return;
		}
		if (opcode == 5055) {
			local157 = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = Class145_Sub1.aClass81_2.method2258(local157).getText();
			return;
		}
		if (opcode == 5056) {
			local157 = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptQuickChat.length(Class145_Sub1.aClass81_2.method2258(local157).responses);
			return;
		}
		if (opcode == 5057) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = Class145_Sub1.aClass81_2.method2258(local157).responses[local192];
			return;
		}
		if (opcode == 5058) {
			currentQuickChatPhrase = new QuickChatPhrase();
			currentQuickChatPhrase.id = intStack[--intStackPtr];
			currentQuickChatPhrase.type = Class145_Sub1.aClass81_2.method2258(currentQuickChatPhrase.id);
			currentQuickChatPhrase.values = new int[currentQuickChatPhrase.type.getDynamicCommandCount()];
			return;
		}
		if (opcode == 5059) {
			PingWorker.method5476(CacheableNodeByteArray.aClass215_48);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
			local157 = ParticleNode.aClass4_Sub12_Sub1_5.currentPosition;
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(currentQuickChatPhrase.id);
			currentQuickChatPhrase.type.encodeValues(currentQuickChatPhrase.values, ParticleNode.aClass4_Sub12_Sub1_5);
			ParticleNode.aClass4_Sub12_Sub1_5.method2545(ParticleNode.aClass4_Sub12_Sub1_5.currentPosition - local157);
			return;
		}
		if (opcode == 5060) {
			local75 = stringStack[--stringStackPtr];
			PingWorker.method5476(GlToolkit.aClass215_25);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
			local192 = ParticleNode.aClass4_Sub12_Sub1_5.currentPosition;
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(local75);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(currentQuickChatPhrase.id);
			currentQuickChatPhrase.type.encodeValues(currentQuickChatPhrase.values, ParticleNode.aClass4_Sub12_Sub1_5);
			ParticleNode.aClass4_Sub12_Sub1_5.method2545(ParticleNode.aClass4_Sub12_Sub1_5.currentPosition - local192);
			return;
		}
		if (opcode == 5061) {
			PingWorker.method5476(CacheableNodeByteArray.aClass215_48);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
			local157 = ParticleNode.aClass4_Sub12_Sub1_5.currentPosition;
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(currentQuickChatPhrase.id);
			currentQuickChatPhrase.type.encodeValues(currentQuickChatPhrase.values, ParticleNode.aClass4_Sub12_Sub1_5);
			ParticleNode.aClass4_Sub12_Sub1_5.method2545(ParticleNode.aClass4_Sub12_Sub1_5.currentPosition - local157);
			return;
		}
		if (opcode == 5062) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = GlShadowMap.aClass62_1.method1607(local157).aCharArray3[local192];
			return;
		}
		if (opcode == 5063) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = GlShadowMap.aClass62_1.method1607(local157).aCharArray4[local192];
			return;
		}
		if (opcode == 5064) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = ScriptQuickChat.valueForChar(GlShadowMap.aClass62_1.method1607(local157), local192);
			return;
		}
		if (opcode == 5065) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = ScriptQuickChat.alternateForChar(GlShadowMap.aClass62_1.method1607(local157), local192);
			return;
		}
		if (opcode == 5066) {
			local157 = intStack[--intStackPtr];
			intStack[intStackPtr++] = Class145_Sub1.aClass81_2.method2258(local157).getDynamicCommandCount();
			return;
		}
		if (opcode == 5067) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			local89 = Class145_Sub1.aClass81_2.method2258(local157).method226(local192).anInt3060;
			intStack[intStackPtr++] = local89;
			return;
		}
		if (opcode == 5068) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			currentQuickChatPhrase.values[local157] = local192;
			return;
		}
		if (opcode == 5069) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			currentQuickChatPhrase.values[local157] = local192;
			return;
		}
		if (opcode == 5070) {
			intStackPtr -= 3;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			local89 = intStack[intStackPtr + 2];
			QuickchatMessageType local1265 = Class145_Sub1.aClass81_2.method2258(local157);
			if (local1265.method226(local192).anInt3060 != 0) {
				throw new RuntimeException("bad command");
			}
			intStack[intStackPtr++] = local1265.getDynamicCommandParam(local89, local192);
			return;
		}
		if (opcode == 5071) {
			local75 = stringStack[--stringStackPtr];
			local1313 = intStack[--intStackPtr] == 1;
			Class120_Sub1.method4113(local1313, local75);
			intStack[intStackPtr++] = Class4_Sub41.anInt6702;
			return;
		}
		if (opcode == 5072) {
			if (Preference.aShortArray66 != null && Static47.anInt809 < Class4_Sub41.anInt6702) {
				intStack[intStackPtr++] = Preference.aShortArray66[Static47.anInt809++] & 0xFFFF;
				return;
			}
			intStack[intStackPtr++] = -1;
			return;
		}
		if (opcode == 5073) {
			Static47.anInt809 = 0;
			return;
		}
		if (opcode == 5074) {
			PingWorker.method5476(CacheableNodeByteArray.aClass215_48);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(0);
			local157 = ParticleNode.aClass4_Sub12_Sub1_5.currentPosition;
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(2);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(currentQuickChatPhrase.id);
			currentQuickChatPhrase.type.encodeValues(currentQuickChatPhrase.values, ParticleNode.aClass4_Sub12_Sub1_5);
			ParticleNode.aClass4_Sub12_Sub1_5.method2545(ParticleNode.aClass4_Sub12_Sub1_5.currentPosition - local157);
			return;
		}
		throw new IllegalStateException();
	}
}
