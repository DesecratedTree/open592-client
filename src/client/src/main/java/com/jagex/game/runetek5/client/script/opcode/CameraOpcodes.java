package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.scene.SceneAccess;
import com.jagex.game.runetek5.client.camera.CameraTransition;
import com.jagex.game.runetek5.GpuFaceNormal;
import com.jagex.game.runetek5.Js5TextureSource;
import com.jagex.game.runetek5.cache.compression.GzipDecompressor;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub33;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub4;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpColorGradient;
import com.jagex.game.runetek5.deob.Class111;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.deob.Class4_Sub45;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.deob.Static145;
import com.jagex.game.runetek5.deob.Static283;
import com.jagex.game.runetek5.deob.Static368;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.graphics.texture.Class27_Sub2;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.js5.Js5WorkerThread;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2_Sub3;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatchNode;
import com.jagex.game.runetek5.toolkit.opengl.GlParticleRenderer;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class CameraOpcodes {
	private CameraOpcodes() {
	}

	static void execute(int opcode) {
		int local157;
		int local89;
		int local192;
		int local95;
		if (opcode == 5500) {
			intStackPtr -= 4;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			local89 = intStack[intStackPtr + 2];
			local95 = intStack[intStackPtr + 3];
			Class16_Sub2_Sub3.method3596(local192, false, local95, (local157 & 0x3FFF) - SceneAccess.baseY(), (local157 >> 14 & 0x3FFF) - SceneAccess.baseX(), local89);
			return;
		}
		if (opcode == 5501) {
			intStackPtr -= 4;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			local89 = intStack[intStackPtr + 2];
			local95 = intStack[intStackPtr + 3];
			Class189.method4175(local95, local192, (local157 & 0x3FFF) - SceneAccess.baseY(), local89, (local157 >> 14 & 0x3FFF) - SceneAccess.baseX());
			return;
		}
		if (opcode == 5502) {
			intStackPtr -= 6;
			local157 = intStack[intStackPtr];
			if (local157 >= 2) {
				throw new RuntimeException();
			}
			Js5TextureSource.anInt2836 = local157;
			local192 = intStack[intStackPtr + 1];
			if (local192 + 1 >= Class27_Sub2.anIntArrayArrayArray3[Js5TextureSource.anInt2836].length >> 1) {
				throw new RuntimeException();
			}
			Static145.anInt2908 = local192;
			Class4_Sub7.anInt605 = 0;
			TextureOpColorGradient.anInt1765 = intStack[intStackPtr + 2];
			GpuFaceNormal.anInt6951 = intStack[intStackPtr + 3];
			local89 = intStack[intStackPtr + 4];
			if (local89 >= 2) {
				throw new RuntimeException();
			}
			Class27_Sub2.anInt2797 = local89;
			local95 = intStack[intStackPtr + 5];
			if (local95 + 1 >= Class27_Sub2.anIntArrayArrayArray3[Class27_Sub2.anInt2797].length >> 1) {
				throw new RuntimeException();
			}
			Class111.anInt3368 = local95;
			Class3_Sub3.anInt2386 = 3;
			return;
		}
		if (opcode == 5503) {
			GlParticleRenderer.method913();
			return;
		}
		if (opcode == 5504) {
			intStackPtr -= 2;
			MusicPatchNode.method3451(intStack[intStackPtr], intStack[intStackPtr + 1]);
			return;
		}
		if (opcode == 5505) {
			intStack[intStackPtr++] = (int) Class16_Sub2.aFloat142 >> 3;
			return;
		}
		if (opcode == 5506) {
			intStack[intStackPtr++] = (int) Static368.aFloat192 >> 3;
			return;
		}
		if (opcode == 5507) {
			ModelNormalsGL.method3442();
			return;
		}
		if (opcode == 5508) {
			Class4_Sub6_Sub33.method5041();
			return;
		}
		if (opcode == 5509) {
			Class4_Sub6_Sub4.method1276();
			return;
		}
		if (opcode == 5510) {
			GzipDecompressor.method4170();
			return;
		}
		if (opcode == 5511) {
			local157 = intStack[--intStackPtr];
			local192 = local157 >> 14 & 0x3FFF;
			local89 = local157 & 0x3FFF;
			local192 -= SceneAccess.baseX();
			if (local192 < 0) {
				local192 = 0;
			} else if (local192 >= GLBillowTextureData.anInt5666) {
				local192 = GLBillowTextureData.anInt5666;
			}
			local89 -= SceneAccess.baseY();
			if (local89 < 0) {
				local89 = 0;
			} else if (local89 >= Static283.anInt5187) {
				local89 = Static283.anInt5187;
			}
			Js5WorkerThread.anInt7059 = (local192 << 7) + 64;
			Class4_Sub45.anInt7360 = (local89 << 7) + 64;
			Class3_Sub3.anInt2386 = 4;
			return;
		}
		if (opcode == 5512) {
			CameraTransition.begin();
			return;
		}
		throw new IllegalStateException();
	}
}
