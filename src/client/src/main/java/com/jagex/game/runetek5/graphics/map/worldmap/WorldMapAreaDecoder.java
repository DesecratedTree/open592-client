package com.jagex.game.runetek5.graphics.map.worldmap;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.MultiLocEntry;
import com.jagex.game.runetek5.entity.EntityNodeList;
import com.jagex.game.runetek5.entity.WorldMapTile;
import com.jagex.game.runetek5.graphics.Toolkit;
import com.jagex.game.runetek5.toolkit.opengl.effect.CubeMapSpecularEffect;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

/** Decodes a single area directly into the renderer's existing tile buffers. */
public final class WorldMapAreaDecoder {
	private final int width;
	private final int originX;
	private final int originZ;
	private final byte[] underlayIds;
	private final byte[] overlayIds;
	private final byte[] overlayShapes;
	private final short[] tileLocIds;
	private final byte[] tileLocShapes;
	private final CubeMapSpecularEffect multiLocs;
	private final EntityNodeList[][][] tiles;

	public WorldMapAreaDecoder(int width, int originX, int originZ, byte[] underlayIds, byte[] overlayIds,
			byte[] overlayShapes, short[] tileLocIds, byte[] tileLocShapes, CubeMapSpecularEffect multiLocs,
			EntityNodeList[][][] tiles) {
		this.width = width;
		this.originX = originX;
		this.originZ = originZ;
		this.underlayIds = underlayIds;
		this.overlayIds = overlayIds;
		this.overlayShapes = overlayShapes;
		this.tileLocIds = tileLocIds;
		this.tileLocShapes = tileLocShapes;
		this.multiLocs = multiLocs;
		this.tiles = tiles;
	}

	public void decode(Toolkit toolkit, Packet packet) {
		int[] underlays = palette(packet);
		int[] overlays = palette(packet);
		while (packet.currentPosition < packet.buffer.length) {
			boolean partial = packet.method2490() != 0;
			int chunkX = packet.method2490();
			int chunkZ = packet.method2490();
			int startX = chunkX * 64 - originX;
			int startZ = chunkZ * 64 - originZ;
			if (partial) {
				startX += packet.method2490() * 8;
				startZ += packet.method2490() * 8;
			}
			int size = partial ? 8 : 64;
			for (int x = startX; x < startX + size; x++) {
				for (int z = startZ; z < startZ + size; z++) {
					decodeTile(toolkit, packet, chunkX, chunkZ, x, z, underlays, overlays);
				}
			}
		}
	}

	private static int[] palette(Packet packet) {
		int[] ids = new int[packet.method2490()];
		for (int i = 0; i < ids.length; i++) {
			ids[i] = packet.method2490();
		}
		return ids;
	}

	@OriginalMember(owner = "client!hj", name = "a", descriptor = "(Lclient!ya;Lclient!iv;IIII[I[I)V")
	private void decodeTile(@OriginalArg(0) Toolkit toolkit, @OriginalArg(1) Packet packet, @OriginalArg(2) int chunkX, @OriginalArg(3) int chunkZ, @OriginalArg(4) int x, @OriginalArg(5) int z, @OriginalArg(6) int[] underlayPalette, @OriginalArg(7) int[] overlayPalette) {
		int flags = packet.method2490();
		int index = x + z * width;
		if ((flags & 1) == 0) {
			boolean underlay = (flags & 2) == 0;
			int id = flags >> 2;
			if (id == 62) {
				return;
			}
			if (id == 63) {
				id = packet.method2490();
			} else {
				id = underlay ? underlayPalette[id] : overlayPalette[id];
			}
			if (underlay) {
				underlayIds[index] = (byte) id;
				overlayIds[index] = 0;
			} else {
				overlayIds[index] = (byte) id;
				overlayShapes[index] = 0;
				underlayIds[index] = packet.method2542();
			}
			return;
		}

		int planes = (flags >> 1 & 3) + 1;
		for (int plane = 0; plane < planes; plane++) {
			int underlay = packet.method2490();
			int overlay = (flags & 8) != 0 ? packet.method2490() : 0;
			int shape = (flags & 8) != 0 ? packet.method2490() : 0;
			int count = (flags & 16) != 0 ? packet.method2490() : 0;
			if (plane == 0) {
				underlayIds[index] = (byte) underlay;
				overlayIds[index] = (byte) overlay;
				overlayShapes[index] = (byte) shape;
				if (count == 1) {
					tileLocIds[index] = (short) (packet.method2536() + 1);
					tileLocShapes[index] = packet.method2542();
					continue;
				}
				if (count == 0) {
					continue;
				}
				tileLocIds[index] = -1;
			}
			short[] ids = count == 0 ? null : new short[count];
			byte[] shapes = count == 0 ? null : new byte[count];
			for (int i = 0; i < count; i++) {
				ids[i] = (short) packet.method2536();
				shapes[i] = packet.method2542();
			}
			if (plane == 0) {
				multiLocs.method2703((long) (x << 16 | z), new MultiLocEntry(ids, shapes));
			} else {
				int cx = chunkX - (originX >> 6);
				int cz = chunkZ - (originZ >> 6);
				EntityNodeList[][] layer = tiles[plane - 1];
				if (layer[cx][cz] == null) {
					layer[cx][cz] = new EntityNodeList();
				}
				layer[cx][cz].offer(new WorldMapTile(x & 63, z & 63, underlay, overlay, shape, ids, shapes));
			}
		}
	}
}
