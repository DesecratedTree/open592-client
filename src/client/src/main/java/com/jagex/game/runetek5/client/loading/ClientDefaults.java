package com.jagex.game.runetek5.client.loading;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub33;
import com.jagex.game.runetek5.deob.Class95_Sub2;
import com.jagex.game.runetek5.graphics.model.GlModel;

/** Decodes the 592 defaults archive. Only the variable-length lists use the missing-ID sentinel. */
public final class ClientDefaults {

	private ClientDefaults() {
	}

	public static void decode(byte[] data) {
		Packet packet = new Packet(data);
		while (true) {
			switch (packet.method2490()) {
				case 0:
					return;
				case 1:
					Class4_Sub6_Sub33.anIntArray491 = new int[6];
					for (int i = 0; i < 6; i++) {
						Class4_Sub6_Sub33.anIntArray491[i] = packet.method2536();
					}
					break;
				case 4:
					Class95_Sub2.anIntArray490 = new int[packet.method2490()];
					readIds(packet, Class95_Sub2.anIntArray490);
					break;
				case 5:
					GlModel.anIntArray217 = new int[packet.method2490()];
					readIds(packet, GlModel.anIntArray217);
					break;
				default:
					// The original decoder skips unrecognized tag bytes.
					break;
			}
		}
	}

	private static void readIds(Packet packet, int[] ids) {
		for (int i = 0; i < ids.length; i++) {
			int id = packet.method2536();
			ids[i] = id == 65535 ? -1 : id;
		}
	}
}
