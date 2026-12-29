package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

@DisplayName("117 HD capability gates")
class HdCapabilitiesTest {

	@ParameterizedTest(name = "parseVersion({0}) == {1}.{2}")
	@CsvSource({
		"2.1, 2, 1",
		"4.6.0 NVIDIA 560.0, 4, 6",
		"3.3.0 - Build 27, 3, 3",
		"1.4, 1, 4"
	})
	@DisplayName("GL version parsing keeps the leading major.minor pair")
	void parseVersion_shouldReadLeadingPair(String version, int major, int minor) {
		assertArrayEquals(new int[] {major, minor}, HdCapabilities.parseVersion(version));
	}

	@Test
	@DisplayName("malformed version strings fall back to 0.0")
	void parseVersion_shouldFallBackWhenMissing() {
		assertArrayEquals(new int[] {0, 0}, HdCapabilities.parseVersion(null));
		assertArrayEquals(new int[] {0, 0}, HdCapabilities.parseVersion(""));
		assertArrayEquals(new int[] {0, 0}, HdCapabilities.parseVersion("OpenGL"));
	}

	@Test
	@DisplayName("extension lookup matches whole tokens only")
	void hasExtension_shouldMatchWholeTokens() {
		String extensions = "GL_ARB_shader_objects GL_ARB_vertex_shader GL_EXT_framebuffer_object";
		assertTrue(HdCapabilities.hasExtension(extensions, "GL_ARB_shader_objects"));
		assertTrue(HdCapabilities.hasExtension(extensions, "GL_EXT_framebuffer_object"));
		assertFalse(HdCapabilities.hasExtension(extensions, "GL_ARB_shader"));
		assertFalse(HdCapabilities.hasExtension(null, "GL_ARB_shader_objects"));
	}

	@Test
	@DisplayName("no capabilities gate every feature off")
	void none_shouldSupportNothing() {
		assertFalse(HdCapabilities.NONE.supportsGpuShaders());
		for (HdFeature feature : HdFeature.values()) {
			assertFalse(HdCapabilities.NONE.supports(feature));
		}
	}

	@Test
	@DisplayName("terrain, models and water need shaders; shadows also need framebuffer and depth")
	void supports_shouldGateShadowsOnFramebufferAndDepth() {
		HdCapabilities shadersOnly = new HdCapabilities(2, 1, true, true, true, false, false, false, false);
		assertTrue(shadersOnly.supportsGpuShaders());
		assertTrue(shadersOnly.supports(HdFeature.TERRAIN));
		assertTrue(shadersOnly.supports(HdFeature.MODELS));
		assertTrue(shadersOnly.supports(HdFeature.WATER));
		assertTrue(shadersOnly.supports(HdFeature.LIGHTS));
		assertFalse(shadersOnly.supports(HdFeature.SHADOWS));

		HdCapabilities noFragment = new HdCapabilities(2, 1, true, true, false, true, true, false, false);
		assertFalse(noFragment.supportsGpuShaders());
		assertFalse(noFragment.supports(HdFeature.TERRAIN));
		assertFalse(noFragment.supports(HdFeature.SHADOWS));
		assertFalse(noFragment.supports(HdFeature.LIGHTS));

		HdCapabilities full = new HdCapabilities(4, 6, true, true, true, true, true, true, true);
		assertTrue(full.supports(HdFeature.SHADOWS));
	}
}
