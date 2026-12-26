package com.jagex.game.runetek5.client.scene;

import com.jagex.game.runetek5.GpuFaceNormal;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub38;
import com.jagex.game.runetek5.deob.Class4_Sub9;
import com.jagex.game.runetek5.scene.render.Class70;
import com.jagex.game.runetek5.entity.gameobject.SceneLocEntity;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBoxBlur;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.graphics.model.GlModel;
import com.jagex.game.runetek5.graphics.texture.OpenGl2DImageTexture;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatchPcmStream;

/** Scene maintenance shared by map loading and the world update. */
public final class SceneUpdates {

	private SceneUpdates() {
	}

	public static int maxBuildArea(int memoryMb) {
		if (memoryMb < 96) {
			return 0;
		}
		return memoryMb < 128 ? 2 : 3;
	}

	public static void clearTemporaryEntities() {
		for (int i = 0; i < Static1.anInt6; i++) {
			Class16_Sub1 entity = Class4_Sub6_Sub38.aClass16_Sub1Array3[i];
			SceneTileEntities.remove(entity);
			Class4_Sub6_Sub38.aClass16_Sub1Array3[i] = null;
		}
		Static1.anInt6 = 0;
	}

	public static void initializePlane(int level) {
		MusicPatchPcmStream.anInt6251 = level;
		for (int x = 0; x < GpuFaceNormal.menuOpenWidth; x++) {
			for (int z = 0; z < GlModel.anInt3361; z++) {
				if (Class70.aClass164ArrayArrayArray5[level][x][z] == null) {
					Class70.aClass164ArrayArrayArray5[level][x][z] = new Class164(level, x, z);
				}
			}
		}
	}

	public static void updateNpcs() {
		for (int i = 0; i < Class10.anInt163; i++) {
			int id = TextureOpBoxBlur.anIntArray412[i];
			NPCEntity npc = SceneEntities.npc(id);
			if (npc != null) {
				Class4_Sub9.method761(npc.npcType.anInt7201, npc);
			}
		}
	}

	public static void resetModelCache(int value) {
		OpenGl2DImageTexture.anInt5475 = value;
		SceneLocEntity.aClass68_19.method1777();
	}
}
