package net.runelite.client.plugins.mousehighlight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.util.List;

import com.GameClient;
import net.runelite.api.MenuEntry;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The mouse tooltip's rules, against the client's own menu entries.
 *
 * <p>Every case is one the live game produces: the array is the client's mini
 * menu in display order, so its last element is the entry under the cursor.
 */
class MouseHighlightOverlayTest
{
	private final TooltipManager tooltips = new TooltipManager();

	/**
	 * The facade with only the menu state a tooltip reads made settable; the
	 * rest of the client is stubbed, because the tooltip never asks it anything.
	 */
	private static final class FakeClient extends GameClient
	{
		private MenuEntry[] entries = new MenuEntry[0];
		private boolean menuOpen;
		private boolean tooltipDisplayed;

		@Override
		public MenuEntry[] getMenuEntries()
		{
			return entries;
		}

		@Override
		public boolean isMenuOpen()
		{
			return menuOpen;
		}

		@Override
		public boolean isTooltipDisplayed()
		{
			return tooltipDisplayed;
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
			return 512;
		}

		@Override
		public int getCanvasHeight()
		{
			return 334;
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

	private static final class TestConfig implements MouseHighlightConfig
	{
		private final boolean uiTooltip;

		private TestConfig(boolean uiTooltip)
		{
			this.uiTooltip = uiTooltip;
		}

		@Override
		public boolean uiTooltip()
		{
			return uiTooltip;
		}
	}

	private String render(FakeClient client)
	{
		return render(client, true);
	}

	private String render(FakeClient client, boolean uiTooltip)
	{
		// TooltipOverlay clears the list once it has drawn the frame's tooltips.
		tooltips.clear();
		return paint(client, uiTooltip);
	}

	private String paint(FakeClient client, boolean uiTooltip)
	{
		MouseHighlightOverlay overlay = new MouseHighlightOverlay(client, tooltips, new TestConfig(uiTooltip));
		BufferedImage image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try
		{
			overlay.render(graphics);
		}
		finally
		{
			graphics.dispose();
		}
		List<Tooltip> rendered = tooltips.getTooltips();
		return rendered.isEmpty() ? null : rendered.get(0).getText();
	}

	private static MenuEntry entry(String option, String target)
	{
		return entry(option, target, 3, 0, 0);
	}

	private static MenuEntry entry(String option, String target, int type, int param0, int param1)
	{
		MenuEntry entry = new MenuEntry();
		entry.setOption(option);
		entry.setTarget(target);
		entry.setType(type);
		entry.setParam0(param0);
		entry.setParam1(param1);
		return entry;
	}

	@Test
	@DisplayName("the entry under the cursor becomes the tooltip")
	void topEntryBecomesTheTooltip()
	{
		FakeClient client = new FakeClient();
		client.entries = new MenuEntry[] {entry("Walk here", ""), entry("Attack", "Goblin")};

		assertEquals("Attack Goblin", render(client));
	}

	@Test
	@DisplayName("an entry with no target is the option on its own")
	void targetlessOptionIsTheWholeTooltip()
	{
		FakeClient client = new FakeClient();
		client.entries = new MenuEntry[] {entry("Home", "")};

		assertEquals("Home", render(client));
	}

	@Test
	@DisplayName("options the client shows everywhere are not tooltipped")
	void trivialOptionsShowNothing()
	{
		for (String option : new String[] {"Walk here", "Cancel", "Continue", "Set heading"})
		{
			FakeClient client = new FakeClient();
			client.entries = new MenuEntry[] {entry(option, "")};

			assertNull(render(client), option + " should not be tooltipped");
		}
	}

	@Test
	@DisplayName("Move is hidden on a sliding piece and shown anywhere else")
	void moveIsHiddenOnlyOnSlidingPieces()
	{
		FakeClient piece = new FakeClient();
		piece.entries = new MenuEntry[] {entry("Move", "Sliding piece")};
		assertNull(render(piece));

		FakeClient goblin = new FakeClient();
		goblin.entries = new MenuEntry[] {entry("Move", "Goblin")};
		assertEquals("Move Goblin", render(goblin));
	}

	@Test
	@DisplayName("nothing is shown while the right-click menu is open")
	void openMenuShowsNothing()
	{
		FakeClient client = new FakeClient();
		client.entries = new MenuEntry[] {entry("Attack", "Goblin")};
		client.menuOpen = true;

		assertNull(render(client));
	}

	@Test
	@DisplayName("nothing is shown while the client is showing its own tooltip")
	void clientTooltipSuppressesTheOverlay()
	{
		FakeClient client = new FakeClient();
		client.entries = new MenuEntry[] {entry("Attack", "Goblin")};
		client.tooltipDisplayed = true;

		assertNull(render(client));
	}

	@Test
	@DisplayName("an empty menu shows nothing")
	void emptyMenuShowsNothing()
	{
		assertNull(render(new FakeClient()));
	}

	@Test
	@DisplayName("right-click-only entries are never tooltipped")
	void rightClickOnlyEntriesShowNothing()
	{
		for (int type : new int[] {1501, 1007})
		{
			FakeClient client = new FakeClient();
			client.entries = new MenuEntry[] {entry("Configure", "Goblin", type, 0, 0)};

			assertNull(render(client), "type " + type + " is right-click only");
		}
	}

	@Test
	@DisplayName("interface tooltips follow the config, world entries do not")
	void interfaceTooltipsFollowTheConfig()
	{
		int widgetId = 548 << 16 | 5;

		FakeClient widget = new FakeClient();
		widget.entries = new MenuEntry[] {entry("Deposit", "Coins", 57, 995, widgetId)};
		assertEquals("Deposit Coins", render(widget, true));
		assertNull(render(widget, false), "interface tooltips are off");

		FakeClient world = new FakeClient();
		world.entries = new MenuEntry[] {entry("Attack", "Goblin", 3, 0, 0)};
		assertEquals("Attack Goblin", render(world, false), "world actions are not interface tooltips");
	}

	@Test
	@DisplayName("the mouse tooltip goes in front of the other tooltips")
	void tooltipIsAddedInFront()
	{
		FakeClient client = new FakeClient();
		client.entries = new MenuEntry[] {entry("Attack", "Goblin")};
		tooltips.add(new Tooltip("infobox"));

		paint(client, true);

		assertEquals(2, tooltips.getTooltips().size());
		assertEquals("Attack Goblin", tooltips.getTooltips().get(0).getText());
		assertEquals("infobox", tooltips.getTooltips().get(1).getText());
	}
}
