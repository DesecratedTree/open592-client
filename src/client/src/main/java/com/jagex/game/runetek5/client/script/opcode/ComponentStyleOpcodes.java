package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.ModeWhere;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub33;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class133;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.deob.Class229;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.Class62;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.deob.Static410;
import com.jagex.game.runetek5.graphics.gl.OpenGlCubeTextureGenerator;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlElementsArrayBuffer;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ComponentStyleOpcodes {
	private ComponentStyleOpcodes() {
	}

	static void execute(int opcode, Component component) {
		int paramValue;
		int value;
		String paramText;
		String text;
		if (opcode == 1100) {
			intStackPtr -= 2;
			component.anInt6825 = intStack[intStackPtr];
			if (component.anInt6825 > component.anInt6821 - component.anInt6833) {
				component.anInt6825 = component.anInt6821 - component.anInt6833;
			}
			if (component.anInt6825 < 0) {
				component.anInt6825 = 0;
			}
			component.anInt6849 = intStack[intStackPtr + 1];
			if (component.anInt6849 > component.anInt6834 - component.anInt6805) {
				component.anInt6849 = component.anInt6834 - component.anInt6805;
			}
			if (component.anInt6849 < 0) {
				component.anInt6849 = 0;
			}
			Class4_Sub12_Sub1.method1142(component);
			if (component.anInt6865 == -1) {
				Class189.method4176(component.anInt6809);
			}
			return;
		}
		if (opcode == 1101) {
			component.anInt6772 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			if (component.anInt6865 == -1) {
				Static410.method5271(component.anInt6809);
			}
			return;
		}
		if (opcode == 1102) {
			component.aBoolean618 = intStack[--intStackPtr] == 1;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1103) {
			component.anInt6851 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1104) {
			component.anInt6794 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1105) {
			value = intStack[--intStackPtr];
			if (component.lb != value) {
				component.lb = value;
				Class4_Sub12_Sub1.method1142(component);
			}
			if (component.anInt6865 == -1) {
				Class4_Sub6_Sub22.method3502(component.anInt6809);
			}
			return;
		}
		if (opcode == 1106) {
			component.anInt6818 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1107) {
			component.aBoolean621 = intStack[--intStackPtr] == 1;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1108) {
			component.anInt6796 = 1;
			component.anInt6781 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			if (component.anInt6865 == -1) {
				Class229.method5086(component.anInt6809);
			}
			return;
		}
		if (opcode == 1109) {
			intStackPtr -= 6;
			component.anInt6814 = intStack[intStackPtr];
			component.anInt6826 = intStack[intStackPtr + 1];
			component.anInt6844 = intStack[intStackPtr + 2];
			component.anInt6858 = intStack[intStackPtr + 3];
			component.anInt6843 = intStack[intStackPtr + 4];
			component.spriteScale = intStack[intStackPtr + 5];
			Class4_Sub12_Sub1.method1142(component);
			if (component.anInt6865 == -1) {
				ModeWhere.method4942(component.anInt6809);
				OpenGlCubeTextureGenerator.method2667(component.anInt6809);
			}
			return;
		}
		if (opcode == 1110) {
			value = intStack[--intStackPtr];
			if (component.anInt6788 != value) {
				component.anInt6788 = value;
				component.anInt6815 = 0;
				component.anInt6783 = 1;
				component.anInt6829 = 0;
				Class4_Sub12_Sub1.method1142(component);
			}
			if (component.anInt6865 == -1) {
				Class4_Sub6_Sub33.method5045(component.anInt6809);
			}
			return;
		}
		if (opcode == 1111) {
			component.aBoolean620 = intStack[--intStackPtr] == 1;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1112) {
			text = stringStack[--stringStackPtr];
			if (!text.equals(component.aString67)) {
				component.aString67 = text;
				Class4_Sub12_Sub1.method1142(component);
			}
			if (component.anInt6865 == -1) {
				Class62.method1608(component.anInt6809);
			}
			return;
		}
		if (opcode == 1113) {
			component.anInt6791 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			if (component.anInt6865 == -1) {
				GlElementsArrayBuffer.method3995(component.anInt6809);
			}
			return;
		}
		if (opcode == 1114) {
			intStackPtr -= 3;
			component.anInt6838 = intStack[intStackPtr];
			component.anInt6803 = intStack[intStackPtr + 1];
			component.anInt6853 = intStack[intStackPtr + 2];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1115) {
			component.aBoolean615 = intStack[--intStackPtr] == 1;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1116) {
			component.anInt6831 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1117) {
			component.anInt6778 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1118) {
			component.aBoolean609 = intStack[--intStackPtr] == 1;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1119) {
			component.aBoolean623 = intStack[--intStackPtr] == 1;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1120) {
			intStackPtr -= 2;
			component.anInt6821 = intStack[intStackPtr];
			component.anInt6834 = intStack[intStackPtr + 1];
			Class4_Sub12_Sub1.method1142(component);
			if (component.anInt6840 == 0) {
				Class95_Sub3_Sub1.method4998(component, false);
			}
			return;
		}
		if (opcode == 1121) {
			intStackPtr -= 2;
			component.anInt6862 = (short) intStack[intStackPtr];
			component.anInt6782 = (short) intStack[intStackPtr + 1];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1122) {
			component.aBoolean614 = intStack[--intStackPtr] == 1;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1123) {
			component.spriteScale = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			if (component.anInt6865 == -1) {
				ModeWhere.method4942(component.anInt6809);
			}
			return;
		}
		if (opcode == 1124) {
			value = intStack[--intStackPtr];
			component.aBoolean610 = value == 1;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1125) {
			intStackPtr -= 2;
			component.anInt6846 = intStack[intStackPtr];
			component.anInt6793 = intStack[intStackPtr + 1];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1126) {
			component.anInt6817 = intStack[--intStackPtr];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		Class133 paramType;
		if (opcode == 1127) {
			intStackPtr -= 2;
			value = intStack[intStackPtr];
			paramValue = intStack[intStackPtr + 1];
			paramType = Class4_Sub1_Sub11.aClass180_1.method4121(value);
			if (paramValue != paramType.anInt4123) {
				component.method5315(value, paramValue);
				return;
			}
			component.method5303(value);
			return;
		}
		if (opcode == 1128) {
			value = intStack[--intStackPtr];
			paramText = stringStack[--stringStackPtr];
			paramType = Class4_Sub1_Sub11.aClass180_1.method4121(value);
			if (!paramType.aString40.equals(paramText)) {
				component.method5297(paramText, value);
				return;
			}
			component.method5303(value);
			return;
		}
		throw new IllegalStateException();
	}
}
