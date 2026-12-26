package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Class30;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptKeyboardTest {

	private static final class FakeKeyboard extends Class244 {

		private final int heldKey;

		FakeKeyboard(int heldKey) {
			this.heldKey = heldKey;
		}

		@Override
		public Class30 method5483() {
			return null;
		}

		@Override
		public void method5486() {
		}

		@Override
		public void method5487() {
		}

		@Override
		public boolean method5489(int keycode) {
			return keycode == this.heldKey;
		}
	}

	@Test
	void reportsHeldModifierAsOne() {
		assertEquals(1, ScriptKeyboard.isHeld(new FakeKeyboard(ScriptKeyboard.SHIFT), ScriptKeyboard.SHIFT));
		assertEquals(1, ScriptKeyboard.isHeld(new FakeKeyboard(ScriptKeyboard.CONTROL), ScriptKeyboard.CONTROL));
		assertEquals(1, ScriptKeyboard.isHeld(new FakeKeyboard(ScriptKeyboard.ALT), ScriptKeyboard.ALT));
	}

	@Test
	void reportsMissingModifierAsZero() {
		assertEquals(0, ScriptKeyboard.isHeld(new FakeKeyboard(ScriptKeyboard.SHIFT), ScriptKeyboard.CONTROL));
		assertEquals(0, ScriptKeyboard.isHeld(new FakeKeyboard(-1), ScriptKeyboard.SHIFT));
		assertEquals(0, ScriptKeyboard.isHeld(new FakeKeyboard(-1), ScriptKeyboard.CONTROL));
		assertEquals(0, ScriptKeyboard.isHeld(new FakeKeyboard(-1), ScriptKeyboard.ALT));
	}
}
