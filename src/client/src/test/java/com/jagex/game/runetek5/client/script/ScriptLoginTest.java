package com.jagex.game.runetek5.client.script;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptLoginTest {

	@Test
	void onlyStateTenIsTheLoginScreen() {
		assertTrue(ScriptLogin.isLoginScreen(10));
		assertFalse(ScriptLogin.isLoginScreen(0));
		assertFalse(ScriptLogin.isLoginScreen(5));
		assertFalse(ScriptLogin.isLoginScreen(25));
		assertFalse(ScriptLogin.isLoginScreen(28));
		assertFalse(ScriptLogin.isLoginScreen(30));
		assertFalse(ScriptLogin.isLoginScreen(40));
		assertFalse(ScriptLogin.isLoginScreen(1000));
	}

	@Test
	void allowsScreenRequiresLoginStateAndNoOpenModals() {
		assertTrue(ScriptLogin.allowsScreen(10, 0, 0, 0));
		assertFalse(ScriptLogin.allowsScreen(30, 0, 0, 0));
		assertFalse(ScriptLogin.allowsScreen(10, 1, 0, 0));
		assertFalse(ScriptLogin.allowsScreen(10, 0, 1, 0));
		assertFalse(ScriptLogin.allowsScreen(10, 0, 0, 1));
	}

	@Test
	void allowsScreenWithOtherModalChecksAllFourFlags() {
		assertTrue(ScriptLogin.allowsScreen(10, 0, 0, 0, 0));
		assertFalse(ScriptLogin.allowsScreen(10, 1, 0, 0, 0));
		assertFalse(ScriptLogin.allowsScreen(10, 0, 1, 0, 0));
		assertFalse(ScriptLogin.allowsScreen(10, 0, 0, 1, 0));
		assertFalse(ScriptLogin.allowsScreen(10, 0, 0, 0, 1));
		assertFalse(ScriptLogin.allowsScreen(30, 0, 0, 0, 0));
	}
}
