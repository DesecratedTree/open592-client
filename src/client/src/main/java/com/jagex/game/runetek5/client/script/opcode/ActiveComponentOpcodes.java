package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class133;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.client;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ActiveComponentOpcodes {
	private ActiveComponentOpcodes() {
	}

	static void geometry(int opcode, boolean secondary) {
		Component component;
		Component parent;
		component = secondary ? activeComponent2 : activeComponent;
		if (opcode == 1500) {
			intStack[intStackPtr++] = component.anInt6836;
			return;
		}
		if (opcode == 1501) {
			intStack[intStackPtr++] = component.anInt6859;
			return;
		}
		if (opcode == 1502) {
			intStack[intStackPtr++] = component.anInt6833;
			return;
		}
		if (opcode == 1503) {
			intStack[intStackPtr++] = component.anInt6805;
			return;
		}
		if (opcode == 1504) {
			intStack[intStackPtr++] = component.hidden ? 1 : 0;
			return;
		}
		if (opcode == 1505) {
			intStack[intStackPtr++] = component.anInt6850;
			return;
		}
		if (opcode == 1506) {
			parent = Class10.method125(component);
			intStack[intStackPtr++] = parent == null ? -1 : parent.anInt6809;
			return;
		}
		throw new IllegalStateException();
	}

	static void properties(int opcode, boolean secondary) {
		Component component;
		int local19;
		Class133 paramType;
		component = secondary ? activeComponent2 : activeComponent;
		if (opcode == 1600) {
			intStack[intStackPtr++] = component.anInt6825;
			return;
		}
		if (opcode == 1601) {
			intStack[intStackPtr++] = component.anInt6849;
			return;
		}
		if (opcode == 1602) {
			stringStack[stringStackPtr++] = component.aString67;
			return;
		}
		if (opcode == 1603) {
			intStack[intStackPtr++] = component.anInt6821;
			return;
		}
		if (opcode == 1604) {
			intStack[intStackPtr++] = component.anInt6834;
			return;
		}
		if (opcode == 1605) {
			intStack[intStackPtr++] = component.spriteScale;
			return;
		}
		if (opcode == 1606) {
			intStack[intStackPtr++] = component.anInt6844;
			return;
		}
		if (opcode == 1607) {
			intStack[intStackPtr++] = component.anInt6843;
			return;
		}
		if (opcode == 1608) {
			intStack[intStackPtr++] = component.anInt6858;
			return;
		}
		if (opcode == 1609) {
			intStack[intStackPtr++] = component.anInt6851;
			return;
		}
		if (opcode == 1610) {
			intStack[intStackPtr++] = component.anInt6814;
			return;
		}
		if (opcode == 1611) {
			intStack[intStackPtr++] = component.anInt6826;
			return;
		}
		if (opcode == 1612) {
			intStack[intStackPtr++] = component.lb;
			return;
		}
		if (opcode == 1613) {
			local19 = intStack[--intStackPtr];
			paramType = Class4_Sub1_Sub11.aClass180_1.method4121(local19);
			if (paramType.method3350()) {
				stringStack[stringStackPtr++] = component.method5314(paramType.aString40, local19);
			} else {
				intStack[intStackPtr++] = component.method5299(paramType.anInt4123, local19);
			}
		}
		throw new IllegalStateException();
	}

	static void item(int opcode, boolean secondary) {
		Component component;
		component = secondary ? activeComponent2 : activeComponent;
		if (opcode == 1700) {
			intStack[intStackPtr++] = component.anInt6779;
			return;
		}
		if (opcode == 1701) {
			if (component.anInt6779 != -1) {
				intStack[intStackPtr++] = component.anInt6832;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 1702) {
			intStack[intStackPtr++] = component.anInt6865;
			return;
		}
		throw new IllegalStateException();
	}

	static void actions(int opcode, boolean secondary) {
		Component component;
		int local19;
		component = secondary ? activeComponent2 : activeComponent;
		if (opcode == 1800) {
			intStack[intStackPtr++] = client.method900(component).method3911();
			return;
		}
		if (opcode == 1801) {
			local19 = intStack[--intStackPtr];
			local19--;
			if (component.options != null && local19 < component.options.length && component.options[local19] != null) {
				stringStack[stringStackPtr++] = component.options[local19];
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 1802) {
			if (component.aString66 == null) {
				stringStack[stringStackPtr++] = "";
				return;
			}
			stringStack[stringStackPtr++] = component.aString66;
			return;
		}
		throw new IllegalStateException();
	}
}
