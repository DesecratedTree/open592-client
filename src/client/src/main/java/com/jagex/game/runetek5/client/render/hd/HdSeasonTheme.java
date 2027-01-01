package com.jagex.game.runetek5.client.render.hd;

import java.util.Calendar;
import java.util.TimeZone;

/** Pure seasonal theme selection and the palettes shared by all HD passes. */
final class HdSeasonTheme {

	enum Resolved { SUMMER, AUTUMN, WINTER }

	static final HdSeasonTheme NONE = new HdSeasonTheme(Resolved.SUMMER, HdSettings.NATIVE_FOG,
			1.00F, 1.00F, 1.00F, 1.00F, 1.00F, 1.00F, 1.00F, 1.00F);
	static final HdSeasonTheme SUMMER = NONE;
	static final HdSeasonTheme AUTUMN = new HdSeasonTheme(Resolved.AUTUMN, 0xFDDCB4,
			1.08F, 0.98F, 0.80F, 1.06F, 0.98F, 0.84F, 0.95F, 1.05F);
	static final HdSeasonTheme WINTER = new HdSeasonTheme(Resolved.WINTER, 0xB8C5DB,
			0.88F, 0.95F, 1.08F, 0.82F, 0.93F, 1.12F, 0.90F, 1.12F);

	final Resolved resolved;
	final int fogColor;
	final float sunR, sunG, sunB;
	final float ambientR, ambientG, ambientB;
	final float sunScale, ambientScale;

	private HdSeasonTheme(Resolved resolved, int fogColor, float sunR, float sunG, float sunB,
			float ambientR, float ambientG, float ambientB, float sunScale, float ambientScale) {
		this.resolved = resolved;
		this.fogColor = fogColor;
		this.sunR = sunR;
		this.sunG = sunG;
		this.sunB = sunB;
		this.ambientR = ambientR;
		this.ambientG = ambientG;
		this.ambientB = ambientB;
		this.sunScale = sunScale;
		this.ambientScale = ambientScale;
	}

	static Resolved resolve(HdSettings.SeasonalTheme theme, HdSettings.SeasonalHemisphere hemisphere, int month) {
		HdSettings.SeasonalTheme choice = theme == null ? HdSettings.SeasonalTheme.SUMMER : theme;
		if (choice == HdSettings.SeasonalTheme.AUTUMN) return Resolved.AUTUMN;
		if (choice == HdSettings.SeasonalTheme.WINTER) return Resolved.WINTER;
		if (choice == HdSettings.SeasonalTheme.SUMMER) return Resolved.SUMMER;
		int shifted = Math.floorMod(month + (hemisphere == HdSettings.SeasonalHemisphere.SOUTHERN ? 6 : 0), 12);
		if (shifted >= 8 && shifted <= 10) return Resolved.AUTUMN;
		if (shifted == 11 || shifted <= 1) return Resolved.WINTER;
		return Resolved.SUMMER;
	}

	static int utcMonth(long utcMillis) {
		Calendar calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"));
		calendar.setTimeInMillis(utcMillis);
		return calendar.get(Calendar.MONTH);
	}

	static HdSeasonTheme of(Resolved resolved) {
		if (resolved == Resolved.WINTER) return WINTER;
		if (resolved == Resolved.AUTUMN) return AUTUMN;
		return NONE;
	}

	static HdSeasonTheme select(HdSettings settings, HdEnvironment.Kind kind, long utcMillis) {
		if (settings == null || !settings.isEnabled() || kind != HdEnvironment.Kind.OUTDOOR) {
			return NONE;
		}
		HdSettings.SeasonalTheme theme = settings.seasonalTheme == null
				? HdSettings.SeasonalTheme.SUMMER : settings.seasonalTheme;
		if (theme == HdSettings.SeasonalTheme.SUMMER) return NONE;
		if (theme == HdSettings.SeasonalTheme.AUTUMN) return AUTUMN;
		if (theme == HdSettings.SeasonalTheme.WINTER) return WINTER;
		return of(resolve(theme, settings.seasonalHemisphere, utcMonth(utcMillis)));
	}

	boolean isNone() {
		return resolved == Resolved.SUMMER;
	}

	int fogColor() {
		return fogColor;
	}

	float snowCover(int materialId, HdGroundTextures.Material replacement, boolean dirt) {
		if (resolved != Resolved.WINTER) return 0F;
		if (HdTerrainMaterial.isGrass(materialId)) return 1.0F;
		if (HdTerrainMaterial.isDirt(materialId) || dirt) return 0.85F;
		HdMaterialCategory category = HdMaterialMap.classify(materialId);
		if (category == HdMaterialCategory.GRASS) return 1.0F;
		if (replacement != null) {
			if (replacement == HdGroundTextures.Material.CONCRETE) return 0.55F;
			if (replacement == HdGroundTextures.Material.GRAVEL) return 0.72F;
			return 0.65F;
		}
		if (category == HdMaterialCategory.PATH) return 0.75F;
		if (category == HdMaterialCategory.STONE) return 0.55F;
		return 0F;
	}

	float autumnCover(int materialId, HdGroundTextures.Material replacement, boolean dirt) {
		if (resolved != Resolved.AUTUMN) return 0F;
		if (HdTerrainMaterial.isGrass(materialId)) return 0.9F;
		if (HdTerrainMaterial.isDirt(materialId) || dirt) return 0.55F;
		HdMaterialCategory category = HdMaterialMap.classify(materialId);
		if (category == HdMaterialCategory.GRASS) return 0.9F;
		if (category == HdMaterialCategory.PATH) return 0.2F;
		return 0F;
	}
}
