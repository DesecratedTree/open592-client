package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HookArgumentsTest {

	private static HookRequest request() {
		HookRequest hook = new HookRequest();
		hook.anInt5254 = 11;
		hook.anInt5252 = 22;
		hook.anInt5250 = 33;
		hook.typedKeyCode = 44;
		hook.anInt5251 = 55;
		hook.aString50 = "op";
		hook.source = new Component();
		hook.source.anInt6809 = 66;
		hook.source.anInt6865 = 77;
		hook.targetComponent = new Component();
		hook.targetComponent.anInt6809 = 88;
		hook.targetComponent.anInt6865 = 99;
		return hook;
	}

	@Test
	void resolvesEachPlaceholderFromTheHook() {
		HookRequest hook = request();
		assertEquals(11, HookArguments.resolveInt(HookArguments.MOUSE_X, hook));
		assertEquals(22, HookArguments.resolveInt(HookArguments.MOUSE_Y, hook));
		assertEquals(66, HookArguments.resolveInt(HookArguments.SOURCE_COMPONENT, hook));
		assertEquals(33, HookArguments.resolveInt(HookArguments.MOUSE_BUTTON, hook));
		assertEquals(77, HookArguments.resolveInt(HookArguments.SOURCE_SLOT, hook));
		assertEquals(88, HookArguments.resolveInt(HookArguments.TARGET_COMPONENT, hook));
		assertEquals(99, HookArguments.resolveInt(HookArguments.TARGET_SLOT, hook));
		assertEquals(44, HookArguments.resolveInt(HookArguments.KEY_CODE, hook));
		assertEquals(55, HookArguments.resolveInt(HookArguments.KEY_CODE2, hook));
		assertEquals(-7, HookArguments.resolveInt(-7, hook));
	}

	@Test
	void missingComponentsResolveToMinusOne() {
		HookRequest hook = request();
		hook.source = null;
		hook.targetComponent = null;
		assertEquals(-1, HookArguments.resolveInt(HookArguments.SOURCE_COMPONENT, hook));
		assertEquals(-1, HookArguments.resolveInt(HookArguments.SOURCE_SLOT, hook));
		assertEquals(-1, HookArguments.resolveInt(HookArguments.TARGET_COMPONENT, hook));
		assertEquals(-1, HookArguments.resolveInt(HookArguments.TARGET_SLOT, hook));
	}

	@Test
	void chainedPlaceholderValuesContinueLikeTheLegacyChecks() {
		HookRequest hook = request();
		hook.anInt5254 = HookArguments.MOUSE_Y;
		assertEquals(22, HookArguments.resolveInt(HookArguments.MOUSE_X, hook));
	}

	@Test
	void eventOpbaseOnlyReplacesTheExactString() {
		HookRequest hook = request();
		assertEquals("op", HookArguments.resolveString("event_opbase", hook));
		assertEquals("event_opbase ", HookArguments.resolveString("event_opbase ", hook));
		assertEquals("text", HookArguments.resolveString("text", hook));
	}
}
