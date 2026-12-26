package com.jagex.game.runetek5.client.bootstrap;

import com.jagex.game.runetek5.JavaMatrix;
import com.jagex.game.runetek5.cache.FileOnDisk;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class136;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub37;
import com.jagex.game.runetek5.deob.Class60;
import com.jagex.game.runetek5.sign.SignLink;
import com.jagex.game.runetek5.toolkit.opengl.OpenGLTextureCache;
import java.io.IOException;

/** Transfers open cache files from SignLink to the game after the stores are ready. */
final class CacheBootstrap {

	private CacheBootstrap() {
	}

	static void open() {
		try {
			if (Class126.aClass66_4.aClass207_3 != null) {
				Class60.aClass139_1 = new FileOnDisk(Class126.aClass66_4.aClass207_3, 5200, 0);
				for (int index = 0; index < 30; index++) {
					OpenGLTextureCache.aClass139Array1[index] = new FileOnDisk(Class126.aClass66_4.aClass207Array1[index], 6000, 0);
				}
				Class4_Sub6_Sub37.aClass139_5 = new FileOnDisk(Class126.aClass66_4.cacheIndex255, 6000, 0);
				Class136.aClass222_2 = new Class222(255, Class60.aClass139_1, Class4_Sub6_Sub37.aClass139_5, 500000);
				JavaMatrix.aClass139_4 = new FileOnDisk(Class126.aClass66_4.aClass207_2, 24, 0);
				Class126.aClass66_4.cacheIndex255 = null;
				Class126.aClass66_4.aClass207_2 = null;
				Class126.aClass66_4.aClass207_3 = null;
				Class126.aClass66_4.aClass207Array1 = null;
			}
		} catch (IOException ignored) {
			JavaMatrix.aClass139_4 = null;
			Class60.aClass139_1 = null;
			Class136.aClass222_2 = null;
			Class4_Sub6_Sub37.aClass139_5 = null;
		}
	}
}
