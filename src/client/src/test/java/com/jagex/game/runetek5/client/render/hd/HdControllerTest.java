package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD controller boundary")
class HdControllerTest {

	@BeforeEach
	void reset() {
		HdController.resetForTest();
	}

	@AfterEach
	void cleanUp() {
		HdController.resetForTest();
	}

	@Test
	@DisplayName("request publishes the immutable settings and null becomes disabled")
	void request_shouldPublishImmutableSettings() {
		HdSettings settings = new HdSettings(true, true, false, false, false, 120, 80);
		HdController.request(settings);
		assertSame(settings, HdController.requested());

		HdController.request(null);
		assertSame(HdSettings.DISABLED, HdController.requested());
	}

	@Test
	@DisplayName("no renderer means off and inactive")
	void initialStatus_shouldBeOff() {
		assertEquals("off", HdController.statusDescription());
		assertFalse(HdController.isActive());
	}

	@Test
	@DisplayName("software renderer keeps HD inactive even when requested")
	void beginFrame_shouldStayOff_onSoftwareRenderer() {
		HdController.request(new HdSettings(true, true, false, false, false, 100, 100));
		HdController.beginFrame(null);
		assertFalse(HdController.isActive());
		assertEquals("off (software renderer)", HdController.statusDescription());
	}

	@Test
	@DisplayName("plugin off keeps the software renderer on the plain off status")
	void beginFrame_shouldReportPlainOff_whenDisabledOnSoftware() {
		HdController.beginFrame(null);
		assertFalse(HdController.isActive());
		assertEquals("off", HdController.statusDescription());
	}

	@Test
	@DisplayName("draw summary stays safe while off")
	void summary_shouldStaySafeWhileOff() {
		String summary = HdController.drawSummary();
		assertTrue(summary.contains("waterDraws=0"));
		assertTrue(summary.contains("modelDraws=0"));
		HdController.beginFrame(null);
		assertFalse(HdController.isActive());
		assertEquals("off", HdController.statusDescription());
		assertTrue(HdController.environmentSummary().contains("kind=OUTDOOR"));
	}

	@Test
	@DisplayName("enable twice and disable twice are idempotent at the boundary")
	void beginFrame_shouldBeIdempotent_whenToggledRepeatedly() {
		HdSettings on = new HdSettings(true, true, false, false, false, 100, 100);
		HdController.request(on);
		HdController.beginFrame(null);
		assertEquals("off (software renderer)", HdController.statusDescription());
		HdController.beginFrame(null);
		assertEquals("off (software renderer)", HdController.statusDescription());
		HdController.request(HdSettings.DISABLED);
		HdController.beginFrame(null);
		assertEquals("off", HdController.statusDescription());
		HdController.beginFrame(null);
		assertEquals("off", HdController.statusDescription());
	}
}
