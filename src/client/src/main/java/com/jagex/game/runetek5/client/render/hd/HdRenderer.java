package com.jagex.game.runetek5.client.render.hd;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import jaggl.OpenGL;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.buffer.ElementsBufferGL;
import com.jagex.game.runetek5.cache.node.GlGroundLayer;
import com.jagex.game.runetek5.cache.node.GlMemoryPool;
import com.jagex.game.runetek5.js5.Js5MasterIndex;
import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.client.scene.SceneAccess;
import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.client.render.hd.HdProgram.HdShaderException;
import com.jagex.game.runetek5.QuickChatPhrase;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.graphics.Toolkit;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;

/**
 * The render-thread owner of 117 HD GL resources.
 *
 * <p>Settings are requested from the plugin thread and applied here at a safe
 * frame boundary, while the GL context is current. Unsupported contexts,
 * missing resources and compile failures all leave the stock renderer in
 * charge and are reported once through the status string.</p>
 */
final class HdRenderer {

	private static final int CURRENT_PROGRAM = 0x8B8D;

	private static final int ACTIVE_TEXTURE = 0x84E0;

	private static final int TEXTURE_BINDING_2D = 0x8069;

	private static final int TEXTURE_2D = 0x0DE1;

	private GlToolkit toolkit;

	private HdCapabilities capabilities = HdCapabilities.NONE;

	private boolean capabilitiesProbed;

	private HdPlan activePlan = HdPlan.NONE;

	private HdLightAtlas lightAtlas;
	private final HdSceneLights sceneLights = new HdSceneLights();
	private HdSettings activeSettings = HdSettings.DISABLED;

	private HdEnvironment activeEnvironment = HdEnvironment.DEFAULT;

	private HdProgram terrainProgram;
	private HdPostProcess post;
	private HdGroundTextures ground;

	private HdProgram modelProgram;

	private HdProgram waterProgram;
	private HdSky sky;
	private HdRain rain;
	private final HdSnow snow = new HdSnow();
	private final HdFootprints footprints = new HdFootprints();
	private HdRainShelter shelter = new HdRainShelter();
	private HdLightning lightning = HdLightning.NONE;
	private HdWaterSpecular waterSpecular = HdWaterSpecular.NONE;
	private HdSeasonTheme season = HdSeasonTheme.NONE;

	private HdShadowPass shadowPass;
	private final HdShadowSelection selection = new HdShadowSelection();

	private HdShadowMap.ShadowView shadowView;

	private boolean shadowReady;

	private List<HdShadowCaster> activeCasters = new ArrayList<>();

	private List<HdShadowCaster> pendingCasters = new ArrayList<>();

	private float[] modelTransform;
	private HdPointLights cachedModelLights;
	private int modelLightReuses;

	private HdSettings lastAttempted;

	private String status = "off";

	private final float[] lightSnapshot = new float[HdPointLights.MAX_LIGHTS * HdPointLights.SCENE_LIGHT_FLOATS];

	private int terrainDraws;
	private int variedDraws, pathDraws, scaledDraws, overlayDraws, roleDraws, nativeEffects;
	private int nativeEffectId, nativeEffectType;

	private int normalMappedDraws;

	private int waterDraws;
	private int flatWaterDraws;
	private int lastWaterId, lastWaterEffect, lastWaterCoords;

	private int modelDraws;

	private int modelShadedDraws;

	private int litDraws;

	private int lastLightCount;

	private int shadowPasses;
	private int lightningFrames;

	private int shadowCastersLast;

	private int shadowSkipped;
	private int shadowStale, shadowBudgetDrops, shadowMerged;
	private int staleTerrain, stalePositions, solidCasters;
	private boolean inScene;
	private boolean entityModels;
	boolean sceneryModels;
	private HdShadowStreams streams = new HdShadowStreams();
	private HdShadowStreams spareStreams = new HdShadowStreams();
	private final HdAnimatedReflections animation = new HdAnimatedReflections();
	private int streamedCasters;
	private final HdStaticScene staticScene = new HdStaticScene();
	private boolean underwaterPass, mirrorFailed, wasReflecting;
	private int earlyShadows, underwaterTransitions, linkedTiles;
	private HdWaterScene waterScene;
	private final HdWaterWakes wakes = new HdWaterWakes();
	private int sceneX, sceneY, sceneWidth, sceneHeight;
	private int offscreenDraws;
	private int modelRadius, modelMinY, modelMaxY, outsideShadow;

