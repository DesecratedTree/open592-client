package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.client.runelite.NpcEventHook;
import com.jagex.game.runetek5.client.runelite.ShellCallbacks;
import com.jagex.game.runetek5.config.material.texture.MonochromeImageCache;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub37;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBoxBlur;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.graphics.texture.Class48_Sub1_Sub1;
import org.openrs2.deob.annotation.OriginalMember;

/** 592 NPC update sequence. Movement and additions are bit-packed, followed by byte-aligned masks. */
public final class NpcUpdates {
	private NpcUpdates() {
	}

	// Indices pending removal and indices with byte-aligned update blocks.
	@OriginalMember(owner = "client!eh", name = "g", descriptor = "I")
	private static int anInt1816 = 0;

	@OriginalMember(owner = "client!bj", name = "H", descriptor = "[I")
	private static final int[] anIntArray35 = new int[1000];

	@OriginalMember(owner = "client!bv", name = "N", descriptor = "I")
	private static int anInt759 = 0;

	@OriginalMember(owner = "client!wf", name = "q", descriptor = "[I")
	private static final int[] mapElementLocIds = new int[250];

	public static void decode(Class4_Sub12_Sub1 packet, int length, boolean largeOffsets) {
		anInt1816 = 0;
		anInt759 = 0;
		readExisting(packet);
		readAdditions(packet, length, largeOffsets);
		readBlocks(packet);
		removeStale();
		if (packet.currentPosition != length) {
			throw new RuntimeException("gnp1 pos:" + packet.currentPosition + " psize:" + length);
		}
		for (int i = 0; i < Class10.anInt163; i++) {
			if (Class93.aClass16_Sub1_Sub5_Sub2Array1[TextureOpBoxBlur.anIntArray412[i]] == null) {
				throw new RuntimeException("gnp2 pos:" + i + " size:" + Class10.anInt163);
			}
		}
		ShellCallbacks.npcUpdate();
	}

	private static void removeStale() {
		for (int i = 0; i < anInt1816; i++) {
			int id = anIntArray35[i];
			NPCEntity npc = Class93.aClass16_Sub1_Sub5_Sub2Array1[id];
			if (npc.anInt6015 == Shadow.anInt5323) {
				continue;
			}
			if (npc.npcType.method5578()) {
				Class4_Sub6_Sub37.method5429(npc);
			}
			NpcEventHook.postDespawned(npc, id);
			npc.method4766(null);
			Class93.aClass16_Sub1_Sub5_Sub2Array1[id] = null;
		}
	}

	public static void readExisting(Class4_Sub12_Sub1 packet) {
		packet.method1136();
		int retained = packet.method1143(8);
		for (int i = retained; i < Class10.anInt163; i++) {
			anIntArray35[anInt1816++] = TextureOpBoxBlur.anIntArray412[i];
		}
		if (retained > Class10.anInt163) {
			throw new RuntimeException("gnpov1");
		}
		Class10.anInt163 = 0;
		for (int i = 0; i < retained; i++) {
			int id = TextureOpBoxBlur.anIntArray412[i];
			NPCEntity npc = Class93.aClass16_Sub1_Sub5_Sub2Array1[id];
			int movement = packet.method1143(1) == 0 ? -1 : packet.method1143(2);
			if (movement == 3) {
				anIntArray35[anInt1816++] = id;
				continue;
			}
			TextureOpBoxBlur.anIntArray412[Class10.anInt163++] = id;
			npc.anInt6015 = Shadow.anInt5323;
			if (movement == -1) {
				continue;
			}
			if (movement == 1) {
				npc.move(packet.method1143(3), 1);
			} else if (movement == 2) {
				if (packet.method1143(1) == 1) {
					npc.move(packet.method1143(3), 2);
					npc.move(packet.method1143(3), 2);
				} else {
					npc.move(packet.method1143(3), 0);
				}
			}
			if (movement == 0 || packet.method1143(1) == 1) {
				mapElementLocIds[anInt759++] = id;
			}
		}
	}

