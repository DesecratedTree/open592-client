package com.jagex.game.runetek5.client.render;

import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub9;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CylindricalMappingTest {

	@Test
	void shellPreservesProjectionAndRotationOrder() {
		float[] identity = {1, 0, 0, 0, 1, 0, 0, 0, 1};
		float[] u = {1, -0.75F, -1, 0.75F};
		float[] v = {0.75F, 1, -0.75F, -1};
		float oldU = VertexDeclarationComponent.aFloat211;
		float oldV = Class4_Sub1_Sub9.aFloat102;
		try {
			for (int rotation = 0; rotation < 4; rotation++) {
				GameShell.method875(1, 0.25F, 0, 0, identity, 0, 0, 2F, rotation, 0);
				assertEquals(u[rotation], VertexDeclarationComponent.aFloat211);
				assertEquals(v[rotation], Class4_Sub1_Sub9.aFloat102);
			}
		} finally {
			VertexDeclarationComponent.aFloat211 = oldU;
			Class4_Sub1_Sub9.aFloat102 = oldV;
		}
	}
}
