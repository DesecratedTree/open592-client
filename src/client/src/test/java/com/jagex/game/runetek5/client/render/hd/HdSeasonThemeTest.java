package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD seasonal themes")
class HdSeasonThemeTest {

	private static HdSettings settings(boolean enabled, HdSettings.SeasonalTheme theme,
			HdSettings.SeasonalHemisphere hemisphere) {
		return new HdSettings(enabled, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false, theme, hemisphere);
	}

	@Test
	@DisplayName("automatic northern months map to summer, autumn and winter")
	void resolve_shouldMapNorthernMonths() {
		HdSeasonTheme.Resolved[] expected = {
			HdSeasonTheme.Resolved.WINTER, HdSeasonTheme.Resolved.WINTER,
			HdSeasonTheme.Resolved.SUMMER, HdSeasonTheme.Resolved.SUMMER,
			HdSeasonTheme.Resolved.SUMMER, HdSeasonTheme.Resolved.SUMMER,
			HdSeasonTheme.Resolved.SUMMER, HdSeasonTheme.Resolved.SUMMER,
			HdSeasonTheme.Resolved.AUTUMN, HdSeasonTheme.Resolved.AUTUMN,
			HdSeasonTheme.Resolved.AUTUMN, HdSeasonTheme.Resolved.WINTER
		};
		for (int month = 0; month < 12; month++) {
			assertEquals(expected[month], HdSeasonTheme.resolve(HdSettings.SeasonalTheme.AUTOMATIC,
					HdSettings.SeasonalHemisphere.NORTHERN, month), "month " + month);
		}
	}

	@Test
	@DisplayName("southern automatic months are shifted by six months")
	void resolve_shouldShiftSouthernMonths() {
		HdSeasonTheme.Resolved[] expected = {
			HdSeasonTheme.Resolved.SUMMER, HdSeasonTheme.Resolved.SUMMER,
			HdSeasonTheme.Resolved.AUTUMN, HdSeasonTheme.Resolved.AUTUMN,
			HdSeasonTheme.Resolved.AUTUMN, HdSeasonTheme.Resolved.WINTER,
			HdSeasonTheme.Resolved.WINTER, HdSeasonTheme.Resolved.WINTER,
			HdSeasonTheme.Resolved.SUMMER, HdSeasonTheme.Resolved.SUMMER,
			HdSeasonTheme.Resolved.SUMMER, HdSeasonTheme.Resolved.SUMMER
		};
		for (int month = 0; month < 12; month++) {
			assertEquals(expected[month], HdSeasonTheme.resolve(HdSettings.SeasonalTheme.AUTOMATIC,
					HdSettings.SeasonalHemisphere.SOUTHERN, month), "month " + month);
		}
	}

	@Test
	@DisplayName("fixed themes ignore the calendar and hemisphere")
	void resolve_shouldHonorFixedTheme() {
		assertEquals(HdSeasonTheme.Resolved.SUMMER, HdSeasonTheme.resolve(HdSettings.SeasonalTheme.SUMMER,
				HdSettings.SeasonalHemisphere.SOUTHERN, 0));
		assertEquals(HdSeasonTheme.Resolved.AUTUMN, HdSeasonTheme.resolve(HdSettings.SeasonalTheme.AUTUMN,
				HdSettings.SeasonalHemisphere.NORTHERN, 5));
		assertEquals(HdSeasonTheme.Resolved.WINTER, HdSeasonTheme.resolve(HdSettings.SeasonalTheme.WINTER,
				HdSettings.SeasonalHemisphere.SOUTHERN, 7));
		assertEquals(HdSeasonTheme.Resolved.SUMMER, HdSeasonTheme.resolve(null, null, 0));
	}

	@Test
	@DisplayName("out-of-range months wrap with floor modulo")
	void resolve_shouldWrapMonths() {
		assertEquals(HdSeasonTheme.Resolved.WINTER, HdSeasonTheme.resolve(HdSettings.SeasonalTheme.AUTOMATIC,
				HdSettings.SeasonalHemisphere.NORTHERN, 12));
		assertEquals(HdSeasonTheme.Resolved.WINTER, HdSeasonTheme.resolve(HdSettings.SeasonalTheme.AUTOMATIC,
				HdSettings.SeasonalHemisphere.NORTHERN, -1));
		assertEquals(HdSeasonTheme.Resolved.AUTUMN, HdSeasonTheme.resolve(HdSettings.SeasonalTheme.AUTOMATIC,
				HdSettings.SeasonalHemisphere.NORTHERN, 20));
	}

