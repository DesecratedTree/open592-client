package com.jagex.game.runetek5.client.render.hd;

import java.util.IdentityHashMap;

/** Distance-based trails in world units. Keep the player budget independent of crowds. */
final class HdFootprints {
	static final int LIMIT = 12;
	static final int CAPACITY = 2 * LIMIT;
	private static final int STRIDE = 58;
	private static final int NPC_GAP = 500;

	private static final class Walker {
		int x, z;
		float carry, side = 11;
		long last;
	}

	final float[] x = new float[CAPACITY], z = new float[CAPACITY];
	final float[] dx = new float[CAPACITY], dz = new float[CAPACITY], life = new float[CAPACITY];
	private final boolean[] npc = new boolean[CAPACITY];
	private final Walker player = new Walker();
	private final IdentityHashMap<Object, Walker> walkers = new IdentityHashMap<>();
	private long lastSweep;
	int count, plane = -1, revision;

	void clear() {
		if (plane == -1) return;
		plane = -1;
		count = 0;
		walkers.clear();
		revision++;
	}

	void move(long now, int px, int pz, int level, int snowfall) {
		long elapsed = now - player.last;
		if (plane != level || elapsed < 0 || elapsed > 1500 || jumped(player, px, pz)) {
			clear();
			plane = level;
			lastSweep = now;
			reset(player, now, px, pz);
			return;
		}
		if (now - lastSweep >= NPC_GAP) {
			if (!walkers.isEmpty()) walkers.values().removeIf(w -> now - w.last > NPC_GAP);
			lastSweep = now;
		}
		if (count > 0 && elapsed > 0) {
			float decay = elapsed * (1 + snowfall * 0.03f) / 16000;
			for (int i = 0; i < count; i++) life[i] -= decay;
			while (count > 0 && life[count - 1] <= 0) count--;
			revision++;
		}
		walk(player, now, px, pz);
	}

	// Called by visible NPC draws, after the player sets the frame clock.
	void observeNpc(Object actor, int px, int pz, int level) {
		if (plane < 0 || plane != level) return;
		long now = player.last;
		Walker walker = walkers.get(actor);
		if (walker == null) {
			walker = new Walker();
			walkers.put(actor, walker);
			reset(walker, now, px, pz);
		} else if (now - walker.last > NPC_GAP || jumped(walker, px, pz)) {
			reset(walker, now, px, pz);
		} else {
			walk(walker, now, px, pz);
		}
	}

	private static boolean jumped(Walker walker, int px, int pz) {
		float vx = px - walker.x, vz = pz - walker.z;
		return vx * vx + vz * vz > 256 * 256;
	}

	private static void reset(Walker walker, long now, int px, int pz) {
		walker.x = px;
		walker.z = pz;
		walker.carry = 0;
		walker.side = 11;
		walker.last = now;
	}

	private void walk(Walker walker, long now, int px, int pz) {
		walker.last = now;
		if (px == walker.x && pz == walker.z) return;
		float vx = px - walker.x, vz = pz - walker.z;
		float distance = (float) Math.sqrt(vx * vx + vz * vz);
		vx /= distance;
		vz /= distance;
		for (float d = STRIDE - walker.carry; d <= distance; d += STRIDE) {
			stamp(walker.x + d * vx - walker.side * vz, walker.z + d * vz + walker.side * vx,
					vx, vz, walker != player);
			walker.side = -walker.side;
		}
		walker.carry = (walker.carry + distance) % STRIDE;
		walker.x = px;
		walker.z = pz;
	}

	private void stamp(float px, float pz, float vx, float vz, boolean isNpc) {
		// Newest first. Evict only the oldest print from the same budget.
		int end = count, used = 0;
		for (int i = 0; i < count; i++) {
			if (npc[i] == isNpc && ++used == LIMIT) {
				end = i;
				break;
			}
		}
		if (end == count) count++;
		for (int i = end; i > 0; i--) {
			x[i] = x[i - 1];
			z[i] = z[i - 1];
			dx[i] = dx[i - 1];
			dz[i] = dz[i - 1];
			life[i] = life[i - 1];
			npc[i] = npc[i - 1];
		}
		x[0] = px;
		z[0] = pz;
		dx[0] = vx;
		dz[0] = vz;
		life[0] = 1;
		npc[0] = isNpc;
		revision++;
	}
}
