package com.jagex.game.runetek5.client.input;

import static org.junit.jupiter.api.Assertions.*;

import java.awt.Canvas;
import java.awt.event.MouseWheelEvent;

import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.deob.Class14;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Static384;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.preference.Preference;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.sign.SignLink;
import org.junit.jupiter.api.Test;

class CanvasInputTest {
	@Test
	void replacementMovesTheWheelOnceAndShutdownReleasesOnlyClientListeners() {
		Canvas original = Class164.aCanvas5;
		Class244 keys = Static384.aClass244_1;
		Preference mouse = MaterialType.aClass80_1;
		Class14 wheel = PlayerEntity.aClass14_1;
		int cursor = ClientScript.cameraPitch;
		String vendor = SignLink.aString23;
		Canvas first = new Canvas();
		Canvas second = new Canvas();
		second.addMouseWheelListener(event -> {});
		try {
			SignLink.aString23 = "Unknown";
			Class164.aCanvas5 = first;
			CanvasInput.start();
			assertListeners(first, 1, 1);
			first.getMouseWheelListeners()[0].mouseWheelMoved(new MouseWheelEvent(first,
					MouseWheelEvent.MOUSE_WHEEL, 0L, 0, 0, 0, 0, false,
					MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, -2));
			ClientScript.cameraPitch = 7;
			CanvasInput.replaceCanvas(() -> {
				assertListeners(first, 0, 0);
				Class164.aCanvas5 = second;
			});
			assertEquals(-1, ClientScript.cameraPitch);
			assertListeners(second, 1, 2);
			assertEquals(-2, PlayerEntity.aClass14_1.consumeWheelRotation());
			assertEquals(0, PlayerEntity.aClass14_1.consumeWheelRotation());
			CanvasInput.shutdown();
			CanvasInput.shutdown();
			assertListeners(second, 0, 1);
			assertNull(Static384.aClass244_1);
			assertNull(MaterialType.aClass80_1);
			assertNull(PlayerEntity.aClass14_1);
		} finally {
			Class164.aCanvas5 = original;
			Static384.aClass244_1 = keys;
			MaterialType.aClass80_1 = mouse;
			PlayerEntity.aClass14_1 = wheel;
			ClientScript.cameraPitch = cursor;
			SignLink.aString23 = vendor;
		}
	}

	private static void assertListeners(Canvas canvas, int devices, int wheels) {
		assertEquals(devices, canvas.getKeyListeners().length);
		assertEquals(devices, canvas.getFocusListeners().length);
		assertEquals(devices, canvas.getMouseListeners().length);
		assertEquals(devices, canvas.getMouseMotionListeners().length);
		assertEquals(wheels, canvas.getMouseWheelListeners().length);
	}
}
