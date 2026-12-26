package com.jagex.game.runetek5.client.network;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub12;
import com.jagex.game.runetek5.deob.Static449;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.toolkit.opengl.GlRenderList;

/** Publish the original byte counters every 50 game ticks. */
public final class NetworkStatistics {

	private NetworkStatistics() {
	}

	public static void sample(int tick) {
		if (tick % 50 == 0) {
			Static449.anInt7316 = GlRenderList.anInt1097;
			WorldMapElement.anInt1020 = Class4_Sub6_Sub12.anInt2826;
			GlRenderList.anInt1097 = 0;
			Class4_Sub6_Sub12.anInt2826 = 0;
		}
	}
}
