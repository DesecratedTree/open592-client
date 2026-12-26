package com.jagex.game.runetek5.client.scene;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub38;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.scene.render.Class70;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.scene.tile.Class7;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class SceneTileEntitiesTest {
	private static PlayerEntity player(int size) {
		PlayerEntity player = new PlayerEntity();
		player.setSize(size);
		player.anInt6893 = player.anInt6892 = size * 64;
		return player;
	}

	private static Class7 link(PlayerEntity player, int mask, Class7 next) {
		Class7 link = new Class7();
		link.aClass16_Sub1_1 = player;
		link.anInt118 = mask;
		link.aClass7_1 = next;
		return link;
	}

	@Test
	void ownerUsesRemainingFootprintAndKeepsFirstOnTies() {
		Class164 tile = new Class164(0, 0, 0);
		PlayerEntity small = player(1);
		PlayerEntity large = player(2);
		tile.aClass7_3 = link(small, 1, link(large, 2, link(player(2), 4, null)));
		assertSame(large, SceneTileEntities.overheadOwner(tile, 0, 0));
		assertSame(large, SceneTileEntities.overheadOwner(tile, 1, 1));
		assertNull(SceneTileEntities.overheadOwner(tile, 2, 1));
		assertNull(SceneTileEntities.overheadOwner(null, 0, 0));
	}

	@Test
	void clearingTemporaryEntityUnlinksEveryTileAndPreservesOtherMasks() {
		Class164[][][] scene = Class70.aClass164ArrayArrayArray5;
		Class16_Sub1[] temporary = Class4_Sub6_Sub38.aClass16_Sub1Array3;
		int count = Static1.anInt6;
		Class7 free = Class4_Sub7.aClass7_2;
		int pooled = Class4_Sub1_Sub11.anInt3086;
		try {
			PlayerEntity removed = player(2);
			removed.aShort94 = removed.aShort96 = 0;
			removed.aShort97 = removed.aShort95 = 1;
			removed.aByte82 = 0;
			Class164 first = new Class164(0, 0, 0);
			Class164 last = new Class164(0, 1, 1);
			first.aClass7_3 = link(removed, 1, null);
			last.aClass7_3 = link(player(1), 2, link(removed, 1, link(player(1), 4, null)));
			first.aByte50 = 1;
			last.aByte50 = 7;
			Class70.aClass164ArrayArrayArray5 = new Class164[][][]{{{first, null}, {null, last}}};
			Class4_Sub6_Sub38.aClass16_Sub1Array3 = new Class16_Sub1[]{removed};
			Static1.anInt6 = 1;
			SceneUpdates.clearTemporaryEntities();
			assertEquals(0, Static1.anInt6);
			assertNull(Class4_Sub6_Sub38.aClass16_Sub1Array3[0]);
			assertNull(first.aClass7_3);
			assertEquals(0, first.aByte50);
			assertEquals(6, last.aByte50);
			assertEquals(4, last.aClass7_3.aClass7_1.anInt118);
		} finally {
			Class70.aClass164ArrayArrayArray5 = scene;
			Class4_Sub6_Sub38.aClass16_Sub1Array3 = temporary;
			Static1.anInt6 = count;
			Class4_Sub7.aClass7_2 = free;
			Class4_Sub1_Sub11.anInt3086 = pooled;
		}
	}
}
