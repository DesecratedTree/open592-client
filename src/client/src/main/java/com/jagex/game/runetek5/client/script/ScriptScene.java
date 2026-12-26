package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.scene.Class28;

/** Map element opcodes 3903-3913 and packed coordinate helpers. The interpreter keeps stack and pointers. */
public final class ScriptScene {

	private ScriptScene() {
	}

	public static int plane(int packed) {
		return packed >> 28;
	}

	public static int x(int packed) {
		return packed >> 14 & 0x3FFF;
	}

	public static int y(int packed) {
		return packed & 0x3FFF;
	}

	public static int query(Class28 element, int opcode) {
		switch (opcode) {
		case 3903:
			return element.method668();
		case 3904:
			return element.anInt660;
		case 3905:
			return element.anInt663;
		case 3906:
			return element.anInt664;
		case 3907:
			return element.anInt658;
		case 3908:
			return element.anInt669;
		case 3910:
			return element.method667() == 0 ? 1 : 0;
		case 3911:
			return element.method667() == 2 ? 1 : 0;
		case 3912:
			return element.method667() == 5 ? 1 : 0;
		case 3913:
			return element.method667() == 1 ? 1 : 0;
		default:
			throw new IllegalArgumentException("Unknown map element opcode: " + opcode);
		}
	}
}
