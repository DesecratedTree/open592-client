package com.jagex.game.runetek5.client.frame;

import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.config.cursor.CursorType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMandelbrot;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Class4_Sub17;
import com.jagex.game.runetek5.deob.Class83;
import com.jagex.game.runetek5.deob.Static298;
import com.jagex.game.runetek5.entity.ProjectileAnimation;
import com.jagex.game.runetek5.graphics.font.AbstractFontRenderer;

/** Computes the scene viewport and optionally fills its letterbox or pillarbox margins. */
public final class ViewportLayout {

	private ViewportLayout() {
	}

	static int heightWeight(int height) {
		return Math.min(434, Math.max(334, height)) - 334;
	}

	public static void apply(int x, int y, int width, int height, boolean paintMargins) {
		width = Math.max(width, 1);
		height = Math.max(height, 1);
		int weight = heightWeight(height);
		int zoom = (Class83.aShort24 - Static298.aShort67) * weight / 100 + Static298.aShort67;
		if (TextureOpMandelbrot.aShort66 > zoom) {
			zoom = TextureOpMandelbrot.aShort66;
		} else if (zoom > Class4_Sub17.aShort18) {
			zoom = Class4_Sub17.aShort18;
		}
		int ratio = height * 512 * zoom / (width * 334);
		int size;
		int margin;
		short bound;
		if (CursorType.aShort19 > ratio) {
			bound = CursorType.aShort19;
			zoom = width * bound * 334 / (height * 512);
			if (zoom > Class4_Sub17.aShort18) {
				zoom = Class4_Sub17.aShort18;
				size = height * zoom * 512 / (bound * 334);
				margin = (width - size) / 2;
				if (paintMargins) {
					MonoStereoData.aClass19_16.e();
					MonoStereoData.aClass19_16.method4293(x, margin, y, -16777216, height);
					MonoStereoData.aClass19_16.method4293(x + width - margin, margin, y, -16777216, height);
				}
				x += margin;
				width -= margin * 2;
			}
		} else if (Class244.aShort100 < ratio) {
			bound = Class244.aShort100;
			zoom = bound * 334 * width / (height * 512);
			if (zoom < TextureOpMandelbrot.aShort66) {
				zoom = TextureOpMandelbrot.aShort66;
				size = bound * 334 * width / (zoom * 512);
				margin = (height - size) / 2;
				if (paintMargins) {
					MonoStereoData.aClass19_16.e();
					MonoStereoData.aClass19_16.method4293(x, width, y, -16777216, margin);
					MonoStereoData.aClass19_16.method4293(x, width, height + y - margin, -16777216, margin);
				}
				height -= margin * 2;
				y += margin;
			}
		}
		AbstractFontRenderer.anInt6458 = zoom * height / 334;
		ProjectileAnimation.anInt2574 = y;
		Class16_Sub4_Sub2.anInt2527 = (short) height;
		Class196.anInt5685 = (short) width;
		ProjectileAnimation.anInt2600 = x;
	}
}
