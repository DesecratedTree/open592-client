package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.buffer.ElementsBufferGL;
import com.jagex.game.runetek5.cache.node.GlGroundLayer;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.graphics.Toolkit;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.client.render.gpu.GpuController;

/**
 * Thread-safe seam between the 117 HD plugin and the renderer.
 *
 * <p>The plugin publishes immutable {@link HdSettings}; {@link #beginFrame}
 * applies them on the render thread at the frame boundary and logs each
 * status transition once. All draw hooks fail closed to the native path.</p>
 */
public final class HdController {

	private static volatile HdSettings requested = HdSettings.DISABLED;

	private static volatile String statusDescription = "off";

	private static volatile boolean active;

	private static String lastLoggedStatus = "off";

	private static final HdRenderer RENDERER = new HdRenderer();
	private static HdPostProcess gpuFilter;
	private static boolean filterFailed;

	public static void finishScene(int x, int y, int width, int height) {
		// The HD composition shader already includes GPU colour correction.
		boolean combined = active && RENDERER.hasPost();
		if (active) RENDERER.finishScene(x, y, width, height);
		if (combined || GpuController.colorMode() == 0) {
			releaseFilter();
		} else if (!filterFailed) {
			try {
				if (gpuFilter == null) gpuFilter = new HdPostProcess();
				gpuFilter.render(x, y, width, height, HdSettings.DISABLED, 0);
			} catch (java.io.IOException | HdProgram.HdShaderException | RuntimeException | LinkageError failure) {
				releaseFilter();
				filterFailed = true;
				System.err.println("[GPU] Colour correction unavailable: " + failure);
			}
		}
	}

	private static void releaseFilter() {
		if (gpuFilter != null) gpuFilter.destroy();
		gpuFilter = null;
		filterFailed = false;
	}

	private HdController() {
	}

	/** Publishes a new request from any thread. */
	public static void request(HdSettings settings) {
		requested = settings == null ? HdSettings.DISABLED : settings;
	}

	public static HdSettings requested() {
		return requested;
	}

	public static String statusDescription() {
		return statusDescription;
	}

	public static boolean isActive() {
		return active;
	}

	public static boolean shadowsActive() {
		return active && RENDERER.shadowsActive();
	}

	/** Render-thread query: post-only/model-only HD does not need merged terrain. */
	public static boolean terrainBatchingActive() {
		return active && RENDERER.terrainBatchingActive();
	}

	/** Applies pending settings; called once per frame while the context is current. */
	public static void beginFrame(Toolkit toolkit) {
		RENDERER.apply(toolkit, requested);
		String current = RENDERER.status();
		statusDescription = current;
		active = RENDERER.isActive();
		if (!current.equals(lastLoggedStatus)) {
			lastLoggedStatus = current;
			if (current.startsWith("error") || current.startsWith("unavailable")) {
				System.err.println("[" + current + "]");
			} else {
				System.out.println("[117hd] " + current);
			}
		}
	}

	/**
	 * Draws one terrain layer through the HD shader when it is active and
	 * eligible. Returns false so the caller runs the stock draw unchanged.
	 */
	public static boolean drawTerrain(GlGroundLayer layer, GlToolkit toolkit, int index, int count,
			ArrayBufferGL buffer, Class177 colors, Class177 normals, Class177 texCoords, Class177 vertices,
			Class177 roleCoords) {
		return RENDERER.drawTerrain(layer, toolkit, index, count, buffer, colors, normals, texCoords,
				vertices, roleCoords);
	}

	/**
	 * Draws one model batch through the HD model shader when it is active and
	 * eligible. Returns false so the caller runs the stock draw unchanged.
	 */
	public static boolean drawModel(GlToolkit toolkit, int materialId, int index, int count,
			ArrayBufferGL buffer, boolean hasNormals, boolean faceAlpha, Class177 colors,
			Class177 normals, Class177 texCoords, Class177 vertices) {
		return RENDERER.drawModel(toolkit, materialId, index, count, buffer, hasNormals, faceAlpha,
				colors, normals, texCoords, vertices);
	}

