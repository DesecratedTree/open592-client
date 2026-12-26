package com.jagex.game.runetek5.vardomain;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.lru.ParticleEffector;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub1;
import com.jagex.game.runetek5.scene.ground.Ground;

/** Reads the second preferences file, which stores persistent client variables. */
public final class PersistedVariables {
	private PersistedVariables() {
	}

	public static void read(Packet packet) {
		read(packet, ParticleEffector.WALL_ROTATION_FLAGS, Class16_Sub1_Sub1.aBooleanArray3,
				id -> Ground.aClass93_4.method2430(id).aChar5 == '1');
	}

	static void read(Packet packet, int[] values, boolean[] persistent, java.util.function.IntPredicate restricted) {
		if (packet.currentPosition >= packet.buffer.length) {
			return;
		}
		int version = packet.method2490();
		if (version > 1 || packet.buffer.length - packet.currentPosition < 2) {
			return;
		}
		int count = packet.method2536();
		if (packet.buffer.length - packet.currentPosition != count * 6) {
			return;
		}
		for (int i = 0; i < count; i++) {
			int id = packet.method2536();
			int value = packet.method2529();
			if (id >= values.length || !persistent[id]) {
				continue;
			}
			if (!restricted.test(id) || (value >= -1 && value <= 1)) {
				values[id] = value;
			}
		}
	}
}