	void apply(Toolkit candidate, HdSettings requested) {
		inScene = false;
		entityModels = false;
		if (requested == null) {
			requested = HdSettings.DISABLED;
		}
		if (!(candidate instanceof GlToolkit)) {
			if (this.toolkit != null || this.terrainProgram != null || this.modelProgram != null || this.waterProgram != null || sky != null || rain != null) {
				releaseProgram();
				this.toolkit = null;
				this.capabilities = HdCapabilities.NONE;
				this.capabilitiesProbed = false;
				this.activePlan = HdPlan.NONE;
				this.lastAttempted = null;
				this.shadowPass = null;
				this.shadowReady = false;
				this.activeCasters.clear();
				this.pendingCasters.clear();
			}
			this.activeSettings = HdSettings.DISABLED;
			this.activeEnvironment = HdEnvironment.DEFAULT;
			this.status = requested.isEnabled() ? "off (software renderer)" : "off";
			return;
		}
		GlToolkit gl = (GlToolkit) candidate;
		if (gl != this.toolkit) {
			rain = null;
			shelter = new HdRainShelter();
			snow.clear();
			footprints.clear();
			sky = null;
			lightAtlas = null;
			// A replacement context owns fresh GL objects; the old handles died with it.
			waterScene = null;
			post = null;
			ground = null;
			this.terrainProgram = null;
			this.modelProgram = null;
			this.waterProgram = null;
			this.shadowPass = null;
			this.shadowView = null;
			this.shadowReady = false;
			this.activeCasters.clear();
			this.pendingCasters.clear();
			this.modelTransform = null;
			resetStats();
			this.toolkit = gl;
			this.capabilities = HdCapabilities.NONE;
			this.capabilitiesProbed = false;
			this.lastAttempted = null;
		}
		// Native 592 supplies the per-region/per-plane environment every frame.
		HdEnvironment previous = this.activeEnvironment;
		this.activeEnvironment = requested.isEnabled() ? readEnvironment(gl) : HdEnvironment.DEFAULT;
		boolean continuous = previous.getRegionX() == activeEnvironment.getRegionX()
				&& previous.getRegionY() == activeEnvironment.getRegionY()
				&& previous.getPlane() == activeEnvironment.getPlane();
		if (!continuous) pendingCasters.clear();
		if (!continuous || activePlan.isLights() && !requested.usePointLights()) sceneLights.reset();
		animation.advance(continuous && activePlan.isWater());
		if (!continuous || !requested.isWater()) wakes.clear();
		// The last pose remains live past shadow replay until water is drawn.
		HdShadowStreams previousStreams = streams;
		streams = spareStreams;
		spareStreams = previousStreams;
		streams.afterReplay();
		// Retain the previous frame's casters for this frame's single shadow pass.
		List<HdShadowCaster> reusable = this.activeCasters;
		this.activeCasters = this.pendingCasters;
		this.pendingCasters = reusable;
		this.pendingCasters.clear();
		this.shadowReady = false;
		if (requested.equals(this.lastAttempted)) {
			if (activePlan.isAnyEnabled()) applySkyLighting(gl, requested);
			return;
		}
		this.lastAttempted = requested;
		this.activeSettings = requested;
		if (!requested.isEnabled()) {
			// Plugin off is the stock path: no GL probing and no GL calls.
			releaseProgram();
			this.activePlan = HdPlan.NONE;
			this.status = "off";
			return;
		}
		if (!this.capabilitiesProbed) {
			this.capabilities = probe(gl);
			this.capabilitiesProbed = true;
		}
		if (!this.capabilities.supportsGpuShaders()) {
			releaseProgram();
			this.activePlan = HdPlan.NONE;
			this.status = "unavailable: GLSL shader objects are not supported";
			return;
		}
		HdPlan plan = HdPlan.plan(requested, this.capabilities);
		if (!plan.isAnyEnabled()) {
			releaseProgram();
			this.activePlan = HdPlan.NONE;
			this.status = "unavailable: no requested feature is supported";
			return;
		}
		if (plan.isTerrain() && this.terrainProgram == null) {
			try {
				String vertex = HdShaderSource.load(HdShaderSource.TERRAIN_VERTEX);
				if (capabilities.getMajorVersion() < 3) vertex = "#define NATIVE_GROUND\n" + vertex;
				String fragment = HdShaderSource.load(HdShaderSource.TERRAIN_FRAGMENT);
				this.terrainProgram = HdProgram.compile(vertex, fragment);
				resetStats();
			} catch (IOException error) {
				fail(error);
				return;
			} catch (HdShaderException error) {
				fail(error);
				return;
			} catch (RuntimeException error) {
				fail(error);
				return;
			}
		}
		if (plan.isModels() && this.modelProgram == null) {
			try {
				String vertex = HdShaderSource.load(HdShaderSource.MODEL_VERTEX);
				String fragment = HdShaderSource.load(HdShaderSource.MODEL_FRAGMENT);
				this.modelProgram = HdProgram.compile(vertex, fragment);
			} catch (IOException error) {
				fail(error);
				return;
			} catch (HdShaderException error) {
				fail(error);
				return;
			} catch (RuntimeException error) {
				fail(error);
				return;
			}
		}
		if (plan.isWater() && this.waterProgram == null) {
			try {
				this.waterProgram = HdProgram.compile(HdShaderSource.load(HdShaderSource.WATER_VERTEX),
						HdShaderSource.load(HdShaderSource.WATER_FRAGMENT));
			} catch (IOException | HdShaderException | RuntimeException | LinkageError error) {
				plan = plan.withoutWater();
				System.err.println("[117hd] water unavailable: " + error);
			}
		}
		if (plan.isShadows() && this.shadowPass == null) {
			try {
				this.shadowPass = HdShadowPass.create();
			} catch (IOException error) {
				this.shadowPass = null;
				plan = plan.withoutShadows();
				System.err.println("[117hd] shadow pass unavailable: " + error);
			} catch (HdShaderException error) {
				this.shadowPass = null;
				plan = plan.withoutShadows();
				System.err.println("[117hd] shadow pass unavailable: " + error);
			} catch (RuntimeException error) {
				this.shadowPass = null;
				plan = plan.withoutShadows();
				System.err.println("[117hd] shadow pass unavailable: " + error);
			}
		}
		if (!plan.isWater() && waterScene != null) {
			waterScene.destroy();
			waterScene = null;
		}
		if (!plan.isRain()) {
			releaseRain();
		} else if (rain == null) {
			try {
				rain = new HdRain(shelter);
			} catch (IOException | HdShaderException | RuntimeException | LinkageError error) {
				plan = plan.withoutRain();
				System.err.println("[117hd] rain unavailable: " + error);
			}
		}
		if (!plan.isSky()) {
			releaseSky();
		} else if (sky == null) {
			try {
				sky = new HdSky();
			} catch (IOException | HdShaderException | RuntimeException | LinkageError error) {
				plan = plan.withoutSky();
				System.err.println("[117hd] atmospheric sky unavailable: " + error);
			}
		}
		if (!plan.postProcessing()) {
			releasePost();
		} else if (post == null) {
			try {
				post = new HdPostProcess();
			} catch (IOException | HdShaderException | RuntimeException | LinkageError error) {
				System.err.println("117 HD post unavailable: " + error);
				plan = plan.withoutPost();
			}
		}
		if (!plan.isTerrain() || !requested.groundTextures || capabilities.getMajorVersion() < 3) {
			releaseGround();
		} else if (ground == null) {
			try {
				ground = new HdGroundTextures();
			} catch (IOException | RuntimeException | LinkageError error) {
				System.err.println("117 HD using native ground: " + error);
			}
		}
		if (!plan.isShadows()) {
			this.shadowView = null;
			this.shadowReady = false;
		}
		this.activePlan = plan;
		applySkyLighting(gl, requested);
		this.status = plan.isAnyEnabled() ? "active (" + plan.describe() + ")" : "unavailable: requested effects";
	}

	// The scene can enter an interior without changing plugin settings.
	private void applySkyLighting(GlToolkit gl, HdSettings settings) {
		HdSkyLighting light = sky == null ? null : HdSkyLighting.select(settings.sky,
				activeEnvironment.getKind(), GlMemoryPool.aClass242_1 != null);
		HdSeasonTheme selected = activePlan.isSeason()
				? HdSeasonTheme.select(settings, activeEnvironment.getKind(), Class4_Sub1_Sub11.aLong107)
				: HdSeasonTheme.NONE;
		this.season = selected;
		// Ground cover still follows the season under Sunset and Moonlight; only
		// the seasonal lighting and fog palette yields to those sky presets.
		activeEnvironment = activeEnvironment.withLighting(light)
				.withSeason(light == null ? selected : HdSeasonTheme.NONE);
		int fog = light != null ? light.fog(settings.fogColor)
				: settings.fogColor != HdSettings.NATIVE_FOG ? settings.fogColor : selected.fogColor();
		gl.setHdFogColor(fog);
	}

	private void releaseRain() {
		if (rain != null) rain.destroy();
		rain = null;
	}

	private void releaseSky() {
		if (sky != null) sky.destroy();
		sky = null;
	}

	private void releasePost() {
		if (post != null) post.destroy();
		post = null;
	}

	private void releaseGround() {
		if (ground != null) ground.destroy();
		ground = null;
	}

	boolean hasPost() {
		return post != null && activePlan.postProcessing();
	}

	void finishScene(int x, int y, int width, int height) {
		inScene = false;
		if (rain != null && rain.falling()) {
			try {
				toolkit.copySceneProjection(rain.projection);
				rain.draw(x, y, width, height);
			} catch (RuntimeException | LinkageError error) {
				releaseRain();
				activePlan = activePlan.withoutRain();
				status = activePlan.isAnyEnabled() ? "active (" + activePlan.describe() + ")" : "unavailable: rain";
				System.err.println("[117hd] rain disabled: " + error);
			}
		}
		if (post == null || !activePlan.postProcessing()) return;
		try {
			if (post.needsDepth(activeSettings)) toolkit.copySceneProjection(post.projection);
			post.render(x, y, width, height, activeSettings, QuickChatPhrase.anInt7074);
		} catch (RuntimeException | LinkageError error) {
			releasePost();
			activePlan = activePlan.withoutPost();
			status = activePlan.isAnyEnabled() ? "active (" + activePlan.describe() + ")" : "unavailable: post";
			System.err.println("117 HD post disabled: " + error);
		}
	}

