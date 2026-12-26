package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.client.script.ScriptViewport;
import com.jagex.game.runetek5.config.cursor.CursorType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMandelbrot;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.core.compress.BzipDecompressor;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Class4_Sub17;
import com.jagex.game.runetek5.deob.Class83;
import com.jagex.game.runetek5.deob.Static14;
import com.jagex.game.runetek5.deob.Static298;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ViewportOpcodes {
	private ViewportOpcodes() {
	}

	static void execute(int opcode) {
		if (opcode == 6200) {
			intStackPtr -= 2;
			Static298.aShort67 = (short) ScriptViewport.positiveOrDefault(intStack[intStackPtr], 256);
			Class83.aShort24 = (short) ScriptViewport.positiveOrDefault(intStack[intStackPtr + 1], 205);
			return;
		}
		if (opcode == 6201) {
			intStackPtr -= 2;
			Static14.aShort1 = (short) ScriptViewport.positiveOrDefault(intStack[intStackPtr], 256);
			BzipDecompressor.aShort13 = (short) ScriptViewport.positiveOrDefault(intStack[intStackPtr + 1], 320);
			return;
		}
		if (opcode == 6202) {
			intStackPtr -= 4;
			TextureOpMandelbrot.aShort66 = (short) ScriptViewport.positiveOrDefault(intStack[intStackPtr], 1);
			Class4_Sub17.aShort18 = (short) ScriptViewport.orderedOrMax(intStack[intStackPtr + 1], TextureOpMandelbrot.aShort66);
			CursorType.aShort19 = (short) ScriptViewport.positiveOrDefault(intStack[intStackPtr + 2], 1);
			Class244.aShort100 = (short) ScriptViewport.orderedOrMax(intStack[intStackPtr + 3], CursorType.aShort19);
			return;
		}
		if (opcode == 6203) {
			GameShell.method878(0, ParticleProducerType.aClass247_7.anInt6833, 0, false, ParticleProducerType.aClass247_7.anInt6805);
			intStack[intStackPtr++] = Class196.anInt5685;
			intStack[intStackPtr++] = Class16_Sub4_Sub2.anInt2527;
			return;
		}
		if (opcode == 6204) {
			intStack[intStackPtr++] = Static14.aShort1;
			intStack[intStackPtr++] = BzipDecompressor.aShort13;
			return;
		}
		if (opcode == 6205) {
			intStack[intStackPtr++] = Static298.aShort67;
			intStack[intStackPtr++] = Class83.aShort24;
			return;
		}
		throw new IllegalStateException();
	}
}
