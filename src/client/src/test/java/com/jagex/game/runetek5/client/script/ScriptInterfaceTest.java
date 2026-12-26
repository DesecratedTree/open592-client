package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.config.rsinterface.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ScriptInterfaceTest {

	@Test
	void packCombinesInterfaceAndComponentIds() {
		assertEquals(0x00020003, ScriptInterface.pack(2, 3));
		assertEquals(0x00010000, ScriptInterface.pack(1, 0));
		assertEquals(0x0000FFFF, ScriptInterface.pack(0, 0xFFFF));
		assertEquals(0x00123456, ScriptInterface.pack(0x12, 0x3456));
	}

	@Test
	void titleReturnsTextBeforeColon() {
		Component[][] interfaces = new Component[3][];
		Component component = new Component();
		component.name = "Combat:Level";
		interfaces[1] = new Component[] { component };
		Component unnamed = new Component();
		interfaces[2] = new Component[] { unnamed };
		assertEquals("Combat", ScriptInterface.title(interfaces[1]));
		assertEquals("", ScriptInterface.title(interfaces[0]));
		assertEquals("", ScriptInterface.title(interfaces[2]));
	}

	@Test
	void countReturnsZeroForMissingInterface() {
		Component[][] interfaces = new Component[2][];
		interfaces[1] = new Component[] { new Component(), new Component() };
		assertEquals(0, ScriptInterface.count(interfaces[0]));
		assertEquals(2, ScriptInterface.count(interfaces[1]));
	}

	@Test
	void nameAndTriggersHandleMissingEntries() {
		Component[][] interfaces = new Component[2][];
		Component named = new Component();
		named.name = "Skill:Attack";
		named.serverTriggers = 17;
		Component unnamed = new Component();
		interfaces[1] = new Component[] { named, unnamed };
		assertEquals("Skill:Attack", ScriptInterface.name(interfaces[1], 0));
		assertEquals("", ScriptInterface.name(interfaces[1], 1));
		assertEquals(17, ScriptInterface.serverTriggers(interfaces[1], 0));
		assertEquals(0, ScriptInterface.serverTriggers(interfaces[1], 1));
		assertEquals("", ScriptInterface.name(interfaces[0], 0));
		assertEquals(0, ScriptInterface.serverTriggers(interfaces[0], 0));
	}
}