	boolean isActive() {
		return this.activePlan != null && this.activePlan.isAnyEnabled();
	}

	boolean shadowsActive() {
		return activePlan.isShadows();
	}

	boolean terrainBatchingActive() {
		return activePlan.isTerrain() || activePlan.isWater();
	}

	String status() {
		return this.status;
	}

	String drawSummary() {
		return "terrainDraws=" + this.terrainDraws + " varied=" + variedDraws + " paths=" + pathDraws
			+ " scaled=" + scaledDraws + " roleLayers=" + roleDraws + " overlayLayers=" + overlayDraws + " nativeEffects=" + nativeEffects + " lastNative=" + nativeEffectId + "/" + nativeEffectType + " normalMapped=" + this.normalMappedDraws
			+ " earlyShadows=" + earlyShadows + " linkedTiles=" + linkedTiles
			+ " underwaterTransitions=" + underwaterTransitions
			+ " mirrorCulled=" + (waterScene == null || waterScene.mirror == null ? 0 : waterScene.mirror.culled)
			+ " animatedMirrors=" + (waterScene == null || waterScene.mirror == null ? 0 : waterScene.mirror.animated)
			+ " entityMirrors=" + (waterScene == null || waterScene.mirror == null ? 0 : waterScene.mirror.entities)
			+ " secondMirrors=" + (waterScene == null || waterScene.mirror == null ? 0 : waterScene.mirror.secondPasses)
			+ " mirrorDraws=" + (waterScene == null || waterScene.mirror == null ? 0 : waterScene.mirror.draws)
			+ " mirrorTerrainTriangles=" + (waterScene == null || waterScene.mirror == null ? 0 : waterScene.mirror.terrainTriangles)
			+ " hiddenMirrors=" + (waterScene == null || waterScene.mirror == null ? 0 : waterScene.mirror.hiddenDraws)
			+ " waterCaptures=" + (waterScene == null ? 0 : waterScene.captures)
			+ " waterDraws=" + this.waterDraws + " flatWater=" + flatWaterDraws
			+ " waterId/effect/coords=" + lastWaterId + "/" + lastWaterEffect + "/" + lastWaterCoords
			+ " modelDraws=" + this.modelDraws + " modelShaded=" + this.modelShadedDraws
			+ " measuredWalls=" + sceneLights.measuredWalls + " clearedWalls=" + sceneLights.clearedWalls
			+ " sharedModels=" + sceneLights.sharedModels + " blendedModels=" + sceneLights.blendedModels + " modelLightReuses=" + modelLightReuses
			+ " instanceZones=" + sceneLights.instanceZones + " nativeOverlaps=" + sceneLights.overlaps
			+ " crowdedZones=" + sceneLights.crowdedZones + " lightZones=" + sceneLights.zones + " blockedLights=" + sceneLights.blocked
			+ " atlasReuses=" + (lightAtlas == null ? 0 : lightAtlas.reused) + " lightUploads=" + (lightAtlas == null ? 0 : lightAtlas.uploads)
			+ " crowdedLights=" + sceneLights.crowded + " objectLights=" + sceneLights.objects + " effectLights=" + sceneLights.effects + " fadingLights=" + sceneLights.fading
			+ " litDraws=" + this.litDraws + " lights=" + this.lastLightCount
			+ " shadowPasses=" + this.shadowPasses + " shadowCasters=" + this.shadowCastersLast
			+ " shadowBudget=" + this.activeSettings.quality.casterBudget
			+ " shadowSkipped=" + this.shadowSkipped
			+ " stale=" + shadowStale + " budgetDrops=" + shadowBudgetDrops + " merged=" + shadowMerged
			+ " staleTerrain=" + staleTerrain + " stalePositions=" + stalePositions + " solids=" + solidCasters
			+ " offscreenDraws=" + offscreenDraws + " streamed=" + streamedCasters
			+ " outsideShadow=" + outsideShadow
			+ (rain == null ? "" : " rainFrames=" + rain.frames + " shelteredTiles=" + shelter.tiles + " shelterUploads=" + shelter.uploads)
			+ (sky == null ? "" : " skyFrames=" + sky.frames)
			+ " lightningFrames=" + lightningFrames
			+ " uniformWrites=" + (writes(terrainProgram) + writes(modelProgram) + writes(waterProgram))
			+ " uniformReuses=" + (reuses(terrainProgram) + reuses(modelProgram) + reuses(waterProgram))
			+ (ground == null ? "" : " groundDraws=" + ground.draws())
			+ (post == null ? "" : " " + post.summary());
	}

	private static long writes(HdProgram program) { return program == null ? 0 : program.uniformWrites(); }
	private static long reuses(HdProgram program) { return program == null ? 0 : program.uniformReuses(); }

	String shadowSummary() {
		return this.shadowView == null ? "off" : this.shadowView.describe()
				+ " passes=" + this.shadowPasses + " casters=" + this.shadowCastersLast
				+ " skipped=" + this.shadowSkipped;
	}

	void setModelTransform(float[] matrix, int radius, int minY, int maxY) {
		if ((this.activePlan.isModels() || replayActive()) && matrix != null && matrix.length >= 16) {
			cachedModelLights = null;
			modelRadius = radius;
			modelMinY = minY;
			modelMaxY = maxY;
			float[] copy = new float[16];
			System.arraycopy(matrix, 0, copy, 0, 16);
			this.modelTransform = copy;
		}
	}

	void clearModelTransform() {
		streams.endModel();
		this.modelTransform = null;
	}

	void retainPositions(GlToolkit gl, ElementsBufferGL buffer, byte[] bytes, int size, int stride) {
		if (inScene && gl == toolkit && !gl.aBoolean192 && modelTransform != null
				&& replayActive()) {
			streams.capture(gl, buffer, bytes, size, stride, true);
		}
	}

	void waterImpact(int plane, double x, double y, double z, double endX, double endY, double endZ) {
		if (inScene && !underwaterPass && activePlan.isWater() && plane == activeEnvironment.getPlane()) {
			wakes.impact(x, y, z, endX, endY, endZ);
		}
	}

	void waterWake(PathingEntity actor) {
		if (!inScene || underwaterPass || actor.aByte82 != activeEnvironment.getPlane()) return;
		if (actor instanceof NPCEntity && footprints.plane >= 0) {
			footprints.observeNpc(actor, activeEnvironment.getRegionX() * 128 + actor.anInt6893,
					activeEnvironment.getRegionY() * 128 + actor.anInt6892, actor.aByte82);
		}
		if (activePlan.isWater()) {
			wakes.observe(actor, actor.anInt6893, actor.anInt6889, actor.anInt6892);
		}
	}

	void entityModels(boolean drawing) { entityModels = drawing; }

	boolean entityReflectionsActive() {
		// Terrain is submitted before actors. No visible planar water means no additional copies.
		return entityModels && mirrorActive();
	}

	boolean replayActive() {
		return mirrorActive() || inScene && !underwaterPass && activePlan.isShadows()
				&& (!entityModels || activePlan.isModels());
	}

	private boolean mirrorActive() {
		return inScene && !underwaterPass && activePlan.isWater()
				&& waterScene != null && waterScene.mirror != null && waterScene.mirror.ready;
	}

