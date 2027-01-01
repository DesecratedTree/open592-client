package net.runelite.client.plugins.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jagex.game.runetek5.client.render.hd.HdSettings;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD plugin config mapping")
class HdPluginTest {

	private static HdConfig config(final boolean terrain, final boolean models, final boolean water,
			final boolean shadows, final int sun, final int ambient) {
		return new HdConfig() {
			@Override
			public boolean terrainShading() {
				return terrain;
			}

			@Override
			public boolean modelShading() {
				return models;
			}

			@Override
			public boolean water() {
				return water;
			}

			@Override
			public boolean shadows() {
				return shadows;
			}

			@Override
			public int sunStrength() {
				return sun;
			}

			@Override
			public int ambientStrength() {
				return ambient;
			}
		};
	}

	@Test
	void mapsFogPickerWithoutConfusingWhiteWithNative() {
		for (int rgb : new int[] {0, 0xabcdef, 0xffffff}) {
			HdSettings options = HdPlugin.settingsFrom(new HdConfig() {
				@Override public boolean customFogColor() { return true; }
				@Override public java.awt.Color fogColor() { return new java.awt.Color(rgb); }
				@Override public int groundMist() { return 42; }
			}, true);
			assertEquals(rgb, options.fogColor);
			assertEquals(42, options.groundMist);
		}
		assertEquals(HdSettings.NATIVE_FOG, HdPlugin.settingsFrom(new HdConfig() {}, true).fogColor);
	}

	@Test
	void mapsIndependentLightsAndStrength() {
		HdSettings settings = HdPlugin.settingsFrom(new HdConfig() {
			@Override public boolean shadows() { return false; }
			@Override public HdSettings.PointLights pointLights() { return HdSettings.PointLights.ON; }
			@Override public int pointLightStrength() { return 145; }
		}, true);
		assertTrue(settings.usePointLights());
		assertEquals(145, settings.pointLightStrength);
	}

	@Test
	void mapsSnowfall() {
		HdSettings settings = HdPlugin.settingsFrom(new HdConfig() {
			@Override public int snowfall() { return 120; }
		}, true);
		assertEquals(100, settings.snowfall);
		HdSettings dry = HdPlugin.settingsFrom(new HdConfig() {}, true);
		assertEquals(0, dry.snowfall);
		assertFalse(dry.equals(settings));
	}

	@Test
	void mapsLightningAndRain() {
		HdSettings settings = HdPlugin.settingsFrom(new HdConfig() {
			@Override public int rain() { return 40; }
			@Override public int lightning() { return 63; }
		}, true);
		assertEquals(40, settings.rain);
		assertEquals(63, settings.lightning);
		assertEquals(0, HdPlugin.settingsFrom(new HdConfig() {}, true).lightning);
	}

	@Test
	void mapsWaterSpecularReflections() {
		HdSettings on = HdPlugin.settingsFrom(new HdConfig() {
			@Override public boolean waterSpecularReflections() { return true; }
		}, true);
		HdSettings off = HdPlugin.settingsFrom(new HdConfig() {
			@Override public boolean waterSpecularReflections() { return false; }
		}, true);
		assertTrue(on.waterSpecular);
		assertFalse(off.waterSpecular);
		assertTrue(HdPlugin.settingsFrom(new HdConfig() {}, true).waterSpecular);
	}

	@Test
	void mapsSeasonalThemeAndHemisphere() {
		HdSettings settings = HdPlugin.settingsFrom(new HdConfig() {
			@Override public HdSettings.SeasonalTheme seasonalTheme() { return HdSettings.SeasonalTheme.AUTUMN; }
			@Override public HdSettings.SeasonalHemisphere seasonalHemisphere() {
				return HdSettings.SeasonalHemisphere.SOUTHERN;
			}
		}, true);
		assertEquals(HdSettings.SeasonalTheme.AUTUMN, settings.seasonalTheme);
		assertEquals(HdSettings.SeasonalHemisphere.SOUTHERN, settings.seasonalHemisphere);
		HdSettings defaults = HdPlugin.settingsFrom(new HdConfig() {}, true);
		assertEquals(HdSettings.SeasonalTheme.SUMMER, defaults.seasonalTheme);
		assertEquals(HdSettings.SeasonalHemisphere.NORTHERN, defaults.seasonalHemisphere);
	}

	@Test
	void mapsDepthOfField() {
		HdSettings settings = HdPlugin.settingsFrom(new HdConfig() {
			@Override public int depthOfField() { return 73; }
		}, true);
		assertEquals(73, settings.depthOfField);
		assertEquals(0, HdPlugin.settingsFrom(new HdConfig() {}, true).depthOfField);
	}

	@Test
	void mapsColorAdjustments() {
		HdSettings settings = HdPlugin.settingsFrom(new HdConfig() {
			@Override public int brightness() { return 150; }
			@Override public int saturation() { return 80; }
			@Override public int contrast() { return 120; }
		}, true);
		assertEquals(150, settings.brightness);
		assertEquals(80, settings.saturation);
		assertEquals(120, settings.contrast);
		HdSettings defaults = HdPlugin.settingsFrom(new HdConfig() {}, true);
		assertEquals(100, defaults.brightness);
		assertEquals(100, defaults.saturation);
		assertEquals(100, defaults.contrast);
		assertFalse(defaults.postProcessing());
	}

	@Test
	@DisplayName("plugin start maps config to an enabled request")
	void settingsFrom_shouldEnableRequestedFeatures() {
		HdSettings settings = HdPlugin.settingsFrom(config(true, false, false, false, 100, 100), true);
		assertTrue(settings.isEnabled());
		assertTrue(settings.groundTextures);
		assertFalse(settings.postProcessing());
		assertEquals(HdSettings.Quality.BALANCED, settings.quality);
		assertTrue(settings.isTerrainShading());
		assertFalse(settings.isModelShading());
		assertEquals(100, settings.getSunStrength());
	}

	@Test
	@DisplayName("plugin stop maps to a disabled request with the stored values")
	void settingsFrom_shouldDisableOnStop() {
		HdSettings settings = HdPlugin.settingsFrom(config(true, true, true, true, 150, 50), false);
		assertFalse(settings.isEnabled());
		assertTrue(settings.isTerrainShading());
		assertEquals(150, settings.getSunStrength());
		assertEquals(50, settings.getAmbientStrength());
	}
}
