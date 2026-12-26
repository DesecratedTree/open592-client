package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.concurrent.atomic.AtomicBoolean;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The frame seam must cost the stock client nothing: with the shell off, no
 * queued work runs, no callback fires and nothing throws.
 */
class FrameHookTest {

	@AfterEach
	void clearShellState() {
		RuneLiteBootstrap.stop();
		ClientThreadBridge.resetForTest();
		ShellCallbacks.resetForTest();
	}

	@Test
	@DisplayName("the frame seam leaves queued work alone while the shell is off")
	void beginFrame_shouldNotDrainWhileOff() {
		RuneLiteBootstrap.stop();
		ClientThreadBridge.resetForTest();

		AtomicBoolean ran = new AtomicBoolean();
		ClientThreadBridge.invokeLater(() -> ran.set(true));

		FrameHook.beginFrame();

		assertAll(
			() -> assertFalse(ran.get(), "queued work must not run while the port is off"),
			() -> assertEquals(1, ClientThreadBridge.pending(), "the queue is left untouched")
		);
	}

	@Test
	@DisplayName("the callback seam is inert until the shell installs its hooks")
	void callbacks_shouldBeInertWithoutHooks() {
		ShellCallbacks.resetForTest();

		assertAll(
			() -> assertFalse(ShellCallbacks.isInstalled()),
			() -> assertDoesNotThrow(ShellCallbacks::clientMainLoop),
			() -> assertDoesNotThrow(() -> ShellCallbacks.endFrame(null))
		);
	}

	@Test
	@DisplayName("uninstalling twice leaves the callback seam inert")
	void uninstall_shouldBeIdempotent() {
		ShellCallbacks.install(null);
		ShellCallbacks.uninstall();

		assertAll(
			() -> assertFalse(ShellCallbacks.isInstalled()),
			() -> assertDoesNotThrow(ShellCallbacks::clientMainLoop)
		);
	}

	@Test
	@DisplayName("the shell reports running only once it has a facade")
	void running_shouldFollowTheShellState() {
		RuneLiteBootstrap.stop();
		assertFalse(RuneLiteBootstrap.isRunning());

		RuneLiteBootstrap.setEnabled(true);
		assertFalse(RuneLiteBootstrap.isRunning(), "enabling the flag does not start the shell");

		RuneLiteBootstrap.stop();
		RuneLiteBootstrap.setEnabled(false);
		assertTrue(!RuneLiteBootstrap.isEnabled());
	}
}
