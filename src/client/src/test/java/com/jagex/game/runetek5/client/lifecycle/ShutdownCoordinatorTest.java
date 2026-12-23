package com.jagex.game.runetek5.client.lifecycle;

import com.jagex.game.runetek5.graphics.FramebufferCompositor;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ShutdownCoordinatorTest {

	@Test
	void reentrantCleanupCannotClaimTheSameShellTwice() {
		boolean previous = FramebufferCompositor.aBoolean675;
		try {
			FramebufferCompositor.aBoolean675 = false;
			Object shell = new Object();
			assertTrue(ShutdownCoordinator.begin(shell));
			assertTrue(FramebufferCompositor.aBoolean675);
			assertFalse(ShutdownCoordinator.begin(shell));
		} finally {
			FramebufferCompositor.aBoolean675 = previous;
		}
	}
}
