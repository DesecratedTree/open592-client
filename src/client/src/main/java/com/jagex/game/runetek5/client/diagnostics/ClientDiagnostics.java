package com.jagex.game.runetek5.client.diagnostics;

import com.jagex.game.runetek5.client.scene.SceneAccess;
import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.deob.Class269;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub25;
import com.jagex.game.runetek5.deob.Static283;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.toolkit.opengl.effect.BreakingWaterEffect;
import jagex3.jagmisc.jagmisc;

/** Builds the original numbered crash context, returning partial data during early startup. */
public final class ClientDiagnostics {

	private ClientDiagnostics() {
	}

	public static String snapshot() {
		String context = null;
		try {
			context = "[1)" + SceneAccess.baseX() + "," + SceneAccess.baseY() + "," + GLBillowTextureData.anInt5666 + "," + Static283.anInt5187 + "|";
			if (SceneEntities.localPlayer() != null) {
				context += "2)" + Class4_Sub6_Sub25.anInt4963 + "," + (SceneAccess.baseX() + SceneEntities.localPlayer().movementBaseX[0]) + "," + (SceneEntities.localPlayer().movementBaseY[0] + SceneAccess.baseY()) + "|";
			}
			context += "3)" + Packet.anInt2973 + "|4)" + TextureOpBrightness.aClass50_Sub1_1.anInt3440 + "|5)" + Class269.method5664() + "|6)" + GpuPointLight.anInt2881 + "," + EffectiveVertex.anInt5346 + "|";
			context += "7)" + TextureOpBrightness.aClass50_Sub1_1.method2854(Packet.anInt2973) + "|";
			context += "8)" + TextureOpBrightness.aClass50_Sub1_1.method2850(Packet.anInt2973) + "|";
			context += "9)" + TextureOpBrightness.aClass50_Sub1_1.aBoolean294 + "|";
			context += "10)" + TextureOpBrightness.aClass50_Sub1_1.aBoolean307 + "|";
			context += "11)" + TextureOpBrightness.aClass50_Sub1_1.aBoolean300 + "|";
			context += "12)" + TextureOpBrightness.aClass50_Sub1_1.method2861(Packet.anInt2973) + "|";
			context += "13)" + BreakingWaterEffect.anInt1503 + "|";
			try {
				context += "|15)" + jagmisc.getTotalPhysicalMemory();
			} catch (Throwable nativeUnavailable) {
			}
			context += "]";
		} catch (Throwable incomplete) {
		}
		return context;
	}
}
