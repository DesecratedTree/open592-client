package com.jagex.game.runetek5.client.loading;

import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub33;
import com.jagex.game.runetek5.deob.Class95_Sub2;
import com.jagex.game.runetek5.graphics.model.GlModel;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ClientDefaultsTest {

	@Test
	void onlyVariableListsTranslateMissingIds() {
		int[] fixed = Class4_Sub6_Sub33.anIntArray491;
		int[] first = Class95_Sub2.anIntArray490;
		int[] second = GlModel.anIntArray217;
		try {
			ClientDefaults.decode(new byte[] {
					1, -1, -1, 0, 1, 0, 2, 0, 3, 0, 4, 0, 5,
					4, 2, 1, 2, -1, -1,
					5, 1, -1, -1, 0, 5, 0
			});
			assertArrayEquals(new int[] {65535, 1, 2, 3, 4, 5}, Class4_Sub6_Sub33.anIntArray491);
			assertArrayEquals(new int[] {258, -1}, Class95_Sub2.anIntArray490);
			assertArrayEquals(new int[] {-1}, GlModel.anIntArray217);
		} finally {
			Class4_Sub6_Sub33.anIntArray491 = fixed;
			Class95_Sub2.anIntArray490 = first;
			GlModel.anIntArray217 = second;
		}
	}
}
