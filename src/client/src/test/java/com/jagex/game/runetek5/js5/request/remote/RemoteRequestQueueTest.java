package com.jagex.game.runetek5.js5.request.remote;

import com.jagex.game.runetek5.js5.request.Js5ResourceRequest;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class RemoteRequestQueueTest {

	@Test
	void interruptedSendRetainsUnsentWorkAndReconnectRequeuesInFlight() throws IOException {
		RemoteRequestQueue queue = new RemoteRequestQueue();
		Js5ResourceRequest background = queue.enqueue(1, (byte) 2, false, 3);
		Js5ResourceRequest urgent = queue.enqueue(1, (byte) 0, true, 2);
		assertThrows(IOException.class, () -> queue.sendPending((priority, key) -> {
			if (!priority) {
				throw new IOException();
			}
		}));
		assertSame(urgent, queue.findInFlight(65538, false));
		assertThrows(IOException.class, () -> queue.findInFlight(65539, true));
		queue.requeueInFlight();
		List<Integer> sent = new ArrayList<>();
		queue.sendPending((priority, key) -> sent.add(key));
		assertEquals(Arrays.asList(65538, 65539), sent);
		assertSame(background, queue.findInFlight(65539, true));
		queue.complete(urgent);
		assertFalse(urgent.waiting);
		assertThrows(IOException.class, () -> queue.findInFlight(65538, false));
		queue.requeueInFlight();
		queue.sendPending((priority, key) -> sent.add(key));
		assertEquals(Arrays.asList(65538, 65539, 65539), sent);
		assertEquals(0, queue.urgentCount());
		assertEquals(1, queue.prefetchCount());
	}

	@Test
	void capacityIncludesSentRequestsAndIsIndependentPerPriority() throws IOException {
		RemoteRequestQueue queue = new RemoteRequestQueue();
		for (int i = 0; i < 20; i++) {
			queue.enqueue(2, (byte) 0, true, i);
		}
		queue.sendPending((priority, key) -> {});
		assertThrows(RuntimeException.class, () -> queue.enqueue(2, (byte) 0, true, 20));
		assertNotNull(queue.enqueue(2, (byte) 0, false, 20));
	}
}
