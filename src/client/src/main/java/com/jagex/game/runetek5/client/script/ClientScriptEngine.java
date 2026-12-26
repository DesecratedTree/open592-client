package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.client.script.opcode.ScriptInterpreter;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.deob.Static271;

/** Public script entry points for hooks, interface loading and world-map triggers. */
public final class ClientScriptEngine {
	private ClientScriptEngine() {
	}

	public static void executeHook(HookRequest hook) {
		ScriptInterpreter.executeHook(hook);
	}

	public static void runInterfaceOnLoad(int interfaceId) {
		ScriptInterpreter.runInterfaceOnLoad(interfaceId);
	}

	public static void runTrigger(Class186 trigger, int elementId, int category) {
		ScriptInterpreter.runTrigger(trigger, elementId, category);
	}

	public static void profileClear() {
		Static271.profileClear();
	}

	public static void profileOutput() {
		Static271.profileOutput();
	}
}
