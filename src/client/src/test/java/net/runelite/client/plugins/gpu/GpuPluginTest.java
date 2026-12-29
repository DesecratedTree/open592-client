package net.runelite.client.plugins.gpu;

import com.jagex.game.runetek5.client.render.gpu.GpuSettings;
import net.runelite.client.plugins.PluginDescriptor;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class GpuPluginTest {
	@Test
	void upstreamDefaultsAreOptIn() {
		assertFalse(GpuPlugin.class.getAnnotation(PluginDescriptor.class).enabledByDefault());
		GpuSettings settings = GpuPlugin.settingsFrom(new GpuPluginConfig() {});
		assertTrue(settings.enabled);
		assertEquals(50, settings.drawDistance);
		assertEquals(0, settings.fogDepth);
		assertEquals(2, settings.antiAliasing.samples);
		assertEquals(1, settings.anisotropy);
		assertEquals(60, settings.frameLimit(180, false));
		assertEquals(0, settings.frameLimit(180, true));
		assertEquals(180, GpuSettings.OFF.frameLimit(180, false));
		assertEquals(GpuSettings.ColorBlindMode.NONE, settings.colorBlindMode);
	}

	@Test
	void clampsStoredValuesAndIgnoresVsyncWhileLocked() {
		GpuSettings s = new GpuSettings(true, -1, 300, 99, true, false, -5,
				GpuSettings.SyncMode.ADAPTIVE, null, null, 150);
		assertEquals(1, s.drawDistance);
		assertEquals(100, s.fogDepth);
		assertEquals(16, s.anisotropy);
		assertEquals(1, s.fpsTarget);
		assertEquals(100, s.intensity);
		assertEquals(50, s.frameLimit(180, false));
		assertEquals(GpuSettings.SyncMode.OFF, s.syncMode);
	}
}
