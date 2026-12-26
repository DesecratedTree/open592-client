package com.jagex.game.runetek5.client.console;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConsoleCommandsTest {

	@Test
	void restrictedWorldRequiresAtLeastTwoRights() {
		for (int rights = 0; rights <= 3; rights++) {
			assertTrue(ConsoleCommands.allowed(false, rights));
			assertEquals(rights >= 2, ConsoleCommands.allowed(true, rights));
		}
	}

	@Test
	void displayModesAcceptOnlyStockCommands() {
		for (int mode = 0; mode <= 4; mode++) {
			assertEquals(mode >= 1 && mode <= 3 ? mode : -1, DisplayCommands.displayMode("Wm" + mode, "wm", 1));
			assertEquals(mode <= 3 ? mode : -1, DisplayCommands.displayMode("tK" + mode, "tk", 0));
		}
		for (String command : new String[] { "tk", "tk00", "tk ", "tk1 ", "tk-1", "wm1" }) {
			assertEquals(-1, DisplayCommands.displayMode(command, "tk", 0), command);
		}
	}

	@Test
	void localResponseStopsDispatchAndFallbackPreservesGeneratedFlag() {
		List<String> messages = new ArrayList<>();
		List<String> forwarded = new ArrayList<>();
		for (String command : new String[] {"maxfps", "fps 50", "unknown Command"}) {
			ConsoleCommands.dispatch(command, command.startsWith("unknown"), messages::add,
					(text, generated) -> forwarded.add(text + ":" + generated));
		}
		assertEquals(1, messages.size());
		assertTrue(messages.get(0).startsWith("maxfps="));
		assertEquals(Arrays.asList("fps 50:false", "unknown Command:true"), forwarded);
	}

	@Test
	void unknownCommandsReachServerFallback() {
		for (String command : new String[] { "tele 0,1,2,3,4", "fps 50", "unknown" }) {
			assertFalse(SystemCommands.execute(command));
			assertFalse(DisplayCommands.execute(command));
			assertFalse(GraphicsCommands.execute(command));
			assertFalse(SceneCommands.execute(command));
			assertFalse(DiagnosticCommands.execute(command));
		}
	}
}
