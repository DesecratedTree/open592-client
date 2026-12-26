package com.jagex.game.runetek5.client.camera;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Path;

import com.jagex.game.runetek5.client.animation.Tweening;
import com.jagex.game.runetek5.client.cursor.CursorSettings;
import com.jagex.game.runetek5.client.features.ClientFeatures;
import com.jagex.game.runetek5.client.features.DebugOverlay;
import com.jagex.game.runetek5.deob.OutputStream_Sub1;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ClientFeaturePreferencesTest {
	@Test
	void roundTripsRegisteredSettingsAndLeavesFpsSessionLocal(@TempDir Path home) {
		int zoom = CameraZoom.getCurrentZoom();
		int zoomTarget = CameraZoom.getTargetZoom();
		int fog = FogDistance.getCurrentFog();
		int fogTarget = FogDistance.getTargetFog();
		boolean cursor = CursorSettings.isEnabled();
		boolean tween = Tweening.isEnabled();
		boolean renderer = OutputStream_Sub1.aBoolean244;
		boolean fps = DebugOverlay.isFpsVisible();
		String previousHome = System.setProperty("user.home", home.toString());
		try {
			CursorSettings.reset();
			Tweening.reset();
			ClientFeatures.loadPreferences();
			assertTrue(CursorSettings.isEnabled());
			assertTrue(Tweening.isEnabled());
			assertEquals(CameraZoom.ZOOM_DEFAULT, CameraZoom.getCurrentZoom());
			assertEquals(FogDistance.FOG_DEFAULT, FogDistance.getCurrentFog());

			CameraZoom.setTarget(CameraZoom.ZOOM_MIN);
			FogDistance.setTarget(FogDistance.FOG_MAX);
			CursorSettings.setEnabled(false);
			Tweening.setEnabled(false);
			DebugOverlay.setFpsVisible(true);
			ClientFeatures.savePreferences();

			CameraZoom.snapTo(CameraZoom.ZOOM_DEFAULT);
			FogDistance.snapTo(FogDistance.FOG_DEFAULT);
			CursorSettings.reset();
			Tweening.reset();
			DebugOverlay.setFpsVisible(false);
			ClientFeatures.loadPreferences();
			assertEquals(CameraZoom.ZOOM_MIN, CameraZoom.getCurrentZoom());
			assertEquals(FogDistance.FOG_MAX, FogDistance.getCurrentFog());
			assertFalse(CursorSettings.isEnabled());
			assertFalse(Tweening.isEnabled());
			assertFalse(OutputStream_Sub1.aBoolean244);
			assertFalse(DebugOverlay.isFpsVisible());
		} finally {
			if (previousHome == null) {
				System.clearProperty("user.home");
			} else {
				System.setProperty("user.home", previousHome);
			}
			CameraZoom.setForTest(zoom, zoomTarget);
			FogDistance.setForTest(fog, fogTarget);
			CursorSettings.setEnabled(cursor);
			Tweening.setEnabled(tween);
			OutputStream_Sub1.aBoolean244 = renderer;
			DebugOverlay.setFpsVisible(fps);
		}
	}
}