	/** Publishes the current model-to-world transform for shadow retentions. */
	public static void setModelTransform(float[] matrix, int radius, int minY, int maxY) {
		RENDERER.setModelTransform(matrix, radius, minY, maxY);
	}

	/** Replay before any of the scene's streaming uploads, including underwater batches. */
	public static void beginScene(Toolkit toolkit, int x, int y, int width, int height) {
		if (active && toolkit instanceof GlToolkit) RENDERER.beginScene((GlToolkit) toolkit, x, y, width, height);
	}

	public static void selectTiles(boolean underwater, byte[][][] masks, int roofPlane, byte hidden,
			int first, int limit, int minX, int maxX, int minZ, int maxZ) {
		if (active) RENDERER.selectTiles(underwater, masks, roofPlane, hidden,
				first, limit, minX, maxX, minZ, maxZ);
	}

	public static void offscreenModel(GlToolkit gl, Class177 vertices, ArrayBufferGL indices,
			float[] matrix, int radius, int minY, int maxY, int[] ranges, short[] materials) {
		if (active) RENDERER.offscreenModel(gl, vertices, indices, matrix, radius, minY, maxY, ranges, materials);
	}

	public static void clearModelTransform() {
		RENDERER.clearModelTransform();
	}

	public static void retainPositions(GlToolkit gl, ElementsBufferGL buffer, byte[] bytes, int size, int stride) {
		RENDERER.retainPositions(gl, buffer, bytes, size, stride);
	}

	/** Scope around native player/NPC model submissions, not their ground shadows or overheads. */
	public static void sceneryModels(boolean drawing) {
		if (active) RENDERER.sceneryModels = drawing;
	}

	public static void entityModels(boolean drawing) {
		if (active) RENDERER.entityModels(drawing);
	}

	public static void waterImpact(int plane, double x, double y, double z, double endX, double endY, double endZ) {
		if (active) RENDERER.waterImpact(plane, x, y, z, endX, endY, endZ);
	}

	public static void waterWake(PathingEntity actor) {
		if (active) RENDERER.waterWake(actor);
	}

	public static boolean replayActive() { return active && RENDERER.replayActive(); }

	public static boolean entityReflectionsActive() { return active && RENDERER.entityReflectionsActive(); }

	public static void retainEntityIndices(GlToolkit gl, ArrayBufferGL buffer, byte[] bytes, int size) {
		RENDERER.retainEntityIndices(gl, buffer, bytes, size);
	}

	public static void recordEntityReflection(GlToolkit gl, Class177 vertices, Class177 colours, ArrayBufferGL buffer, int count) {
		RENDERER.recordEntityReflection(gl, vertices, colours, buffer, count);
	}

	/** Currently selected environment summary, used by verification. */
	public static String environmentSummary() {
		return RENDERER.environmentSummary();
	}

	/** Directional shadow pass view and counters, used by verification. */
	public static String shadowSummary() {
		return RENDERER.shadowSummary();
	}

	/** Draw counters for the current HD activation, used by verification. */
	public static String drawSummary() {
		return RENDERER.drawSummary();
	}

	/**
	 * Draws the opt-in fixed terrain/model/point-light fixture offscreen.
	 * Returns null unless terrain and model programs are active.
	 */
	public static HdFixture.Result renderFixture() {
		if (!active) {
			return null;
		}
		return RENDERER.renderFixture();
	}

	/** Releases GL resources while the context is still current. */
	public static void onToolkitStopping(GlToolkit toolkit) {
		releaseFilter();
		RENDERER.destroyFor(toolkit);
		active = false;
		statusDescription = RENDERER.status();
	}

	/** Test hook: clears the request and renderer state without touching GL. */
	static void resetForTest() {
		requested = HdSettings.DISABLED;
		statusDescription = "off";
		active = false;
		lastLoggedStatus = "off";
		RENDERER.resetForTest();
	}
}
