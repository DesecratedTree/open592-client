package com.jagex.game.runetek5.client.lifecycle;

import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.config.material.texture.TextureOpKaleidoscope;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageTypeList;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class164;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class267;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub35;
import com.jagex.game.runetek5.deob.Class70_Sub2;
import com.jagex.game.runetek5.deob.Game;
import com.jagex.game.runetek5.deob.SpotAnimation;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;

/** Game-owned resources released before unloading the native libraries. */
public final class ClientResources {

	private ClientResources() {
	}

	public static void release() {
		if (TextureOpKaleidoscope.aBoolean256) {
			Class190.method4216();
		}
		if (MonoStereoData.aClass19_16 != null) {
			MonoStereoData.aClass19_16.method4267();
		}
		if (BillowNoiseGenerator.aFrame3 != null) {
			Class267.method5620(Class126.aClass66_4, BillowNoiseGenerator.aFrame3);
			BillowNoiseGenerator.aFrame3 = null;
		}
		if (QuickchatMessageTypeList.aClass11_5 != null) {
			QuickchatMessageTypeList.aClass11_5.method138();
			QuickchatMessageTypeList.aClass11_5 = null;
		}
		if (PlayerEntity.aClass14_1 != null) {
			PlayerEntity.aClass14_1.detachFrom(Class164.aCanvas5);
		}
		PlayerEntity.aClass14_1 = null;
		SpotAnimation.method1241();
		MECType.aClass255_2.method5474();
		Class70_Sub2.aClass254_3.method5433();
		if (Class4_Sub6_Sub35.aClass256_1 != null) {
			Class4_Sub6_Sub35.aClass256_1.close();
			Class4_Sub6_Sub35.aClass256_1 = null;
		}
	}
}
