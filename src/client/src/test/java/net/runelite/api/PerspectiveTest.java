package net.runelite.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.GameClient;
import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.geom.Rectangle2D;
import java.awt.image.BufferedImage;
import net.runelite.api.coords.LocalPoint;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Where a name above an NPC lands on the canvas.
 *
 * <p>The overlay asks for the text location of the NPC's tile raised by 125
 * local units ({@code npc.getHeight() + 125}); this pins the two things that
 * can silently break that: the client projection is the one that positions the
 * name, and the name is centred horizontally on the projected point.
 */
class PerspectiveTest
{
	/**
	 * The facade with only the projection a text location reads made settable;
	 * the rest of the client is stubbed, because the projection never asks it
	 * anything else.
	 */
	private static final class FakeClient extends GameClient
	{
		private Point projected;
		private int projectedHeight;

		@Override
		public Point projectLocalToCanvas(int localX, int localY, int height)
		{
			projectedHeight = height;
			return projected;
		}

		@Override
		public boolean hasNativeProjection()
		{
			return true;
		}

		@Override
		public byte[][][] getTileSettings()
		{
			return new byte[0][][];
		}

		@Override
		public int[][][] getTileHeights()
		{
			return new int[0][][];
		}

		@Override
		public int getPlane()
		{
			return 0;
		}

		@Override
		public int getBaseX()
		{
			return 0;
		}

		@Override
		public int getBaseY()
		{
			return 0;
		}

		@Override
		public boolean isInInstancedRegion()
		{
			return false;
		}

		@Override
		public int[][][] getInstanceTemplateChunks()
		{
			return new int[0][][];
		}

		@Override
		public int[][] getCollisionMaps(int plane)
		{
			return new int[0][];
		}

		@Override
		public Canvas getCanvas()
		{
			return null;
		}

		@Override
		public int getCanvasWidth()
		{
			return 765;
		}

		@Override
		public int getCanvasHeight()
		{
			return 503;
		}

		@Override
		public Dimension getRealDimensions()
		{
			return new Dimension(getCanvasWidth(), getCanvasHeight());
		}

		@Override
		public void invalidateStretching(boolean resize)
		{
		}

		@Override
		public void setAnimationSmoothingEnabled(boolean state)
		{
		}

		@Override
		public boolean isAnimationSmoothingEnabled()
		{
			return false;
		}

		@Override
		public void setDetachedRendererEnabled(boolean enabled)
		{
		}

		@Override
		public void setDetachedRendererFpsTarget(int fps)
		{
		}

		@Override
		public void setAfkSaverEnabled(boolean enabled)
		{
		}

		@Override
		public void setAfkSaverGracePackets(int packets)
		{
		}

		@Override
		public void setShowFpsOverlay(boolean show)
		{
		}

		@Override
		public void setRenderDistance(int tiles)
		{
		}

		@Override
		public void setFogScale(int percent)
		{
		}

		@Override
		public void setCullingDisabled(boolean disabled)
		{
		}

		@Override
		public void setCullingDistance(int tiles)
		{
		}

		@Override
		public void setDrawRadiusScale(int percent)
		{
		}

		@Override
		public void setClampFogToBuiltMap(boolean clamp)
		{
		}

		@Override
		public void setViewCullingDisabled(boolean disabled)
		{
		}

		@Override
		public void setHideUpperFloors(boolean hide)
		{
		}

		@Override
		public void setZoom(int offset)
		{
		}

		@Override
		public void setFogColour(int rgb)
		{
		}

		@Override
		public void forceSceneRebuild()
		{
		}

		@Override
		public int getLocalPlayerLocalX()
		{
			return -1;
		}

		@Override
		public int getLocalPlayerLocalY()
		{
			return -1;
		}

		@Override
		public int getLocalPlayerSceneX()
		{
			return -1;
		}

		@Override
		public int getLocalPlayerSceneY()
		{
			return -1;
		}

		@Override
		public int getLocalPlayerSize()
		{
			return 1;
		}

		@Override
		public boolean hasLocalPlayer()
		{
			return false;
		}

		@Override
		public boolean isClientThread()
		{
			return true;
		}
	}

	private final FakeClient client = new FakeClient();
	private BufferedImage image;
	private Graphics2D graphics;

	@BeforeEach
	void setUp()
	{
		image = new BufferedImage(765, 503, BufferedImage.TYPE_INT_ARGB);
		graphics = image.createGraphics();
	}

	@AfterEach
	void tearDown()
	{
		graphics.dispose();
	}

	private Point nameLocation(String text, int zOffset)
	{
		return Perspective.getCanvasTextLocation(client, graphics, new LocalPoint(3200, 3200), text, zOffset);
	}

	@Test
	@DisplayName("a name is centred horizontally on the projected point")
	void nameIsCentredOnTheProjectedPoint()
	{
		client.projected = new Point(200, 150);

		Point location = nameLocation("Goblin", 125);

		Rectangle2D bounds = graphics.getFontMetrics().getStringBounds("Goblin", graphics);
		assertNotNull(location);
		assertEquals(200 - (int) (bounds.getWidth() / 2), location.getX());
		assertEquals(150, location.getY());
	}

	@Test
	@DisplayName("the name is projected at the tile height raised by the offset")
	void nameIsProjectedAtTheRaisedHeight()
	{
		client.projected = new Point(200, 150);

		nameLocation("Goblin", 125);

		// The tile under the NPC has height 0 here, and the offset is subtracted,
		// which is the direction that raises a point in the client's convention.
		assertEquals(-125, client.projectedHeight);
	}

	@Test
	@DisplayName("an NPC with no name draws no name")
	void noTextDrawsNothing()
	{
		client.projected = new Point(200, 150);

		assertNull(nameLocation(null, 125));
		// nothing was even projected for it
		assertEquals(0, client.projectedHeight);
	}

	@Test
	@DisplayName("a point the client will not project is not named")
	void unprojectablePointDrawsNothing()
	{
		client.projected = null;

		assertNull(nameLocation("Goblin", 125));
	}
}
