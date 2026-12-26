package com.jagex.game.runetek5.client.input;

import com.jagex.game.runetek5.client.cursor.CursorController;
import java.awt.Canvas;
import java.awt.Color;

import com.jagex.game.runetek5.Js5TextureSource;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.staticelements.StaticElements;
import com.jagex.game.runetek5.deob.Static384;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.scene.tile.Class164;

/** Game-thread lifetime of the client input listeners. The shell owns its own focus listener. */
public final class CanvasInput {
	private CanvasInput() {
	}

	public static void start() {
		attach(true);
	}

	/** Keep queued wheel notches across a renderer change. Keys and pointer belong to the old canvas. */
	public static void replaceCanvas(Runnable replace) {
		detach();
		replace.run();
		Class164.aCanvas5.setBackground(Color.BLACK);
		CursorController.canvasChanged();
		attach(false);
	}

	private static void attach(boolean createWheel) {
		Canvas canvas = Class164.aCanvas5;
		Static384.aClass244_1 = Js5TextureSource.method2398(canvas);
		MaterialType.aClass80_1 = Model.method4882(canvas);
		if (createWheel) {
			PlayerEntity.aClass14_1 = StaticElements.method4424();
		}
		if (PlayerEntity.aClass14_1 != null) {
			PlayerEntity.aClass14_1.attachTo(canvas);
		}
	}

	private static void detach() {
		if (Static384.aClass244_1 != null) {
			Static384.aClass244_1.method5486();
			Static384.aClass244_1 = null;
		}
		if (MaterialType.aClass80_1 != null) {
			MaterialType.aClass80_1.validate();
			MaterialType.aClass80_1 = null;
		}
		if (PlayerEntity.aClass14_1 != null && Class164.aCanvas5 != null) {
			PlayerEntity.aClass14_1.detachFrom(Class164.aCanvas5);
		}
	}

	public static void shutdown() {
		detach();
		PlayerEntity.aClass14_1 = null;
	}
}