	static int readOffset(Class4_Sub12_Sub1 packet, boolean large) {
		int bits = large ? 8 : 5;
		int value = packet.method1143(bits);
		int sign = 1 << (bits - 1);
		return (value ^ sign) - sign;
	}

	public static void readAdditions(Class4_Sub12_Sub1 packet, int length, boolean largeOffsets) {
		while (packet.method1137(length) >= 15) {
			int id = packet.method1143(15);
			if (id == 32767) {
				break;
			}
			boolean created = false;
			if (Class93.aClass16_Sub1_Sub5_Sub2Array1[id] == null) {
				Class93.aClass16_Sub1_Sub5_Sub2Array1[id] = new NPCEntity();
				Class93.aClass16_Sub1_Sub5_Sub2Array1[id].anInt6037 = id;
				created = true;
			}
			NPCEntity npc = Class93.aClass16_Sub1_Sub5_Sub2Array1[id];
			TextureOpBoxBlur.anIntArray412[Class10.anInt163++] = id;
			npc.anInt6015 = Shadow.anInt5323;
			if (npc.npcType != null && npc.npcType.method5578()) {
				Class4_Sub6_Sub37.method5429(npc);
			}
			int teleport = packet.method1143(1);
			int plane = packet.method1143(2);
			int hasBlock = packet.method1143(1);
			if (hasBlock == 1) {
				mapElementLocIds[anInt759++] = id;
			}
			int offsetZ = readOffset(packet, largeOffsets);
			int offsetX = readOffset(packet, largeOffsets);
			int orientation = packet.method1143(3) + 4 << 11 & 0x391E;
			npc.method4766(Class196.aClass240_1.method5229(packet.method1143(14)));
			npc.setSize(npc.npcType.anInt7201);
			npc.anInt6080 = npc.npcType.anInt7221 << 3;
			if (npc.anInt6080 == 0) {
				npc.method4745(0);
			} else if (created) {
				npc.method4745(orientation);
			}
			npc.clearPath(plane, offsetX + Static1.aClass16_Sub1_Sub5_Sub1_1.movementBaseX[0], npc.getSize(), teleport == 1, offsetZ + Static1.aClass16_Sub1_Sub5_Sub1_1.movementBaseY[0]);
			if (created) {
				NpcEventHook.postSpawned(npc, id);
			}
			if (npc.npcType.method5578()) {
				MonochromeImageCache.method2264(npc.movementBaseX[0], npc, null, npc.movementBaseY[0], 0, npc.aByte82, null);
			}
		}
		packet.method1135();
	}

