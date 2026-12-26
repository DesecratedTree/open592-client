package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.client.script.HookArguments;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

class ScriptInterpreterTest {
	private static final ScriptInterpreter.FailureHandler FAIL = (script, failure) -> fail(failure);

	private static ClientScript script(int... code) {
		ClientScript script = new ClientScript();
		script.anIntArray5 = code;
		script.anIntArray6 = new int[code.length];
		script.aStringArray1 = new String[code.length];
		return script;
	}

	@org.junit.jupiter.api.AfterEach
	void cleanUp() {
		resetStacks();
		intLocals = null;
		stringVars = null;
		hookRequestCount = 0;
		Arrays.fill(frames, null);
		Arrays.fill(stringStack, null);
	}

	@Test
	void mixedHookArgumentsAndNestedReturnKeepOrder() {
		HookRequest hook = new HookRequest();
		hook.id = 4;
		hook.typedKeyCode = 12;
		hook.aString50 = "base";
		hook.params = new Object[] {55, "event_opbase", HookArguments.KEY_CODE, "end", 5};
		ClientScript caller = script(33, 35, 33, 35, 40, 33, 35, 21);
		caller.anIntArray6 = new int[] {0, 0, 1, 1, 42, 0, 1, 0};
		caller.anInt55 = caller.anInt56 = 2;
		ClientScript child = script(33, 33, 4001, 35, 35, 4101, 21);
		child.anIntArray6 = new int[] {0, 1, 0, 0, 1, 0, 0};
		child.anInt54 = child.anInt55 = child.anInt56 = child.anInt58 = 2;
		ScriptInterpreter.bindArguments(hook, caller);
		ScriptInterpreter.run(caller, 15, id -> {
			assertEquals(42, id);
			return child;
		}, FAIL);
		assertEquals(4, hookRequestCount);
		assertEquals(0, framePtr);
		assertEquals(2, intStackPtr);
		assertEquals(2, stringStackPtr);
		assertArrayEquals(new int[] {7, 12}, Arrays.copyOf(intStack, intStackPtr));
		assertArrayEquals(new String[] {"baseend", "end"}, Arrays.copyOf(stringStack, stringStackPtr));
	}

	@Test
	void nestedCallsShareBudgetAndNextRunStartsEmpty() {
		ClientScript caller = script(40, 21);
		ClientScript child = script(0, 21);
		caller.aString2 = "parent";
		child.aString2 = "child";
		StringBuilder report = new StringBuilder();
		ScriptInterpreter.run(caller, 2, id -> child,
				(script, error) -> report.append(ScriptErrors.context(script, error)));
		assertEquals("Clientscript error in: child\nvia: parent\nOp: -1\nMessage: slow\n", report.toString());
		assertEquals(1, framePtr);
		ScriptInterpreter.run(script(21), 1, id -> null, FAIL);
		assertEquals(0, framePtr);
		assertEquals(0, intStackPtr);
		assertEquals(0, stringStackPtr);
	}

	@Test
	void recursiveCallsStopAtFiftyFrames() {
		ClientScript recursive = script(40);
		recursive.aLong224 = 77;
		StringBuilder report = new StringBuilder();
		ScriptInterpreter.run(recursive, 100, id -> recursive,
				(script, error) -> report.append(ScriptErrors.context(script, error)));
		assertEquals(50, framePtr);
		assertTrue(report.toString().startsWith("CS2: 77 v: 77 "));
		assertTrue(report.toString().endsWith("op: -1"));
	}

	@Test
	void scriptArrayDefaultsAndBounds() {
		int oldLength = globalArrayLengths[0];
		int oldValue = arrayVars[0][0];
		try {
			for (int type : new int[] {0, 105}) {
				ClientScript program = script(0, 44, 0, 45, 21);
				program.anIntArray6 = new int[] {1, type, 0, 0, 0};
				ScriptInterpreter.run(program, 5, id -> null, FAIL);
				assertEquals(type == 105 ? 0 : -1, intStack[0]);
				program.anIntArray6[2] = 1;
				assertThrows(RuntimeException.class, () -> ScriptInterpreter.run(program, 5, id -> null,
						(script, error) -> { throw (RuntimeException) error; }));
			}
		} finally {
			globalArrayLengths[0] = oldLength;
			arrayVars[0][0] = oldValue;
		}
	}
}
