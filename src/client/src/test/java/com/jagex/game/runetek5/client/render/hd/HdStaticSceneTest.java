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

	@Test void prewarmingIsBoundedAndResets() {
		HdStaticScene scene = new HdStaticScene();
		for (int i = 0; i < 4; i++) assertTrue(scene.reserveUpload());
		assertFalse(scene.reserveUpload());
		scene.clear();
		assertTrue(scene.reserveUpload());
	}
}
