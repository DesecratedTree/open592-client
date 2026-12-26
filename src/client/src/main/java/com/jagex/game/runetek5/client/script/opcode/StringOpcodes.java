package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.client.script.ScriptCalendar;
import com.jagex.game.runetek5.client.script.ScriptStrings;
import com.jagex.game.runetek5.deob.Static209;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.model.particle.EmissiveTriangle;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class StringOpcodes {
	private StringOpcodes() {
	}

	static void execute(int opcode) {
		int second;
		int value;
		int first;
		boolean flag;
		String other;
		String text;
		if (opcode == 4100) {
			text = stringStack[--stringStackPtr];
			value = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptStrings.concatInt(text, value);
			return;
		}
		if (opcode == 4101) {
			stringStackPtr -= 2;
			text = stringStack[stringStackPtr];
			other = stringStack[stringStackPtr + 1];
			stringStack[stringStackPtr++] = ScriptStrings.concat(text, other);
			return;
		}
		if (opcode == 4102) {
			text = stringStack[--stringStackPtr];
			value = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptStrings.appendSignedInt(text, value);
			return;
		}
		if (opcode == 4103) {
			text = stringStack[--stringStackPtr];
			stringStack[stringStackPtr++] = ScriptStrings.lowercase(text);
			return;
		}
		if (opcode == 4104) {
			stringStack[stringStackPtr++] = runedayToDateString(intStack[--intStackPtr]);
			return;
		}
		if (opcode == 4105) {
			stringStackPtr -= 2;
			text = stringStack[stringStackPtr];
			other = stringStack[stringStackPtr + 1];
			if (SceneEntities.localPlayer().playerModel != null && SceneEntities.localPlayer().playerModel.female) {
				stringStack[stringStackPtr++] = other;
				return;
			}
			stringStack[stringStackPtr++] = text;
			return;
		}
		if (opcode == 4106) {
			first = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptStrings.fromInt(first);
			return;
		}
		if (opcode == 4107) {
			stringStackPtr -= 2;
			intStack[intStackPtr++] = EmissiveTriangle.method698(stringStack[stringStackPtr + 1], stringStack[stringStackPtr], NativeBillboardFace.anInt3423);
			return;
		}
		com.jagex.game.runetek5.graphics.font.FontMetrics metrics;
		if (opcode == 4108) {
			text = stringStack[--stringStackPtr];
			intStackPtr -= 2;
			value = intStack[intStackPtr];
			second = intStack[intStackPtr + 1];
			metrics = ParticleList.method3546(second, Static209.aClass76_48);
			intStack[intStackPtr++] = metrics.method2347(PingWorker.aClass57Array18, value, text);
			return;
		}
		if (opcode == 4109) {
			text = stringStack[--stringStackPtr];
			intStackPtr -= 2;
			value = intStack[intStackPtr];
			second = intStack[intStackPtr + 1];
			metrics = ParticleList.method3546(second, Static209.aClass76_48);
			intStack[intStackPtr++] = metrics.method2349(text, value, PingWorker.aClass57Array18);
			return;
		}
		if (opcode == 4110) {
			stringStackPtr -= 2;
			text = stringStack[stringStackPtr];
			other = stringStack[stringStackPtr + 1];
			stringStack[stringStackPtr++] = ScriptStrings.choose(intStack[--intStackPtr] == 1, text, other);
			return;
		}
		if (opcode == 4111) {
			text = stringStack[--stringStackPtr];
			stringStack[stringStackPtr++] = ScriptStrings.escapeTags(text);
			return;
		}
		if (opcode == 4112) {
			text = stringStack[--stringStackPtr];
			value = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptStrings.appendChar(text, value);
			return;
		}
		if (opcode == 4113) {
			first = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptStrings.isPrintable(first) ? 1 : 0;
			return;
		}
		if (opcode == 4114) {
			first = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptStrings.isAlphanumeric(first) ? 1 : 0;
			return;
		}
		if (opcode == 4115) {
			first = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptStrings.isLetter(first) ? 1 : 0;
			return;
		}
		if (opcode == 4116) {
			first = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptStrings.isDigit(first) ? 1 : 0;
			return;
		}
		if (opcode == 4117) {
			text = stringStack[--stringStackPtr];
			intStack[intStackPtr++] = ScriptStrings.length(text);
			return;
		}
		if (opcode == 4118) {
			text = stringStack[--stringStackPtr];
			intStackPtr -= 2;
			value = intStack[intStackPtr];
			second = intStack[intStackPtr + 1];
			stringStack[stringStackPtr++] = text.substring(value, second);
			return;
		}
		if (opcode == 4119) {
			text = stringStack[--stringStackPtr];
			stringStack[stringStackPtr++] = ScriptStrings.stripTags(text);
			return;
		}
		if (opcode == 4120) {
			text = stringStack[--stringStackPtr];
			intStackPtr -= 2;
			value = intStack[intStackPtr];
			second = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = text.indexOf(value, second);
			return;
		}
		if (opcode == 4121) {
			stringStackPtr -= 2;
			text = stringStack[stringStackPtr];
			other = stringStack[stringStackPtr + 1];
			second = intStack[--intStackPtr];
			intStack[intStackPtr++] = text.indexOf(other, second);
			return;
		}
		if (opcode == 4122) {
			first = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptStrings.toLowerCase(first);
			return;
		}
		if (opcode == 4123) {
			first = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptStrings.toUpperCase(first);
			return;
		}
		if (opcode == 4124) {
			flag = intStack[--intStackPtr] != 0;
			value = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptStrings.formatLong(flag, (long) value, 0, NativeBillboardFace.anInt3423);
			return;
		}
		if (opcode == 4125) {
			text = stringStack[--stringStackPtr];
			value = intStack[--intStackPtr];
			com.jagex.game.runetek5.graphics.font.FontMetrics local8210 = ParticleList.method3546(value, Static209.aClass76_48);
			intStack[intStackPtr++] = local8210.method2342(text, PingWorker.aClass57Array18);
			return;
		}
		throw new IllegalStateException();
	}

	@OriginalMember(owner = "client!nr", name = "a", descriptor = "(I)Ljava/lang/String;")
	private static String runedayToDateString(@OriginalArg(0) int runeday) {
		return ScriptCalendar.formatDate(runeday, LOCAL_CALENDAR);
	}
}
