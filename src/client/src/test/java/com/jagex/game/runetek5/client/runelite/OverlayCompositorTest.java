package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The compositor draws overlays into an image the GL frame uploads, so the
 * image has to be a real ARGB surface whose pixels are the buffer that gets
 * uploaded, and the whole thing has to cost nothing while the shell is off.
 */
class OverlayCompositorTest {

	@Test
	void boundsMatchReferenceAcrossSparseAndDenseFrames() {
		java.util.Random random = new java.util.Random(592);
		for (int w = 1; w <= 67; w++) {
			for (int density : new int[] {0, 1, 10, 50, 100}) {
				int h = 1 + random.nextInt(33);
				int[] pixels = new int[w * h];
				int left = w, top = h, right = -1, bottom = -1;
				for (int i = 0; i < pixels.length; i++) {
					pixels[i] = random.nextInt() & 0xffffff;
					if (random.nextInt(100) >= density) continue;
					pixels[i] |= 0x01000000;
					left = Math.min(left, i % w);
					top = Math.min(top, i / w);
					right = Math.max(right, i % w);
					bottom = Math.max(bottom, i / w);
				}
				assertArrayEquals(right < 0 ? null : new int[] {left, top, right, bottom},
						OverlayCompositor.contentBounds(pixels, w, h));
			}
		}
	}

	@AfterEach
	void reset() {
		RuneLiteBootstrap.stop();
		ShellCallbacks.resetForTest();
		OverlayCompositor.resetForTest();
	}

	@Test
	@DisplayName("compositing does nothing at all while the shell is off")
	void compose_shouldBeInertWhileOff() {
		RuneLiteBootstrap.stop();

		assertDoesNotThrow(() -> OverlayCompositor.compose(null));

		assertAll(
			() -> assertNull(OverlayCompositor.surfaceForTest(), "no image is allocated off the stock path"),
			() -> assertNull(OverlayCompositor.pixelsForTest(), "no pixel buffer is allocated off the stock path")
		);
	}

	@Test
	@DisplayName("the scene and interface seams do nothing at all while the shell is off")
	void seams_shouldBeInertWhileOff() {
		RuneLiteBootstrap.stop();

		assertAll(
			() -> assertDoesNotThrow(() -> OverlayCompositor.composeScene(null)),
			() -> assertDoesNotThrow(() -> OverlayCompositor.composeAboveOverheads(null)),
			() -> assertDoesNotThrow(() -> OverlayCompositor.composeInterface(null, 548)),
			() -> assertNull(OverlayCompositor.surfaceForTest(), "a seam allocates nothing off the stock path"),
			() -> assertNull(OverlayCompositor.pixelsForTest(), "a seam buffers nothing off the stock path")
		);
	}

	@Test
	@DisplayName("a pass reports the region it painted, and leaves what it drew in the buffer")
	void paintPass_shouldReportThePaintedRegion() {
		int[] empty = OverlayCompositor.paintPass(32, 16, graphics -> {
		});
		int[] painted = OverlayCompositor.paintPass(32, 16, graphics -> {
			graphics.setColor(new Color(255, 0, 255, 200));
			graphics.fillRect(4, 5, 2, 2);
		});

		int pixel = OverlayCompositor.pixelsForTest()[5 * 32 + 4];
		assertAll(
			() -> assertNull(empty, "an empty layer has nothing to upload"),
			() -> assertArrayEquals(new int[] {4, 5, 5, 6}, painted,
				"the pass uploads and draws only the two-by-two rect it painted"),
			() -> assertEquals(200, pixel >>> 24, "the pass leaves its pixels in the uploaded buffer")
		);
	}

	@Test
	@DisplayName("the painted region excludes the frame's transparent margins")
	void contentBounds_shouldFindOnlyThePaintedPixels() {
		int[] empty = new int[16];
		int[] painted = new int[16];
		painted[1 * 4 + 2] = 0x0100FF00;

		assertAll(
			() -> assertNull(OverlayCompositor.contentBounds(empty, 4, 4), "a cleared layer is skipped"),
			() -> assertArrayEquals(new int[] {2, 1, 2, 1}, OverlayCompositor.contentBounds(painted, 4, 4),
				"one pixel is the whole region, at its own coordinates"),
			() -> assertNull(OverlayCompositor.contentBounds(null, 4, 4), "no buffer is no layer")
		);
	}

	@Test
	@DisplayName("the overlay surface is a transparent ARGB image of the frame size")
	void ensureSurface_shouldAllocateArgbSurface() {
		OverlayCompositor.ensureSurface(320, 200);

		BufferedImage surface = OverlayCompositor.surfaceForTest();

		assertAll(
			() -> assertEquals(320, surface.getWidth()),
			() -> assertEquals(200, surface.getHeight()),
			() -> assertTrue(surface.getColorModel().hasAlpha(), "an alpha image, not an opaque one"),
			() -> assertEquals(320 * 200, OverlayCompositor.pixelsForTest().length),
			() -> assertEquals(0, surface.getRGB(0, 0), "the surface starts fully transparent")
		);
	}

