package com.jagex.game.runetek5.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class RendererLabelTest {

	@Test
	void highDetailIsTheOpenGlToolkit() {
		assertEquals(RendererLabel.OPENGL, RendererLabel.of(1));
		assertEquals("OpenGL", RendererLabel.of(1));
	}

	@Test
	void standardDetailIsAlsoAccelerated() {
		assertEquals(RendererLabel.OPENGL, RendererLabel.of(2));
	}

	@Test
	void safeModeIsTheJavaRenderer() {
		// 0 is safe mode and -1 is before the toolkit has been chosen.
		assertEquals(RendererLabel.SOFTWARE, RendererLabel.of(0));
		assertEquals(RendererLabel.SOFTWARE, RendererLabel.of(-1));
		assertEquals("Software", RendererLabel.SOFTWARE);
	}
}
