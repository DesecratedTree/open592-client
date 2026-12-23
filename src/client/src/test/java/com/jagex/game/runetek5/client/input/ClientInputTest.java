package com.jagex.game.runetek5.client.input;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientInputTest {

	@Test
	void onlyAuthorizedConsoleKeysAreConsumed() {
		for (char key : new char[] { '`', '\u00a7', 'a', '~', '\n' }) {
			assertFalse(ClientInput.togglesConsole(false, key));
			assertEquals(key == '`' || key == '\u00a7', ClientInput.togglesConsole(true, key));
		}
	}
}
