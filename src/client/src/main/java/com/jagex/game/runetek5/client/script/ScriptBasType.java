package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.config.bas.BasType;

/** Pure animation sequence helpers for opcode 4600. The interpreter keeps stack and pointers. */
public final class ScriptBasType {

	private ScriptBasType() {
	}

	public static int walkAnimation(BasType type) {
		if (type.anIntArray304 != null && type.anIntArray304.length > 0) {
			int index = 0;
			int highest = type.anIntArray305[0];
			for (int i = 1; i < type.anIntArray304.length; i++) {
				if (type.anIntArray305[i] > highest) {
					index = i;
					highest = type.anIntArray305[i];
				}
			}
			return type.anIntArray304[index];
		}
		return type.anInt4661;
	}
}
