package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.QuickChatPhrase;
import com.jagex.game.runetek5.StackFrame;
import com.jagex.game.runetek5.cache.node.GlGroundLayer;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.cache.node.lru.ParticleEffector;
import com.jagex.game.runetek5.client.script.HookArguments;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.TextureOpKaleidoscope;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.deob.DequeIterator;
import com.jagex.game.runetek5.deob.Static211;
import com.jagex.game.runetek5.deob.Static312;
import com.jagex.game.runetek5.entity.ParticleEmitter;
import com.jagex.game.runetek5.graphics.font.AbstractFontRenderer;
import com.jagex.game.runetek5.js5.request.RequestManager;
import com.jagex.game.runetek5.scene.Class28;
import com.jagex.game.runetek5.scene.Class4_Sub37;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub1;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.toolkit.opengl.effect.CubeMapSpecularEffect;
import java.util.Arrays;
import java.util.function.IntFunction;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

/** Executes core opcodes and dispatches extended commands on the same stacks. */
public final class ScriptInterpreter {
	static final int HOOK_LIMIT = 200000;
	static final int ON_LOAD_LIMIT = 2000000;

	private ScriptInterpreter() {
	}

	public static void executeHook(HookRequest hook) {
		executeHookInternal(hook, HOOK_LIMIT);
	}

	@OriginalMember(owner = "client!nr", name = "a", descriptor = "(Lclient!op;I)V")
	private static void executeHookInternal(@OriginalArg(0) HookRequest hook, @OriginalArg(1) int stackLimit) {
		ClientScript script = Static211.method3200((Integer) hook.params[0]);
		if (script != null) {
			bindArguments(hook, script);
			executeScript(script, stackLimit);
		}
	}

	static void bindArguments(HookRequest hook, ClientScript script) {
		Object[] params = hook.params;
		intLocals = new int[script.anInt55];
		int integer = 0;
		stringVars = new String[script.anInt56];
		int string = 0;
		for (int i = 1; i < params.length; i++) {
			if (params[i] instanceof Integer) {
				intLocals[integer++] = HookArguments.resolveInt((Integer) params[i], hook);
			} else if (params[i] instanceof String) {
				stringVars[string++] = HookArguments.resolveString((String) params[i], hook);
			}
		}
		hookRequestCount = hook.id;
	}

	public static void runInterfaceOnLoad(int interfaceId) {
		if (interfaceId == -1 || !Class4_Sub18.method2034(interfaceId)) {
			return;
		}
		Component[] components = ComponentAccess.cachedGroup(interfaceId);
		for (int i = 0; i < components.length; i++) {
			Component component = components[i];
			if (component.anObjectArray28 != null) {
				HookRequest hook = new HookRequest();
				hook.source = component;
				hook.params = component.anObjectArray28;
				executeHookInternal(hook, ON_LOAD_LIMIT);
			}
		}
	}

	public static void runTrigger(Class186 trigger, int elementId, int category) {
		ClientScript script = Class16_Sub4_Sub2.method2147(category, elementId, trigger);
		if (script == null) {
			return;
		}
		intLocals = new int[script.anInt55];
		stringVars = new String[script.anInt56];
		if (script.aClass186_1 == Static312.aClass186_13 || script.aClass186_1 == DequeIterator.aClass186_7 || script.aClass186_1 == AbstractFontRenderer.aClass186_16) {
			int left = 0;
			int top = 0;
			if (GlGroundLayer.aClass247_2 != null) {
				left = GlGroundLayer.aClass247_2.anInt6836;
				top = GlGroundLayer.aClass247_2.anInt6859;
			}
			intLocals[0] = MaterialType.aClass80_1.method2234() - left;
			intLocals[1] = MaterialType.aClass80_1.getDefaultValue() - top;
		}
		executeScript(script, HOOK_LIMIT);
	}

	@OriginalMember(owner = "client!nr", name = "a", descriptor = "(Lclient!ae;I)V")
	private static void executeScript(@OriginalArg(0) ClientScript clientScript, @OriginalArg(1) int stackLimit) {
		run(clientScript, stackLimit, Static211::method3200, ScriptErrors::report);
	}

	interface FailureHandler {
		void report(ClientScript script, Exception failure);
	}

