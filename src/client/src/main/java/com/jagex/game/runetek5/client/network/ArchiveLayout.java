package com.jagex.game.runetek5.client.network;

/** The desktop-only native archive is not served by Majula's browser cache. */
public final class ArchiveLayout {

	public static final int NATIVE_ARCHIVE = 30;
	public static final int DESKTOP_ARCHIVE_COUNT = 31;

	private ArchiveLayout() {
	}

	public static int loginArchiveCount(boolean majula) {
		return majula ? NATIVE_ARCHIVE : DESKTOP_ARCHIVE_COUNT;
	}

	/** Only the trailing native archive may be absent, and only in Majula mode. */
	public static boolean optionalMissing(int archive, int advertisedCount, boolean majula) {
		return majula && archive == NATIVE_ARCHIVE && advertisedCount == NATIVE_ARCHIVE;
	}

	/** Count an intentionally omitted archive as complete without changing loading weights. */
	public static int weightedProgress(int percentage, int weight) {
		return percentage * weight / 100;
	}
}
