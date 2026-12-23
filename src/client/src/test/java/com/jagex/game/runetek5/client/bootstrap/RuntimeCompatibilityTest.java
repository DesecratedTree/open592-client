package com.jagex.game.runetek5.client.bootstrap;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RuntimeCompatibilityTest {

	@Test
	void originalVendorAndVersionGates() {
		for (String vendor : new String[] { "Sun Microsystems", "Apple" }) {
			for (String version : new String[] { "1.1", "1.1.8", "1.2", "1.2.2" }) {
				assertFalse(RuntimeCompatibility.supported(vendor, version));
			}
			assertTrue(RuntimeCompatibility.supported(vendor, "1.10"));
		}
		assertFalse(RuntimeCompatibility.supported("IBM", null));
		assertFalse(RuntimeCompatibility.supported("IBM", "1.4.2"));
		assertTrue(RuntimeCompatibility.supported("IBM", "1.4.2_01"));
		assertTrue(RuntimeCompatibility.supported(null, null));
		assertTrue(RuntimeCompatibility.supported("Other", "1.2"));
	}

	@Test
	void canvasFlagUsesLegacyVersionSyntax() {
		for (String version : new String[] { null, "1.", "1.4.2", "17", "1.x" }) {
			assertFalse(RuntimeCompatibility.legacyJava5Flag(version));
		}
		for (String version : new String[] { "1.5", "1.8.0_514", "1.10" }) {
			assertTrue(RuntimeCompatibility.legacyJava5Flag(version));
		}
	}
}
