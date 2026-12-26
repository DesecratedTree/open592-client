package com.jagex.game.runetek5.client.login;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.cache.node.StringNode;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.config.bas.BasType;
import com.jagex.game.runetek5.config.material.texture.TextureOpKaleidoscope;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class223;
import com.jagex.game.runetek5.deob.Class229;
import com.jagex.game.runetek5.deob.Class30;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub37;
import com.jagex.game.runetek5.deob.FloType;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.deob.Static281;
import com.jagex.game.runetek5.client.ui.InterfaceHookQueue;
import com.jagex.game.runetek5.js5.request.FileWorker;

/** Drives login and reconnection without changing the underlying packet handlers. */
public final class LoginController {

	private LoginController() {
	}

	public static void tick() {
		LoginScene.tick();
		InterfaceHookQueue.drain();
		if (Static281.aClass247_12 != null) {
			Static1.method3();
		}
		if (Shadow.anInt5323 % 1500 == 0) {
			Class30.method744();
		}
		Class223.method4999();
		if (TextureOpKaleidoscope.aBoolean256 && Class168.now() - 60000L > FloType.aLong119) {
			Class190.method4216();
		}
		Class229.method5090();
		FileWorker.method3510();
		Class4_Sub6_Sub37.method5430();
	}

	public static void reconnect() {
		Class4_Sub6_Sub37.method5430();
		if (shouldReset(StringNode.anInt5302)) {
			BasType.method3639();
		}
	}

	static boolean shouldReset(int response) {
		return response != -3 && response != 2 && response != 15;
	}
}
