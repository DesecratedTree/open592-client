package com.jagex.game.runetek5.client.render.gpu;

import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.FileOnDisk;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.camera.FogDistance;
import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.WGLEXTSwapControl;
import org.lwjgl.system.Platform;

/** Only request() runs off the render thread. No GL objects cross a toolkit switch. */
public final class GpuController {
	private static final GpuDistance distance = new GpuDistance();
	private static volatile java.util.function.IntConsumer distanceWriter;
	private static volatile GpuSettings requested = GpuSettings.OFF;
	private static GpuSettings applied = GpuSettings.OFF;
	private static GlToolkit current;
	private static int originalRenderer;
	private static boolean synced;
	private static float anisotropy = 1;
	private static long reused, rebuilt, uploaded, vboUploads;
	private static long zonesReused, zonesRebuilt, zoneUploads, mergedUploads;
	private static long layerReuses, rangeDraws, rangeRuns;

	private GpuController() {}

	public static void request(GpuSettings settings) {
		requested = settings;
	}

	public static void beginFrame() {
		GpuSettings next = requested;
		if (next == GpuSettings.OFF && applied == next) return;
		int state = GameState.current();
		if (state != 10 && state != 30) return;
		GlToolkit gl = toolkit();
		if (next == applied && gl == current) return;
		GpuSettings old = applied;
		boolean starting = next.enabled && !old.enabled;
		if (starting) {
			originalRenderer = Packet.anInt2973;
			reused = rebuilt = uploaded = vboUploads = 0;
			zonesReused = zonesRebuilt = zoneUploads = mergedUploads = 0;
			layerReuses = rangeDraws = rangeRuns = 0;
		}
		boolean switchRenderer = starting && gl == null;
		boolean restore = !next.enabled && old.enabled && gl != null && originalRenderer != 1;
		boolean samplesChanged = gl != null && next != old && gl.multiSamplesPreference !=
				(next.enabled ? next.antiAliasing.samples : gl.nativeSamples());
		distance.configure(next.drawDistance, starting);
		applied = next;
		if (switchRenderer || restore || samplesChanged) {
			ParticleList.method3551(restore ? originalRenderer : 1);
			gl = toolkit();
		}
		boolean fresh = gl != current;
		current = next.enabled ? gl : null;
		synced = false;
		anisotropy = 1;
		if (gl != null) {
			if (GL.getCapabilities().GL_EXT_texture_filter_anisotropic && next.anisotropy > 1) {
				anisotropy = Math.min(next.anisotropy, GL11.glGetFloat(0x84FF));
			}
			if (next.anisotropy != old.anisotropy || next.brightTextures != old.brightTextures
					|| fresh && (next.anisotropy > 1 || next.brightTextures)) {
				gl.textureCache.method1550();
			}
			if (next.syncMode != GpuSettings.SyncMode.OFF || old.syncMode != GpuSettings.SyncMode.OFF) {
				synced = setSync(next.syncMode);
			}
			gl.refreshGpuView();
		}
		FileOnDisk.anInt4431 = FogDistance.scaledTileRadius();
	}

	private static GlToolkit toolkit() {
		return MonoStereoData.aClass19_16 instanceof GlToolkit ? (GlToolkit) MonoStereoData.aClass19_16 : null;
	}

	private static boolean setSync(GpuSettings.SyncMode mode) {
		if (Platform.get() != Platform.WINDOWS) return false;
		try {
			if (!GL.getCapabilitiesWGL().WGL_EXT_swap_control) return false;
			boolean adaptive = mode == GpuSettings.SyncMode.ADAPTIVE && GL.getCapabilitiesWGL().WGL_EXT_swap_control_tear;
			return WGLEXTSwapControl.wglSwapIntervalEXT(mode == GpuSettings.SyncMode.OFF ? 0 : adaptive ? -1 : 1)
					&& mode != GpuSettings.SyncMode.OFF;
		} catch (RuntimeException | LinkageError unavailable) {
			return false;
		}
	}

	public static void stopping(GlToolkit gl) {
		if (current == gl) {
			current = null;
			synced = false;
		}
	}

	public static boolean active() { return current != null; }
	public static int colorMode() {
		return active() && applied.intensity > 0 && applied.colorBlindMode != GpuSettings.ColorBlindMode.NONE
				&& GL.getCapabilities().OpenGL30 ? applied.colorBlindMode.ordinal() : 0;
	}
	public static float intensity() { return applied.intensity * 0.01f; }
	public static int samples(int nativeSamples) { return applied.enabled ? applied.antiAliasing.samples : nativeSamples; }
	public static int fps(int nativeFps) { return active() ? applied.frameLimit(nativeFps, synced) : nativeFps; }
	public static void setDistanceWriter(java.util.function.IntConsumer writer) {
		distanceWriter = writer;
	}

	public static boolean adjustDistance(int notches, int base) {
		java.util.function.IntConsumer writer = distanceWriter;
		GpuSettings settings = requested;
		if (!active() || !settings.enabled || writer == null) return false;
		int tiles = GpuDistance.wheel(settings.drawDistance, notches, base);
		if (tiles != settings.drawDistance) writer.accept(tiles);
		return true;
	}

	public static boolean stepDistance(int delta) {
		return active() && distance.step(delta);
	}

	public static int radius(int nativeRadius, int maximum) {
		return active() && maximum > 0 ? distance.radius(maximum) : nativeRadius;
	}
	public static int far(int nativeFar) {
		if (!active() || nativeFar == Integer.MAX_VALUE) return nativeFar;
		return Math.max(128, FogDistance.scaledTileRadius() * 128);
	}
	public static float fogStart(float start, float end) {
		return active() && applied.fogDepth > 0 ? end - applied.fogDepth * 128f : start;
	}
	public static float brightness() { return active() && applied.brightTextures ? 0.55F : 0.7F; }
	public static void filterTexture() {
		if (active() && anisotropy > 1) GL11.glTexParameterf(GL11.GL_TEXTURE_2D, 0x84FE, anisotropy);
	}

	static void visibility(boolean hit) { if (hit) reused++; else rebuilt++; }
	static void visibilityZones(int changed, int total) {
		zonesRebuilt += changed;
		zonesReused += Math.max(0, total - changed);
	}
	static void rangeDraw(int runs) { rangeDraws++; rangeRuns += runs; }
	static void zoneUploaded() { zoneUploads++; }
	static void layerReused() { layerReuses++; }
	static void mergedUploaded() { mergedUploads++; }
	static void uploaded(int size, boolean vbo) {
		uploaded += size;
		if (vbo) vboUploads++;
	}
	public static String summary() {
		return "gpu=" + active() + " reused=" + reused + " rebuilt=" + rebuilt + " uploaded=" + uploaded
				+ " vboUploads=" + vboUploads
				+ " zonesReused=" + zonesReused + " zonesRebuilt=" + zonesRebuilt + " zoneUploads=" + zoneUploads
				+ " layerReuses=" + layerReuses + " rangeDraws=" + rangeDraws + " rangeRuns=" + rangeRuns
				+ " mergedUploads=" + mergedUploads
				+ " radius=" + FileOnDisk.anInt4431 + " msaa=" + (active() ? current.multiSamplesPreference : 0)
				+ " filtering=" + anisotropy + " synced=" + synced;
	}
}
