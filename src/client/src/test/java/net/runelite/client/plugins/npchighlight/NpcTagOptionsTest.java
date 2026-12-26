package net.runelite.client.plugins.npchighlight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.awt.Color;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NpcTagOptionsTest
{
	@Test
	@DisplayName("without a tag style the global config decides every style")
	void withoutTagStyleTheConfigDecides()
	{
		NpcTagOptions options = NpcTagOptions.resolve(null, true, false, true, false, false, true);

		assertTrue(options.isHull());
		assertFalse(options.isTile());
		assertTrue(options.isTrueTile());
		assertFalse(options.isSouthWestTile());
		assertFalse(options.isSouthWestTrueTile());
		assertTrue(options.isOutline());
	}

	@Test
	@DisplayName("a tag style replaces the global config with exactly that one style")
	void tagStyleOverridesTheConfig()
	{
		for (String style : NpcTagOptions.STYLE_KEYS)
		{
			NpcTagOptions options = NpcTagOptions.resolve(style, true, true, true, true, true, true);

			assertEquals(NpcTagOptions.STYLE_HULL.equals(style), options.isHull(), style);
			assertEquals(NpcTagOptions.STYLE_TILE.equals(style), options.isTile(), style);
			assertEquals(NpcTagOptions.STYLE_TRUE_TILE.equals(style), options.isTrueTile(), style);
			assertEquals(NpcTagOptions.STYLE_SW_TILE.equals(style), options.isSouthWestTile(), style);
			assertEquals(NpcTagOptions.STYLE_SW_TRUE_TILE.equals(style), options.isSouthWestTrueTile(), style);
			assertEquals(NpcTagOptions.STYLE_OUTLINE.equals(style), options.isOutline(), style);
		}
	}

	@Test
	@DisplayName("the tag style cycle visits every style and then goes back to the config")
	void tagStyleCycleVisitsEveryStyle()
	{
		String style = null;
		for (String expected : NpcTagOptions.STYLE_KEYS)
		{
			style = NpcTagOptions.nextStyle(style);
			assertEquals(expected, style);
		}

		assertNull(NpcTagOptions.nextStyle(style));
	}

	@Test
	@DisplayName("the tag colour cycle visits every colour and then goes back to the config")
	void tagColorCycleVisitsEveryColor()
	{
		Color color = null;
		for (Color expected : NpcTagOptions.TAG_COLORS)
		{
			color = NpcTagOptions.nextColor(color);
			assertEquals(expected, color);
		}

		assertNull(NpcTagOptions.nextColor(color));
	}

	@Test
	@DisplayName("the menu says Default when nothing is set")
	void namesDefaultForUnsetOptions()
	{
		assertEquals("Default", NpcTagOptions.styleName(null));
		assertEquals("Default", NpcTagOptions.colorName(null));
		assertEquals("Tile", NpcTagOptions.styleName(NpcTagOptions.STYLE_TILE));
		assertEquals("Red", NpcTagOptions.colorName(Color.RED));
		assertNotNull(NpcTagOptions.nextStyle("not a style"));
	}
}
