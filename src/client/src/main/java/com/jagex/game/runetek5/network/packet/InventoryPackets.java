package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.Js5TextureSource;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub9_Sub2;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.graphics.model.GlModel;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;

final class InventoryPackets {
	private InventoryPackets() {
	}

	static void partial(Class4_Sub12_Sub1 packet) {
		int local224;
		int local228;
		int local1190;
		int local327 = packet.method2536();
		int local70 = packet.method2490();
		boolean local1411 = (local70 & 0x1) == 1;
		while (PointEntity.anInt4075 > packet.currentPosition) {
			local224 = packet.method2506();
			local228 = packet.method2536();
			local1190 = 0;
			if (local228 != 0) {
				local1190 = packet.method2490();
				if (local1190 == 255) {
					local1190 = packet.method2529();
				}
			}
			Class4_Sub1_Sub11.method2603(local224, local228 - 1, local327, local1190, local1411);
		}
		DynamicWall.anIntArray500[Js5TextureSource.anInt2841++ & 0x1F] = local327;
	}

	static void clear(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2536();
		int local70 = packet.method2489();
		boolean local1411 = (local70 & 0x1) == 1;
		Class4_Sub1_Sub9_Sub2.method2573(local327, local1411);
		DynamicWall.anIntArray500[Js5TextureSource.anInt2841++ & 0x1F] = local327;
	}

	static void full(Class4_Sub12_Sub1 packet) {
		int local228;
		int local1190;
		int local2473;
		int local327 = packet.method2536();
		int local70 = packet.method2490();
		boolean local1411 = (local70 & 0x1) == 1;
		GlModel.method2796(local327, local1411);
		int local224 = packet.method2536();
		for (local228 = 0; local228 < local224; local228++) {
			local1190 = packet.method2489();
			if (local1190 == 255) {
				local1190 = packet.method2511();
			}
			local2473 = packet.method2536();
			Class4_Sub1_Sub11.method2603(local228, local2473 - 1, local327, local1190, local1411);
		}
		DynamicWall.anIntArray500[Js5TextureSource.anInt2841++ & 0x1F] = local327;
	}
}
