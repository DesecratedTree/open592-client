package com.jagex.game.runetek5.client.frame;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.objtype.ObjTypeList;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class269;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub37;
import com.jagex.game.runetek5.deob.Static17;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;
import com.jagex.game.runetek5.deob.TileMessage;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;
import com.jagex.game.runetek5.js5.request.Js5WorkerRequestMessage;
import com.jagex.game.runetek5.js5.request.RequestManager;
import java.awt.Container;
import java.awt.Insets;

/** Window and fullscreen transitions are checked before selecting the redraw path. */
final class DisplayManager {

	private DisplayManager() {
	}

	static boolean resizeDue(long deadline, long now) {
		return deadline != 0L && now > deadline;
	}

	static void update() {
		if (GameState.interactive(GameState.current())) {
			if (TileMessage.aLong223 != 0L && resizeDue(TileMessage.aLong223, Class168.now())) {
				Class120.method4107(Class269.method5664(), TextureOpBrightness.aClass50_Sub1_1.anInt3450, TextureOpBrightness.aClass50_Sub1_1.anInt3431, false);
			} else if (!MonoStereoData.aClass19_16.method4258() && Js5WorkerRequestMessage.aBoolean383) {
				ObjTypeList.method4711();
			}
		}
		if (BillowNoiseGenerator.aFrame3 == null) {
			updateWindowSize();
		}
		if (BillowNoiseGenerator.aFrame3 != null && !RequestManager.aBoolean457 && (GameState.interactive(GameState.current()))) {
			Class120.method4107(TextureOpBrightness.aClass50_Sub1_1.anInt3447, -1, -1, false);
		}
	}

	private static void updateWindowSize() {
		Container container;
		if (ModelNormalsGL.aFrame1 == null) {
			container = Class126.aClass66_4.anApplet1;
		} else {
			container = ModelNormalsGL.aFrame1;
		}
		int width = container.getSize().width;
		int height = container.getSize().height;
		if (container == ModelNormalsGL.aFrame1) {
			Insets insets = ModelNormalsGL.aFrame1.getInsets();
			height -= insets.bottom + insets.top;
			width -= insets.left + insets.right;
		}
		if (width != Class4_Sub6_Sub37.anInt7000 || Static17.anInt222 != height) {
			if (MonoStereoData.aClass19_16 == null || MonoStereoData.aClass19_16.method4245()) {
				TextureCombinerOp.method3938();
			} else {
				Static17.anInt222 = height;
				Class4_Sub6_Sub37.anInt7000 = width;
			}
			TileMessage.aLong223 = Class168.now() + 500L;
		}
	}
}