	void retainEntityIndices(GlToolkit gl, ArrayBufferGL buffer, byte[] bytes, int size) {
		if (replayActive() && gl == toolkit && modelTransform != null)
			streams.captureIndices(gl, buffer, bytes, size);
	}

	void recordEntityReflection(GlToolkit gl, Class177 vertices, Class177 colours, ArrayBufferGL indices, int count) {
		if (entityReflectionsActive() && gl == toolkit && modelTransform != null && !gl.aBoolean192)
			animation.addEntity(streams, vertices, colours, indices, count, modelTransform, modelRadius, modelMinY, modelMaxY);
	}

	private HdPointLights readPointLights(GlToolkit gl) {
		try {
			if (cachedModelLights != null) {
				modelLightReuses++;
				return cachedModelLights;
			}
			int available = gl.snapshotHdPointLights(this.lightSnapshot);
			float centreY = modelTransform[13] + modelTransform[5] * (modelMinY + modelMaxY) * .5F;
			return cachedModelLights = sceneLights.model(activeEnvironment.getPlane(), lightSnapshot, available,
					modelTransform, modelRadius, centreY);
		} catch (RuntimeException error) {
			return HdPointLights.NONE;
		}
	}

	private HdPointLights groundLights(int plane) {
		return activePlan.isLights() && !underwaterPass ? sceneLights.forPlane(plane) : HdPointLights.NONE;
	}

	void drawMirrorLayer(HdProgram program, int plane, Runnable geometry) {
		if (activePlan.isLights()) {
			sceneLights.forPlane(plane);
			HdLightGrid grid = sceneLights.grid(plane);
			if (grid != null && grid.populated > 0) {
				drawLitLayer(program, plane, geometry);
				return;
			}
		}
		geometry.run();
	}

	void prepareMirrorLighting(HdMirrorLighting lighting, HdProgram mirror) {
		mirror.setClouds(sky == null ? null : sky.clouds);
		mirror.setLightning(lightning);
		mirror.setSeasonGround(0F, 0F);
		lighting.season = season;
		lighting.footprints = footprints;
		// The mirror pass saves and restores all texture bindings with glPushAttrib.
		lighting.rainIntensity = rain == null ? 0 : rain.intensity;
		lighting.freshSnow = snow.visible;
		lighting.sceneryDepth = activePlan.isModels() ? HdSnow.sceneryDepth(season, snow.visible) : 0;
		if (lighting.rainIntensity > 0 || snow.visible > 0 || season == HdSeasonTheme.WINTER) shelter.bind(mirror);
		boolean shadows = activePlan.isShadows() && shadowReady && shadowPass != null && shadowView != null;
		lighting.begin(shadows ? shadowView : null, shadows ? shadowPass.getTexture() : 0);
	}

	private void drawLitLayer(HdProgram program, int plane, Runnable geometry) {
		HdLightGrid grid = sceneLights.grid(plane);
		if (grid == null || underwaterPass || !activePlan.isLights() || capabilities.getMajorVersion() < 3) {
			geometry.run();
			return;
		}
		if (lightAtlas == null) lightAtlas = new HdLightAtlas();
		lightAtlas.draw(program, grid, plane, activeSettings.pointLightStrength, geometry);
	}

	private void applyPointLights(HdProgram program, HdPointLights lights) {
		program.setPointLights(lights, activeSettings.pointLightStrength);
		int count = lights.getCount();
		if (count > this.lastLightCount) {
			this.lastLightCount = count;
		}
		if (count > 0) {
			this.litDraws++;
		}
	}

	String environmentSummary() {
		return this.activeEnvironment.describe();
	}

	/** Opt-in fixed terrain/model/light fixture into an offscreen target. */
	HdFixture.Result renderFixture() {
		if (this.terrainProgram == null || this.modelProgram == null || this.activePlan == null
				|| !this.activePlan.isTerrain() || !this.activePlan.isModels()) {
			return null;
		}
		return HdFixtureRenderer.render(this.terrainProgram, this.modelProgram,
				this.activePlan.isShadows() ? this.shadowPass : null);
	}

	private static HdEnvironment readEnvironment(GlToolkit gl) {
		int regionX = SceneAccess.baseX();
		int regionY = SceneAccess.baseY();
		PlayerEntity player = SceneEntities.localPlayer();
		int plane = player == null ? 0 : player.aByte82;
		return HdEnvironment.select(regionX, regionY, plane, gl.aBoolean192, gl.sunBrightness,
			gl.sunDirection);
	}

	private float[] sunDirection() {
		return new float[] {this.activeEnvironment.getSunX(), this.activeEnvironment.getSunY(),
				this.activeEnvironment.getSunZ()};
	}

