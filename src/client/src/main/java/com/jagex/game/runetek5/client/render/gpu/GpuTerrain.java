package com.jagex.game.runetek5.client.render.gpu;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlVboArrayBuffer;

/**
 * Cache per immutable GlGround mesh, split into world-aligned tile zones.
 *
 * <p>Multi-zone layers share one element buffer on capable drivers. Moving the
 * camera only re-uploads zones whose visible tile sequence changed. The full
 * visible prefix is still compared so stationary frames reuse every zone and
 * keep the visibility counters meaningful.</p>
 */
public final class GpuTerrain {
	/** 16 x 16 tile zones. */
	public static final int ZONE_SHIFT = 4;
	private static final int ZONE_SIZE = 1 << ZONE_SHIFT;
	private static final int ZONE_CAPACITY = ZONE_SIZE * ZONE_SIZE;

	private static boolean measuring, bypass;
	private static long elapsed, calls;

	/** Opt-in desktop comparison with the same camera, clipping, MSAA and frame limit. */
	public static void startMeasurement(boolean nativePath) {
		bypass = nativePath;
		elapsed = calls = 0;
		measuring = true;
	}

	public static String endMeasurement() {
		measuring = bypass = false;
		return "passes=" + calls + " meanSubmitNs=" + elapsed / Math.max(1L, calls);
	}

	public static long startPass() { return measuring ? System.nanoTime() : 0L; }
	public static void endPass(long start) {
		if (start != 0L) {
			elapsed += System.nanoTime() - start;
			calls++;
		}
	}

	public static boolean enabled() { return !bypass && GpuController.active(); }

	/** HD sets up shaders and textures per draw; prefer one draw per material even while moving. */
	public static boolean preferMerged(boolean unchanged, boolean hd) { return unchanged || hd; }

	private int[] visibleTiles = new int[0];
	private int size = -1;
	private boolean initialized;
	private boolean unchanged;
	private final Batch[] batches;
	private final int sceneWidth;
	private final int columns, rows, zoneTotal;
	private final int[][] zoneTiles, scratchTiles;
	private final int[] zoneCount, scratchCount;
	private final boolean[] zoneDirty;

	public GpuTerrain(int layers) {
		this(layers, 0, 0);
	}

	public GpuTerrain(int layers, int sceneWidth, int sceneHeight) {
		this.sceneWidth = sceneWidth;
		this.columns = sceneWidth > 0 ? (sceneWidth + ZONE_SIZE - 1) >> ZONE_SHIFT : 1;
		this.rows = sceneHeight > 0 ? (sceneHeight + ZONE_SIZE - 1) >> ZONE_SHIFT : 1;
		this.zoneTotal = columns * rows;
		this.zoneTiles = new int[zoneTotal][];
		this.scratchTiles = new int[zoneTotal][];
		this.zoneCount = new int[zoneTotal];
		this.scratchCount = new int[zoneTotal];
		this.zoneDirty = new boolean[zoneTotal];
		batches = new Batch[layers];
		for (int i = 0; i < layers; i++) batches[i] = new Batch(zoneTotal);
	}

