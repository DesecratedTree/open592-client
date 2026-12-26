package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * The launch gate.
 *
 * <p>The shell is the default shell; {@code --vanilla} turns it off. That is not
 * just a convenience: every frame calls into the shell's seam, so "off" has to
 * mean no injector, no queue draining and no file access.
 */
class PluginGateTest {

	@BeforeEach
	void reset() {
		ClientThreadBridge.resetForTest();
		RuneLiteBootstrap.stop();
		RuneLiteBootstrap.setEnabled(false);
	}

	@AfterEach
	void resetAgain() {
		ClientThreadBridge.resetForTest();
		RuneLiteBootstrap.stop();
		RuneLiteBootstrap.setEnabled(false);
	}

	@Test
	void disabledMeansNotRunning() {
		assertFalse(RuneLiteBootstrap.isEnabled());
		assertFalse(RuneLiteBootstrap.isRunning());
		assertNull(RuneLiteBootstrap.getInjector());
	}

	@Test
	void noFacadeIsCreatedWhileDisabled() {
		assertNull(RuneLiteBootstrap.createFacadeIfEnabled());
		assertFalse(RuneLiteBootstrap.isRunning());
		assertNull(RuneLiteBootstrap.getInjector());
	}

	@Test
	void startingWhileDisabledLeavesTheShellStopped() {
		assertFalse(RuneLiteBootstrap.startShell(null, null));
		assertFalse(RuneLiteBootstrap.isRunning());
		assertNull(RuneLiteBootstrap.getInjector());
	}

	@Test
	void theFrameSeamDoesNotDrainWhileStopped() {
		int[] runs = {0};
		ClientThreadBridge.invokeLater(() -> runs[0]++);

		FrameHook.beginFrame();

		assertEquals(1, ClientThreadBridge.pending());
		assertEquals(0, runs[0]);
	}

	@Test
	void theFrameSeamDoesNotMarkAThreadWhileStopped() {
		FrameHook.beginFrame();
		assertFalse(ClientThreadBridge.isClientThread());
	}
}
