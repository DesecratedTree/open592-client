package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.deob.Class249;
import com.jagex.game.runetek5.deob.Static441;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

/** Preserve the original named and anonymous script diagnostics, including the -1 op marker. */
final class ScriptErrors {
	private ScriptErrors() {
	}

	static String context(ClientScript script, Exception failure) {
		boolean named = script.aString2 != null;
		StringBuilder message = new StringBuilder();
		if (named) {
			message.append("Clientscript error in: ").append(script.aString2).append('\n');
		} else {
			message.append("CS2: ").append(script.aLong224).append(' ');
		}
		for (int i = framePtr - 1; i >= 0; i--) {
			ClientScript caller = frames[i].script;
			if (named) {
				message.append("via: ").append(caller.aString2).append('\n');
			} else {
				message.append("v: ").append(caller.aLong224).append(' ');
			}
		}
		message.append(named ? "Op: -1\n" : "op: -1");
		if (named && failure.getMessage() != null && !failure.getMessage().isEmpty()) {
			message.append("Message: ").append(failure.getMessage()).append('\n');
		}
		return message.toString();
	}

	static void report(ClientScript script, Exception failure) {
		if (script.aString2 != null) {
			Class249.method5323("Clientscript error in: " + script.aString2);
		}
		String message = context(script, failure);
		Class64_Sub1.method1654(failure, message);
		if (script.aString2 != null) {
			Static441.method5568(message);
		}
	}
}
