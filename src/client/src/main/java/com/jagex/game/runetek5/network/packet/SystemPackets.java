package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.cache.node.lru.ProjectileAnimationNode;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpDiagonalWaves;
import com.jagex.game.runetek5.config.sequence.PathingEntitySequence;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Resampler;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.graphics.sprite.SpriteGL;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;

final class SystemPackets {
	private SystemPackets() {
	}

	static void openUrl(Class4_Sub12_Sub1 packet) {
		if (BillowNoiseGenerator.aFrame3 != null) {
			Class120.method4107(TextureOpBrightness.aClass50_Sub1_1.anInt3447, -1, -1, false);
		}
		byte[] local1483 = new byte[PointEntity.anInt4075];
		packet.method1132(PointEntity.anInt4075, local1483);
		String local210 = SpriteGL.method5293(local1483, PointEntity.anInt4075, 0);
		PathingEntitySequence.method3929(Class126.aClass66_4, local210, Packet.anInt2973 == 1, true);
	}

	static void settings(Class4_Sub12_Sub1 packet) {
		Resampler.method5553(packet.method2537());
	}

	static void reverseDns(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2529();
		TextureOpDiagonalWaves.aClass199_7 = Class126.aClass66_4.method1739(local327);
	}

	static void reflectionCheck(Class4_Sub12_Sub1 packet) {
		ProjectileAnimationNode.method1665(packet, PointEntity.anInt4075, Class126.aClass66_4);
	}

	static void randomData(Class4_Sub12_Sub1 packet) {
		packet.currentPosition += 28;
		if (packet.method2500()) {
			HashTable.method2669(packet, packet.currentPosition - 28);
		}
	}
}
