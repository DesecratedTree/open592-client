package com.jagex.game.runetek5.client.bootstrap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ConnectionSettingsTest {

	@Test
	void preservesAppletHostRules() {
		assertTrue(ConnectionSettings.hostAllowed("World1.RuneScape.com"));
		assertTrue(ConnectionSettings.hostAllowed("jagex.com"));
		assertTrue(ConnectionSettings.hostAllowed("127.0.0.1"));
		assertTrue(ConnectionSettings.hostAllowed("192.168.1.12"));
		assertFalse(ConnectionSettings.hostAllowed("otherjagex.com"));
		assertFalse(ConnectionSettings.hostAllowed("192.168.2.12"));
	}
}
