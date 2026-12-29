package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.deob.Static214;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5_Sub2;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;

/** Trace two controlled rays against a real wall without mutating live geometry. */
public final class HdLiveLightCheck {
	private HdLiveLightCheck() {}

	public static boolean check() {
		HdLightWalls walls = new HdLightWalls();
		walls.set(PlayerVarDomain.aClass213Array1[0]);
		Class164[][] tiles = Static214.aClass164ArrayArrayArray4[0];
		for (int x = 1; x < tiles.length - 1; x++) {
			for (int z = 1; z < tiles[x].length - 1; z++) {
				Class164 tile = tiles[x][z];
				if (tile == null || tile.aByte53 != 0) continue;
				if (check(walls, tile.aClass16_Sub5_2, x, z) || check(walls, tile.aClass16_Sub5_3, x, z)) return true;
			}
		}
		throw new AssertionError("No measurable projectile-blocking wall");
	}

	private static boolean check(HdLightWalls walls, Class16_Sub5 wall, int x, int z) {
		if (!(wall instanceof Class16_Sub5_Sub2)) return false;
		Class16_Sub5_Sub2 fixed = (Class16_Sub5_Sub2) wall;
		walls.heights.begin(x, z, null);
		walls.heights.collect(x, z, fixed);
		if (walls.heights.measured == 0) return false;
		int direction = fixed.anInt6551;
		int otherX = x + (direction == 1 ? -1 : direction == 4 ? 1 : 0);
		int otherZ = z + (direction == 8 ? -1 : direction == 2 ? 1 : 0);
		if (!walls.blocked(x, z, otherX, otherZ)) return false;
		int top = fixed.hdBaseHeight() + fixed.aClass110_6.setOffsets();
		if (!walls.blocked(x, z, otherX, otherZ, top + 1, top + 1)
				|| walls.blocked(otherX, otherZ, x, z, top - 1, top - 1))
			throw new AssertionError("Measured top did not separate the two rays");
		System.out.println("Live wall blocked below and cleared above at " + x + "," + z + " top=" + top);
		return true;
	}
}
