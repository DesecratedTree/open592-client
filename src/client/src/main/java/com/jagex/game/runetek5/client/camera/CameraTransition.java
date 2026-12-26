package com.jagex.game.runetek5.client.camera;

import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.JavaMatrix;
import com.jagex.game.runetek5.Js5TextureSource;
import com.jagex.game.runetek5.QuickChatPhrase;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub16;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub25;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBoxBlur;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.param.ParamTypeList;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.Class133;
import com.jagex.game.runetek5.deob.Class4_Sub23;
import com.jagex.game.runetek5.deob.Static145;
import com.jagex.game.runetek5.deob.Static368;
import com.jagex.game.runetek5.entity.grounditem.ObjStackEntity;
import com.jagex.game.runetek5.graphics.font.FontMetrics;
import com.jagex.game.runetek5.graphics.texture.Class27_Sub2;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlBitBuffer;
import org.openrs2.deob.annotation.OriginalMember;

/** Stock 100-tick return from a scripted camera. Evaluated at the existing render call site. */
public final class CameraTransition {
	private CameraTransition() {
	}

	@OriginalMember(owner = "client!gf", name = "l", descriptor = "I")
	private static int anInt2626;
	@OriginalMember(owner = "client!os", name = "p", descriptor = "I")
	private static int anInt446 = 0;
	@OriginalMember(owner = "client!fe", name = "a", descriptor = "I")
	private static int anInt2321;
	@OriginalMember(owner = "client!ja", name = "f", descriptor = "I")
	private static int anInt3427;
	@OriginalMember(owner = "client!cs", name = "Q", descriptor = "I")
	private static int anInt1090;
	@OriginalMember(owner = "client!kg", name = "k", descriptor = "I")
	private static int anInt3896;

	public static void begin() {
		for (int i = 0; i < 5; i++) {
			TextureOpBoxBlur.aBooleanArray17[i] = false;
		}
		anInt2321 = TextureOpIrregularBricks.anInt2024;
		anInt2626 = Class4_Sub23.anInt3197;
		anInt1090 = Static145.anInt2906;
		Class133.anInt4125 = 0;
		Js5TextureSource.anInt2836 = -1;
		anInt446 = Shadow.anInt5323;
		Class3_Sub3.anInt2386 = 5;
		ParamTypeList.anInt6417 = 0;
		Class27_Sub2.anInt2797 = -1;
		anInt3896 = QuickChatPhrase.anInt7074;
		anInt3427 = FontMetrics.anInt2790;
	}

	static float progress(int elapsed) {
		int remaining = 100 - elapsed;
		return 1.0F - (float) (remaining * remaining * remaining) / 1000000.0F;
	}

	public static void update(int buildTrigger) {
		int elapsed = Shadow.anInt5323 - anInt446;
		if (elapsed >= 100) {
			Class3_Sub3.anInt2386 = 1;
			return;
		}
		int pitch = (int) Class16_Sub2.aFloat142;
		if (GlBitBuffer.anInt3012 >> 8 > pitch) {
			pitch = GlBitBuffer.anInt3012 >> 8;
		}
		if (TextureOpBoxBlur.aBooleanArray17[4] && ObjStackEntity.anIntArray46[4] + 128 > pitch) {
			pitch = ObjStackEntity.anIntArray46[4] + 128;
		}
		int yaw = Class164.anInt5119 + (int) Static368.aFloat192 & 0x3FFF;
		Class4_Sub6_Sub16.setCameraPosition(JavaMatrix.anInt6578, CameraZoom.computeDistance(pitch), MusicPatch.anInt5636, yaw, BufferedSocket.method135(SceneEntities.localPlayer().anInt6893, Class4_Sub6_Sub25.anInt4963, SceneEntities.localPlayer().anInt6892) - 50, buildTrigger, pitch);
		float progress = progress(elapsed);
		Static145.anInt2906 = (int) (progress * (float) (Static145.anInt2906 - anInt1090) + (float) anInt1090);
		TextureOpIrregularBricks.anInt2024 = (int) ((float) anInt2321 + (float) (TextureOpIrregularBricks.anInt2024 - anInt2321) * progress);
		QuickChatPhrase.anInt7074 = (int) ((float) anInt3896 + (float) (QuickChatPhrase.anInt7074 - anInt3896) * progress);
		Class4_Sub23.anInt3197 = (int) ((float) (Class4_Sub23.anInt3197 - anInt2626) * progress + (float) anInt2626);
		FontMetrics.anInt2790 = interpolateYaw(anInt3427, FontMetrics.anInt2790, progress);
	}

	static int interpolateYaw(int start, int target, float progress) {
		int delta = target - start;
		if (delta > 8192) {
			delta -= 16384;
		} else if (delta < -8192) {
			delta += 16384;
		}
		return (int) (start + delta * progress) & 0x3FFF;
	}
}
