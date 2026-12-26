package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class38;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub17;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlElementsArrayBuffer;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ComponentLayoutOpcodes {
	private ComponentLayoutOpcodes() {
	}

	static void execute(int opcode, Component component) {
		int verticalMode;
		int horizontalMode;
		if (opcode == 1000) {
			intStackPtr -= 4;
			component.anInt6804 = intStack[intStackPtr];
			component.anInt6808 = intStack[intStackPtr + 1];
			horizontalMode = intStack[intStackPtr + 2];
			if (horizontalMode < 0) {
				horizontalMode = 0;
			} else if (horizontalMode > 5) {
				horizontalMode = 5;
			}
			verticalMode = intStack[intStackPtr + 3];
			if (verticalMode < 0) {
				verticalMode = 0;
			} else if (verticalMode > 5) {
				verticalMode = 5;
			}
			component.aByte79 = (byte) horizontalMode;
			component.aByte81 = (byte) verticalMode;
			Class4_Sub12_Sub1.method1142(component);
			Class4_Sub17.method2016(component);
			if (component.anInt6865 == -1) {
				GlElementsArrayBuffer.method3994(component.anInt6809);
			}
			return;
		}
		if (opcode == 1001) {
			intStackPtr -= 4;
			component.anInt6816 = intStack[intStackPtr];
			component.anInt6802 = intStack[intStackPtr + 1];
			component.anInt6822 = 0;
			component.anInt6792 = 0;
			horizontalMode = intStack[intStackPtr + 2];
			if (horizontalMode < 0) {
				horizontalMode = 0;
			} else if (horizontalMode > 4) {
				horizontalMode = 4;
			}
			verticalMode = intStack[intStackPtr + 3];
			if (verticalMode < 0) {
				verticalMode = 0;
			} else if (verticalMode > 4) {
				verticalMode = 4;
			}
			component.aByte80 = (byte) horizontalMode;
			component.aByte78 = (byte) verticalMode;
			Class4_Sub12_Sub1.method1142(component);
			Class4_Sub17.method2016(component);
			if (component.anInt6840 == 0) {
				Class95_Sub3_Sub1.method4998(component, false);
			}
			return;
		}
		if (opcode == 1003) {
			boolean hidden = intStack[--intStackPtr] == 1;
			if (component.hidden != hidden) {
				component.hidden = hidden;
				Class4_Sub12_Sub1.method1142(component);
			}
			if (component.anInt6865 == -1) {
				Class38.method842(component.anInt6809);
			}
			return;
		}
		if (opcode == 1004) {
			intStackPtr -= 2;
			component.anInt6774 = intStack[intStackPtr];
			component.anInt6856 = intStack[intStackPtr + 1];
			Class4_Sub12_Sub1.method1142(component);
			Class4_Sub17.method2016(component);
			if (component.anInt6840 == 0) {
				Class95_Sub3_Sub1.method4998(component, false);
			}
			return;
		}
		if (opcode == 1005) {
			component.aBoolean622 = intStack[--intStackPtr] == 1;
			return;
		}
		throw new IllegalStateException();
	}
}
