package com.jagex.game.runetek5.config.flo;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.config.flu.FluTypeList;
import com.jagex.game.runetek5.deob.FloType;
import com.jagex.game.runetek5.deob.FluType;
import com.jagex.game.runetek5.js5.Js5MasterIndex;
import com.jagex.game.runetek5.js5.Js5ResourceProvider;
import com.jagex.game.runetek5.js5.request.FileWorker;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FloorOverlayTest {

	@Test
	void sentinelFallsBackToPrimaryAndPriorityIncludesDefinitionId() {
		FloType overlay = new FloType();
		overlay.anInt3385 = 42;
		Packet data = new Packet(new byte[] {2, 9, 15, -1, -1, 11, 3, 5, 10, 12, 0, 2, 99});
		overlay.method2822(data);
		overlay.method2818();
		assertEquals(11, data.currentPosition);
		assertEquals(9, overlay.anInt3375);
		assertEquals((3 << 8) | 42, overlay.anInt3373);
		assertFalse(overlay.aBoolean285);
		assertFalse(overlay.aBoolean284);
		assertTrue(overlay.aBoolean283);
	}

	@Test
	void absentDefinitionsUseCachedDefaults() {
		Js5ResourceProvider archive = new Js5ResourceProvider(new FileWorker() {
			@Override public Js5MasterIndex index() { return null; }
			@Override public int completePercentage(int id) { return 0; }
			@Override public void requestGroup(int id) { fail(); }
			@Override public byte[] fetchgroup(int id) { return fail(); }
		}, false, 0);
		FloTypeList overlays = new FloTypeList(null, 0, archive);
		FluTypeList underlays = new FluTypeList(null, 0, archive);
		FloType overlay = overlays.method3150(3);
		FluType underlay = underlays.method4340(7);
		assertSame(overlay, overlays.method3150(3));
		assertSame(underlay, underlays.method4340(7));
		assertEquals(-1, overlay.anInt3375);
		assertEquals(128, underlay.anInt6353);
		overlay.decode(new Packet(new byte[] {8, 0}));
		assertEquals(3, overlays.lastLoadedOverlayId);
	}
}
