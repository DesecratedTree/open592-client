package com.jagex.game.runetek5.client.network;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ArchiveLayoutTest {
	@Test
	void majulaOmitsOnlyTheTrailingNativeArchive() {
		assertEquals(30, ArchiveLayout.loginArchiveCount(true));
		assertEquals(31, ArchiveLayout.loginArchiveCount(false));
		for (int archive = 0; archive < 31; archive++) {
			assertEquals(archive == 30, ArchiveLayout.optionalMissing(archive, 30, true));
			assertFalse(ArchiveLayout.optionalMissing(archive, 30, false));
			assertFalse(ArchiveLayout.optionalMissing(archive, 31, true));
			assertFalse(ArchiveLayout.optionalMissing(archive, 29, true));
		}
	}

	@Test
	void omittedNativeArchiveContributesItsFullProgressWeight() {
		assertEquals(1, ArchiveLayout.weightedProgress(100, 1));
		assertEquals(0, ArchiveLayout.weightedProgress(99, 1));
		assertEquals(46, ArchiveLayout.weightedProgress(100, 46));
	}
}
