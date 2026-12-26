package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.QuickChatPhrase;
import com.jagex.game.runetek5.StackFrame;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.config.rsinterface.Component;
import java.util.Calendar;
import org.openrs2.deob.annotation.OriginalMember;

/** One game-thread stack. Script arrays and active components persist between hooks. */
final class ScriptState {
	private ScriptState() {
	}

	@OriginalMember(owner = "client!nr", name = "a", descriptor = "[I")
	static int[] intLocals;

	@OriginalMember(owner = "client!nr", name = "g", descriptor = "Lclient!vq;")
	static QuickChatPhrase currentQuickChatPhrase;

	@OriginalMember(owner = "client!nr", name = "j", descriptor = "Lclient!uu;")
	static com.jagex.game.runetek5.config.rsinterface.Component activeComponent;

	@OriginalMember(owner = "client!nr", name = "u", descriptor = "Lclient!uu;")
	static com.jagex.game.runetek5.config.rsinterface.Component activeComponent2;

	@OriginalMember(owner = "client!nr", name = "y", descriptor = "[Ljava/lang/String;")
	static String[] stringVars;

	@OriginalMember(owner = "client!nr", name = "i", descriptor = "[I")
	static final int[] intStack = new int[1000];

	@OriginalMember(owner = "client!nr", name = "l", descriptor = "[Ljava/lang/String;")
	static final String[] stringStack = new String[1000];

	@OriginalMember(owner = "client!nr", name = "m", descriptor = "I")
	static int stringStackPtr = 0;

	@OriginalMember(owner = "client!nr", name = "n", descriptor = "[[I")
	static final int[][] arrayVars = new int[5][5000];

	@OriginalMember(owner = "client!nr", name = "q", descriptor = "I")
	static int intStackPtr = 0;

	@OriginalMember(owner = "client!nr", name = "s", descriptor = "Ljava/util/Calendar;")
	static final Calendar LOCAL_CALENDAR = Calendar.getInstance();

	@OriginalMember(owner = "client!nr", name = "t", descriptor = "[Lclient!b;")
	static final StackFrame[] frames = new StackFrame[50];

	@OriginalMember(owner = "client!nr", name = "w", descriptor = "[I")
	static final int[] globalArrayLengths = new int[5];

	@OriginalMember(owner = "client!nr", name = "x", descriptor = "I")
	static int framePtr = 0;

	@OriginalMember(owner = "client!nr", name = "A", descriptor = "[I")
	static final int[] coordConversionBuffer = new int[3];

	@OriginalMember(owner = "client!nr", name = "C", descriptor = "I")
	static int hookRequestCount = 0;

	static void resetStacks() {
		intStackPtr = 0;
		stringStackPtr = 0;
		framePtr = 0;
	}

	static void enter(ClientScript caller, int pc, ClientScript callee) {
		int[] integers = new int[callee.anInt55];
		String[] strings = new String[callee.anInt56];
		System.arraycopy(intStack, intStackPtr - callee.anInt54, integers, 0, callee.anInt54);
		System.arraycopy(stringStack, stringStackPtr - callee.anInt58, strings, 0, callee.anInt58);
		intStackPtr -= callee.anInt54;
		stringStackPtr -= callee.anInt58;
		StackFrame frame = new StackFrame();
		frame.script = caller;
		frame.pc = pc;
		frame.intVars = intLocals;
		frame.stringVars = stringVars;
		if (framePtr >= frames.length) {
			throw new RuntimeException();
		}
		frames[framePtr++] = frame;
		intLocals = integers;
		stringVars = strings;
	}

	static StackFrame leave() {
		StackFrame frame = frames[--framePtr];
		intLocals = frame.intVars;
		stringVars = frame.stringVars;
		return frame;
	}
}
