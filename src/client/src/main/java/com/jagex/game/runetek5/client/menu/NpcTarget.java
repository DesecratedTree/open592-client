package com.jagex.game.runetek5.client.menu;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.deob.Class215;

/** Open592 OPNPCT, consumed by OPNPC.THandler. Includes spells and inventory targets. */
final class NpcTarget {
	static final Class215 OPCODE = new Class215(34, 11);
	private static final Class215 MAJULA_OPCODE = new Class215(33, 11);

	static Class215 opcode(boolean majula) {
		return majula ? MAJULA_OPCODE : OPCODE;
	}

	static void write(Packet packet, int component, int npc, int slot, int item, boolean run) {
		write(packet, component, npc, slot, item, run, false);
	}

	static void write(Packet packet, int component, int npc, int slot, int item, boolean run, boolean majula) {
		if (majula) {
			// Stock 592 OPNPCT: nid (BE+128), obj (LE+128), com, slot (LE+128), ctrl.
			packet.method2505(npc);
			packet.method2496(item);
			packet.method2531(component);
			packet.method2496(slot);
			packet.method2551(run ? 1 : 0);
			return;
		}
		packet.method2551(run ? 1 : 0);
		packet.method2531(component);
		packet.method2494(npc);
		packet.method2496(slot);
		packet.method2494(item);
	}
}
