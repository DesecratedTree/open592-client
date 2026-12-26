package net.runelite.client.ui.overlay.tooltip;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.awt.Point;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Where a tooltip sits: the cursor, shifted by the Mouse Tooltips plugin's
 * offsets, kept on the canvas.
 *
 * <p>The vertical anchor is measured against the tooltip's size as drawn last
 * frame, so the same numbers are checked from both sides: above the cursor the
 * box's bottom edge is at the cursor, under it the box starts 24 pixels below.
 */
class TooltipOverlayTest
{
	/** The canvas the live client draws at, so the clamps are the real ones. */
	private static final int CANVAS_WIDTH = 856;
	private static final int CANVAS_HEIGHT = 529;
	private static final int UNDER_OFFSET = 24;

	/** A tooltip like the mouse tooltip's: one line of the small font. */
	private static final int WIDTH = 134;
	private static final int HEIGHT = 22;

	private static Point origin(int mouseX, int mouseY, boolean aboveCursor, int offsetX, int offsetY)
	{
		return TooltipOverlay.tooltipOrigin(CANVAS_WIDTH, CANVAS_HEIGHT, mouseX, mouseY,
			WIDTH, HEIGHT, aboveCursor, offsetX, offsetY);
	}

	@Test
	@DisplayName("with no offsets the tooltip is placed exactly as before")
	void zeroOffsetsKeepTheStockPlacement()
	{
		assertEquals(new Point(429, 259 - HEIGHT), origin(429, 259, true, 0, 0));
		assertEquals(new Point(429, 259 + UNDER_OFFSET), origin(429, 259, false, 0, 0));
	}

	@Test
	@DisplayName("the offsets shift the tooltip by exactly those pixels")
	void offsetsShiftByExactlyTheirPixels()
	{
		for (boolean above : new boolean[] {true, false})
		{
			final Point base = origin(429, 259, above, 0, 0);

			assertEquals(new Point(base.x + 17, base.y), origin(429, 259, above, 17, 0),
				"horizontal offset only moves x");
			assertEquals(new Point(base.x, base.y - 9), origin(429, 259, above, 0, -9),
				"a negative vertical offset moves the tooltip up");
			assertEquals(new Point(base.x - 5, base.y + 5), origin(429, 259, above, -5, 5));
		}
	}

	@Test
	@DisplayName("an offset cannot push the tooltip off an edge")
	void offsetsClampInsideTheCanvas()
	{
		// The cursor is at the origin of the canvas, so any negative offset would
		// leave it.
		assertEquals(new Point(0, 0), origin(0, 400, true, -20, -500));

		// And at the far corner, any positive one would.
		assertEquals(new Point(CANVAS_WIDTH - WIDTH, CANVAS_HEIGHT - HEIGHT),
			origin(CANVAS_WIDTH - 1, CANVAS_HEIGHT - 1, false, 500, 500));
	}

	@Test
	@DisplayName("a tooltip wider than the canvas sits at the left edge rather than off it")
	void oversizedTooltipClampsToTheEdge()
	{
		Point origin = TooltipOverlay.tooltipOrigin(100, 100, 40, 40, 134, 22, false, 0, 0);

		assertEquals(new Point(0, 64), origin);
	}
}