	void beginScene(GlToolkit gl, int left, int top, int width, int height) {
		if (gl != toolkit) return;
		inScene = true;
		underwaterPass = false;
		staticScene.clear();
		sceneX = left;
		sceneY = top;
		sceneWidth = width;
		sceneHeight = height;
		wasReflecting = mirrorActive();
		lightning = activePlan.isLightning()
				? HdLightning.select(activeSettings, activeEnvironment, Class4_Sub1_Sub11.aLong107)
				: HdLightning.NONE;
		if (lightning.flash > 0F) lightningFrames++;
		waterSpecular = activePlan.isWaterSpecular()
				? HdWaterSpecular.select(activeSettings, activeEnvironment,
						GlMemoryPool.aClass242_1 != null, sky != null)
				: HdWaterSpecular.NONE;
		if (activePlan.isWater()) wakes.begin(Class4_Sub1_Sub11.aLong107);
		long weatherTime = Class4_Sub1_Sub11.aLong107;
		snow.begin(weatherTime, activeEnvironment.getKind(), activeSettings.snowfall, activeSettings.rain);
		boolean snowy = snow.visible > 0 || season == HdSeasonTheme.WINTER;
		if (snowy || rain != null) shelter.update(activeEnvironment);
		PlayerEntity walker = snowy && activePlan.isTerrain() && GameState.current() == 30 ? SceneEntities.localPlayer() : null;
		if (walker != null) {
			footprints.move(weatherTime, activeEnvironment.getRegionX() * 128 + walker.anInt6893,
					activeEnvironment.getRegionY() * 128 + walker.anInt6892, walker.aByte82, activeSettings.snowfall);
		} else {
			footprints.clear();
		}
		if (rain != null) {
			rain.begin(activeEnvironment, activeSettings.rain, activeSettings.snowfall, weatherTime, gl.aClass31_Sub1_4.method5161());
		}
		if (sky != null) {
			sky.begin(activeSettings, activeEnvironment, GlMemoryPool.aClass242_1 != null,
					gl.resolveFogColor(Js5MasterIndex.anInt6110), Class4_Sub1_Sub11.aLong107, lightning);
			sky.draw(activeSettings, activeEnvironment, gl.aClass31_Sub1_4.method5161(),
					gl.anInt2309, gl.anInt2294, left, top, width, height);
		}
		if (waterScene != null) waterScene.begin();
		if (post != null) {
			post.sunlight.reset();
			post.mist.reset();
			if (activeSettings.groundMist > 0) {
				post.mist.prepare(gl.aClass31_Sub1_4.method5161(), activeEnvironment, activeSettings.groundMist);
			}
		}
		if (activePlan != null && activePlan.isLights()) {
			PlayerEntity player = SceneEntities.localPlayer();
			if (player != null && GameState.current() == 30) {
				sceneLights.begin(player.anInt6893, player.anInt6889, player.anInt6892, Class4_Sub1_Sub11.aLong107);
			} else {
				// Login panoramas can have a placeholder player on a distant tile.
				float[] eye = HdShadowMap.cameraPosition(gl.aClass31_Sub1_4.method5161());
				sceneLights.begin((int) eye[0], (int) eye[1], (int) eye[2], Class4_Sub1_Sub11.aLong107);
			}
		}
		if (this.activePlan == null || !this.activePlan.isShadows() || this.shadowPass == null) {
			return;
		}
		if (this.shadowReady) {
			return;
		}
		try {
			// The toolkit camera is already installed. Its GL axis flip changes
			// orientation only, leaving the inverse camera origin unchanged.
			float[] cameraView = gl.aClass31_Sub1_4.method5161();
			this.shadowView = HdShadowMap.forScene(sunDirection(), cameraView,
					activeEnvironment.getRegionX(), activeEnvironment.getRegionY());
			// Cull against this frame's actual light box before spending its draw budget.
			int submitted = activeCasters.size();
			PlayerEntity player = SceneEntities.localPlayer();
			float x = player == null || GameState.current() != 30 ? shadowView.getCentreX() : player.anInt6893;
			float z = player == null || GameState.current() != 30 ? shadowView.getCentreZ() : player.anInt6892;
			selection.select(activeCasters, shadowView, activeSettings.quality.casterBudget, x, z);
			int recorded = submitted - selection.outside;
			outsideShadow += selection.outside;
			staleTerrain += selection.staleTerrain;
			stalePositions += selection.stalePositions;
			shadowBudgetDrops += selection.dropped;
			this.shadowCastersLast = this.shadowPass.render(this.activeCasters, this.shadowView, gl);
			for (HdShadowCaster caster : activeCasters) {
				if (caster.offscreen && caster.isCurrent()) offscreenDraws++;
				if (caster.tileCulled && caster.isCurrent()) earlyShadows++;
			}
			this.shadowPasses++;
			if (post != null && shadowCastersLast > 0 && HdVolumetricSunlight.enabled(activeSettings, activeEnvironment.getKind())) {
				post.sunlight.prepare(cameraView, shadowView, shadowPass.getTexture(), activeEnvironment, activeSettings);
				post.sunlight.clouds = sky == null ? null : sky.clouds;
			}
			this.shadowSkipped += recorded - shadowCastersLast;
			shadowStale = shadowSkipped - shadowBudgetDrops;
		} catch (RuntimeException error) {
			System.err.println("[117hd] shadow pass failed: " + error);
			this.activePlan = this.activePlan.withoutShadows();
			this.status = "active (" + this.activePlan.describe() + ")";
			this.shadowView = null;
		} finally {
			// The first scene draw installs its own layout.
			streams.afterReplay();
			gl.method1934(null, null, null, null);
		}
		this.shadowReady = true;
	}

	void selectTiles(boolean underwater, byte[][][] masks, int roofPlane, byte hidden,
			int first, int limit, int minX, int maxX, int minZ, int maxZ) {
		if (!inScene) return;
		staticScene.clear();
		if (underwaterPass != underwater) {
			underwaterPass = underwater;
			if (waterScene != null) waterScene.begin();
			if (!underwater) underwaterTransitions++;
		}
		// The native underwater mesh must finish before resolving scene colour.
		if (underwater) return;
		if (activePlan.isLights()) {
			sceneLights.collect(com.jagex.game.runetek5.scene.render.Class70.aClass164ArrayArrayArray5,
					masks, roofPlane, hidden, first, limit);
		}
		PlayerEntity player = SceneEntities.localPlayer();
		if (!activePlan.isWater() && !activePlan.isShadows()) return;
		int x = player == null ? (minX + maxX) / 2 : player.anInt6893 >> 7;
		int z = player == null ? (minZ + maxZ) / 2 : player.anInt6892 >> 7;
		staticScene.select(activePlan.isShadows(), activePlan.isWater() && !mirrorFailed, wasReflecting,
				() -> staticScene.collect(com.jagex.game.runetek5.scene.render.Class70.aClass164ArrayArrayArray5,
						x, z, masks, roofPlane, hidden, first, limit, minX, maxX, minZ, maxZ));
		linkedTiles += staticScene.links;
		if (activePlan.isShadows() && shadowView != null) {
			for (HdShadowCaster object : staticScene.objects) {
				if ((object.tileCulled || object.nativeOnly || !activePlan.isModels()) && !object.outside(shadowView))
					pendingCasters.add(object);
			}
		}
	}

	void offscreenModel(GlToolkit gl, Class177 vertices, ArrayBufferGL indices, float[] matrix,
			int radius, int minY, int maxY, int[] ranges, short[] materials) {
		if (!inScene || underwaterPass || gl != toolkit || gl.aBoolean192 || !shadowReady || shadowView == null
				|| !activePlan.isModels() || !activePlan.isShadows()) return;
		float[] transform = null;
		HdShadowCaster last = null;
		for (int i = 1; i < ranges.length; i++) {
			int start = ranges[i - 1], end = ranges[i];
			if (start < 0 || end <= start || end > materials.length) continue;
			int material = materials[start] & 0xffff;
			if (material != 65535 && !HdMaterialMap.isShadeableModel(material, true, false)) continue;
			if (transform == null) transform = matrix.clone();
			int count = (end - start) * 3;
			if (last != null && last.append(vertices, indices, start * 3, count, transform)) continue;
			last = new HdShadowCaster(vertices, indices, start * 3, count, transform, radius, minY, maxY);
			if (last.outside(shadowView)) return;
			last.offscreen = true;
			pendingCasters.add(last);
		}
	}

	private void recordCaster(Class177 vertices, ArrayBufferGL indices, int index, int count, float[] worldMatrix) {
		if (!inScene || this.activePlan == null || !this.activePlan.isShadows() || vertices == null
				|| vertices.anInterface11_7 == null || indices == null || count <= 0) {
			return;
		}
		if (worldMatrix != null) {
			Class177 retained = streams.retained(vertices);
			if (retained != vertices) streamedCasters++;
			vertices = retained;
		}
		if (!pendingCasters.isEmpty() && pendingCasters.get(pendingCasters.size() - 1)
				.append(vertices, indices, index, count, worldMatrix)) {
			shadowMerged++;
			return;
		}
		this.pendingCasters.add(new HdShadowCaster(vertices, indices, index, count, worldMatrix,
				modelRadius, modelMinY, modelMaxY));
	}

