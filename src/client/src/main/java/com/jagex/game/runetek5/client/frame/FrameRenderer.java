package com.jagex.game.runetek5.client.frame;
import com.jagex.game.runetek5.graphics.texture.Class6;

import com.jagex.game.runetek5.EnvironmentContext;
import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.cache.node.lru.StructType;
import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.config.enumtype.EnumType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpSquareWaveform;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.config.particle.ParticleType;
import com.jagex.game.runetek5.config.sequence.PathingEntitySequence;
import com.jagex.game.runetek5.deob.Class120_Sub1;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.deob.Class259;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub8_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.Resampler;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.deob.Static298;
import com.jagex.game.runetek5.deob.Static331;
import com.jagex.game.runetek5.deob.Static45;
import com.jagex.game.runetek5.entity.pathingentity.player.PlayerAppearance;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.gl.GlCubeTexture;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.model.GlModel;

/** Per-frame presentation, display updates, drawing and final presentation in stock order. */
public final class FrameRenderer {

	private FrameRenderer() {
	}

	public static void render(FramePresentation presentation) {
		if (GameState.current() == GameState.FATAL_ERROR) {
			return;
		}
		long deltaMillis = Class4_Sub1_Sub11.method2607() / 1000000L - Class4_Sub1_Sub11.aLong107;
		Class4_Sub1_Sub11.aLong107 = Class4_Sub1_Sub11.method2607() / 1000000L;
		// Presentation only: game state still advances in the tick alone.
		presentation.beginFrame(deltaMillis);
		boolean musicReady = Class120_Sub1.method4111();
		if (musicReady && TextureOpSquareWaveform.aBoolean666 && Class4_Sub43.aClass49_2 != null) {
			Class4_Sub43.aClass49_2.method2064();
		}
		DisplayManager.update();
		boolean fullRedraw = RedrawManager.prepare();
		draw(deltaMillis, fullRedraw);
		RedrawManager.present(fullRedraw);
		int delay = cpuDelayMillis(TextureOpBrightness.aClass50_Sub1_1.anInt3437);
		if (delay > 0) {
			Class259.method5503(delay);
		}
		if (ParticleType.aBoolean10) {
			ParticleProducerType.method3117();
		}
		if (TextureOpBrightness.aClass50_Sub1_1.aBoolean297 && GameState.current() == GameState.LOGIN_SCREEN && EnumType.anInt5766 != -1) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean297 = false;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
		}
	}

	static int cpuDelayMillis(int setting) {
		switch (setting) {
			case 0: return 15;
			case 1: return 10;
			case 2: return 5;
			case 3: return 2;
			default: return 0;
		}
	}

	private static void draw(long deltaMillis, boolean fullRedraw) {
		switch (GameState.current()) {
			case GameState.LOADING:
				EnvironmentContext.method4604(GlModel.aColorArray5[StructType.anInt5940], Class16_Sub2.aColorArray6[StructType.anInt5940], SpotAnimation.aColorArray3[StructType.anInt5940], GlFramebuffer.anInt4590, fullRedraw, Shadow.aString53);
				break;
			case GameState.TITLE_LOADING:
				Class4_Sub1_Sub8_Sub1.method3773(Class16_Sub2.aColorArray6[StructType.anInt5940].getRGB(), fullRedraw | MonoStereoData.aClass19_16.method4258(), SpotAnimation.aColorArray3[StructType.anInt5940].getRGB(), GlModel.aColorArray5[StructType.anInt5940].getRGB(), Static331.aClass46_10, MonoStereoData.aClass19_16);
				break;
			case GameState.LOGIN_SCREEN:
				Static298.method4085();
				break;
			case GameState.REGION_LOADING:
			case GameState.LOGIN_REGION_LOADING:
				drawRegionProgress();
				break;
			case GameState.LOGGED_IN:
				Static45.method764(deltaMillis);
				break;
			case GameState.RECONNECTING:
				TextureOpSquareWaveform.method5519(true, Terrain.aClass83_150.method2267(NativeBillboardFace.anInt3423) + "<br>" + GlCubeTexture.aClass83_69.method2267(NativeBillboardFace.anInt3423), Class6.aClass46_9);
				break;
		}
	}

	private static void drawRegionProgress() {
		if (PlayerAppearance.anInt883 == 1) {
			if (TextureOpIrregularBricks.lastMiscUpdateTick > KeyRecordEntry.anInt448) {
				KeyRecordEntry.anInt448 = TextureOpIrregularBricks.lastMiscUpdateTick;
			}
			int percent = (KeyRecordEntry.anInt448 - TextureOpIrregularBricks.lastMiscUpdateTick) * 50 / KeyRecordEntry.anInt448;
			TextureOpSquareWaveform.method5519(true, Resampler.aClass83_148.method2267(NativeBillboardFace.anInt3423) + "<br>(" + percent + "%)", Class6.aClass46_9);
		} else if (PlayerAppearance.anInt883 == 2) {
			if (Terrain.anInt7298 < PathingEntitySequence.anInt5144) {
				Terrain.anInt7298 = PathingEntitySequence.anInt5144;
			}
			int percent = (Terrain.anInt7298 - PathingEntitySequence.anInt5144) * 50 / Terrain.anInt7298 + 50;
			TextureOpSquareWaveform.method5519(true, Resampler.aClass83_148.method2267(NativeBillboardFace.anInt3423) + "<br>(" + percent + "%)", Class6.aClass46_9);
		} else {
			TextureOpSquareWaveform.method5519(true, Resampler.aClass83_148.method2267(NativeBillboardFace.anInt3423), Class6.aClass46_9);
		}
	}
}
