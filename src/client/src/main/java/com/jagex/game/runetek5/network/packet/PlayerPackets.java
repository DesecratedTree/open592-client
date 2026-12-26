package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.client.runelite.StatEventHook;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.material.texture.TextureOpFlip;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub15;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpConstant;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpCurve;
import com.jagex.game.runetek5.config.npc.NPCType;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class204;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub19;
import com.jagex.game.runetek5.deob.Class4_Sub25;
import com.jagex.game.runetek5.deob.Class4_Sub29;
import com.jagex.game.runetek5.deob.DequeIterator;
import com.jagex.game.runetek5.deob.Static14;
import com.jagex.game.runetek5.deob.Static167;
import com.jagex.game.runetek5.deob.Static17;
import com.jagex.game.runetek5.deob.Static2;
import com.jagex.game.runetek5.deob.Static308;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.graphics.sprite.SpriteGL;
import com.jagex.game.runetek5.scene.Class103;
import com.jagex.game.runetek5.scene.Class243;
import com.jagex.game.runetek5.scene.Class28;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;

final class PlayerPackets {
	private PlayerPackets() {
	}

	static void zoneFlags(Class4_Sub12_Sub1 packet) {
		Static14.anInt189 = packet.method2520();
		SpriteGL.anInt6765 = packet.method2523();
	}

	static void destination(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2490();
		int local70 = packet.method2523();
		if (local327 == 255) {
			local70 = -1;
			local327 = -1;
		}
		NPCType.method5573(local327, local70);
	}

	static void skill(Class4_Sub12_Sub1 packet) {
		int local228;
		int local327 = packet.method2511();
		int local70 = packet.method2520();
		int local335 = packet.method2489();
		Class103.anIntArray207[local70] = local327;
		Static395.anIntArray502[local70] = local335;
		// Read order is experience then level, and that is also the order they are stored in:
		// local327 is the four-byte experience just written to anIntArray207, local335 the level
		// byte just written to anIntArray502. So this is (skill, xp, level), never the reverse.
		StatEventHook.post(local70, local327, local335);
		ParticleProducerType.anIntArray258[local70] = 1;
		int local224 = Class4_Sub19.anIntArray167[local70] - 1;
		for (local228 = 0; local228 < local224; local228++) {
			if (local327 >= Class126.anIntArray260[local228]) {
				ParticleProducerType.anIntArray258[local70] = local228 + 2;
			}
		}
		TextureOpCurve.anIntArray40[Class204.anInt5948++ & 0x1F] = local70;
	}

	static void weight(Class4_Sub12_Sub1 packet) {
		Static17.anInt223 = packet.method2512();
		Static308.anInt5413 = MusicPatch.anInt5640;
	}

	static void exchangeOffer(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2490();
		if (packet.method2490() == 0) {
			Class243.aClass28Array1[local327] = new Class28();
		} else {
			packet.currentPosition--;
			Class243.aClass28Array1[local327] = new Class28(packet);
		}
		Class4_Sub29.anInt4589 = MusicPatch.anInt5640;
	}

	static void energy(Class4_Sub12_Sub1 packet) {
		DequeIterator.anInt1847 = packet.method2490();
		IdkType.aClass22_246 = null;
		Static308.anInt5413 = MusicPatch.anInt5640;
	}

	static void rebootTimer(Class4_Sub12_Sub1 packet) {
		Class120.anInt5353 = packet.method2536() * 30;
		IdkType.aClass22_246 = null;
		Static308.anInt5413 = MusicPatch.anInt5640;
	}

	static void status(Class4_Sub12_Sub1 packet) {
		TextureOpFlip.anInt3532 = packet.method2490();
	}

	static void activity(Class4_Sub12_Sub1 packet) {
		Static167.aString35 = PointEntity.anInt4075 > 2 ? packet.method2537() : Class4_Sub6_Sub15.aClass83_76.method2267(NativeBillboardFace.anInt3423);
		TextureOpConstant.anInt4097 = PointEntity.anInt4075 > 0 ? packet.method2536() : -1;
		IdkType.aClass22_246 = null;
		if (TextureOpConstant.anInt4097 == 65535) {
			TextureOpConstant.anInt4097 = -1;
		}
	}

	static void chatFilter(Class4_Sub12_Sub1 packet) {
		Class4_Sub25.aClass104_2 = Static2.method6(packet.method2490());
	}
}