	boolean drawTerrain(GlGroundLayer layer, GlToolkit gl, int index, int count, ArrayBufferGL buffer,
			Class177 colors, Class177 normals, Class177 texCoords, Class177 vertices, Class177 roleCoords) {
		if (underwaterPass || layer == null || gl == null || gl != this.toolkit || buffer == null || gl.aBoolean192
				|| (!this.activePlan.isTerrain() && !this.activePlan.isWater())) {
			return false;
		}
		int materialId = layer.anInt1647;
		boolean plain = materialId < 0 && layer.anInt1640 == 0 && layer.waterDepth == 0
				&& (season == HdSeasonTheme.WINTER || snow.visible > 0);
		MaterialType metrics = materialId < 0 || gl.materialProvider == null ? null : gl.materialProvider.getMetrics(materialId);
		if (!plain && metrics == null) return false;
		int effect = plain ? 0 : metrics.aByte89;
		if (this.activePlan.isWater() && this.waterProgram != null && texCoords != null
				&& HdWater.eligible(materialId, effect, gl.aBoolean192, texCoords.aByte56)) {
			try {
				// FrameRenderer has already sampled the frame clock for this draw.
				boolean flat = HdWater.flat(materialId, effect, texCoords.aByte56);
				HdWaterScene snapshot = null;
				if (inScene && capabilities.getMajorVersion() >= 3
						&& capabilities.isFramebufferObject() && capabilities.isDepthTexture()) {
					if (waterScene == null) waterScene = new HdWaterScene();
					if (waterScene.capture(sceneX, sceneY, sceneWidth, sceneHeight)) {
						snapshot = waterScene;
						if (!mirrorFailed && layer.hdWaterLevels != null && layer.hdWaterLevels.first != HdWaterLevels.NONE
								&& (snapshot.mirror == null || snapshot.mirror.needs(layer.hdWaterLevels))) {
							try {
								if (snapshot.mirror == null) snapshot.mirror = new HdWaterMirror();
								snapshot.mirror.render(layer.hdWaterLevels, gl, staticScene, animation,
										this, activeSettings, activeEnvironment, ground);
							} catch (IOException | HdShaderException | RuntimeException | LinkageError error) {
								mirrorFailed = true;
								System.err.println("[117hd] planar reflections unavailable: " + error);
							} finally {
								gl.method1934(colors, normals, texCoords, vertices);
							}
						}
					}
				}
				boolean captured = snapshot != null;
				HdWater.draw(this.waterProgram, this.activeSettings, this.activeEnvironment,
						Class4_Sub1_Sub11.aLong107, this.capabilities.isCubeMap() && (effect == 8 || effect == 9), flat, materialId, snapshot, groundLights(layer.hdPlane()),
						() -> {
							wakes.water(layer.hdWaterLevels);
							waterProgram.setWakes(wakes);
							waterProgram.setRain(rain);
							if (HdCaustics.strength(activeSettings, activeEnvironment, flat, captured) > 0) {
								boolean shadowed = activePlan.isShadows() && shadowReady && shadowPass != null && shadowView != null;
								waterProgram.setShadow(shadowed ? shadowView : null);
								if (shadowed) {
									int unit = GL11.glGetInteger(ACTIVE_TEXTURE);
									GL13.glActiveTexture(GL13.GL_TEXTURE7);
									GL11.glBindTexture(TEXTURE_2D, shadowPass.getTexture());
									GL13.glActiveTexture(unit);
								}
							}
							if (sky != null) sky.apply(waterProgram);
							else {
								waterProgram.setAtmosphere(0, 0, 0);
								waterProgram.setClouds(null);
							}
							waterProgram.setLightning(lightning);
							waterSpecular.apply(waterProgram);
							int previousMap = rain != null && rain.intensity > 0 ? shelter.bind(waterProgram) : -1;
							try {
								drawLitLayer(waterProgram, layer.hdPlane(), () -> gl.method1967(index, count, buffer));
							} finally {
								HdRainShelter.restore(previousMap);
							}
						});
				if (!flat && post != null) post.mist.transparentWater = true;
				this.waterDraws++;
				if (flat) flatWaterDraws++;
				lastWaterId = materialId;
				lastWaterEffect = effect;
				lastWaterCoords = texCoords.aByte56;
				return true;
			} catch (RuntimeException | LinkageError error) {
				this.activePlan = this.activePlan.withoutWater();
				applySkyLighting(gl, activeSettings);
				this.status = this.activePlan.isAnyEnabled()
						? "active (" + this.activePlan.describe() + ")" : "unavailable: water draw";
				System.err.println("[117hd] water draw failed: " + error);
				return false;
			}
		}
		if (!this.activePlan.isTerrain() || this.terrainProgram == null
				|| !plain && !HdMaterialMap.isShadeableTerrain(materialId, layer.anInt1640, layer.waterDepth,
						metrics.aBoolean640, effect, metrics.aByte91, metrics.aByte93)) {
			if (activePlan.isTerrain() && effect != 0) {
				nativeEffects++;
				nativeEffectId = materialId;
				nativeEffectType = effect;
			}
			return false;
		}
		boolean shadowSampling = this.activePlan.isShadows() && this.shadowReady
				&& this.shadowPass != null && this.shadowView != null;
		HdGroundTextures pack = ground;
		HdGroundTextures.Material material = pack == null ? null : HdGroundTextures.material(materialId);
		boolean replaced = false;
		int variants = HdTerrainMaterial.variants(materialId, pack != null);
		boolean dirt = HdTerrainMaterial.isDirt(materialId);
		float normalStrength = HdTerrainMaterial.isGrass(materialId) ? 0f
				: HdTerrainMaterial.normalStrength(materialId);
		float uvScale = HdTerrainMaterial.uvScale(layer.textureScale);
		float texelSize = HdTerrainMaterial.texelSize(!plain && metrics.isSmall, gl.size);
		boolean roleData = roleCoords != null && roleCoords.anInterface11_7 != null
				&& layer.hdOrder >= 0 && layer.hdRoleMask != 0;
		int previousProgram = GL11.glGetInteger(CURRENT_PROGRAM);
		int previousActiveTexture = GL11.glGetInteger(ACTIVE_TEXTURE);
		int previousClientActiveTexture = roleData ? GL11.glGetInteger(GL13.GL_CLIENT_ACTIVE_TEXTURE) : GL13.GL_TEXTURE0;
		boolean roleArrayTouched = false;
		int previousUnit2Binding = 0;
		boolean previousUnit2Enabled = false;
		boolean unit2Touched = false;
		boolean drawn = false;
		try {
			if (previousActiveTexture != GL13.GL_TEXTURE0) {
				OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
			}
			if (roleData) {
				GL13.glClientActiveTexture(GL13.GL_TEXTURE1);
				roleArrayTouched = !GL11.glIsEnabled(GL11.GL_TEXTURE_COORD_ARRAY);
				gl.bindHdRoleCoordinates(roleCoords);
				GL13.glClientActiveTexture(previousClientActiveTexture);
			}
			boolean shadowActive = false;
			if (shadowSampling) {
				OpenGL.glActiveTexture(GL13.GL_TEXTURE2);
				unit2Touched = true;
				previousUnit2Binding = GL11.glGetInteger(TEXTURE_BINDING_2D);
				previousUnit2Enabled = GL11.glIsEnabled(TEXTURE_2D);
				OpenGL.glBindTexture(TEXTURE_2D, this.shadowPass.getTexture());
				if (!previousUnit2Enabled) {
					OpenGL.glEnable(TEXTURE_2D);
				}
				OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
				shadowActive = true;
			}
			if (material != null) {
				pack.bind(material);
				replaced = true;
			} else if (variants != 0) {
				pack.bindChoices(activeEnvironment, layer.hdPlane());
			}
			this.terrainProgram.bind();
			terrainProgram.setRain(rain);
			if (sky != null) sky.apply(terrainProgram);
			else {
				terrainProgram.setAtmosphere(0, 0, 0);
				terrainProgram.setClouds(null);
			}
			terrainProgram.setLightning(lightning);
			this.terrainProgram.setSceneLighting(this.activeSettings, this.activeEnvironment, gl, normals == null);
			boolean path = HdTerrainMaterial.pathOverlay(materialId, material != null);
			this.terrainProgram.setTerrainMaterial(normalStrength, texelSize, normals != null,
					material, variants, path, dirt, uvScale, layer.hdOrder, roleData);
			boolean snowy = terrainProgram.setSeasonGround(season, snow.visible, materialId, material, dirt);
			if (snowy) terrainProgram.setFootprints(footprints, layer.hdPlane());
			this.terrainProgram.setShadow(shadowActive ? this.shadowView : null);
			terrainProgram.setNativeLightPass(layer.hasNativeLights());
			applyPointLights(terrainProgram, groundLights(layer.hdPlane()));
			boolean wet = terrainProgram.setWetGround(materialId, rain == null ? 0 : rain.intensity);
			// The terrain material and light atlas both return to unit zero.
			int previousMap = wet || snowy ? shelter.bind(terrainProgram, GL13.GL_TEXTURE0) : -1;
			try {
				drawLitLayer(terrainProgram, layer.hdPlane(), () -> gl.method1967(index, count, buffer));
			} finally {
				HdRainShelter.restore(previousMap, GL13.GL_TEXTURE0);
			}
			drawn = true;
			this.terrainDraws++;
			if (variants != 0) variedDraws++;
			if (path) pathDraws++;
			if (uvScale != 128.0F) scaledDraws++;
			if (roleData) roleDraws++;
			if (roleData && (layer.hdRoleMask & 2) != 0) overlayDraws++;
			this.recordCaster(vertices, buffer, index, count, null);
			if (replaced || normalStrength > 0.0F) {
				this.normalMappedDraws++;
			}
			return true;
		} catch (RuntimeException error) {
			fail(error);
			return false;
		} catch (LinkageError error) {
			fail(error);
			return false;
		} finally {
			try {
				OpenGL.glUseProgramObjectARB(previousProgram);
				if (replaced || variants != 0) pack.restore();
				if (roleData) {
					GL13.glClientActiveTexture(GL13.GL_TEXTURE1);
					if (roleArrayTouched) {
						OpenGL.glDisableClientState(GL11.GL_TEXTURE_COORD_ARRAY);
					}
					GL13.glClientActiveTexture(previousClientActiveTexture);
				}
				if (unit2Touched) {
					OpenGL.glActiveTexture(GL13.GL_TEXTURE2);
					OpenGL.glBindTexture(TEXTURE_2D, previousUnit2Binding);
					if (previousUnit2Enabled) {
						OpenGL.glEnable(TEXTURE_2D);
					} else {
						OpenGL.glDisable(TEXTURE_2D);
					}
				}
				OpenGL.glActiveTexture(previousActiveTexture);
			} catch (RuntimeException error) {
				if (drawn) {
					fail(error);
				}
			}
		}
	}

