package com.jagex.game.runetek5.client.login;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LoginControllerTest {

	@Test
	void reconnectKeepsOnlyTheThreeLegacyResponses() {
		for (int response = -4; response <= 16; response++) {
			boolean keep = response == -3 || response == 2 || response == 15;
			assertEquals(!keep, LoginController.shouldReset(response));
		}
	}

	@Test
	void npcDestinationAccountsForSizeAndMapEdge() {
		assertEquals(0, LoginScene.clampTile(-1, 104, 2));
		assertEquals(46, LoginScene.clampTile(46, 104, 2));
		assertEquals(101, LoginScene.clampTile(102, 104, 2));
		assertEquals(102, LoginScene.clampTile(102, 104, 1));
	}
}
