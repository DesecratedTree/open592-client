package com.jagex.game.runetek5.client.network;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class Js5RetryPolicyTest {

	@Test
	void delayAndPortAlternation() {
		int[] errors = { 0, 1, 2, 12, 13, 14, 100 };
		int[] delays = { 0, 0, 250, 2750, 3000, 3000, 3000 };
		for (int i = 0; i < errors.length; i++) {
			assertEquals(delays[i], Js5RetryPolicy.delayTicks(errors[i]));
		}
		assertEquals(443, Js5RetryPolicy.nextPort(43594, 43594, 443));
		assertEquals(43594, Js5RetryPolicy.nextPort(443, 43594, 443));
		assertFalse(Js5Connection.timedOut(30000L));
		assertTrue(Js5Connection.timedOut(30001L));
	}

	@Test
	void versionAndCrcFailuresTakePrecedenceOverLoadingErrors() {
		for (int state : new int[] { 0, 5, 10, 25, 28, 30, 40 }) {
			assertNull(Js5RetryPolicy.fatalError(1, 6, state));
			assertEquals("js5connect_outofdate", Js5RetryPolicy.fatalError(2, 6, state));
			assertNull(Js5RetryPolicy.fatalError(3, -1, state));
			assertEquals("js5crc", Js5RetryPolicy.fatalError(4, -1, state));
			boolean loading = state == 0 || state == 5;
			for (int full : new int[] { 7, 9 }) {
				assertEquals(loading ? "js5connect_full" : null, Js5RetryPolicy.fatalError(4, full, state));
			}
			assertEquals(loading ? "js5io" : null, Js5RetryPolicy.fatalError(4, 0, state));
			assertEquals(loading ? "js5connect" : null, Js5RetryPolicy.fatalError(4, 1001, state));
		}
	}
}