	@Test
	@DisplayName("drawing into the surface writes the buffer that is uploaded")
	void surface_shouldShareTheUploadedBuffer() {
		OverlayCompositor.ensureSurface(64, 32);

		Graphics2D graphics = OverlayCompositor.surfaceForTest().createGraphics();
		try {
			graphics.setColor(new Color(255, 0, 255, 220));
			graphics.fillRect(4, 6, 10, 8);
		} finally {
			graphics.dispose();
		}

		int pixel = OverlayCompositor.pixelsForTest()[6 * 64 + 4];
		int alpha = pixel >>> 24;
		assertAll(
			() -> assertEquals(220, alpha, "the drawn alpha reaches the uploaded buffer"),
			() -> assertEquals(0xff00ff, pixel & 0xffffff, "the drawn colour reaches the uploaded buffer")
		);
	}

	@Test
	@DisplayName("a resize replaces the surface with one of the new frame size")
	void ensureSurface_shouldFollowTheFrameSize() {
		OverlayCompositor.ensureSurface(320, 200);
		int[] first = OverlayCompositor.pixelsForTest();

		OverlayCompositor.ensureSurface(100, 50);

		assertAll(
			() -> assertEquals(100, OverlayCompositor.surfaceForTest().getWidth()),
			() -> assertEquals(50, OverlayCompositor.surfaceForTest().getHeight()),
			() -> assertEquals(100 * 50, OverlayCompositor.pixelsForTest().length),
			() -> assertNotSame(first, OverlayCompositor.pixelsForTest())
		);
	}

		@Test
	@DisplayName("the same frame size keeps the surface it already has")
	void ensureSurface_shouldReuseTheSameFrameSize()
	{
		OverlayCompositor.ensureSurface(80, 60);
		BufferedImage first = OverlayCompositor.surfaceForTest();

		OverlayCompositor.ensureSurface(80, 60);

		assertSame(first, OverlayCompositor.surfaceForTest(),
			"the surface is reused, not rebuilt, for an unchanged frame size");
	}

	@Test
	@DisplayName("the overlay texture clamps at its edge, because GL_CLAMP white-boxes a non-power-of-two canvas")
	void textureWrap_shouldClampToEdge()
	{
		// GL_CLAMP_TO_EDGE is the only wrap mode that makes a non-power-of-two
		// texture complete, and the canvas is essentially never one: with
		// GL_CLAMP the texture is incomplete, every sample reads back white, and
		// the painted region is drawn as a white box - a tooltip, and the gap
		// between two overlays, both covered by the same quad.
		final int clampToEdge = 0x812F;
		final int glClamp = 0x2900;

		assertEquals(clampToEdge, OverlayCompositor.textureWrapMode());
		assertTrue(OverlayCompositor.textureWrapMode() != glClamp,
			"GL_CLAMP on a non-power-of-two texture samples as solid white");
	}

	@Test
	@DisplayName("the overlay quad draws without scene fog, which would fill every overlay with the fog colour")
	void blit_shouldDisableSceneFog()
	{
		// GL_FOG is left enabled by the world; the quad is drawn with an identity
		// model view at eye z = 0, so linear fog would replace its texels with the
		// fog colour and every overlay would become a solid pale box.
		assertEquals(0x0B60, OverlayCompositor.fogEnable(), "GL_FOG (2912)");
	}

	@Test
	@DisplayName("the overlay quad switches off the other fixed-function texture units")
	void textureUnitCount_shouldClampTheUnitsItTouches()
	{
		// The client can leave extra texture units enabled, and fixed-function
		// combining then fills the overlay quad with their texture. The draw turns
		// them off, but unit 0 must stay on and a bad driver limit must be clamped.
		assertAll(
			() -> assertEquals(1, OverlayCompositor.textureUnitCount(0), "a zero limit touches no other unit"),
			() -> assertEquals(1, OverlayCompositor.textureUnitCount(1), "one unit means unit 0 only"),
			() -> assertEquals(4, OverlayCompositor.textureUnitCount(4), "four units switch off units 1 to 3"),
			() -> assertEquals(16, OverlayCompositor.textureUnitCount(4096), "an absurd limit is capped")
		);
	}

	@Test
	@DisplayName("an upload forces tightly packed rows, whatever the client left set")
	void tightUnpackState_shouldPackRows()
	{
		// The keys are GL_UNPACK_ROW_LENGTH, GL_UNPACK_SKIP_ROWS,
		// GL_UNPACK_SKIP_PIXELS and GL_UNPACK_ALIGNMENT, and the values are the
		// ones that read the gathered rows back exactly as they were written: a
		// stride or a skip left behind by the client's own uploads makes every
		// row after the first come from the wrong place.
		int[] state = OverlayCompositor.tightUnpackState();

		assertAll(
			() -> assertEquals(8, state.length, "four {pname, value} pairs"),
			() -> assertEquals(0x0CF2, state[0], "GL_UNPACK_ROW_LENGTH"),
			() -> assertEquals(0, state[1], "no row stride"),
			() -> assertEquals(0x0CF3, state[2], "GL_UNPACK_SKIP_ROWS"),
			() -> assertEquals(0, state[3], "no skipped rows"),
			() -> assertEquals(0x0CF4, state[4], "GL_UNPACK_SKIP_PIXELS"),
			() -> assertEquals(0, state[5], "no skipped pixels"),
			() -> assertEquals(0x0CF5, state[6], "GL_UNPACK_ALIGNMENT"),
			() -> assertEquals(4, state[7], "four-byte aligned rows")
		);
	}
}
