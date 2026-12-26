package com.jagex.game.runetek5.client.cursor;

import java.awt.Point;
import java.util.function.IntPredicate;

import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.client.menu.MenuSelection;
import com.jagex.game.runetek5.config.cursor.CursorType;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class30;
import com.jagex.game.runetek5.graphics.sprite.SpriteType;
import com.jagex.game.runetek5.js5.Js5ResourceProvider;
import com.jagex.game.runetek5.scene.tile.Class164;

/** Selects and installs the cursor at the original 592 draw sites. */
public final class CursorController {
	private static final int DEFAULT = -1;

	private CursorController() {
	}

	public static void update() {
		apply(select(MenuSelection.cursorId(), HashTable.anInt3147, Class30.anInt770));
	}

	static int select(int menu, int component, int fallback) {
		if (menu != DEFAULT) {
			return menu;
		}
		return component != DEFAULT ? component : fallback;
	}

	// Despite its legacy name this field caches the cursor ID on the current canvas.
	public static void canvasChanged() {
		ClientScript.cameraPitch = DEFAULT;
	}

	public static void apply(int requested) {
		ClientScript.cameraPitch = apply(requested, ClientScript.cameraPitch, CursorSettings.isEnabled(),
				CursorController::install, CursorController::restoreDefault);
	}

	static int apply(int requested, int installed, boolean enabled, IntPredicate install, Runnable restore) {
		int desired = enabled ? requested : DEFAULT;
		if (desired == installed) {
			return installed;
		}
		if (desired != DEFAULT && install.test(desired)) {
			return desired;
		}
		// A missing sprite can load later. Leave the ID uncached so the next draw retries.
		if (installed != DEFAULT) {
			restore.run();
		}
		return DEFAULT;
	}

	private static boolean install(int id) {
		CursorType type = Js5ResourceProvider.aClass172_2.method3977(id);
		SpriteType sprite = type.method2061();
		if (sprite == null) {
			return false;
		}
		Point hotspot = new Point(type.anInt2420, type.anInt2419);
		Class126.aClass66_4.method1743(hotspot, Class164.aCanvas5, sprite.widthSum(), sprite.getPixels(), sprite.heightSum());
		return true;
	}

	private static void restoreDefault() {
		Class126.aClass66_4.method1743(new Point(), Class164.aCanvas5, -1, null, -1);
	}
}
