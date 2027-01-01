package com.jagex.game.runetek5.client.loading;

import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientLoadingTest {

	@Test
	void startupDoesNotWaitForTheHeapToShrink() {
		int stage = Static1.anInt5;
		int progress = GlFramebuffer.anInt4590;
		String message = Shadow.aString53;
		try {
			Static1.anInt5 = 0;
			ClientLoading.advance(bytes -> fail(), error -> fail(error));
			assertEquals(10, Static1.anInt5);
			assertEquals(5, GlFramebuffer.anInt4590);
		} finally {
			Static1.anInt5 = stage;
			GlFramebuffer.anInt4590 = progress;
			Shadow.aString53 = message;
		}
	}

	@Test
	void rendererAnnouncementStopsBeforeToolkitInitialization() {
		int stage = Static1.anInt5;
		int progress = GlFramebuffer.anInt4590;
		String message = Shadow.aString53;
		try {
			Static1.anInt5 = 90;
			ClientLoading.advance(bytes -> fail(), error -> fail(error));
			assertEquals(95, Static1.anInt5);
			assertEquals(50, GlFramebuffer.anInt4590);
			Static1.anInt5 = 91;
			ClientLoading.advance(bytes -> fail(), error -> fail(error));
			assertEquals(91, Static1.anInt5);
		} finally {
			Static1.anInt5 = stage;
			GlFramebuffer.anInt4590 = progress;
			Shadow.aString53 = message;
		}
	}

	@Test
	void onlySevenAndNineReportAFullWorldList() {
		for (int result = -1; result <= 10; result++) {
			assertEquals(result == 7 || result == 9, LoginLoading.worldListFull(result));
		}
	}
}
