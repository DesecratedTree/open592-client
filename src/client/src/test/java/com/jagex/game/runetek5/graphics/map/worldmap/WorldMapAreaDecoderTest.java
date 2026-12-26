package com.jagex.game.runetek5.graphics.map.worldmap;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.MultiLocEntry;
import com.jagex.game.runetek5.entity.EntityNodeList;
import com.jagex.game.runetek5.entity.WorldMapTile;
import com.jagex.game.runetek5.toolkit.opengl.effect.CubeMapSpecularEffect;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class WorldMapAreaDecoderTest {
	private final byte[] underlays = new byte[4096];
	private final byte[] overlays = new byte[4096];
	private final byte[] shapes = new byte[4096];
	private final short[] locations = new short[4096];
	private final byte[] locShapes = new byte[4096];
	private final CubeMapSpecularEffect multiple = new CubeMapSpecularEffect(8);
	private final EntityNodeList[][][] layers = new EntityNodeList[3][1][1];
	private final WorldMapAreaDecoder decoder = new WorldMapAreaDecoder(64, 128, 192, underlays, overlays,
			shapes, locations, locShapes, multiple, layers);

	@Test
	void fullRegionUsesXMajorWireOrderAndPreservesSkippedTiles() {
		byte[] data = new byte[7 + 4096 + 2];
		Arrays.fill(data, (byte) (62 << 2));
		byte[] header = {1, 11, 1, 22, 0, 2, 3, 0, 2, 33};
		System.arraycopy(header, 0, data, 0, header.length);
		data[data.length - 2] = (byte) (63 << 2);
		data[data.length - 1] = (byte) 255;
		underlays[1] = 42;
		Packet packet = new Packet(data);
		decoder.decode(null, packet);
		assertEquals(data.length, packet.currentPosition);
		assertEquals(11, underlays[0]);
		assertEquals(22, overlays[64]);
		assertEquals(33, underlays[64]);
		assertEquals(42, underlays[1]);
		assertEquals(255, underlays[4095] & 255);
	}

	@Test
	void lastChunkDecodesSingleAndMultipleLocationsAcrossPlanes() {
		byte[] header = {0, 0, 1, 2, 3, 7, 7,
				17, 1, 1, 0, 42, 7,
				27, 2, 3, 4, 2, 0, 5, 6, 0, 7, 8,
				9, 10, 11, 1, 1, 2, 12};
		byte[] data = Arrays.copyOf(header, header.length + 62);
		Arrays.fill(data, header.length, data.length, (byte) (62 << 2));
		Packet packet = new Packet(data);
		decoder.decode(null, packet);
		assertEquals(data.length, packet.currentPosition);
		int start = 56 * 64 + 56;
		assertEquals(43, locations[start]);
		assertEquals(7, locShapes[start]);
		assertEquals(-1, locations[start + 64]);
		assertEquals(4, shapes[start + 64]);
		MultiLocEntry entry = (MultiLocEntry) multiple.method2700(56 << 16 | 57);
		assertArrayEquals(new short[]{5, 7}, entry.locIds);
		assertArrayEquals(new byte[]{6, 8}, entry.locShapes);
		WorldMapTile tile = (WorldMapTile) layers[0][0][0].method2312();
		assertEquals(56, tile.x);
		assertEquals(57, tile.z);
		assertEquals(9, tile.underlayIdOrColour);
		assertEquals(10, tile.overlayId);
		assertEquals(11, tile.shape);
		assertArrayEquals(new short[]{258}, tile.locIds);
		assertArrayEquals(new byte[]{12}, tile.locShapes);
		assertNull(layers[1][0][0]);
	}
}