	public static void readBlocks(Class4_Sub12_Sub1 packet) {
		for (int i = 0; i < anInt759; i++) {
			int id = mapElementLocIds[i];
			NPCEntity npc = Class93.aClass16_Sub1_Sub5_Sub2Array1[id];
			int mask = packet.method2490();
			if ((mask & 0x40) != 0) {
				mask += packet.method2490() << 8;
			}
			// Custom pet flag. Must be read before the other blocks because the server writes it first.
			if ((mask & 0x4000) != 0) {
				npc.isPet = packet.method2490() != 0;
			}
			int local44;
			if ((mask & 0x1000) != 0) {
				local44 = packet.method2523();
				int[] local47 = new int[local44];
				int[] local50 = new int[local44];
				int[] local53 = new int[local44];
				for (int local55 = 0; local55 < local44; local55++) {
					int local61 = packet.method2536();
					if (local61 == 65535) {
						local61 = -1;
					}
					local47[local55] = local61;
					local50[local55] = packet.method2520();
					local53[local55] = packet.method2536();
				}
				Class48_Sub1_Sub1.method3758(local50, npc, local47, local53);
			}
			if ((mask & 0x10) != 0) {
				if (npc.npcType.method5578()) {
					Class4_Sub6_Sub37.method5429(npc);
				}
				npc.method4766(Class196.aClass240_1.method5229(packet.method2536()));
				npc.setSize(npc.npcType.anInt7201);
				npc.anInt6080 = npc.npcType.anInt7221 << 3;
				if (npc.npcType.method5578()) {
					MonochromeImageCache.method2264(npc.movementBaseX[0], npc, null, npc.movementBaseY[0], 0, npc.aByte82, null);
				}
			}
			int local162;
			if ((mask & 0x2) != 0) {
				local44 = packet.method2506();
				local162 = packet.method2520();
				npc.method4746(local44, Shadow.anInt5323, local162);
			}
			if ((mask & 0x400) != 0) {
				npc.anInt6089 = packet.method2548();
				npc.anInt6095 = packet.method2538();
			}
			if ((mask & 0x100) != 0) {
				npc.anInt6043 = packet.method2534();
				npc.anInt6052 = packet.method2534();
				npc.anInt6044 = packet.method2507();
				npc.anInt6074 = packet.method2534();
				npc.anInt6018 = packet.method2536() + Shadow.anInt5323;
				npc.anInt6023 = packet.method2548() + Shadow.anInt5323;
				npc.lb = packet.method2489();
				npc.anInt6052 += npc.movementBaseY[0];
				npc.anInt6074 += npc.movementBaseY[0];
				npc.anInt6043 += npc.movementBaseX[0];
				npc.anInt6044 += npc.movementBaseX[0];
				npc.pathPointer = 1;
				npc.anInt6087 = 0;
			}
			int local294;
			if ((mask & 0x800) != 0) {
				local44 = packet.method2536();
				local162 = packet.method2491();
				if (local44 == 65535) {
					local44 = -1;
				}
				local294 = packet.method2489();
				npc.method4748(local294, local162, true, local44);
			}
			if ((mask & 0x4) != 0) {
				local44 = packet.method2538();
				if (local44 == 65535) {
					local44 = -1;
				}
				local162 = packet.method2489();
				Class4_Sub7.method632(local44, local162, npc);
			}
			if ((mask & 0x2000) != 0) {
				npc.aByte71 = packet.method2549();
				npc.aByte69 = packet.method2549();
				npc.aByte70 = packet.method2549();
				npc.aByte68 = (byte) packet.method2523();
				npc.anInt6020 = Shadow.anInt5323 + packet.method2515();
				npc.anInt6068 = Shadow.anInt5323 + packet.method2536();
			}
			if ((mask & 0x1) != 0) {
				local44 = packet.method2548();
				if (local44 == 65535) {
					local44 = -1;
				}
				local162 = packet.method2510();
				local294 = packet.method2489();
				npc.method4748(local294, local162, false, local44);
			}
			if ((mask & 0x200) != 0) {
				local44 = packet.method2515();
				npc.anInt6051 = packet.method2520();
				npc.anInt6054 = packet.method2490();
				npc.anInt6041 = local44 & 0x7FFF;
				npc.aBoolean559 = (local44 & 0x8000) != 0;
				npc.anInt6035 = npc.anInt6051 + Shadow.anInt5323 + npc.anInt6041;
			}
			if ((mask & 0x8) != 0) {
				npc.anInt6034 = packet.method2548();
				if (npc.anInt6034 == 65535) {
					npc.anInt6034 = -1;
				}
			}
			if ((mask & 0x80) != 0) {
				npc.aString60 = packet.method2537();
				npc.anInt6077 = 100;
			}
			if ((mask & 0x20) != 0) {
				local44 = packet.method2506();
				local162 = packet.method2520();
				npc.method4746(local44, Shadow.anInt5323, local162);
				npc.anInt6072 = Shadow.anInt5323 + 300;
				npc.anInt6026 = packet.method2520();
			}
		}
	}
}
