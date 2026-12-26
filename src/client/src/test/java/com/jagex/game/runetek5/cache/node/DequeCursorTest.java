package com.jagex.game.runetek5.cache.node;

import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.deob.CacheableNodeByteArray;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.DequeIterator;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DequeCursorTest {

	@Test
	void iterationSurvivesUnlinkAndRebinding() {
		Class183 queue = new Class183();
		Country first = new Country();
		Country last = new Country();
		queue.method4137(first);
		queue.method4137(last);
		DequeIterator cursor = new DequeIterator(queue);
		assertSame(first, cursor.method1611());
		first.method5684();
		assertSame(last, cursor.method1612());
		assertNull(cursor.method1612());
		cursor.method1615(new Class183());
		assertNull(cursor.method1611());
	}

	@Test
	void byteNodeKeepsTheOriginalPayload() {
		byte[] data = {42};
		CacheableNodeByteArray node = new CacheableNodeByteArray(data);
		assertSame(data, node.bytes());
		assertSame(node.aByteArray57, node.bytes());
	}
}
