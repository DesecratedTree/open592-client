package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.entity.ProjectileAnimation;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.entity.gameobject.GameObject;
import com.jagex.game.runetek5.scene.tile.*;

/** Local 592 profiles. Sizes and colours are artistic choices in scene units. */
enum HdEmitters {
	CANDLE(0xffb660, 210, 96, 0.52F),
	TORCH(0xff9d43, 310, 176, 0.76F),
	HEARTH(0xff762e, 356, 84, 0.85F),
	AIR(0xaedfff, 275, 0, 0.88F),
	BIND(0x98ef76, 240, 0, 0.70F),
	STORM(0xc7c2ff, 320, 0, 1.05F),
	FIRE(0xff641d, 300, 0, 1.15F),
	WATER(0x5bbaff, 260, 0, 0.90F),
	EARTH(0xffb362, 240, 0, 0.75F);

	final int colour, radius, height;
	final float strength;

	HdEmitters(int colour, int radius, int height, float strength) {
		this.colour = colour;
		this.radius = radius;
		this.height = height;
		this.strength = strength;
	}

	// Names verified from the local Lumbridge scene's LocType definitions.
	static HdEmitters object(int id) {
		switch (id) {
		case 37007: case 45270: case 45272: case 45273: case 45274:
		case 45275: case 45276: case 45277: return CANDLE;
		case 45269: case 45271: return TORCH;
		case 114: case 36815: case 45310: case 45319: return HEARTH;
		default: return null;
		}
	}

	// ModernSpellScript start, projectile and impact graphics, separate from loc IDs.
	static HdEmitters spell(int id) {
		switch (id) {
		case 90: case 91: case 92: case 117: case 118: case 119: case 132: case 133: case 134:
		case 158: case 159: case 160: case 1455: case 1456: case 1457: return AIR;
		case 177: case 178: case 179: case 180: case 181: case 77: return BIND;
		case 457: case 1019: case 76: return STORM;
		case 96: case 97: case 98: case 123: case 124: case 125: case 138: case 139: case 140:
		case 164: case 165: case 166: case 1461: case 1462: case 1463: return EARTH;
		case 78: case 99: case 100: case 101: case 126: case 127: case 128: case 129: case 130: case 131:
		case 155: case 156: case 157: case 1464: case 1465: case 1466:
		return FIRE;
		case 120: case 121: case 122: case 135: case 136: case 137:
		case 161: case 162: case 163: case 1458: case 1459: case 1460:
		case 93: case 94: case 95: return WATER;
		default: return null;
		}
	}

	private static void offer(HdLightGrid lights, Object source, HdEmitters type, int kind, int x, int y, int z) {
		if (type != null) lights.offer(source, kind, x, y - type.height, z, type.colour, type.strength, type.radius);
	}

	private static void spell(HdLightGrid lights, Object source, int id, boolean projectile,
			int kind, int x, int y, int z) {
		HdSpellEmitters.Emitter[] emitters = projectile ? HdSpellEmitters.projectile(id) : HdSpellEmitters.graphic(id);
		for (int i = 0; i < emitters.length; i++) {
			HdSpellEmitters.Emitter emitter = emitters[i];
			lights.offer(source, i, kind, x + emitter.right, y - emitter.up, z + emitter.forward,
					emitter.colour, emitter.strength * HdSpellEmitters.STRENGTH_SCALE, emitter.radius);
		}
	}

	private static void decoration(HdLightGrid lights, Class16_Sub2 wall) {
		if (wall instanceof GameObject) {
			offer(lights, wall, object(((GameObject) wall).method5350()), HdLightSelection.OBJECT,
					wall.anInt4566 + wall.anInt4550, wall.worldY(), wall.anInt4552 + wall.anInt4551);
		}
	}

	static void tile(HdLightGrid lights, Class164 tile, int x, int z) {
		decoration(lights, tile.aClass16_Sub2_2);
		decoration(lights, tile.aClass16_Sub2_3);
		for (Class7 node = tile.aClass7_3; node != null; node = node.aClass7_1) {
			Class16_Sub1 entity = node.aClass16_Sub1_1;
			if (entity == null || x != entity.aShort94 || z != entity.aShort96) continue;
			if (entity instanceof GameObject) {
				offer(lights, entity, object(((GameObject) entity).method5350()), HdLightSelection.OBJECT,
						entity.anInt6893, entity.anInt6889, entity.anInt6892);
			} else if (entity instanceof ProjectileAnimation) {
				ProjectileAnimation shot = (ProjectileAnimation) entity;
				spell(lights, shot, shot.effectId(), true, HdLightSelection.PROJECTILE,
						shot.currentX(), shot.currentY(), shot.currentZ());
			} else if (entity instanceof SpotAnimation) {
				SpotAnimation spot = (SpotAnimation) entity;
				if (!spot.aBoolean113 && spot.startCycle <= Shadow.anInt5323)
					spell(lights, spot, spot.effectId(), false, HdLightSelection.EFFECT,
							spot.anInt6893, spot.anInt6889, spot.anInt6892);
			} else if (entity instanceof PathingEntity) {
				PathingEntity actor = (PathingEntity) entity;
				int effect = actor.anInt6057 <= Shadow.anInt5323 ? actor.anInt6029 : -1;
				int height = actor.anInt6014;
				if ((effect == -1 || spell(effect) == null) && actor.anInt6066 <= Shadow.anInt5323) {
					effect = actor.anInt6045;
					height = actor.anInt6053;
				}
				if (effect != -1 && spell(effect) != null) spell(lights, actor, effect, false, HdLightSelection.EFFECT,
						actor.anInt6893, actor.anInt6889 - Math.max(64, height), actor.anInt6892);
			}
		}
	}
}
