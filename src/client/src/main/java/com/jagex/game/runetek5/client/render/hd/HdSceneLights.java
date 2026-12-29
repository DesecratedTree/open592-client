package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.MapRegion;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.deob.Static214;
import com.jagex.game.runetek5.cache.node.PointLight;
import com.jagex.game.runetek5.config.struct.StructTypeList;
import com.jagex.game.runetek5.scene.ground.Ground;
import com.jagex.game.runetek5.scene.light.Class191;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub6;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;
import java.util.Arrays;

/** Rolling zone selections and a compatibility fallback per source plane. */
final class HdSceneLights {
	private final HdPointLights[] planes = new HdPointLights[4];
	private final HdLightGrid[] selection = {new HdLightGrid(), new HdLightGrid(),
			new HdLightGrid(), new HdLightGrid()};
	private int tileX, tileZ, elapsed;
	private long previous = -1;
	int measuredWalls, clearedWalls, blendedModels, sharedModels;
	int objects, effects, fading, crowded, zones, blocked, overlaps, instanceZones, crowdedZones;
	private Object scene;

	HdLightGrid grid(int plane) {
		return plane < 0 || plane >= selection.length ? null : selection[plane];
	}

	void reset() {
		for (HdLightGrid lights : selection) lights.reset();
		Arrays.fill(planes, null);
		previous = -1;
		scene = null;
	}

	void begin(int x, int y, int z, long millis) {
		// Instance rebuilds can replace every chunk without changing the base
		// or moving the player. The surface array is new for each rebuild.
		begin(x, y, z, millis, Static214.aClass164ArrayArrayArray4,
				MapRegion.anInt7307 == 0 ? null : Class189.anIntArrayArrayArray12);
	}

	void begin(int x, int y, int z, long millis, Object surface, int[][][] chunks) {
		if (scene != surface || previous < 0 || millis < previous || millis - previous > 500
				|| Math.abs(tileX - (x >> 7)) > 16 || Math.abs(tileZ - (z >> 7)) > 16) reset();
		scene = surface;
		elapsed = (int) Math.min(50, millis - previous);
		previous = millis;
		tileX = x >> 7;
		tileZ = z >> 7;
		for (int i = 0; i < selection.length; i++) {
			// A plane skipped for a frame must not replay vanished emitters.
			if (planes[i] == null) selection[i].reset();
			selection[i].begin(x, y, z, PlayerVarDomain.aClass213Array1[i]);
			selection[i].walls.heights.begin(tileX, tileZ, Class16_Sub1_Sub6.aClass65Array4 != null
					&& i < Class16_Sub1_Sub6.aClass65Array4.length ? Class16_Sub1_Sub6.aClass65Array4[i] : null);
			if (chunks != null && i < chunks.length) selection[i].walls.set(PlayerVarDomain.aClass213Array1[i], chunks[i]);
		}
		Arrays.fill(planes, null);
	}

	void collect(Class164[][][] levels, byte[][][] masks, int roofPlane, byte hidden, int first, int limit) {
		if (levels == null) return;
		for (int p = first; p < Math.min(levels.length, limit); p++) {
			Class164[][] tiles = levels[p];
			for (int i = Math.max(0, tileX - 24); i <= tileX + 24 && i < tiles.length; i++) {
				for (int j = Math.max(0, tileZ - 24); j <= tileZ + 24 && j < tiles[i].length; j++) {
					if (masks != null && p >= roofPlane && masks[p][i][j] == hidden) continue;
					for (Class164 t = tiles[i][j]; t != null; t = t.aClass164_1) {
						int plane = t.aByte53;
						if (plane < 0 || plane >= selection.length) continue;
						HdWallHeights heights = selection[plane].walls.heights;
						heights.collect(i, j, t.aClass16_Sub5_2);
						heights.collect(i, j, t.aClass16_Sub5_3);
						HdEmitters.tile(selection[plane], t, i, j);
					}
				}
			}
		}
	}

	static boolean reaches(int plane, int source, boolean below, boolean above) {
		return plane == source || plane < source && below || plane > source && above;
	}

	HdPointLights forPlane(int plane) {
		if (plane < 0 || plane >= planes.length) return HdPointLights.NONE;
		if (planes[plane] != null) return planes[plane];
		Class191[] sources = StructTypeList.aClass191Array1;
		HdLightGrid lights = selection[plane];
		int limit = sources == null ? 0 : Math.min(Ground.anInt7322, sources.length);
		for (int i = 0; i < limit; i++) {
			Class191 entry = sources[i];
			if (entry == null || !reaches(plane, entry.anInt5570, entry.aBoolean500, entry.aBoolean499)) continue;
			PointLight light = entry.aClass4_Sub21_2;
			if (light == null) continue;
			lights.offer(light, HdLightSelection.NATIVE, light.method3160(), light.method3161(), light.method3164(),
					light.method3162(), light.getIntensity(), light.method3165());
		}
		lights.finish(elapsed);
		zones += lights.populated;
		measuredWalls += lights.walls.heights.measured;
		clearedWalls += lights.walls.heights.cleared;
		if (lights.walls.instanced()) instanceZones += lights.populated;
		crowdedZones += lights.crowded;
		overlaps += lights.overlaps;
		blocked += lights.blocked;
		planes[plane] = lights.fallback.finish(elapsed);
		if (lights.fallback.offered > HdPointLights.MAX_LIGHTS) crowded++;
		objects += lights.fallback.objects;
		effects += lights.fallback.effects;
		fading += lights.fallback.fading;
		return planes[plane];
	}

	HdPointLights model(int plane, float[] raw, int count, float[] transform, int radius, float centreY) {
		if (plane < 0 || plane >= selection.length) return HdPointLights.select(raw, count, HdPointLights.MAX_LIGHTS);
		forPlane(plane);
		HdLightGrid grid = selection[plane];
		int before = grid.blendedModels, reused = grid.models.reuses;
		HdPointLights result = grid.model(raw, count, transform[12], centreY, transform[14], radius);
		blendedModels += grid.blendedModels - before;
		sharedModels += grid.models.reuses - reused;
		return result;
	}
}
