package com.jagex.game.runetek5.client.frame;

import com.jagex.game.runetek5.ModeWhere;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.client.runelite.OverlayCompositor;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.sequence.SeqType;
import com.jagex.game.runetek5.deob.Class217;
import com.jagex.game.runetek5.deob.Class269;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub23;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub25;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub31;
import com.jagex.game.runetek5.deob.Static433;
import com.jagex.game.runetek5.graphics.shader.Texture3DShaderGL;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.sign.SignLink;
import java.awt.Rectangle;

/** Tracks invalidated areas and composites shell overlays immediately before either swap. */
final class RedrawManager {

	private RedrawManager() {
	}

	static boolean prepare() {
		boolean fullRedraw = false;
		if (TextureOpIrregularBricks.aBoolean189) {
			TextureOpIrregularBricks.aBoolean189 = false;
			fullRedraw = true;
		}
		if (fullRedraw) {
			Class4_Sub6_Sub31.method4697();
		}
		if (MonoStereoData.aClass19_16 != null && MonoStereoData.aClass19_16.method4258() || Class269.method5664() != 1) {
			ModeWhere.method4940();
		}
		return fullRedraw;
	}

	static void present(boolean fullRedraw) {
		if (GlGround.lastSentMouseX == 3) {
			for (int i = 0; i < SeqType.p12FullIndex; i++) {
				Rectangle area = Class4_Sub6_Sub23.aRectangleArray1[i];
				if (Texture3DShaderGL.aBooleanArray9[i]) {
					MonoStereoData.aClass19_16.method4293(area.x, area.width, area.y, -1996553985, area.height);
				} else if (Class4_Sub6_Sub25.aBooleanArray15[i]) {
					MonoStereoData.aClass19_16.method4293(area.x, area.width, area.y, -1996554240, area.height);
				}
			}
		}
		if (LocalRequester.method5440()) {
			Static433.method5498(MonoStereoData.aClass19_16);
		}
		if ((GameState.interactive(GameState.current())) && GlGround.lastSentMouseX == 0 && Class269.method5664() == 1 && !fullRedraw && SignLink.aString24.equals("1.1")) {
			int count = collectDirty(Class4_Sub6_Sub25.aBooleanArray15, Class4_Sub6_Sub23.aRectangleArray1,
					Class217.aRectangleArray2, SeqType.p12FullIndex);
			OverlayCompositor.compose(MonoStereoData.aClass19_16);
			MonoStereoData.aClass19_16.method4290(Class217.aRectangleArray2, count);
		} else if (GameState.current() != GameState.LOADING) {
			OverlayCompositor.compose(MonoStereoData.aClass19_16);
			MonoStereoData.aClass19_16.method4247();
			for (int i = 0; i < SeqType.p12FullIndex; i++) {
				Class4_Sub6_Sub25.aBooleanArray15[i] = false;
			}
		}
	}

	static int collectDirty(boolean[] dirty, Rectangle[] source, Rectangle[] target, int length) {
		int count = 0;
		for (int i = 0; i < length; i++) {
			if (dirty[i]) {
				dirty[i] = false;
				target[count++] = source[i];
			}
		}
		return count;
	}
}
