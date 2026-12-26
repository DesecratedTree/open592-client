package com.jagex.game.runetek5.client.cycle;

import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class GameStateTest {

	@Test
	void stateGroupsHaveDifferentBoundaries() {
		for (int s : new int[] { -1, 0, 5, 10, 25, 28, 30, 40, 1000 }) {
			assertEquals(s == 0 || s == 5, GameState.loading(s));
			assertEquals(s == 25 || s == 28, GameState.loadingRegion(s));
			assertEquals(s == 10 || s == 30, GameState.interactive(s));
			assertEquals(s == 5 || s == 10 || s == 28, GameState.title(s));
		}
	}

	@Test
	void fatalStateSkipsTickBeforeAnyServiceRuns() {
		int previous = VertexDeclarationComponent.anInt6667;
		try {
			VertexDeclarationComponent.anInt6667 = GameState.FATAL_ERROR;
			Runnable unexpected = () -> fail("tick ran");
			new ClientTick(unexpected, unexpected, unexpected).run();
		} finally {
			VertexDeclarationComponent.anInt6667 = previous;
		}
	}
}
