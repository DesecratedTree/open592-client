package net.runelite.client.plugins.gpu;

import com.jagex.game.runetek5.client.render.gpu.GpuSettings.AntiAliasingMode;
import com.jagex.game.runetek5.client.render.gpu.GpuSettings.SyncMode;
import com.jagex.game.runetek5.client.render.gpu.GpuSettings.ColorBlindMode;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

@ConfigGroup(GpuPluginConfig.GROUP)
public interface GpuPluginConfig extends Config
{
	String GROUP = "gpu";

	@ConfigItem(keyName = "colorBlindMode", name = "Colorblind mode", position = 8,
		description = "Adjust scene colours before interfaces and overlays on OpenGL 3+.")
	default ColorBlindMode colorBlindMode()
	{
		return ColorBlindMode.NONE;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "colorBlindIntensity", name = "Colorblind intensity", position = 9,
		description = "Strength of the colour correction in percent.")
	default int colorBlindIntensity()
	{
		return 100;
	}

	@Range(min = 1, max = 184)
	@ConfigItem(keyName = "drawDistance", name = "Draw distance", position = 0,
		description = "Tile radius, limited to the built 592 scene.")
	default int drawDistance()
	{
		return 50;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "fogDepth", name = "Fog depth", position = 1,
		description = "Distance in tiles over which the horizon fades. Zero keeps native fog.")
	default int fogDepth()
	{
		return 0;
	}

	@ConfigItem(keyName = "antiAliasingMode", name = "Anti-aliasing", position = 2,
		description = "Changing MSAA reloads the OpenGL scene.")
	default AntiAliasingMode antiAliasingMode()
	{
		return AntiAliasingMode.MSAA_2;
	}

	@Range(min = 1, max = 16)
	@ConfigItem(keyName = "anisotropicFilteringLevel", name = "Anisotropic filtering", position = 3,
		description = "Improve texture clarity at grazing angles.")
	default int anisotropicFilteringLevel()
	{
		return 1;
	}

	@ConfigItem(keyName = "brightTextures", name = "Bright textures", position = 4,
		description = "Brighten native material textures.")
	default boolean brightTextures()
	{
		return false;
	}

	@ConfigItem(keyName = "unlockFps", name = "Unlock FPS", position = 5,
		description = "Render above 50 FPS when the window has focus.")
	default boolean unlockFps()
	{
		return true;
	}

	@ConfigItem(keyName = "vsyncMode", name = "VSync mode", position = 6,
		description = "Synchronize on supported Windows drivers. Other platforms use the FPS target.")
	default SyncMode syncMode()
	{
		return SyncMode.OFF;
	}

	@Range(min = 1, max = 999)
	@ConfigItem(keyName = "fpsTarget", name = "FPS target", position = 7,
		description = "Foreground frame limit when unlocked without VSync.")
	default int fpsTarget()
	{
		return 60;
	}
}