	@Test
	@DisplayName("UTC month uses the epoch month regardless of local time")
	void utcMonth_shouldUseUtcCalendar() {
		assertEquals(0, HdSeasonTheme.utcMonth(0L));
		assertEquals(11, HdSeasonTheme.utcMonth(Instant.parse("2026-12-15T23:59:59Z").toEpochMilli()));
		assertEquals(0, HdSeasonTheme.utcMonth(Instant.parse("2027-01-01T00:00:00Z").toEpochMilli()));
		assertEquals(8, HdSeasonTheme.utcMonth(Instant.parse("2027-09-01T00:00:00Z").toEpochMilli()));
	}

	@Test
	@DisplayName("selection needs an enabled outdoor scene and resolves automatic months")
	void select_shouldGateTheme() {
		long winter = Instant.parse("2027-01-15T12:00:00Z").toEpochMilli();
		long summer = Instant.parse("2027-06-15T12:00:00Z").toEpochMilli();
		HdSettings automatic = settings(true, HdSettings.SeasonalTheme.AUTOMATIC,
				HdSettings.SeasonalHemisphere.NORTHERN);
		assertSame(HdSeasonTheme.WINTER, HdSeasonTheme.select(automatic, HdEnvironment.Kind.OUTDOOR, winter));
		assertSame(HdSeasonTheme.NONE, HdSeasonTheme.select(automatic, HdEnvironment.Kind.OUTDOOR, summer));
		assertSame(HdSeasonTheme.NONE, HdSeasonTheme.select(automatic, HdEnvironment.Kind.INTERIOR, winter));
		assertSame(HdSeasonTheme.NONE, HdSeasonTheme.select(automatic, HdEnvironment.Kind.UNDERWATER, winter));
		assertSame(HdSeasonTheme.NONE, HdSeasonTheme.select(null, HdEnvironment.Kind.OUTDOOR, winter));
		assertSame(HdSeasonTheme.NONE, HdSeasonTheme.select(settings(false, HdSettings.SeasonalTheme.WINTER,
				HdSettings.SeasonalHemisphere.NORTHERN), HdEnvironment.Kind.OUTDOOR, winter));
		assertSame(HdSeasonTheme.AUTUMN, HdSeasonTheme.select(settings(true, HdSettings.SeasonalTheme.AUTUMN,
				HdSettings.SeasonalHemisphere.NORTHERN), HdEnvironment.Kind.OUTDOOR, summer));
		assertSame(HdSeasonTheme.WINTER, HdSeasonTheme.select(settings(true, HdSettings.SeasonalTheme.WINTER,
				HdSettings.SeasonalHemisphere.NORTHERN), HdEnvironment.Kind.OUTDOOR, summer));
		HdSettings southern = settings(true, HdSettings.SeasonalTheme.AUTOMATIC,
				HdSettings.SeasonalHemisphere.SOUTHERN);
		assertSame(HdSeasonTheme.AUTUMN, HdSeasonTheme.select(southern, HdEnvironment.Kind.OUTDOOR,
				Instant.parse("2027-04-15T12:00:00Z").toEpochMilli()));
	}

	@Test
	@DisplayName("palettes expose fog, light tints and scales for each season")
	void palette_shouldDescribeSeason() {
		assertTrue(HdSeasonTheme.NONE.isNone());
		assertEquals(HdSettings.NATIVE_FOG, HdSeasonTheme.NONE.fogColor());
		assertEquals(0xFDDCB4, HdSeasonTheme.AUTUMN.fogColor());
		assertEquals(0xB8C5DB, HdSeasonTheme.WINTER.fogColor());
		assertFalse(HdSeasonTheme.AUTUMN.isNone());
		assertFalse(HdSeasonTheme.WINTER.isNone());
		assertTrue(HdSeasonTheme.AUTUMN.sunR > HdSeasonTheme.AUTUMN.sunB);
		assertTrue(HdSeasonTheme.WINTER.ambientB > HdSeasonTheme.WINTER.ambientR);
		assertTrue(HdSeasonTheme.WINTER.ambientB > HdSeasonTheme.WINTER.ambientG);
		assertTrue(HdSeasonTheme.WINTER.sunScale < 1F);
		assertTrue(HdSeasonTheme.WINTER.ambientScale > 1F);
		assertEquals(1F, HdSeasonTheme.NONE.sunScale);
		assertEquals(1F, HdSeasonTheme.NONE.ambientScale);
		assertSame(HdSeasonTheme.NONE, HdSeasonTheme.of(null));
		assertSame(HdSeasonTheme.SUMMER, HdSeasonTheme.of(HdSeasonTheme.Resolved.SUMMER));
		assertSame(HdSeasonTheme.AUTUMN, HdSeasonTheme.of(HdSeasonTheme.Resolved.AUTUMN));
		assertSame(HdSeasonTheme.WINTER, HdSeasonTheme.of(HdSeasonTheme.Resolved.WINTER));
	}

