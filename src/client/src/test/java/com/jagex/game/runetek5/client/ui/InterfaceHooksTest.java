package com.jagex.game.runetek5.client.ui;

import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.rsinterface.ComponentSurface;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InterfaceHooksTest {

	@Test
	void historyWrapsAndOnlyFallsBackAfterThirtyTwoChanges() {
		int[] history = new int[32];
		history[0] = 7;
		assertFalse(InterfaceHooks.matches(31, 32, new int[] { 7 }, history));
		assertTrue(InterfaceHooks.matches(31, 33, new int[] { 7 }, history));
		assertFalse(InterfaceHooks.matches(31, 63, new int[] { 8 }, history));
		assertTrue(InterfaceHooks.matches(31, 64, new int[] { 8 }, history));
		assertFalse(InterfaceHooks.matches(31, 31, null, history));
		assertTrue(InterfaceHooks.matches(31, 32, null, history));
	}

	@Test
	void detachedAndReplacedSlotsRejectStaleHooks() {
		Component parent = new Component();
		Component source = new Component();
		source.anInt6865 = 0;
		assertFalse(InterfaceHookQueue.attached(source, null));
		assertFalse(InterfaceHookQueue.attached(source, parent));
		parent.slotChildren = new Component[] { source };
		assertTrue(InterfaceHookQueue.attached(source, parent));
		parent.slotChildren[0] = new Component();
		assertFalse(InterfaceHookQueue.attached(source, parent));
		source.anInt6865 = 1;
		assertFalse(InterfaceHookQueue.attached(source, parent));
	}

	@Test
	void releaseAndExitClearFlagsWithoutListeners() {
		Component component = new Component();
		component.aBoolean617 = true;
		component.aBoolean611 = true;
		InterfaceHooks.pointer(component, 0, 0, false, false, false, null);
		assertFalse(component.aBoolean617);
		assertFalse(component.aBoolean611);
	}

	@Test
	void timerKeepsItsSourceAndArguments() {
		Component component = new Component();
		component.anObjectArray8 = new Object[] { 123 };
		assertNull(ComponentSurface.aClass183_52.method4140());
		InterfaceHooks.pointer(component, 0, 0, false, false, false, null);
		HookRequest hook = (HookRequest) ComponentSurface.aClass183_52.method4136();
		assertSame(component, hook.source);
		assertSame(component.anObjectArray8, hook.params);
		assertFalse(hook.hasMousePosition);
	}
}
