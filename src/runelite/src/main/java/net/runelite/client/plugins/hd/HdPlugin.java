package net.runelite.client.plugins.hd;

import com.GameClient;
import com.google.inject.Provides;
import com.jagex.game.runetek5.client.render.hd.HdSettings;
import javax.inject.Inject;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

/**
 * Opt-in 117 HD plugin. It only publishes immutable settings; the client
 * applies them on the render thread at the next frame boundary and falls back
 * to stock rendering on unsupported contexts.
 */
@PluginDescriptor(
	name = "117 HD",
	description = "Terrain and model lighting, water reflections and directional shadows",
	tags = {"hd", "117", "graphics", "render", "shader"},
	enabledByDefault = false,
	loadWhenOutdated = true
)
public class HdPlugin extends Plugin
{
	@Inject
	private GameClient client;

	@Inject
	private HdConfig config;

	@Provides
	HdConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(HdConfig.class);
	}

	@Override
	protected void startUp()
	{
		apply(true);
	}

	@Override
	protected void shutDown()
	{
		apply(false);
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (HdConfig.GROUP.equals(event.getGroup()))
		{
			apply(true);
		}
	}

	private void apply(boolean enabled)
	{
		client.requestHdSettings(settingsFrom(config, enabled));
	}

	static HdSettings settingsFrom(HdConfig config, boolean enabled)
	{
		return new HdSettings(
			enabled,
			config.terrainShading(),
			config.modelShading(),
			config.water(),
			config.shadows(),
			config.sunStrength(),
			config.ambientStrength(),
			config.groundTextures(), config.bloom(), config.colorGrading(), config.fxaa(), config.quality(),
			config.pointLights(), config.pointLightStrength(), config.ambientOcclusion(), config.volumetricSunlight(), config.sky(),
			config.customFogColor() ? config.fogColor().getRGB() & 0xffffff : HdSettings.NATIVE_FOG, config.groundMist(),
			config.cloudShadows(), config.rain(), config.caustics(), config.lightning(),
			config.waterSpecularReflections(), config.seasonalTheme(), config.seasonalHemisphere(),
			config.depthOfField(), config.brightness(), config.saturation(), config.contrast(), config.snowfall());
	}
}