	/**
	 * Records the visible tile prefix for this mesh. Returns true when the
	 * complete ordered prefix matches the previous frame. Zones whose tile
	 * sequence changed retain both lists until the next frame, so each
	 * material can check only its own triangles.
	 */
	public boolean begin(int[] visible, int count) {
		boolean hit = count == size;
		for (int i = 0; hit && i < count; i++) hit = visibleTiles[i] == visible[i];
		GpuController.visibility(hit);
		unchanged = hit;
		if (hit) {
			for (int zone = 0; zone < zoneTotal; zone++) zoneDirty[zone] = false;
			return true;
		}
		if (visibleTiles.length < count) visibleTiles = new int[count];
		System.arraycopy(visible, 0, visibleTiles, 0, count);
		size = count;
		for (int zone = 0; zone < zoneTotal; zone++) scratchCount[zone] = 0;
		for (int i = 0; i < count; i++) {
			int tile = visible[i];
			int zone = zoneOf(tile);
			int[] bucket = scratchTiles[zone];
			if (bucket == null) {
				bucket = new int[ZONE_CAPACITY];
				scratchTiles[zone] = bucket;
			}
			bucket[scratchCount[zone]++] = tile;
		}
		int changed = 0;
		boolean first = !initialized;
		initialized = true;
		for (int zone = 0; zone < zoneTotal; zone++) {
			int next = scratchCount[zone];
			boolean same = !first && next == zoneCount[zone];
			int[] current = zoneTiles[zone];
			int[] incoming = scratchTiles[zone];
			for (int i = 0; same && i < next; i++) same = current[i] == incoming[i];
			zoneDirty[zone] = !same;
			if (!same) {
				zoneTiles[zone] = incoming;
				scratchTiles[zone] = current;
				scratchCount[zone] = zoneCount[zone];
				zoneCount[zone] = next;
				changed++;
			}
		}
		GpuController.visibilityZones(changed, zoneTotal);
		return false;
	}

	int zoneOf(int tile) {
		if (sceneWidth <= 0) return 0;
		int tileZ = tile / sceneWidth;
		int tileX = tile - tileZ * sceneWidth;
		int zoneX = tileX >> ZONE_SHIFT;
		int zoneZ = tileZ >> ZONE_SHIFT;
		if (zoneX < 0 || zoneX >= columns || zoneZ < 0 || zoneZ >= rows) return 0;
		return zoneZ * columns + zoneX;
	}

	/** True when this frame reused the previous visible tile prefix. */
	public boolean unchanged() { return unchanged; }

	public Batch layer(int index) { return batches[index]; }

	public int zoneCount() { return zoneTotal; }
	public boolean zoneDirty(int zone) { return zoneDirty[zone]; }

	/** The mesh is immutable, so identical contributing tiles imply identical indices. */
	public boolean layerDirty(int zone, int[] masks) {
		if (!zoneDirty[zone]) return false;
		int[] old = scratchTiles[zone], next = zoneTiles[zone];
		int n = scratchCount[zone], m = zoneCount[zone];
		int i = 0, j = 0;
		boolean populated = false;
		while (true) {
			while (i < n && masks[old[i]] == 0) i++;
			while (j < m && masks[next[j]] == 0) j++;
			if (i == n || j == m) {
				if (i != n || j != m) return true;
				if (populated) GpuController.layerReused();
				return false;
			}
			if (old[i++] != next[j++]) return true;
			populated = true;
		}
	}
	public int[] zoneTiles(int zone) { return zoneTiles[zone]; }
	public int zoneTileCount(int zone) { return zoneCount[zone]; }

	public static final class Batch {
		private final ArrayBufferGL[] indices;
		private final int[] counts;
		private final byte[][] zoneData;
		private final int[] zoneLengths;
		private final boolean[] zonePending;
		private byte[] mergedScratch = new byte[0];
		private ArrayBufferGL merged;
		private int mergedCount;
		private boolean mergedReady;
		private GpuZoneBuffer resident;
		private boolean rangesDirty;
		private int populated;

		/** Promote only materials spanning multiple visible zones. Keep this layout until mesh disposal. */
		public GpuZoneBuffer resident(GlToolkit gl, GpuTerrain terrain, int[] masks, short[][] vertices) {
			if (!rangesDirty) return resident;
			rangesDirty = false;
			if (resident != null) {
				resident.refresh(zoneData, zoneLengths, zonePending);
			} else if (populated >= 2 && gl.supportsTerrainRanges()) {
				GpuZoneRanges ranges = new GpuZoneRanges(terrain, masks, vertices);
				ranges.prepare(zoneLengths);
				byte[] initial = new byte[ranges.bytes()];
				for (int z = 0; z < zoneLengths.length; z++) {
					if (zoneLengths[z] == 0) continue;
					System.arraycopy(zoneData[z], 0, initial, ranges.start(z), zoneLengths[z]);
					zonePending[z] = false;
				}
				resident = new GpuZoneBuffer(gl, ranges, initial);
				merged = null;
				mergedScratch = new byte[0];
				java.util.Arrays.fill(indices, null);
			}
			return resident;
		}

