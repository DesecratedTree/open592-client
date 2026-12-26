package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.client;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ExplicitComponentOpcodes {
	private ExplicitComponentOpcodes() {
	}

	static void geometry(int opcode) {
		Component component;
		Component parent;
		component = ComponentAccess.lookup(intStack[--intStackPtr]);
		if (opcode == 2500) {
			intStack[intStackPtr++] = component.anInt6836;
			return;
		}
		if (opcode == 2501) {
			intStack[intStackPtr++] = component.anInt6859;
			return;
		}
		if (opcode == 2502) {
			intStack[intStackPtr++] = component.anInt6833;
			return;
		}
		if (opcode == 2503) {
			intStack[intStackPtr++] = component.anInt6805;
			return;
		}
		if (opcode == 2504) {
			intStack[intStackPtr++] = component.hidden ? 1 : 0;
			return;
		}
		if (opcode == 2505) {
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

	static void properties(int opcode) {
		Component component;
		component = ComponentAccess.lookup(intStack[--intStackPtr]);
		if (opcode == 2600) {
			intStack[intStackPtr++] = component.anInt6825;
			return;
		}
		if (opcode == 2601) {
			intStack[intStackPtr++] = component.anInt6849;
			return;
		}
		if (opcode == 2602) {
			stringStack[stringStackPtr++] = component.aString67;
			return;
		}
		if (opcode == 2603) {
			intStack[intStackPtr++] = component.anInt6821;
			return;
		}
		if (opcode == 2604) {
			intStack[intStackPtr++] = component.anInt6834;
			return;
		}
		if (opcode == 2605) {
			intStack[intStackPtr++] = component.spriteScale;
			return;
		}
		if (opcode == 2606) {
			intStack[intStackPtr++] = component.anInt6844;
			return;
		}
		if (opcode == 2607) {
			intStack[intStackPtr++] = component.anInt6843;
			return;
		}
		if (opcode == 2608) {
			intStack[intStackPtr++] = component.anInt6858;
			return;
		}
		if (opcode == 2609) {
			intStack[intStackPtr++] = component.anInt6851;
			return;
		}
		if (opcode == 2610) {
			intStack[intStackPtr++] = component.anInt6814;
			return;
		}
		if (opcode == 2611) {
			intStack[intStackPtr++] = component.anInt6826;
			return;
		}
		if (opcode == 2612) {
			intStack[intStackPtr++] = component.lb;
			return;
		}
		throw new IllegalStateException();
	}

	static void item(int opcode) {
		Component component;
		int local25;
		int local19;
		int local13;
		Class4_Sub43 local3751;
		Class4_Sub43 local3649;
		if (opcode == 2700) {
			component = ComponentAccess.lookup(intStack[--intStackPtr]);
			intStack[intStackPtr++] = component.anInt6779;
			return;
		}
		if (opcode == 2701) {
			component = ComponentAccess.lookup(intStack[--intStackPtr]);
			if (component.anInt6779 != -1) {
				intStack[intStackPtr++] = component.anInt6832;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 2702) {
			local13 = intStack[--intStackPtr];
			local3649 = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) local13);
			if (local3649 != null) {
				intStack[intStackPtr++] = 1;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 2703) {
			component = ComponentAccess.lookup(intStack[--intStackPtr]);
			if (component.slotChildren == null) {
				intStack[intStackPtr++] = 0;
				return;
			}
			local19 = component.slotChildren.length;
			for (local25 = 0; local25 < component.slotChildren.length; local25++) {
				if (component.slotChildren[local25] == null) {
					local19 = local25;
					break;
				}
			}
			intStack[intStackPtr++] = local19;
			return;
		}
		if (opcode == 2704 || opcode == 2705) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local3751 = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) local13);
			if (local3751 != null && local3751.anInt6979 == local19) {
				intStack[intStackPtr++] = 1;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		throw new IllegalStateException();
	}

	static void actions(int opcode) {
		Component component;
		int local19;
		component = ComponentAccess.lookup(intStack[--intStackPtr]);
		if (opcode == 2800) {
			intStack[intStackPtr++] = client.method900(component).method3911();
			return;
		}
		if (opcode == 2801) {
			local19 = intStack[--intStackPtr];
			local19--;
			if (component.options != null && local19 < component.options.length && component.options[local19] != null) {
				stringStack[stringStackPtr++] = component.options[local19];
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 2802) {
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
