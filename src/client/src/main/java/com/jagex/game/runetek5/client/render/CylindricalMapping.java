package com.jagex.game.runetek5.client.render;

import com.jagex.game.runetek5.deob.Class4_Sub1_Sub9;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;

/** Cylindrical mesh UV mapping. Preserve the original floating-point operation order. */
public final class CylindricalMapping {

	private CylindricalMapping() {
	}

	public static void project(int x, int y, int z, int originX, int originY, int originZ,
			float[] matrix, float offset, float scale, int rotation) {
		int dy = y - originY;
		int dx = x - originX;
		int dz = z - originZ;
		float mappedX = (float) dz * matrix[2] + (float) dy * matrix[1] + matrix[0] * (float) dx;
		float mappedY = matrix[3] * (float) dx + (float) dy * matrix[4] + matrix[5] * (float) dz;
		float mappedZ = matrix[7] * (float) dy + (float) dx * matrix[6] + matrix[8] * (float) dz;
		float u = (float) Math.atan2((double) mappedX, (double) mappedZ) / 6.2831855F + 0.5F;
		if (scale != 1.0F) {
			u *= scale;
		}
		float v = offset + mappedY + 0.5F;
		float temp;
		if (rotation == 1) {
			temp = u;
			u = -v;
			v = temp;
		} else if (rotation == 2) {
			u = -u;
			v = -v;
		} else if (rotation == 3) {
			temp = u;
			u = v;
			v = -temp;
		}
		Class4_Sub1_Sub9.aFloat102 = v;
		VertexDeclarationComponent.aFloat211 = u;
	}
}
