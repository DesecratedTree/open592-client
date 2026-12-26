package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.config.param.ParamTypeList;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class56;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ComponentActionOpcodes {
	private ComponentActionOpcodes() {
	}

	static void execute(int opcode, Component component) {
		int local25;
		int local19;
		int local353;
		int local2290;
		if (opcode == 1300) {
			local19 = intStack[--intStackPtr] - 1;
			if (local19 >= 0 && local19 <= 9) {
				component.method5305(stringStack[--stringStackPtr], local19);
				return;
			}
			stringStackPtr--;
			return;
		}
		if (opcode == 1301) {
			intStackPtr -= 2;
			local19 = intStack[intStackPtr];
			local25 = intStack[intStackPtr + 1];
			if (local19 == -1 && local25 == -1) {
				component.depthChildOverride = null;
				return;
			}
			component.depthChildOverride = ComponentAccess.lookup(local19, local25);
			return;
		}
		if (opcode == 1302) {
			local19 = intStack[--intStackPtr];
			if (local19 != GlRectangleTexture.anInt5106 && local19 != Class56.anInt1656 && local19 != ParamTypeList.anInt6419) {
				return;
			}
			component.anInt6777 = local19;
			return;
		}
		if (opcode == 1303) {
			component.anInt6795 = intStack[--intStackPtr];
			return;
		}
		if (opcode == 1304) {
			component.anInt6786 = intStack[--intStackPtr];
			return;
		}
		if (opcode == 1305) {
			component.aString66 = stringStack[--stringStackPtr];
			return;
		}
		if (opcode == 1306) {
			component.aString68 = stringStack[--stringStackPtr];
			return;
		}
		if (opcode == 1307) {
			component.options = null;
			return;
		}
		if (opcode == 1308) {
			component.anInt6773 = intStack[--intStackPtr];
			component.anInt6790 = intStack[--intStackPtr];
			return;
		}
		if (opcode == 1309) {
			local19 = intStack[--intStackPtr];
			local25 = intStack[--intStackPtr];
			if (local25 >= 1 && local25 <= 10) {
				component.method5298(local19, local25 - 1);
			}
			return;
		}
		if (opcode == 1310) {
			component.aString64 = stringStack[--stringStackPtr];
			return;
		}
		if (opcode == 1311) {
			component.anInt6845 = intStack[--intStackPtr];
			return;
		}
		if (opcode == 1312 || opcode == 1313) {
			if (opcode == 1312) {
				intStackPtr -= 3;
				local19 = intStack[intStackPtr] - 1;
				local25 = intStack[intStackPtr + 1];
				local353 = intStack[intStackPtr + 2];
				if (local19 < 0 || local19 > 9) {
					throw new RuntimeException("IOR13121313");
				}
			} else {
				intStackPtr -= 2;
				local19 = 10;
				local25 = intStack[intStackPtr];
				local353 = intStack[intStackPtr + 1];
			}
			if (component.keyTriggeringAction == null) {
				if (local25 == 0) {
					return;
				}
				component.keyTriggeringAction = new byte[11];
				component.keyTriggerParams = new byte[11];
				component.anIntArray523 = new int[11];
			}
			component.keyTriggeringAction[local19] = (byte) local25;
			if (local25 == 0) {
				component.aBoolean624 = false;
				for (local2290 = 0; local2290 < component.keyTriggeringAction.length; local2290++) {
					if (component.keyTriggeringAction[local2290] != 0) {
						component.aBoolean624 = true;
						break;
					}
				}
			} else {
				component.aBoolean624 = true;
			}
			component.keyTriggerParams[local19] = (byte) local353;
			return;
		}
		if (opcode == 1314) {
			component.anInt6789 = intStack[--intStackPtr];
			return;
		}
		throw new IllegalStateException();
	}
}
