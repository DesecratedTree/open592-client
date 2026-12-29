package com.jagex.game.runetek5.client.render.gpu;

/** Immutable render request. Changes take effect together on the client thread. */
public final class GpuSettings {
	public enum AntiAliasingMode {
		DISABLED(0), MSAA_2(2), MSAA_4(4), MSAA_8(8);
		public final int samples;
		AntiAliasingMode(int samples) { this.samples = samples; }
	}

	public enum SyncMode { OFF, ON, ADAPTIVE }
	public enum ColorBlindMode { NONE, PROTANOPE, DEUTERANOPE, TRITANOPE }

	public static final GpuSettings OFF = new GpuSettings(false, 50, 0, 1, false, false, 60,
			SyncMode.OFF, AntiAliasingMode.DISABLED, ColorBlindMode.NONE, 100);
	public final boolean enabled, brightTextures, unlockFps;
	public final int drawDistance, fogDepth, anisotropy, fpsTarget;
	public final SyncMode syncMode;
	public final AntiAliasingMode antiAliasing;
	public final ColorBlindMode colorBlindMode;
	public final int intensity;

	public GpuSettings(boolean enabled, int distance, int fog, int anisotropy, boolean bright,
			boolean unlock, int fps, SyncMode sync, AntiAliasingMode aa, ColorBlindMode mode, int intensity) {
		this.enabled = enabled;
		drawDistance = Math.max(1, Math.min(184, distance));
		fogDepth = Math.max(0, Math.min(100, fog));
		this.anisotropy = Math.max(1, Math.min(16, anisotropy));
		brightTextures = bright;
		unlockFps = unlock;
		fpsTarget = Math.max(1, Math.min(999, fps));
		syncMode = unlock && sync != null ? sync : SyncMode.OFF;
		antiAliasing = aa == null ? AntiAliasingMode.DISABLED : aa;
		colorBlindMode = mode == null ? ColorBlindMode.NONE : mode;
		this.intensity = Math.max(0, Math.min(100, intensity));
	}

	public int frameLimit(int nativeLimit, boolean synced) {
		if (!enabled) return nativeLimit;
		return !unlockFps ? 50 : synced ? 0 : fpsTarget;
	}
}
