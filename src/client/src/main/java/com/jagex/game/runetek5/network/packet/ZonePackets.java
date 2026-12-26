package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.ByteArrayWrapper;
import com.jagex.game.runetek5.EnvironmentContext;
import com.jagex.game.runetek5.MapRegion;
import com.jagex.game.runetek5.config.cursor.CursorType;
import com.jagex.game.runetek5.config.loctype.LocTypeList;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteTypeList;
import com.jagex.game.runetek5.deob.Class21;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub9;
import com.jagex.game.runetek5.deob.Class4_Sub36;
import com.jagex.game.runetek5.deob.Class4_Sub9;
import com.jagex.game.runetek5.deob.Class50_Sub1;
import com.jagex.game.runetek5.deob.Class75;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.scene.render.Class70_Sub2;
import com.jagex.game.runetek5.toolkit.opengl.OpenGLTextureCache;

final class ZonePackets {
	private ZonePackets() {
	}

	static void setOrigin(Class4_Sub12_Sub1 packet) {
		ByteArrayWrapper.cameraStepV = packet.method2534() << 3;
		Class70_Sub2.anInt6487 = packet.method2542() << 3;
		CursorType.anInt2426 = packet.method2523();
	}

	static void enclosed(Class4_Sub12_Sub1 packet) {
		ByteArrayWrapper.cameraStepV = packet.method2534() << 3;
		Class70_Sub2.anInt6487 = packet.method2542() << 3;
		CursorType.anInt2426 = packet.method2523();
		while (PointEntity.anInt4075 > packet.currentPosition) {
			Class21 local4723 = MapRegion.method5650()[packet.method2490()];
			Class4_Sub1_Sub9.method2572(local4723);
		}
	}

	static void clear(Class4_Sub12_Sub1 packet) {
		int local70;
		int local224;
		int local335;
		CursorType.anInt2426 = packet.method2523();
		ByteArrayWrapper.cameraStepV = packet.method2534() << 3;
		Class70_Sub2.anInt6487 = packet.method2507() << 3;
		for (Class4_Sub18 local5469 = (Class4_Sub18) LocTypeList.aClass102_40.method2705(); local5469 != null; local5469 = (Class4_Sub18) LocTypeList.aClass102_40.method2704()) {
			local70 = (int) (local5469.aLong224 & 0x3FFFL);
			local335 = (int) (local5469.aLong224 >> 14 & 0x3FFFL);
			local224 = (int) (local5469.aLong224 >> 28 & 0x3L);
			if (local224 == CursorType.anInt2426 && local70 >= ByteArrayWrapper.cameraStepV && ByteArrayWrapper.cameraStepV + 8 > local70 && Class70_Sub2.anInt6487 <= local335 && Class70_Sub2.anInt6487 + 8 > local335) {
				local5469.method5684();
				MapSpriteTypeList.method5595(CursorType.anInt2426, local70, local335);
			}
		}
		for (Class4_Sub9 local5544 = (Class4_Sub9) Class75.aClass183_15.method4140(); local5544 != null; local5544 = (Class4_Sub9) Class75.aClass183_15.method4144()) {
			if (ByteArrayWrapper.cameraStepV <= local5544.anInt793 && ByteArrayWrapper.cameraStepV + 8 > local5544.anInt793 && local5544.anInt790 >= Class70_Sub2.anInt6487 && Class70_Sub2.anInt6487 + 8 > local5544.anInt790 && CursorType.anInt2426 == local5544.anInt800) {
				local5544.anInt796 = 0;
			}
		}
	}

	static void animateLocation(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2523();
		int local70 = local327 >> 2;
		int local335 = local327 & 0x3;
		int local224 = EnvironmentContext.anIntArray410[local70];
		int local228 = packet.method2511();
		int local1190 = local228 >> 28 & 0x3;
		int local2473 = local228 >> 14 & 0x3FFF;
		int local1263 = local228 & 0x3FFF;
		int local1267 = packet.method2538();
		int local5820 = local1263 - OpenGLTextureCache.anInt1771;
		if (local1267 == 65535) {
			local1267 = -1;
		}
		local2473 -= Class50_Sub1.anInt3453;
		Class4_Sub36.method4071(local1190, local335, local1267, local224, local70, local2473, local5820);
	}
}
