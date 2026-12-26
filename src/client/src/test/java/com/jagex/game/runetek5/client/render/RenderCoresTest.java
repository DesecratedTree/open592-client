package com.jagex.game.runetek5.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.jagex.game.runetek5.config.material.texture.TextureType;

/**
 * Covers the two jobs {@link RenderCores} has: clamping a count the queue can
 * actually use, and keeping the default at stock's single worker.
 */
class RenderCoresTest {

	private int originalTextureCores;

	@BeforeEach
	void resetSettings() {
		this.originalTextureCores = TextureType.anInt4043;
		RenderCores.resetForTest();
	}

	@AfterEach
	void restoreGlobals() {
		RenderCores.resetForTest();
		TextureType.anInt4043 = this.originalTextureCores;
	}

	@Test
	void clampsToTheRangeTheQueueCanBind() {
		assertEquals(RenderCores.MIN, RenderCores.clamp(-5));
		assertEquals(RenderCores.MIN, RenderCores.clamp(0));
		assertEquals(2, RenderCores.clamp(2));
		assertEquals(RenderCores.MAX, RenderCores.clamp(4));
		assertEquals(RenderCores.MAX, RenderCores.clamp(99));
	}

	@Test
	void defaultIsSingleThreadedLikeStock() {
		assertEquals(1, RenderCores.defaultFor(1));
		assertEquals(1, RenderCores.defaultFor(2));
		assertEquals(1, RenderCores.defaultFor(8));
		assertEquals(1, RenderCores.defaultFor(64));
	}

	@Test
	void firstUseResolvesOneWorkerAndPushesIt() {
		assertEquals(1, RenderCores.get());
		assertEquals(1, TextureType.anInt4043);
	}

	@Test
	void setPushesTheCountToTheRenderer() {
		assertEquals(2, RenderCores.set(2));
		assertEquals(2, TextureType.anInt4043);
	}

	@Test
	void setClampsBeforePushing() {
		assertEquals(RenderCores.MAX, RenderCores.set(99));
		assertEquals(RenderCores.MAX, TextureType.anInt4043);
	}
}
