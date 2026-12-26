package net.runelite.client.plugins.mousehighlight;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup("mousehighlight")
public interface MouseHighlightConfig extends Config
{
	@ConfigItem(
		position = 0,
		keyName = "uiTooltip",
		name = "Interface tooltips",
		description = "Whether or not tooltips are shown on interfaces."
	)
	default boolean uiTooltip()
	{
		return true;
	}

	@Range(min = -500, max = 500)
	@ConfigItem(
		position = 1,
		keyName = "tooltipXOffset",
		name = "Horizontal offset",
		description = "Pixels to shift the tooltip from the cursor. Negative values move it left."
	)
	default int tooltipXOffset()
	{
		return 0;
	}

	@Range(min = -500, max = 500)
	@ConfigItem(
		position = 2,
		keyName = "tooltipYOffset",
		name = "Vertical offset",
		description = "Pixels to shift the tooltip from the cursor. Negative values move it up."
	)
	default int tooltipYOffset()
	{
		return 0;
	}
}
