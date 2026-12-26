package com.jagex.game.runetek5.client.input;

import com.jagex.game.runetek5.cache.node.PointLight;
import com.jagex.game.runetek5.client.camera.CameraZoomController;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMonochromeEdgeDetector;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.deob.Class30;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub15;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub19;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub25;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub31;
import com.jagex.game.runetek5.deob.Static105;
import com.jagex.game.runetek5.deob.Static384;
import com.jagex.game.runetek5.deob.Static433;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import org.openrs2.deob.annotation.Pc;

/** Tick input. The frame path samples the pointer independently for mouse-look. */
public final class ClientInput {

	private static final int KEY_LIMIT = 128;
	private static final int CLICK_LIMIT = 10;

	private ClientInput() {
	}

	public static void pollDevices() {
		Static384.aClass244_1.method5487();
		MaterialType.aClass80_1.method2236();
		if (PlayerEntity.aClass14_1 != null) {
			// Ctrl (without Shift) + wheel zooms; Alt (without Ctrl) + wheel
			// changes fog distance; Ctrl+Shift+wheel and plain wheel stay on
			// the legacy scroll path (see CameraZoomController).
			@Pc(85) int wheelNotches = PlayerEntity.aClass14_1.consumeWheelRotation();
			PointLight.pendingWheelDelta = CameraZoomController.routeWheel(wheelNotches);
		}
	}

	/** Called after the toolkit and environment have advanced. */
	public static void dispatchEvents() {
		drainKeys();
		drainMouse();
		if (LocalRequester.method5440()) {
			Class4_Sub6_Sub19.tickClientInput();
		}
	}

	static boolean togglesConsole(boolean allowed, char key) {
		return allowed && (key == '`' || key == '\u00a7');
	}

	private static void drainKeys() {
		Class4_Sub6_Sub15.anInt3602 = 0;
		for (@Pc(106) Class30 event = Static384.aClass244_1.method5483(); event != null && Class4_Sub6_Sub15.anInt3602 < KEY_LIMIT; event = Static384.aClass244_1.method5483()) {
			if (event.method745() != 1) {
				@Pc(119) char key = event.method749();
				if (!togglesConsole(TextureOpMonochromeEdgeDetector.method5406(), key)) {
					Class16_Sub2.aClass30Array4[Class4_Sub6_Sub15.anInt3602] = event;
					Class4_Sub6_Sub15.anInt3602++;
				} else if (LocalRequester.method5440()) {
					Static433.method5500();
				} else {
					Class4_Sub6_Sub25.method3806();
				}
			}
		}
	}

	private static void drainMouse() {
		for (@Pc(168) Class4_Sub5 event = MaterialType.aClass80_1.method2232(); event != null; event = MaterialType.aClass80_1.method2232()) {
			@Pc(174) int button = event.method515();
			if (button == -1) {
				Class4_Sub6_Sub31.aClass183_42.method4137(event);
			} else if (Static105.method1981(button)) {
				Component.aClass183_47.method4137(event);
			}
			if (Component.aClass183_47.method4148() > CLICK_LIMIT) {
				Component.aClass183_47.method4136();
			}
		}
	}
}
