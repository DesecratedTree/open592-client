package net.runelite.client.plugins.gpu;

import com.GameClient;
import com.google.inject.Provides;
import com.jagex.game.runetek5.client.render.gpu.GpuSettings;
import javax.inject.Inject;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@PluginDescriptor(
	name = "GPU",
	description = "Accelerate terrain rendering with cached OpenGL buffers and configure frame pacing",
	tags = {"graphics", "performance", "fps", "opengl"},
	enabledByDefault = false,
	loadWhenOutdated = true
)
public class GpuPlugin extends Plugin
{
	@Inject private GameClient client;
	@Inject private ConfigManager manager;
	@Inject private GpuPluginConfig config;

	@Provides
	GpuPluginConfig provideConfig(ConfigManager manager)
	{
		return manager.getConfig(GpuPluginConfig.class);
	}

	@Override
	protected void startUp()
	{
		client.setGpuDistanceWriter(tiles -> manager.setConfiguration(GpuPluginConfig.GROUP, "drawDistance", tiles));
		client.requestGpuSettings(settingsFrom(config));
	}

	@Override
	protected void shutDown()
	{
		client.setGpuDistanceWriter(null);
		client.requestGpuSettings(GpuSettings.OFF);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (GpuPluginConfig.GROUP.equals(event.getGroup()))
		{
			client.requestGpuSettings(settingsFrom(config));
		}
	}

	static GpuSettings settingsFrom(GpuPluginConfig config)
	{
		return new GpuSettings(true, config.drawDistance(), config.fogDepth(), config.anisotropicFilteringLevel(),
			config.brightTextures(), config.unlockFps(), config.fpsTarget(), config.syncMode(), config.antiAliasingMode(),
			config.colorBlindMode(), config.colorBlindIntensity());
	}
}
