package com.jagex.game.runetek5.client.console;

import com.jagex.game.runetek5.FixedFunctionSpecularPass;
import com.jagex.game.runetek5.OpenGlArbElementArrayBuffer;
import com.jagex.game.runetek5.cache.node.lru.ParticleEffector;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageTypeList;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class16_Sub1_Sub1;
import com.jagex.game.runetek5.deob.Class30;
import com.jagex.game.runetek5.deob.Class70_Sub2;
import com.jagex.game.runetek5.deob.Static167;
import com.jagex.game.runetek5.deob.Static277;
import com.jagex.game.runetek5.deob.Static441;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;
import jagex3.jagmisc.jagmisc;
import org.openrs2.deob.annotation.Pc;

final class SystemCommands {

	private SystemCommands() {
	}

	static boolean execute(String command) {
		if (command.equals("systemmem")) {
			try {
				Static441.method5568("System memory: " + jagmisc.getAvailablePhysicalMemory() / 1048576L + "/" + jagmisc.getTotalPhysicalMemory() / 1048576L + "Mb");
				return true;
			} catch (@Pc(75) Throwable ignored) {
				return true;
			}
		}
		if (command.equalsIgnoreCase("cls")) {
			OpenGlArbElementArrayBuffer.anInt1881 = 0;
			Static167.chatScrollOffset = 0;
			return true;
		}
		if (command.equalsIgnoreCase("cleartext")) {
			GameShell.aClass84_4.method2310();
			Static441.method5568("Text coords cleared");
			return true;
		}
		@Pc(106) int attempt;
		@Pc(125) int usedKb;
		@Pc(115) Runtime runtime;
		if (command.equalsIgnoreCase("gc")) {
			Class70_Sub2.method5082();
			for (attempt = 0; attempt < 10; attempt++) {
				System.gc();
			}
			runtime = Runtime.getRuntime();
			usedKb = (int) ((runtime.totalMemory() - runtime.freeMemory()) / 1024L);
			Static441.method5568("mem=" + usedKb + "k");
			return true;
		}
		if (command.equalsIgnoreCase("compact")) {
			Class70_Sub2.method5082();
			for (attempt = 0; attempt < 10; attempt++) {
				System.gc();
			}
			runtime = Runtime.getRuntime();
			usedKb = (int) ((runtime.totalMemory() - runtime.freeMemory()) / 1024L);
			Static441.method5568("Memory before cleanup=" + usedKb + "k");
			Class30.method743();
			Class70_Sub2.method5082();
			for (@Pc(185) int pass = 0; pass < 10; pass++) {
				System.gc();
			}
			usedKb = (int) ((runtime.totalMemory() - runtime.freeMemory()) / 1024L);
			Static441.method5568("Memory after cleanup=" + usedKb + "k");
			return true;
		}
		if (command.equalsIgnoreCase("pcachesize")) {
			Static441.method5568("Number of player models in cache:" + FixedFunctionSpecularPass.method4232());
			return true;
		}
		if (command.equalsIgnoreCase("clientdrop")) {
			Static441.method5568("Dropped client connection");
			if (VertexDeclarationComponent.anInt6667 == 30) {
				ParticleEffector.method2731();
				return true;
			}
			if (VertexDeclarationComponent.anInt6667 == 25) {
				Class16_Sub1_Sub1.aBoolean38 = true;
			}
			return true;
		}
		if (command.equalsIgnoreCase("clientjs5drop")) {
			MECType.aClass255_2.method5474();
			Static441.method5568("Dropped client js5 net queue");
			return true;
		}
		if (command.equalsIgnoreCase("serverjs5drop")) {
			MECType.aClass255_2.writeTerminate();
			Static441.method5568("Dropped server js5 net queue");
			return true;
		}
		if (command.equalsIgnoreCase("breakcon")) {
			Class126.aClass66_4.method1753();
			QuickchatMessageTypeList.aClass11_5.method132();
			MECType.aClass255_2.method5466();
			Static441.method5568("Breaking new connections for 5 seconds");
			return true;
		}
		if (command.equalsIgnoreCase("rebuild")) {
			PathingEntity.method4744();
			Static277.method3932();
			Static441.method5568("Rebuilding map");
			return true;
		}
		return false;
	}
}
