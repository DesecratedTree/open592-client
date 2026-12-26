package com.jagex.game.runetek5.client.cycle;

import com.jagex.game.runetek5.core.time.Class168;
import java.util.function.LongConsumer;

import com.jagex.game.runetek5.client.runelite.FrameHook;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class149;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.deob.Static173;
import com.jagex.game.runetek5.deob.Static441;

/** Owns frame ordering and accounting for one running shell. */
public final class ClientLoop {

	private ClientLoop() {
	}

	public static void run(FramePacer pacer, Runnable tick, LongConsumer syncCanvas, Runnable draw) {
		ClientFrameClock.install(pacer);
		while (Static173.aLong118 == 0L || Class168.now() < Static173.aLong118) {
			runFrame(pacer.ticksDue(Class149.anInt4535), tick, syncCanvas, draw, ClientLoop::pumpEvents);
			// A command may have changed the interval during this batch.
			pacer.sleepToDeadline(Class149.anInt4535, ParticleProducerType.aBoolean359);
		}
	}

	/** Complete the game-state batch before queued RuneLite work and the single draw. */
	static void runFrame(int due, Runnable tick, LongConsumer syncCanvas, Runnable draw, Runnable pump) {
		int executed = TickBatch.run(due, tick);
		FrameHook.beginFrame();
		present(executed, Class168.now(), syncCanvas, draw, pump);
	}

	static void present(int executed, long nowMillis, LongConsumer syncCanvas, Runnable draw, Runnable pump) {
		FrameRateStats.record(executed, nowMillis);
		syncCanvas.accept(nowMillis);
		draw.run();
		if (executed > 0) {
			pump.run();
		}
	}

	private static void pumpEvents() {
		Static441.method5566(Class126.aClass66_4, Class164.aCanvas5);
	}
}
