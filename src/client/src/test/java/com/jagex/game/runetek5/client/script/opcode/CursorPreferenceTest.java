package com.jagex.game.runetek5.client.script.opcode;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

import com.jagex.game.runetek5.client.cursor.CursorSettings;
import com.jagex.game.runetek5.client.features.ClientFeatures;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class50_Sub1;
import com.jagex.game.runetek5.sign.SignLink;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class CursorPreferenceTest {
	@Test
	void consoleAndScriptShareThePersistedSwitch(@TempDir Path home) {
		boolean previous = CursorSettings.isEnabled();
		Class50_Sub1 preferences = TextureOpBrightness.aClass50_Sub1_1;
		SignLink link = Class126.aClass66_4;
		int pointer = ScriptState.intStackPtr;
		int first = ScriptState.intStack[0];
		String oldHome = System.setProperty("user.home", home.toString());
		try {
			Class126.aClass66_4 = null;
			TextureOpBrightness.aClass50_Sub1_1 = new Class50_Sub1(null);
			ScriptState.intStackPtr = 0;
			assertEquals("custom cursors disabled", ClientFeatures.executeCommand("CursorOff"));
			CursorSettings.reset();
			CursorSettings.load();
			assertRead(0);
			ScriptState.intStack[ScriptState.intStackPtr++] = -1;
			PreferenceOpcodes.set(6028);
			assertEquals(0, ScriptState.intStackPtr);
			assertTrue(TextureOpBrightness.aClass50_Sub1_1.aBoolean304);
			CursorSettings.setEnabled(false);
			CursorSettings.load();
			assertRead(1);
			ScriptState.intStack[ScriptState.intStackPtr++] = 0;
			PreferenceOpcodes.set(6028);
			assertFalse(TextureOpBrightness.aClass50_Sub1_1.aBoolean304);
			assertRead(0);
			assertEquals("custom cursors enabled", ClientFeatures.executeCommand("cursor"));
			assertRead(1);
			assertEquals("custom cursors enabled", ClientFeatures.executeCommand("cursoron"));
			assertNull(ClientFeatures.executeCommand("cursor "));
		} finally {
			if (oldHome == null) {
				System.clearProperty("user.home");
			} else {
				System.setProperty("user.home", oldHome);
			}
			ScriptState.intStackPtr = pointer;
			ScriptState.intStack[0] = first;
			Class126.aClass66_4 = link;
			TextureOpBrightness.aClass50_Sub1_1 = preferences;
			CursorSettings.setEnabled(previous);
		}
	}

	private static void assertRead(int expected) {
		PreferenceOpcodes.get(6128);
		assertEquals(1, ScriptState.intStackPtr);
		assertEquals(expected, ScriptState.intStack[--ScriptState.intStackPtr]);
	}
}
