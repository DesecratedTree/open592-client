package com.jagex.game.runetek5.client.features;
import com.jagex.game.runetek5.graphics.texture.Class6;

import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.cycle.FrameRateStats;
import com.jagex.game.runetek5.config.sequence.PathingEntitySequence;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.deob.Class174;
import com.jagex.game.runetek5.deob.Class22;
import com.jagex.game.runetek5.deob.Class259;
import com.jagex.game.runetek5.deob.Class30;
import com.jagex.game.runetek5.deob.Static308;
import com.jagex.game.runetek5.deob.Static449;
import com.jagex.game.runetek5.deob.Static47;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.graphics.sprite.SpriteGL;
import com.jagex.game.runetek5.graphics.texture.water.NativeWaterTexture;
import com.jagex.game.runetek5.scene.ground.Ground;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;

/** The widget grows down from its anchor, the compact viewport display grows up. */
public final class DebugOverlay {

	private DebugOverlay() {
	}

	public static boolean isFpsVisible() {
		return MusicPatch.aBoolean507;
	}

	public static void setFpsVisible(boolean visible) {
		MusicPatch.aBoolean507 = visible;
	}

	public static void drawCompact(int x, int y) {
		if (isFpsVisible()) {
			drawSummary(x, y, -15, 0);
		}
	}

	static int memoryColor(int kilobytes, int alpha) {
		return alpha | (kilobytes > 65536 ? 0xFF0000 : 0xFFFF00);
	}

	private static int drawSummary(int x, int y, int step, int alpha) {
		int yellow = alpha | 0xFFFF00;
		Class6.aClass46_9.method5059(FrameRateStats.getOverlayText(), y, yellow, x);
		y += step;
		String renderer = FrameRateStats.getRendererInfoText();
		if (renderer != null) {
			Class6.aClass46_9.method5059(renderer, y, yellow, x);
			y += step;
		}
		Runtime runtime = Runtime.getRuntime();
		int used = (int) ((runtime.totalMemory() - runtime.freeMemory()) / 1024L);
		Class6.aClass46_9.method5059("Mem:" + used + "k", y, memoryColor(used, alpha), x);
		return y + step;
	}

	/** Returns whether the caller should mark the widget dirty. */
	public static boolean drawWidget(int x, int y) {
		if (!isFpsVisible() && !Class174.aBoolean477) {
			return false;
		}
		if (isFpsVisible()) {
			y = drawSummary(x, y, 15, 0xFF000000);
			Class6.aClass46_9.method5059("In:" + WorldMapElement.anInt1020 + "B/s Out:" + Static449.anInt7316 + "B/s", y, -256, x);
			y += 15;
			int offHeap = MonoStereoData.aClass19_16.IA() / 1024;
			Class6.aClass46_9.method5059("Offheap:" + offHeap + "k", y, memoryColor(offHeap, 0xFF000000), x);
			y += 15;
			int total = 0;
			int loaded = 0;
			int ready = 0;
			for (int i = 0; i < 30; i++) {
				total += Class16_Sub4_Sub2.aClass143_Sub1Array1[i].groupCount();
				loaded += Class16_Sub4_Sub2.aClass143_Sub1Array1[i].cachedGroupCount();
				ready += Class16_Sub4_Sub2.aClass143_Sub1Array1[i].verificationProgress();
			}
			int percent = ready * 100 / total;
			int hundredths = loaded * 10000 / total;
			String cache = "Cache:" + Class30.method748(true, (long) hundredths, 2, 0) + "% (" + percent + "%)";
			Ground.aClass46_12.method5059(cache, y, -256, x);
			y += 12;
		}
		if (Class259.anInt7099 > 0) {
			Ground.aClass46_12.method5059("Particles: " + PathingEntitySequence.anInt5137 + " / " + Class259.anInt7099, y, -256, x);
		}
		y += 12;
		if (Class174.aBoolean477) {
			Ground.aClass46_12.method5059("Polys: " + MonoStereoData.aClass19_16.ZA() + " Models: " + MonoStereoData.aClass19_16.w(), y, -256, x);
			y += 12;
			Ground.aClass46_12.method5059("Ls: " + NativeWaterTexture.anInt4491 + " La: " + Static308.anInt5410 + " NPC: " + SpriteGL.anInt6770 + " Pl: " + Class22.anInt464, y, -256, x);
			y += 12;
			Static47.method768();
		}
		return true;
	}
}
