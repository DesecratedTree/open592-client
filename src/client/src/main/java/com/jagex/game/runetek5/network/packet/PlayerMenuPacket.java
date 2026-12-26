package com.jagex.game.runetek5.network.packet;
import com.jagex.game.runetek5.client.camera.Class3_Sub4;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.config.objtype.ObjTypeList;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;

/** Player actions use one-based slots and a literal "null" to clear a label. */
final class PlayerMenuPacket {
	private PlayerMenuPacket() {
	}

	static void apply(Packet packet) {
		int slot = packet.method2489() - 1;
		boolean priority = packet.method2523() == 0;
		int cursor = packet.method2548();
		String action = packet.method2537();
		if (slot >= 0 && slot < 8) {
			ObjTypeList.aStringArray29[slot] = "null".equalsIgnoreCase(action) ? null : action;
			GlRectangleTexture.anIntArray333[slot] = cursor == 65535 ? -1 : cursor;
			Class3_Sub4.aBooleanArray13[slot] = priority;
		}
	}
}
