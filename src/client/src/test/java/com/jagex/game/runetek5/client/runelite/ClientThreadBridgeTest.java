package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The client-thread queue: order, one-shot execution, and failure isolation.
 */
class ClientThreadBridgeTest {

	@BeforeEach
	void clearQueue() {
		ClientThreadBridge.resetForTest();
	}

	@AfterEach
	void clearQueueAgain() {
		ClientThreadBridge.resetForTest();
	}

	@Test
	void tasksRunInTheOrderTheyWereQueued() {
		List<String> ran = new ArrayList<>();
		ClientThreadBridge.invokeLater(() -> ran.add("first"));
		ClientThreadBridge.invokeLater(() -> ran.add("second"));
		ClientThreadBridge.invokeLater(() -> ran.add("third"));

		assertEquals(3, ClientThreadBridge.drain());
		assertEquals(Arrays.asList("first", "second", "third"), ran);
	}

	@Test
	void aDrainedTaskDoesNotRunTwice() {
		int[] runs = {0};
		ClientThreadBridge.invokeLater(() -> runs[0]++);

		assertEquals(1, ClientThreadBridge.drain());
		assertEquals(0, ClientThreadBridge.drain());
		assertEquals(1, runs[0]);
	}

	@Test
	void aThrowingTaskDoesNotStopTheRest() {
		List<String> ran = new ArrayList<>();
		ClientThreadBridge.invokeLater(() -> {
			throw new IllegalStateException("plugin failure");
		});
		ClientThreadBridge.invokeLater(() -> ran.add("after"));

		assertEquals(2, ClientThreadBridge.drain());
		assertEquals(Arrays.asList("after"), ran);
	}

	@Test
	void anEmptyQueueDrainsNothing() {
		assertEquals(0, ClientThreadBridge.drain());
		assertEquals(0, ClientThreadBridge.pending());
	}

	@Test
	void nullTasksAreIgnored() {
		ClientThreadBridge.invokeLater(null);
		assertEquals(0, ClientThreadBridge.pending());
	}

	@Test
	void noThreadIsTheClientThreadBeforeTheFirstFrame() {
		assertFalse(ClientThreadBridge.isClientThread());

		ClientThreadBridge.markClientThread();
		assertTrue(ClientThreadBridge.isClientThread());
	}
}
