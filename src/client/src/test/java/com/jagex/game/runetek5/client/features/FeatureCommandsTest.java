package com.jagex.game.runetek5.client.features;

import com.jagex.game.runetek5.client.cycle.FrameRateLimit;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class FeatureCommandsTest {

	@Test
	void leavesStockCommandsAndNearMatchesToOriginalDispatcher() {
		for (String command : new String[] { "displayfps", "fps 50", "MAXFPS", "cursor ", "tweening", "" }) {
			assertNull(FeatureCommands.execute(command), command);
		}
	}

	@Test
	void maxFpsReportsTheEffectiveLimit() {
		int previous = FrameRateLimit.getConfiguredFps();
		try {
			assertEquals("maxfps=0 (0 = uncapped)", FeatureCommands.execute("maxfps 0"));
			assertEquals("maxfps=1000 (0 = uncapped)", FeatureCommands.execute("maxfps1001"));
			assertEquals("maxfps=1000 (0 = uncapped)", FeatureCommands.execute("maxfps"));
		} finally {
			FrameRateLimit.setConfiguredFps(previous);
		}
	}
}