	@Test
	@DisplayName("winter snow covers natural ground and autumn tints grass and paths")
	void groundCover_shouldFollowMaterial() {
		assertEquals(1.0F, HdSeasonTheme.WINTER.snowCover(276, null, false), 0.0001F);
		assertEquals(0.85F, HdSeasonTheme.WINTER.snowCover(154, null, true), 0.0001F);
		assertEquals(0.55F, HdSeasonTheme.WINTER.snowCover(43, null, false), 0.0001F);
		assertEquals(0.75F, HdSeasonTheme.WINTER.snowCover(181, null, false), 0.0001F);
		assertEquals(0.72F, HdSeasonTheme.WINTER.snowCover(181, HdGroundTextures.Material.GRAVEL, false), 0.0001F);
		assertEquals(0.65F, HdSeasonTheme.WINTER.snowCover(408, HdGroundTextures.Material.ROCK_3, false), 0.0001F);
		assertEquals(0.55F, HdSeasonTheme.WINTER.snowCover(424, HdGroundTextures.Material.CONCRETE, false), 0.0001F);
		assertEquals(0F, HdSeasonTheme.WINTER.snowCover(999, null, false), 0.0001F);
		assertEquals(0F, HdSeasonTheme.AUTUMN.snowCover(276, null, false), 0.0001F);
		assertEquals(0F, HdSeasonTheme.NONE.snowCover(276, null, false), 0.0001F);
		assertEquals(0.9F, HdSeasonTheme.AUTUMN.autumnCover(276, null, false), 0.0001F);
		assertEquals(0.55F, HdSeasonTheme.AUTUMN.autumnCover(154, null, true), 0.0001F);
		assertEquals(0.2F, HdSeasonTheme.AUTUMN.autumnCover(181, null, false), 0.0001F);
		assertEquals(0F, HdSeasonTheme.AUTUMN.autumnCover(43, null, false), 0.0001F);
		assertEquals(0F, HdSeasonTheme.WINTER.autumnCover(276, null, false), 0.0001F);
	}

	@Test
	@DisplayName("environment applies season tints and scales only outdoors")
	void environment_shouldCarrySeason() {
		HdEnvironment base = HdEnvironment.select(3200, 3200, 0, false, 1F, new float[]{0F, 1F, 0F});
		assertSame(base, base.withSeason(HdSeasonTheme.NONE));
		HdEnvironment winter = base.withSeason(HdSeasonTheme.WINTER);
		assertEquals(base.getEffectiveSunScale() * HdSeasonTheme.WINTER.sunScale,
				winter.getEffectiveSunScale(), 0.0001F);
		assertEquals(base.getEffectiveAmbientScale() * HdSeasonTheme.WINTER.ambientScale,
				winter.getEffectiveAmbientScale(), 0.0001F);
		assertEquals(base.getSunTintB() * HdSeasonTheme.WINTER.sunB, winter.getSunTintB(), 0.0001F);
		assertTrue(winter.getAmbientTintB() > winter.getAmbientTintR());
		assertTrue(winter.describe().contains("season=WINTER"));
		HdEnvironment interior = HdEnvironment.select(1, 2, 0, false, 0F, null);
		assertSame(interior, interior.withSeason(HdSeasonTheme.WINTER));
		HdEnvironment underwater = HdEnvironment.select(1, 2, 0, true, 1F, new float[]{0F, 1F, 0F});
		assertSame(underwater, underwater.withSeason(HdSeasonTheme.WINTER));
	}

	@Test
	@DisplayName("settings expose seasonal enums with summer and northern defaults")
	void settings_shouldDefaultToSummer() {
		HdSettings old = new HdSettings(true, true, false, false, false, 100, 100);
		assertEquals(HdSettings.SeasonalTheme.SUMMER, old.seasonalTheme);
		assertEquals(HdSettings.SeasonalHemisphere.NORTHERN, old.seasonalHemisphere);
		HdSettings winter = new HdSettings(true, true, false, false, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, null, -1, 0, 0, 0, 0, 0, false,
				HdSettings.SeasonalTheme.WINTER, HdSettings.SeasonalHemisphere.SOUTHERN);
		assertEquals(HdSettings.SeasonalTheme.WINTER, winter.seasonalTheme);
		assertEquals(HdSettings.SeasonalHemisphere.SOUTHERN, winter.seasonalHemisphere);
		assertTrue(winter.toString().contains("seasonalTheme=WINTER"));
		assertFalse(old.equals(winter));
	}
}
