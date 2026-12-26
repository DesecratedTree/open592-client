package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.client.script.ScriptCalendar;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub36;
import com.jagex.game.runetek5.deob.Class95;
import com.jagex.game.runetek5.graphics.shader.Texture3DShaderGL;
import com.jagex.game.runetek5.network.packet.ServerProt;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

class OpcodeDispatcherTest {
	private final Component[][] interfaces = Class4_Sub36.aClass247ArrayArray2;
	private final Component primary = activeComponent;
	private final Component secondary = activeComponent2;
	private final ServerProt mode = Class95.aClass117_9;
	private final int depth = hookRequestCount;

	@org.junit.jupiter.api.AfterEach
	void restore() {
		Class4_Sub36.aClass247ArrayArray2 = interfaces;
		Class95.aClass117_9 = mode;
		activeComponent = primary;
		activeComponent2 = secondary;
		hookRequestCount = depth;
		resetStacks();
		Arrays.fill(stringStack, null);
	}

	private static void run(int[] commands, int... operands) {
		assertEquals(commands.length, operands.length);
		ClientScript script = new ClientScript();
		script.anIntArray5 = commands;
		script.anIntArray6 = operands;
		ScriptInterpreter.run(script, commands.length, id -> fail("Unexpected call"),
				(current, failure) -> { throw (RuntimeException) failure; });
	}

	@Test
	void componentReadsDistinguishPrimarySecondaryAndExplicitTargets() {
		activeComponent = new Component();
		activeComponent.anInt6836 = 17;
		activeComponent2 = new Component();
		activeComponent2.anInt6836 = 23;
		Component explicit = new Component();
		explicit.anInt6836 = 55;
		Class4_Sub36.aClass247ArrayArray2 = new Component[][] {null, {explicit}};
		run(new int[] {1500, 1500, 0, 2500, 21}, 0, 1, 65536, 1, 0);
		assertEquals(3, intStackPtr);
		assertArrayEquals(new int[] {17, 23, 55}, Arrays.copyOf(intStack, intStackPtr));
	}

	@Test
	void explicitHookPopsTargetBeforeTriggersAndMixedArguments() {
		Component target = new Component();
		Class4_Sub36.aClass247ArrayArray2 = new Component[][] {{target}};
		ClientScript script = new ClientScript();
		script.anIntArray5 = new int[] {0, 0, 3, 0, 0, 0, 3, 0, 2407, 21};
		script.anIntArray6 = new int[] {24, 15, 0, 4, 9, 2, 0, 0, 1, 0};
		script.aStringArray1 = new String[10];
		script.aStringArray1[2] = "arg";
		script.aStringArray1[6] = "isY";
		ScriptInterpreter.run(script, 10, id -> null, (current, error) -> fail(error));
		assertArrayEquals(new Object[] {24, 15, "arg"}, target.anObjectArray18);
		assertArrayEquals(new int[] {4, 9}, target.anIntArray515);
		assertEquals(0, intStackPtr);
		assertEquals(0, stringStackPtr);
		assertTrue(target.aBoolean612);
	}

	@Test
	void resizeHookDepthAndModeGuardsRunBeforeHandlers() {
		activeComponent = new Component();
		hookRequestCount = 9;
		run(new int[] {1927, 21}, 0, 0);
		hookRequestCount = 10;
		assertEquals("C29xx-1", assertThrows(RuntimeException.class,
				() -> run(new int[] {1927, 21}, 0, 0)).getMessage());
		Class95.aClass117_9 = null;
		Class4_Sub36.aClass247ArrayArray2 = new Component[][] {new Component[4]};
		assertThrows(IllegalStateException.class, () -> run(new int[] {0, 6703, 21}, 0, 0, 0));
		assertEquals(1, intStackPtr);
		Class95.aClass117_9 = Texture3DShaderGL.aClass117_1;
		run(new int[] {0, 6703, 21}, 0, 0, 0);
		assertEquals(4, intStack[0]);
	}

	@Test
	void extendedCommandsShareCoreStacksAndConditionalJumps() {
		run(new int[] {0, 6304, 0, 8, 0, 0, 0, 0, 4018, 4104, 21},
				2000, 0, 1, 1, 99, 0, 3, 4, 0, 0, 0);
		assertEquals(0, intStackPtr);
		assertEquals(1, stringStackPtr);
		assertEquals(ScriptCalendar.formatDate(0, LOCAL_CALENDAR), stringStack[0]);
	}

	@Test
	void unsupportedExtendedCommandsFailWithoutEatingOperands() {
		for (int opcode : new int[] {300, 999, 3000, 3499, 3700, 4019, 4601, 4999,
				5049, 5099, 5199, 5700, 5999, 6399, 6899, 6900, 9999}) {
			assertThrows(IllegalStateException.class, () -> run(new int[] {0, opcode, 21}, 7, 0, 0));
			assertEquals(1, intStackPtr);
			assertEquals(7, intStack[0]);
		}
		assertEquals("Command: 10000", assertThrows(IllegalStateException.class,
				() -> run(new int[] {10000}, 0)).getMessage());
	}
}