		Batch(int zones) {
			indices = new ArrayBufferGL[zones];
			counts = new int[zones];
			zoneData = new byte[zones][];
			zoneLengths = new int[zones];
			zonePending = new boolean[zones];
		}

		/** Record changed indices on the CPU. Upload only the representation actually drawn. */
		public void cacheZone(int zone, byte[] data, int bytes) {
			mergedReady = false;
			rangesDirty = true;
			if (zoneLengths[zone] == 0 && bytes > 0) populated++;
			if (zoneLengths[zone] > 0 && bytes == 0) populated--;
			zonePending[zone] = bytes > 0;
			counts[zone] = bytes / 2;
			zoneLengths[zone] = bytes;
			if (bytes == 0) return;
			byte[] copy = zoneData[zone];
			// Visibility changes frequently shrink and grow a zone by a few triangles.
			// Keep its high-water capacity instead of allocating on every change.
			if (copy == null || copy.length < bytes) {
				copy = new byte[bytes];
				zoneData[zone] = copy;
			}
			System.arraycopy(data, 0, copy, 0, bytes);
		}

		boolean zonePending(int zone) { return zonePending[zone]; }

		public ArrayBufferGL indices(GlToolkit gl, int zone) {
			if (counts[zone] == 0) return null;
			if (!zonePending[zone]) return indices[zone];
			int bytes = zoneLengths[zone];
			// Use the resident path. The native streaming path deliberately
			// selects client memory on several drivers, including NVIDIA.
			ArrayBufferGL buffer = indices[zone];
			if (buffer == null) {
				buffer = gl.method1955(bytes, false, zoneData[zone]);
				indices[zone] = buffer;
			} else {
				update(buffer, zoneData[zone], bytes);
			}
			zonePending[zone] = false;
			GpuController.uploaded(bytes, buffer.getId() != 0);
			GpuController.zoneUploaded();
			return buffer;
		}

		private static void update(ArrayBufferGL buffer, byte[] data, int bytes) {
			if (buffer instanceof GlVboArrayBuffer) {
				((GlVboArrayBuffer) buffer).replaceTerrainIndices(data, bytes);
			} else {
				buffer.method3657(data, bytes);
			}
		}

		/** Packs cached zone index bytes without touching tiles again. */
		int packMerged() {
			int total = 0;
			for (int length : zoneLengths) total += length;
			if (mergedScratch.length < total) mergedScratch = new byte[total];
			int offset = 0;
			for (int zone = 0; zone < zoneLengths.length; zone++) {
				int length = zoneLengths[zone];
				if (length <= 0) continue;
				System.arraycopy(zoneData[zone], 0, mergedScratch, offset, length);
				offset += length;
			}
			return total;
		}

		byte[] packedBuffer() { return mergedScratch; }

		/**
		 * Uploads the packed visible zone order. HD uses this even during
		 * movement to avoid repeating its shader setup for every zone.
		 */
		public void uploadMerged(GlToolkit gl) {
			int bytes = packMerged();
			if (bytes <= 0) {
				mergedCount = 0;
				mergedReady = true;
				return;
			}
			if (merged == null) {
				merged = gl.method1955(bytes, false, mergedScratch);
			} else {
				update(merged, mergedScratch, bytes);
			}
			mergedCount = bytes / 2;
			mergedReady = true;
			GpuController.uploaded(bytes, merged.getId() != 0);
			GpuController.mergedUploaded();
		}

		public boolean hasMerged() { return mergedReady; }
		public ArrayBufferGL mergedIndices() { return merged; }
		public int mergedCount() { return mergedCount; }

		public int count(int zone) { return counts[zone]; }
	}
}
