package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBoxBlur;
import com.jagex.game.runetek5.config.npc.NPCType;
import com.jagex.game.runetek5.deob.Class22;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Static105;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class9_Sub3;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import static org.junit.jupiter.api.Assertions.*;

class NpcUpdatesTest {
	private final int count = Class10.anInt163;
	private final int first = TextureOpBoxBlur.anIntArray412[0];
	private final NPCEntity previous = Class93.aClass16_Sub1_Sub5_Sub2Array1[17];
	private final Class22 type = IdkType.aClass22_246;
	private final int size = PointEntity.anInt4075;

	@AfterEach
	void restore() {
		Class10.anInt163 = count;
		TextureOpBoxBlur.anIntArray412[0] = first;
		Class93.aClass16_Sub1_Sub5_Sub2Array1[17] = previous;
		IdkType.aClass22_246 = type;
		PointEntity.anInt4075 = size;
	}

	private static Class4_Sub12_Sub1 packet(int... bytes) {
		Class4_Sub12_Sub1 packet = new Class4_Sub12_Sub1(bytes.length);
		for (int value : bytes) {
			packet.method2551(value);
		}
		packet.currentPosition = 0;
		return packet;
	}

	private static NPCEntity existing() {
		Class10.anInt163 = 1;
		TextureOpBoxBlur.anIntArray412[0] = 17;
		NPCEntity npc = new NPCEntity();
		npc.npcType = new NPCType();
		npc.anInt6015 = Shadow.anInt5323 - 1;
		Class93.aClass16_Sub1_Sub5_Sub2Array1[17] = npc;
		return npc;
	}

	@Test
	void offsetWidthsSignExtendAtEveryValue() {
		for (int bits : new int[]{5, 8}) {
			int sign = 1 << (bits - 1);
			for (int value = -sign; value < sign; value++) {
				Class4_Sub12_Sub1 packet = packet(value << (8 - bits));
				packet.method1136();
				assertEquals(value, NpcUpdates.readOffset(packet, bits == 8));
				assertEquals(8 - bits, packet.method1137(1));
			}
		}
	}

	@Test
	void bothRoutesAlignAfterSentinelAndReadPetFlagBeforeText() throws IOException {
		for (Class22 route : new Class22[]{Static105.aClass22_94, Class9_Sub3.aClass22_71}) {
			NPCEntity npc = existing();
			// Retain one NPC, mask only (100), end additions (15 ones), then align.
			Class4_Sub12_Sub1 payload = packet(1, 0x9F, 0xFF, 0xC0, 0xC0, 0x40, 1, 'H', 'i', 0);
			PointEntity.anInt4075 = payload.buffer.length;
			IdkType.aClass22_246 = route;
			assertTrue(ServerPacketDispatcher.dispatch(payload));
			assertNull(IdkType.aClass22_246);
			assertEquals(10, payload.currentPosition);
			assertEquals(Shadow.anInt5323, npc.anInt6015);
			assertTrue(npc.isPet);
			assertEquals("Hi", npc.aString60);
		}
	}

	@Test
	void explicitAndImplicitRemovalsClearStaleSlots() {
		for (Class4_Sub12_Sub1 payload : new Class4_Sub12_Sub1[]{packet(0), packet(1, 0xE0)}) {
			NPCEntity npc = existing();
			NpcUpdates.decode(payload, payload.buffer.length, false);
			assertEquals(0, Class10.anInt163);
			assertNull(npc.npcType);
			assertNull(Class93.aClass16_Sub1_Sub5_Sub2Array1[17]);
		}
	}

	@Test
	void malformedCountAndTrailingBytePreserveDiagnostics() {
		Class10.anInt163 = 0;
		assertEquals("gnpov1", assertThrows(RuntimeException.class,
				() -> NpcUpdates.decode(packet(1), 1, true)).getMessage());
		assertEquals("gnp1 pos:1 psize:2", assertThrows(RuntimeException.class,
				() -> NpcUpdates.decode(packet(0, 0), 2, false)).getMessage());
	}
}
