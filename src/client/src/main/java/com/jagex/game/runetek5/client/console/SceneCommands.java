package com.jagex.game.runetek5.client.console;

import com.jagex.game.runetek5.client.scene.SceneAccess;
import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.client.menu.MenuState;
import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.render.RenderCores;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpPerlinNoise;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.CacheableNodeByteArray;
import com.jagex.game.runetek5.deob.Class111;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import com.jagex.game.runetek5.deob.Class174;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.graphics.texture.Class48;
import com.jagex.game.runetek5.graphics.texture.Class48_Sub1_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub14;
import com.jagex.game.runetek5.deob.Class4_Sub23;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub31;
import com.jagex.game.runetek5.deob.Static145;
import com.jagex.game.runetek5.deob.Static232;
import com.jagex.game.runetek5.deob.Static277;
import com.jagex.game.runetek5.deob.Static441;
import com.jagex.game.runetek5.deob.Static47;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.toolkit.opengl.effect.StillWaterEffect;

final class SceneCommands {

	private SceneCommands() {
	}

	static boolean execute(String command) {
		if (command.equalsIgnoreCase("shiftclick")) {
			if (!MenuState.isShiftClickEnabled()) {
				Static441.method5568("Shift-click ENABLED!");
				MenuState.setShiftClickEnabled(true);
				return true;
			}
			Static441.method5568("Shift-click disabled.");
			MenuState.setShiftClickEnabled(false);
			return true;
		}
		if (command.equalsIgnoreCase("getcgcoord")) {
			Static441.method5568("x:" + (SceneEntities.localPlayer().anInt6893 >> 7) + " z:" + (SceneEntities.localPlayer().anInt6892 >> 7));
			return true;
		}
		if (command.equalsIgnoreCase("getheight")) {
			Static441.method5568("Height: " + Class16_Sub1_Sub6.aClass65Array4[SceneEntities.localPlayer().aByte82].l(SceneEntities.localPlayer().anInt6893 >> 7, SceneEntities.localPlayer().anInt6892 >> 7));
			return true;
		}
		if (command.equalsIgnoreCase("resetminimap")) {
			GlGround.aClass76_60.method2102();
			GlGround.aClass76_60.method2118();
			Class4_Sub14.aClass265_2.method5587();
			Class4_Sub6_Sub31.aClass182_4.method4127();
			Static277.method3932();
			Static441.method5568("Minimap reset");
			return true;
		}
		if (command.startsWith("mc")) {
			if (!MonoStereoData.aClass19_16.method4264()) {
				Static441.method5568("Current toolkit doesn't support multiple cores");
				return true;
			}
			// RenderCores clamps the override for this session only.
			int cores = RenderCores.set(Integer.parseInt(command.substring(3)));
			MonoStereoData.aClass19_16.allocateThreads(cores);
			MonoStereoData.aClass19_16.linkThreads(0);
			Static441.method5568("Render cores now: " + cores);
			return true;
		}
		if (command.startsWith("cachespace")) {
			Static441.method5568("I(s): " + Class48_Sub1_Sub1.aClass68_26.method1781() + "/" + Class48_Sub1_Sub1.aClass68_26.method1785());
			Static441.method5568("I(m): " + Static232.aClass68_25.method1781() + "/" + Static232.aClass68_25.method1785());
			Static441.method5568("O(s): " + Terrain.aClass206_3.spriteCache.method4944() + "/" + Terrain.aClass206_3.spriteCache.method4954());
			return true;
		}
		if (command.equalsIgnoreCase("getcamerapos")) {
			Static441.method5568("Pos: " + SceneEntities.localPlayer().aByte82 + "," + (SceneAccess.baseX() + (Class4_Sub23.anInt3197 >> 7) >> 6) + "," + (SceneAccess.baseY() + (Static145.anInt2906 >> 7) >> 6) + "," + (SceneAccess.baseX() + (Class4_Sub23.anInt3197 >> 7) & 0x3F) + "," + ((Static145.anInt2906 >> 7) + SceneAccess.baseY() & 0x3F) + " Height: " + (BufferedSocket.method135(Class4_Sub23.anInt3197, SceneEntities.localPlayer().aByte82, Static145.anInt2906) - TextureOpIrregularBricks.anInt2024));
			Static441.method5568("Look: " + SceneEntities.localPlayer().aByte82 + "," + (SceneAccess.baseX() + Class3_Sub3.anInt2379 >> 6) + "," + (StillWaterEffect.anInt6924 + SceneAccess.baseY() >> 6) + "," + (Class3_Sub3.anInt2379 + SceneAccess.baseX() & 0x3F) + "," + (SceneAccess.baseY() + StillWaterEffect.anInt6924 & 0x3F) + " Height: " + (BufferedSocket.method135(Class3_Sub3.anInt2379, SceneEntities.localPlayer().aByte82, StillWaterEffect.anInt6924) - CacheableNodeByteArray.anInt4509));
			return true;
		}
		if (command.equals("showocc")) {
			MaterialType.aBoolean647 = !MaterialType.aBoolean647;
			PathingEntity.method4744();
			Static441.method5568("showocc=" + MaterialType.aBoolean647);
			return true;
		}
		if (command.equals("wallocc")) {
			Class111.aBoolean282 = !Class111.aBoolean282;
			PathingEntity.method4744();
			Static441.method5568("forcewallocc=" + Class111.aBoolean282);
			return true;
		}
		if (command.equals("renderprofile") || command.equals("rp")) {
			Class174.aBoolean477 = !Class174.aBoolean477;
			MonoStereoData.aClass19_16.method4255(Class174.aBoolean477);
			Static47.method768();
			Static441.method5568("showprofiling=" + Class174.aBoolean477);
			return true;
		}
		if (command.equals("performancetest")) {
			Static441.method5568("Java toolkit: " + Class4_Sub43.method5410(Class126.aClass66_4));
			Static441.method5568("GL toolkit:   " + Class4_Sub43.method5410(Class126.aClass66_4));
			Static441.method5568("SSE toolkit:  " + Class4_Sub43.method5410(Class126.aClass66_4));
			return true;
		}
		if (command.equals("nonpcs")) {
			Class48.aBoolean508 = !Class48.aBoolean508;
			Static441.method5568("nonpcs=" + Class48.aBoolean508);
			return true;
		}
		if (command.equals("autoworld")) {
			TextureOpPerlinNoise.method2288();
			Static441.method5568("auto world selected");
			return true;
		}
		return false;
	}
}