	static void run(ClientScript clientScript, int stackLimit, IntFunction<ClientScript> lookup, FailureHandler errors) {
		resetStacks();
		int pc = -1;
		int[] opcodes = clientScript.anIntArray5;
		int[] operands = clientScript.anIntArray6;
		int index;
		try {
			int instructions = 0;
			while (true) {
				if (++instructions > stackLimit) {
					throw new RuntimeException("slow");
				}
				int opcode = opcodes[++pc];
				if (opcode >= 100) {
					OpcodeDispatcher.execute(opcode, operands[pc] == 1);
					continue;
				}
				int operand;
				switch (opcode) {
					case 0:
						intStack[intStackPtr++] = operands[pc];
						break;
					case 1:
						operand = operands[pc];
						intStack[intStackPtr++] = Class4_Sub6_Sub24.aClass114_1.activeVars[operand];
						break;
					case 2:
						operand = operands[pc];
						Class4_Sub6_Sub24.aClass114_1.setVarValueInt(intStack[--intStackPtr], operand);
						break;
					case 3:
						stringStack[stringStackPtr++] = clientScript.aStringArray1[pc];
						break;
					case 6:
						pc += operands[pc];
						break;
					case 7:
						intStackPtr -= 2;
						if (intStack[intStackPtr] != intStack[intStackPtr + 1]) {
							pc += operands[pc];
						}
						break;
					case 8:
						intStackPtr -= 2;
						if (intStack[intStackPtr] == intStack[intStackPtr + 1]) {
							pc += operands[pc];
						}
						break;
					case 9:
						intStackPtr -= 2;
						if (intStack[intStackPtr] < intStack[intStackPtr + 1]) {
							pc += operands[pc];
						}
						break;
					case 10:
						intStackPtr -= 2;
						if (intStack[intStackPtr] > intStack[intStackPtr + 1]) {
							pc += operands[pc];
						}
						break;
					case 21:
						if (framePtr == 0) {
							return;
						}
						StackFrame frame = leave();
						clientScript = frame.script;
						opcodes = clientScript.anIntArray5;
						operands = clientScript.anIntArray6;
						pc = frame.pc;
						break;
					case 25:
						operand = operands[pc];
						intStack[intStackPtr++] = Class4_Sub6_Sub24.aClass114_1.getVarBitValue(operand);
						break;
					case 27:
						operand = operands[pc];
						Class4_Sub6_Sub24.aClass114_1.method2835(operand, intStack[--intStackPtr]);
						break;
					case 31:
						intStackPtr -= 2;
						if (intStack[intStackPtr] <= intStack[intStackPtr + 1]) {
							pc += operands[pc];
						}
						break;
					case 32:
						intStackPtr -= 2;
						if (intStack[intStackPtr] >= intStack[intStackPtr + 1]) {
							pc += operands[pc];
						}
						break;
					case 33:
						intStack[intStackPtr++] = intLocals[operands[pc]];
						break;
					case 34:
						intLocals[operands[pc]] = intStack[--intStackPtr];
						break;
					case 35:
						stringStack[stringStackPtr++] = stringVars[operands[pc]];
						break;
					case 36:
						stringVars[operands[pc]] = stringStack[--stringStackPtr];
						break;
					case 37:
						operand = operands[pc];
						stringStackPtr -= operand;
						String joined = QuickChatPhrase.method5482(stringStackPtr, stringStack, operand);
						stringStack[stringStackPtr++] = joined;
						break;
					case 38:
						intStackPtr--;
						break;
					case 39:
						stringStackPtr--;
						break;
					case 40:
						operand = operands[pc];
						ClientScript callee = lookup.apply(operand);
						if (callee == null) {
							throw new RuntimeException();
						}
						enter(clientScript, pc, callee);
						clientScript = callee;
						opcodes = callee.anIntArray5;
						operands = callee.anIntArray6;
						pc = -1;
						break;
					case 42:
						intStack[intStackPtr++] = ParticleEffector.WALL_ROTATION_FLAGS[operands[pc]];
						break;
					case 43:
						operand = operands[pc];
						ParticleEffector.WALL_ROTATION_FLAGS[operand] = intStack[--intStackPtr];
						Class28.method670(operand);
						TextureOpKaleidoscope.aBoolean256 |= Class16_Sub1_Sub1.aBooleanArray3[operand];
						break;
					case 44:
						operand = operands[pc] >> 16;
						index = operands[pc] & 0xFFFF;
						int length = intStack[--intStackPtr];
						if (length < 0 || length > 5000) {
							throw new RuntimeException();
						}
						globalArrayLengths[operand] = length;
						Arrays.fill(arrayVars[operand], 0, length, index == 105 ? 0 : -1);
						break;
					case 45:
						operand = operands[pc];
						index = intStack[--intStackPtr];
						if (index < 0 || index >= globalArrayLengths[operand]) {
							throw new RuntimeException();
						}
						intStack[intStackPtr++] = arrayVars[operand][index];
						break;
					case 46:
						operand = operands[pc];
						intStackPtr -= 2;
						index = intStack[intStackPtr];
						if (index < 0 || index >= globalArrayLengths[operand]) {
							throw new RuntimeException();
						}
						arrayVars[operand][index] = intStack[intStackPtr + 1];
						break;
					case 47:
						String value = RequestManager.aStringArray20[operands[pc]];
						if (value == null) {
							value = "null";
						}
						stringStack[stringStackPtr++] = value;
						break;
					case 48:
						operand = operands[pc];
						RequestManager.aStringArray20[operand] = stringStack[--stringStackPtr];
						ParticleEmitter.method3629(operand);
						break;
					case 51:
						CubeMapSpecularEffect table = clientScript.aClass102Array1[operands[pc]];
						Class4_Sub37 branch = (Class4_Sub37) table.method2700((long) intStack[--intStackPtr]);
						if (branch != null) {
							pc += branch.anInt5426;
						}
						break;
					default:
						// The 592 loop skips unassigned core commands below 100.
						break;
				}
			}
		} catch (Exception failure) {
			errors.report(clientScript, failure);
		}
	}
}
