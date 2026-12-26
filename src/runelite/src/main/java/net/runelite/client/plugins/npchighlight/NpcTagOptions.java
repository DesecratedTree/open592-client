package net.runelite.client.plugins.npchighlight;

import java.awt.Color;

/**
 * The render style of one highlighted NPC, and the per-NPC tag options stored
 * for it.
 *
 * <p>Upstream keeps a {@code tagstyle_<npcId>} and a {@code highlightcolor_<npcId>}
 * entry per NPC and offers them as "Tag style" and "Tag color" right-click
 * submenus. The ported menu has no submenus, so the two options are cycled
 * through by a single entry each; the stored values are the same.
 */
final class NpcTagOptions
{
	static final String STYLE_HULL = "hull";
	static final String STYLE_TILE = "tile";
	static final String STYLE_TRUE_TILE = "truetile";
	static final String STYLE_SW_TILE = "swtile";
	static final String STYLE_SW_TRUE_TILE = "swtruetile";
	static final String STYLE_OUTLINE = "outline";

	/** The style keys in the order the "Tag style" entry cycles through them. */
	static final String[] STYLE_KEYS =
	{
		STYLE_HULL, STYLE_TILE, STYLE_TRUE_TILE, STYLE_SW_TILE, STYLE_SW_TRUE_TILE, STYLE_OUTLINE
	};

	private static final String[] STYLE_NAMES =
	{
		"Hull", "Tile", "True tile", "South-west tile", "South-west true tile", "Outline"
	};

	/** The default colours upstream offers for a tagged NPC. */
	static final Color[] TAG_COLORS =
	{
		Color.RED, Color.GREEN, Color.BLUE, Color.YELLOW, Color.MAGENTA
	};

	private static final String[] COLOR_NAMES =
	{
		"Red", "Green", "Blue", "Yellow", "Magenta"
	};

	private final boolean hull;
	private final boolean tile;
	private final boolean trueTile;
	private final boolean southWestTile;
	private final boolean southWestTrueTile;
	private final boolean outline;

	private NpcTagOptions(boolean hull, boolean tile, boolean trueTile,
		boolean southWestTile, boolean southWestTrueTile, boolean outline)
	{
		this.hull = hull;
		this.tile = tile;
		this.trueTile = trueTile;
		this.southWestTile = southWestTile;
		this.southWestTrueTile = southWestTrueTile;
		this.outline = outline;
	}

	/**
	 * Resolves the style one NPC is drawn with: a per-NPC {@code tagstyle_<id>}
	 * overrides the global config for every style, exactly like upstream.
	 */
	static NpcTagOptions resolve(String tagStyle, boolean hull, boolean tile, boolean trueTile,
		boolean southWestTile, boolean southWestTrueTile, boolean outline)
	{
		if (tagStyle == null)
		{
			return new NpcTagOptions(hull, tile, trueTile, southWestTile, southWestTrueTile, outline);
		}

		return new NpcTagOptions(
			STYLE_HULL.equals(tagStyle),
			STYLE_TILE.equals(tagStyle),
			STYLE_TRUE_TILE.equals(tagStyle),
			STYLE_SW_TILE.equals(tagStyle),
			STYLE_SW_TRUE_TILE.equals(tagStyle),
			STYLE_OUTLINE.equals(tagStyle));
	}

	/** The next style in the cycle, and {@code null} (the config default) after the last. */
	static String nextStyle(String current)
	{
		if (current == null)
		{
			return STYLE_KEYS[0];
		}

		for (int i = 0; i < STYLE_KEYS.length; i++)
		{
			if (STYLE_KEYS[i].equals(current))
			{
				return i + 1 < STYLE_KEYS.length ? STYLE_KEYS[i + 1] : null;
			}
		}

		return STYLE_KEYS[0];
	}

	/** The next tag colour, and {@code null} (the config default) after the last. */
	static Color nextColor(Color current)
	{
		if (current == null)
		{
			return TAG_COLORS[0];
		}

		for (int i = 0; i < TAG_COLORS.length; i++)
		{
			if (TAG_COLORS[i].equals(current))
			{
				return i + 1 < TAG_COLORS.length ? TAG_COLORS[i + 1] : null;
			}
		}

		return TAG_COLORS[0];
	}

	static String styleName(String style)
	{
		if (style == null)
		{
			return "Default";
		}

		for (int i = 0; i < STYLE_KEYS.length; i++)
		{
			if (STYLE_KEYS[i].equals(style))
			{
				return STYLE_NAMES[i];
			}
		}

		return "Default";
	}

	static String colorName(Color color)
	{
		if (color == null)
		{
			return "Default";
		}

		for (int i = 0; i < TAG_COLORS.length; i++)
		{
			if (TAG_COLORS[i].equals(color))
			{
				return COLOR_NAMES[i];
			}
		}

		return color.getRGB() == 0 ? "Black" : "Custom";
	}

	boolean isHull()
	{
		return hull;
	}

	boolean isTile()
	{
		return tile;
	}

	boolean isTrueTile()
	{
		return trueTile;
	}

	boolean isSouthWestTile()
	{
		return southWestTile;
	}

	boolean isSouthWestTrueTile()
	{
		return southWestTrueTile;
	}

	boolean isOutline()
	{
		return outline;
	}
}