	/**
	 * Shade verified opaque models and apply snow to eligible scenery batches.
	 * Return false to leave the draw to the native renderer.
	 */
	boolean drawModel(GlToolkit gl, int materialId, int index, int count, ArrayBufferGL buffer,
			boolean hasNormals, boolean faceAlpha, Class177 colors, Class177 normals,
			Class177 texCoords, Class177 vertices) {
		if (!inScene || underwaterPass || gl == null || gl != this.toolkit || gl.aBoolean192 || this.modelTransform == null
				|| buffer == null || this.activePlan == null) return false;
		float cover = sceneryModels && !entityModels && activePlan.isModels()
				? HdSnow.sceneryDepth(season, snow.visible) : 0;
		if (cover > 0 && !HdSnow.acceptsScenery(gl, materialId, texCoords != null)) cover = 0;
		boolean streamed = false;
		if (!entityModels && replayActive()) {
			HdShadowCaster pose = animation.streamed(streams, vertices, colors, texCoords, materialId,
					mirrorActive(), buffer, index, count, modelTransform, modelRadius, modelMinY, modelMaxY);
			if (pose != null) pose.snowReceiver = cover > 0;
			if (pose != null && activePlan.isShadows()) {
				pendingCasters.add(pose);
				streamedCasters++;
				streamed = true;
			}
		}
		if (!activePlan.isModels() || modelProgram == null) return false;
		boolean shaded = HdMaterialMap.isShadeableModel(materialId, hasNormals, faceAlpha);
		boolean solid = HdMaterialMap.castsUntextured(materialId, hasNormals, faceAlpha);
		if (!shaded && cover <= 0) {
			// Solid untextured geometry still uses the native colour path.
			if (!streamed && activePlan.isShadows() && solid) {
				recordCaster(vertices, buffer, index, count, modelTransform);
				solidCasters++;
			}
			return false;
		}
		float[] worldMatrix = this.modelTransform;
		boolean shadowSampling = hasNormals && this.activePlan.isShadows() && this.shadowReady
				&& this.shadowPass != null && this.shadowView != null;
		int previousProgram = GL11.glGetInteger(CURRENT_PROGRAM);
		int previousActiveTexture = GL11.glGetInteger(ACTIVE_TEXTURE);
		int previousUnit2Binding = 0;
		boolean previousUnit2Enabled = false;
		boolean unit2Touched = false;
		boolean drawn = false;
		try {
			if (previousActiveTexture != GL13.GL_TEXTURE0) {
				OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
			}
			boolean shadowActive = false;
			if (shadowSampling) {
				OpenGL.glActiveTexture(GL13.GL_TEXTURE2);
				unit2Touched = true;
				previousUnit2Binding = GL11.glGetInteger(TEXTURE_BINDING_2D);
				previousUnit2Enabled = GL11.glIsEnabled(TEXTURE_2D);
				OpenGL.glBindTexture(TEXTURE_2D, this.shadowPass.getTexture());
				if (!previousUnit2Enabled) {
					OpenGL.glEnable(TEXTURE_2D);
				}
				OpenGL.glActiveTexture(GL13.GL_TEXTURE0);
				shadowActive = true;
			}
			this.modelProgram.bind();
			modelProgram.setScenerySnow(cover, materialId < 0, !hasNormals);
			modelProgram.setModelTransform(worldMatrix);
			if (hasNormals) {
				modelProgram.setClouds(sky == null ? null : sky.clouds);
				modelProgram.setSceneLighting(activeSettings, activeEnvironment, gl, false);
				modelProgram.setLightning(lightning);
				modelProgram.setShadow(shadowActive ? shadowView : null);
				applyPointLights(modelProgram, activePlan.isLights() ? readPointLights(gl) : HdPointLights.NONE);
			} else {
				// The native vertex colour already includes lighting.
				modelProgram.setSceneBase(activeEnvironment);
			}
			int previousMap = cover > 0 ? shelter.bind(modelProgram, GL13.GL_TEXTURE0) : -1;
			try {
				gl.method1967(index, count, buffer);
			} finally {
				HdRainShelter.restore(previousMap, GL13.GL_TEXTURE0);
			}
			drawn = true;
			this.modelDraws++;
			this.modelShadedDraws++;
			if (!streamed && (shaded || solid)) this.recordCaster(vertices, buffer, index, count, worldMatrix);
			return true;
		} catch (RuntimeException error) {
			fail(error);
			return false;
		} catch (LinkageError error) {
			fail(error);
			return false;
		} finally {
			try {
				OpenGL.glUseProgramObjectARB(previousProgram);
				if (unit2Touched) {
					OpenGL.glActiveTexture(GL13.GL_TEXTURE2);
					OpenGL.glBindTexture(TEXTURE_2D, previousUnit2Binding);
					if (previousUnit2Enabled) {
						OpenGL.glEnable(TEXTURE_2D);
					} else {
						OpenGL.glDisable(TEXTURE_2D);
					}
				}
				if (previousActiveTexture != (unit2Touched ? GL13.GL_TEXTURE2 : GL13.GL_TEXTURE0)) {
					OpenGL.glActiveTexture(previousActiveTexture);
				}
			} catch (RuntimeException error) {
				if (drawn) {
					fail(error);
				}
			}
		}
	}

