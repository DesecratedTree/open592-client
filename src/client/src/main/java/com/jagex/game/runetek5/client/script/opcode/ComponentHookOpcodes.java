package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.config.rsinterface.Component;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ComponentHookOpcodes {
	private ComponentHookOpcodes() {
	}

	static void execute(int opcode, Component component) {
		String signature = stringStack[--stringStackPtr];
		int[] triggers = null;
		if (signature.endsWith("Y")) {
			int count = intStack[--intStackPtr];
			if (count > 0) {
				triggers = new int[count];
				while (count-- > 0) {
					triggers[count] = intStack[--intStackPtr];
				}
			}
			signature = signature.substring(0, signature.length() - 1);
		}
		Object[] arguments = new Object[signature.length() + 1];
		for (int index = arguments.length - 1; index >= 1; index--) {
			if (signature.charAt(index - 1) == 's') {
				arguments[index] = stringStack[--stringStackPtr];
			} else {
				arguments[index] = Integer.valueOf(intStack[--intStackPtr]);
			}
		}
		int scriptId = intStack[--intStackPtr];
		if (scriptId == -1) {
			arguments = null;
		} else {
			arguments[0] = Integer.valueOf(scriptId);
		}
		if (opcode == 1400) {
			component.anObjectArray12 = arguments;
		} else if (opcode == 1401) {
			component.anObjectArray22 = arguments;
		} else if (opcode == 1402) {
			component.anObjectArray33 = arguments;
		} else if (opcode == 1403) {
			component.anObjectArray32 = arguments;
		} else if (opcode == 1404) {
			component.anObjectArray9 = arguments;
		} else if (opcode == 1405) {
			component.anObjectArray26 = arguments;
		} else if (opcode == 1406) {
			component.anObjectArray25 = arguments;
		} else if (opcode == 1407) {
			component.anObjectArray18 = arguments;
			component.anIntArray515 = triggers;
		} else if (opcode == 1408) {
			component.anObjectArray8 = arguments;
		} else if (opcode == 1409) {
			component.anObjectArray15 = arguments;
		} else if (opcode == 1410) {
			component.anObjectArray16 = arguments;
		} else if (opcode == 1411) {
			component.anObjectArray23 = arguments;
		} else if (opcode == 1412) {
			component.anObjectArray27 = arguments;
		} else if (opcode == 1414) {
			component.anObjectArray19 = arguments;
			component.anIntArray520 = triggers;
		} else if (opcode == 1415) {
			component.anObjectArray36 = arguments;
			component.anIntArray522 = triggers;
		} else if (opcode == 1416) {
			component.anObjectArray21 = arguments;
		} else if (opcode == 1417) {
			component.anObjectArray24 = arguments;
		} else if (opcode == 1418) {
			component.anObjectArray11 = arguments;
		} else if (opcode == 1419) {
			component.anObjectArray20 = arguments;
		} else if (opcode == 1420) {
			component.anObjectArray35 = arguments;
		} else if (opcode == 1421) {
			component.anObjectArray31 = arguments;
		} else if (opcode == 1422) {
			component.anObjectArray14 = arguments;
		} else if (opcode == 1423) {
			component.anObjectArray29 = arguments;
		} else if (opcode == 1424) {
			component.anObjectArray10 = arguments;
		} else if (opcode == 1425) {
			component.anObjectArray13 = arguments;
		} else if (opcode == 1426) {
			component.anObjectArray6 = arguments;
		} else if (opcode == 1427) {
			component.anObjectArray7 = arguments;
		} else if (opcode == 1428) {
			component.anObjectArray30 = arguments;
			component.anIntArray518 = triggers;
		} else if (opcode == 1429) {
			component.anObjectArray34 = arguments;
			component.anIntArray517 = triggers;
		} else if (opcode == 1430) {
			component.anObjectArray17 = arguments;
		}
		component.aBoolean612 = true;
	}
}
