package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.scene.tile.Class164;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdStaticSceneTest {
	@Test void visibleCornerPreventsDuplicateShadowForMultiTileObjects() {
		Class164[][] tiles = new Class164[3][4];
		tiles[1][2] = new Class164(1, 1, 2);
		assertFalse(HdStaticScene.visible(tiles, 0, 1, 1, 3));
		tiles[1][2].aBoolean464 = true;
		assertTrue(HdStaticScene.visible(tiles, 0, 1, 1, 3));
		assertFalse(HdStaticScene.visible(tiles, 2, 3, 0, 3));
		assertTrue(HdStaticScene.visible(tiles, -1, 3, -1, 5));
	}

	@Test void linkedDecksAndGroundAreVisitedOnceUnlessRoofHidden() {
		Class164[][][] planes = new Class164[1][1][1];
		Class164 deck = planes[0][0][0] = new Class164(2, 0, 0);
		deck.aClass164_1 = new Class164(1, 0, 0);
		deck.aClass164_1.aClass164_1 = new Class164(0, 0, 0);
		HdStaticScene scene = new HdStaticScene();
		byte[][][] masks = new byte[1][1][1];
		scene.collect(planes, 0, 0, masks, 0, (byte) 1, 0, 1, 0, 1, 0, 1);
		assertEquals(2, scene.links);
		scene.clear();
		masks[0][0][0] = 1;
		scene.collect(planes, 0, 0, masks, 0, (byte) 1, 0, 1, 0, 1, 0, 1);
		assertEquals(0, scene.links);
	}

	@Test void reflectionUsesOriginalPlaneOutsideShadowRadiusAndRespectsRoofMasks() {
		Class164[][][] tiles = new Class164[1][48][1];
		Class164 bridge = tiles[0][47][0] = new Class164(1, 47, 0);
		bridge.aByte54 = 0;
		bridge.aClass164_1 = new Class164(0, 47, 0);
		HdStaticScene scene = new HdStaticScene();
		scene.reflectScene = true;
		byte[][][] masks = new byte[1][48][1];
		scene.collect(tiles, 0, 0, masks, 0, (byte) 1, 0, 1, 0, 48, 0, 1);
		assertEquals(1, scene.ground[1].size());
		assertEquals(1, scene.ground[0].size());
		short[][] mesh = new short[48][];
		mesh[47] = new short[]{0, 2, 1, 1, 2, 3};
		assertTrue(scene.ground[1].pack(mesh, 48, false));
		assertEquals(6, scene.ground[1].count());
		scene.clear();
		scene.collect(tiles, 0, 0, masks, 0, (byte) 1, 0, 1, 0, 48, 0, 1);
		assertFalse(scene.ground[1].pack(mesh, 48, false));
		scene.clear();
		masks[0][47][0] = 1;
		scene.collect(tiles, 0, 0, masks, 0, (byte) 1, 0, 1, 0, 48, 0, 1);
		assertTrue(scene.ground[1].pack(mesh, 48, false));
		assertEquals(0, scene.ground[1].count());
		assertEquals(0, scene.ground[0].size());
	}

	@Test void sameSizeChangesAndRebuiltGroundInvalidateCachedIndices() {
		HdMirrorGround ground = new HdMirrorGround();
		short[][] triangles = {null, new short[3], new short[6], null};
		ground.add(1, 0);
		assertTrue(ground.pack(triangles, 2, true));
		assertEquals(3, ground.count());
		ground.begin();
		ground.add(0, 1);
		assertTrue(ground.pack(triangles, 2, true));
		assertEquals(6, ground.count());
		assertFalse(ground.pack(triangles, 2, true));
		assertTrue(ground.pack(triangles.clone(), 2, true));
	}

	@Test void dryViewsDeferTheWideScanAndTwoPoolsShareIt() {
		HdStaticScene scene = new HdStaticScene();
		int[] visits = new int[2];
		Runnable collect = () -> visits[scene.reflectScene ? 1 : 0]++;
		scene.select(false, true, false, collect);
		assertArrayEquals(new int[]{0, 0}, visits);
		scene.clear();
		scene.select(true, true, false, collect);
		assertArrayEquals(new int[]{1, 0}, visits);
		scene.prepareMirror();
		scene.prepareMirror();
		assertArrayEquals(new int[]{1, 1}, visits);
		scene.clear();
		scene.select(true, true, true, collect);
		scene.prepareMirror();
		assertArrayEquals(new int[]{1, 2}, visits);
		scene.clear();
		scene.select(true, false, true, collect);
		scene.prepareMirror();
		assertArrayEquals(new int[]{2, 2}, visits);
	}

	@Test void prewarmingIsBoundedAndResets() {
		HdStaticScene scene = new HdStaticScene();
		for (int i = 0; i < 4; i++) assertTrue(scene.reserveUpload());
		assertFalse(scene.reserveUpload());
		scene.clear();
		assertTrue(scene.reserveUpload());
	}
}