	private void fail(Throwable error) {
		releaseProgram();
		this.activePlan = HdPlan.NONE;
		this.status = "error: " + error;
	}

	private void releaseProgram() {
		releaseRain();
		snow.clear();
		footprints.clear();
		shelter.destroy();
		lightning = HdLightning.NONE;
		waterSpecular = HdWaterSpecular.NONE;
		season = HdSeasonTheme.NONE;
		if (toolkit != null) toolkit.setHdFogColor(HdSettings.NATIVE_FOG);
		releaseSky();
		if (lightAtlas != null) lightAtlas.destroy();
		lightAtlas = null;
		animation.clear();
		wakes.clear();
		staticScene.release();
		if (waterScene != null) waterScene.destroy();
		waterScene = null;
		releasePost();
		releaseGround();
		if (this.terrainProgram != null) {
			this.terrainProgram.destroy();
			this.terrainProgram = null;
		}
		if (this.modelProgram != null) {
			this.modelProgram.destroy();
			this.modelProgram = null;
		}
		if (this.waterProgram != null) {
			this.waterProgram.destroy();
			this.waterProgram = null;
		}
		if (this.shadowPass != null) {
			this.shadowPass.destroy();
			this.shadowPass = null;
		}
		this.shadowView = null;
		this.shadowReady = false;
		this.activeCasters.clear();
		this.pendingCasters.clear();
		resetStats();
	}

	private void resetStats() {
		sceneLights.reset();
		sceneLights.zones = sceneLights.blocked = 0;
		sceneLights.measuredWalls = sceneLights.clearedWalls = sceneLights.blendedModels = sceneLights.sharedModels = modelLightReuses = 0;
		sceneLights.instanceZones = sceneLights.overlaps = sceneLights.crowdedZones = 0;
		sceneLights.objects = sceneLights.effects = sceneLights.fading = sceneLights.crowded = 0;
		streams.clear();
		spareStreams.clear();
		animation.clear();
		wakes.clear();
		streamedCasters = 0;
		outsideShadow = 0;
		this.terrainDraws = 0;
		variedDraws = pathDraws = scaledDraws = overlayDraws = roleDraws = nativeEffects = 0;
		nativeEffectId = nativeEffectType = -1;
		this.normalMappedDraws = 0;
		this.waterDraws = 0;
		flatWaterDraws = 0;
		lastWaterId = lastWaterEffect = lastWaterCoords = -1;
		this.modelDraws = 0;
		this.modelShadedDraws = 0;
		this.litDraws = 0;
		this.lastLightCount = 0;
		earlyShadows = underwaterTransitions = linkedTiles = 0;
		mirrorFailed = false;
		staticScene.release();
		offscreenDraws = 0;
		this.shadowPasses = 0;
		lightningFrames = 0;
		this.shadowCastersLast = 0;
		this.shadowSkipped = 0;
		shadowStale = shadowBudgetDrops = shadowMerged = 0;
		staleTerrain = stalePositions = solidCasters = 0;
	}

	void destroyFor(GlToolkit gl) {
		if (gl == this.toolkit) {
			releaseProgram();
			this.toolkit = null;
			this.capabilities = HdCapabilities.NONE;
			this.capabilitiesProbed = false;
			this.activePlan = HdPlan.NONE;
			this.lastAttempted = null;
			this.status = "off";
		}
	}

	void resetForTest() {
		snow.clear();
		footprints.clear();
		shelter = new HdRainShelter();
		rain = null;
		sky = null;
		lightning = HdLightning.NONE;
		waterSpecular = HdWaterSpecular.NONE;
		season = HdSeasonTheme.NONE;
		lightAtlas = null;
		waterScene = null;
		post = null;
		ground = null;
		this.activeEnvironment = HdEnvironment.DEFAULT;
		this.terrainProgram = null;
		this.modelProgram = null;
		this.waterProgram = null;
		this.shadowPass = null;
		this.shadowView = null;
		this.shadowReady = false;
		this.activeCasters.clear();
		this.pendingCasters.clear();
		this.modelTransform = null;
		this.toolkit = null;
		this.capabilities = HdCapabilities.NONE;
		this.capabilitiesProbed = false;
		this.activePlan = HdPlan.NONE;
		this.activeSettings = HdSettings.DISABLED;
		this.lastAttempted = null;
		this.status = "off";
		resetStats();
	}

	private static HdCapabilities probe(GlToolkit gl) {
		try {
			String version = safeString(GL11.GL_VERSION);
			String extensions = safeString(GL11.GL_EXTENSIONS);
			int[] parsed = HdCapabilities.parseVersion(version);
			int major = parsed[0];
			int minor = parsed[1];
			boolean coreShaders = major > 2 || (major == 2 && minor >= 0);
			boolean extensionShaders = HdCapabilities.hasExtension(extensions, "GL_ARB_shader_objects")
					&& HdCapabilities.hasExtension(extensions, "GL_ARB_vertex_shader")
					&& HdCapabilities.hasExtension(extensions, "GL_ARB_fragment_shader");
			boolean shaderObjects = coreShaders || extensionShaders || gl.aBoolean217 || gl.aBoolean214;
			boolean vertexShader = gl.aBoolean217 || coreShaders
					|| HdCapabilities.hasExtension(extensions, "GL_ARB_vertex_shader");
			boolean fragmentShader = gl.aBoolean214 || coreShaders
					|| HdCapabilities.hasExtension(extensions, "GL_ARB_fragment_shader");
			boolean framebuffer = gl.extFramebufferObject
					|| HdCapabilities.hasExtension(extensions, "GL_EXT_framebuffer_object")
					|| HdCapabilities.hasExtension(extensions, "GL_ARB_framebuffer_object");
			boolean depthTexture = HdCapabilities.hasExtension(extensions, "GL_ARB_depth_texture")
					|| HdCapabilities.hasExtension(extensions, "GL_EXT_depth_texture")
					|| major > 1 || (major == 1 && minor >= 4);
			return new HdCapabilities(major, minor, shaderObjects, vertexShader, fragmentShader,
					framebuffer, depthTexture, gl.arbTextureFloat, gl.arbTextureCubeMap);
		} catch (RuntimeException error) {
			return HdCapabilities.NONE;
		} catch (LinkageError error) {
			return HdCapabilities.NONE;
		}
	}

	private static String safeString(int name) {
		try {
			String value = GL11.glGetString(name);
			return value == null ? "" : value;
		} catch (RuntimeException error) {
			return "";
		}
	}
}
