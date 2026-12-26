package com.jagex.game.runetek5.client.network;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub12;
import com.jagex.game.runetek5.deob.Static449;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.toolkit.opengl.GlRenderList;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class NetworkStatisticsTest {

	@Test
	void publishesAndClearsCountersOnlyEveryFiftyTicks() {
		int sent = GlRenderList.anInt1097;
		int received = Class4_Sub6_Sub12.anInt2826;
		int publishedOut = Static449.anInt7316;
		int publishedIn = WorldMapElement.anInt1020;
		try {
			GlRenderList.anInt1097 = 42;
			Class4_Sub6_Sub12.anInt2826 = 73;
			NetworkStatistics.sample(49);
			assertEquals(42, GlRenderList.anInt1097);
			assertEquals(73, Class4_Sub6_Sub12.anInt2826);
			NetworkStatistics.sample(50);
			assertEquals(42, Static449.anInt7316);
			assertEquals(73, WorldMapElement.anInt1020);
			assertEquals(0, GlRenderList.anInt1097);
			assertEquals(0, Class4_Sub6_Sub12.anInt2826);
		} finally {
			GlRenderList.anInt1097 = sent;
			Class4_Sub6_Sub12.anInt2826 = received;
			Static449.anInt7316 = publishedOut;
			WorldMapElement.anInt1020 = publishedIn;
		}
	}
}
