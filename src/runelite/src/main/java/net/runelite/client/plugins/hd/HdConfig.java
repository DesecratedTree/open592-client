package net.runelite.client.plugins.hd;

import com.jagex.game.runetek5.client.render.hd.HdSettings;
import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.Range;

/** Settings for the opt-in 117 HD renderer port. */
@ConfigGroup(HdConfig.GROUP)
public interface HdConfig extends Config
{
	String GROUP = "hd";

	@ConfigItem(
		keyName = "terrainShading",
		name = "Terrain shading",
		description = "Shade opaque terrain layers with directional sunlight and ambient light.",
		position = 0
	)
	default boolean terrainShading()
	{
		return true;
	}

	@ConfigItem(
		keyName = "modelShading",
		name = "Model shading",
		description = "Shade textured opaque models with verified 592 materials; unknown models stay native.",
		position = 1
	)
	default boolean modelShading()
	{
		return false;
	}

	@ConfigItem(
		keyName = "water",
		name = "Water",
		description = "Animate water with sky reflections, shoreline foam and depth-based transparency.",
		position = 2
	)
	default boolean water()
	{
		return false;
	}

	@ConfigItem(
		keyName = "shadows",
		name = "Shadows",
		description = "Enable directional shadows. Point lights follow this switch by default.",
		position = 3
	)
	default boolean shadows()
	{
		return false;
	}

	@ConfigItem(
		keyName = "sunStrength",
		name = "Sun strength (percent)",
		description = "Directional light strength from 0 to 200 percent.",
		position = 4
	)
	default int sunStrength()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "ambientStrength",
		name = "Ambient strength (percent)",
		description = "Ambient fill light from 0 to 200 percent.",
		position = 5
	)
	default int ambientStrength()
	{
		return 100;
	}

	@ConfigItem(keyName = "groundTextures", name = "HD ground textures", position = 6,
		description = "Use the upstream gravel, rock and concrete maps on matching terrain layers.")
	default boolean groundTextures()
	{
		return true;
	}

	@ConfigItem(keyName = "bloom", name = "Bloom", position = 7,
		description = "Add a soft glow around bright highlights in the world.")
	default boolean bloom()
	{
		return false;
	}

	@ConfigItem(keyName = "colorGrading", name = "Color grading", position = 8,
		description = "Apply gentle contrast and saturation to the world.")
	default boolean colorGrading()
	{
		return false;
	}

	@ConfigItem(keyName = "fxaa", name = "Anti-aliasing (FXAA)", position = 9,
		description = "Smooth high-contrast world edges. Works alongside native MSAA.")
	default boolean fxaa()
	{
		return false;
	}

	@ConfigItem(keyName = "pointLights", name = "Point lights", position = 11,
		description = "Use nearby scene lights, independently or with shadows.")
	default HdSettings.PointLights pointLights()
	{
		return HdSettings.PointLights.FOLLOW_SHADOWS;
	}

	@Range(min = 0, max = 200)
	@ConfigItem(keyName = "pointLightStrength", name = "Point light strength", position = 12,
		description = "HD local light intensity in percent. Zero disables the HD contribution.")
	default int pointLightStrength()
	{
		return 100;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "ambientOcclusion", name = "Ambient occlusion", position = 13,
		description = "Darken creases and contact points in the world. Try 50 for subtle shading. Zero disables it.")
	default int ambientOcclusion()
	{
		return 0;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "volumetricSunlight", name = "Volumetric sunlight", position = 14,
		description = "Scatter sunlight through gaps in outdoor shadows. Requires shadows. Zero disables it.")
	default int volumetricSunlight()
	{
		return 0;
	}

	@ConfigItem(keyName = "sky", name = "Sky", position = 15,
		description = "Outdoor sky and reflections. Sunset and Moonlight also change scene lighting and fog.")
	default HdSettings.Sky sky()
	{
		return HdSettings.Sky.NATIVE;
	}

	@ConfigItem(keyName = "customFogColor", name = "Custom fog color", position = 16,
		description = "Override regional fog and horizon colors. Turn off to restore the native colors.")
	default boolean customFogColor()
	{
		return false;
	}

	@ConfigItem(keyName = "fogColor", name = "Fog color", position = 17,
		description = "Color of distance fog, ground mist and the sky horizon when Custom fog color is enabled.")
	default Color fogColor()
	{
		return new Color(0xADC4D6);
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "groundMist", name = "Ground mist", position = 18,
		description = "Add low-lying outdoor mist. Higher ground stays clearer. Zero disables it.")
	default int groundMist()
	{
		return 0;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "cloudShadows", name = "Cloud shadows", position = 19,
		description = "Dim direct sunlight under drifting clouds. Requires Cloudy sky. Zero disables the effect.")
	default int cloudShadows()
	{
		return 0;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "rain", name = "Rain", position = 20,
		description = "Outdoor rainfall intensity. Enable Water to see impact ripples. Zero disables rain.")
	default int rain()
	{
		return 0;
	}

	@ConfigItem(keyName = "waterSpecularReflections", name = "Water sun & moon reflections", position = 23,
		description = "Show a glittering sun or moon path on HD water. Requires Water. Turn off to remove the extra path.")
	default boolean waterSpecularReflections()
	{
		return true;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "lightning", name = "Lightning", position = 22,
		description = "Bright lightning strikes during outdoor rain. Needs Rain above zero and an HD terrain, model, water or sky pass. Higher values strike more often. Contains flashing lights. Zero disables it.")
	default int lightning()
	{
		return 0;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "caustics", name = "Water caustics", position = 21,
		description = "Moving sunlight on shallow outdoor riverbeds. Requires Water and a visible bottom.")
	default int caustics()
	{
		return 0;
	}

	@ConfigItem(keyName = "seasonalTheme", name = "Seasonal theme", position = 24,
		description = "Choose summer, autumn or winter colors, fog and snow. Automatic follows the UTC calendar. Summer keeps the normal look.")
	default HdSettings.SeasonalTheme seasonalTheme()
	{
		return HdSettings.SeasonalTheme.SUMMER;
	}

	@ConfigItem(keyName = "seasonalHemisphere", name = "Seasonal hemisphere", position = 25,
		description = "Choose which hemisphere the Automatic seasonal theme uses.")
	default HdSettings.SeasonalHemisphere seasonalHemisphere()
	{
		return HdSettings.SeasonalHemisphere.NORTHERN;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "depthOfField", name = "Depth of field", position = 26,
		description = "Soften distant scenery. Focus follows camera zoom. Higher values blur more. Zero disables it.")
	default int depthOfField()
	{
		return 0;
	}

	@Range(min = HdSettings.MIN_BRIGHTNESS, max = HdSettings.MAX_BRIGHTNESS)
	@ConfigItem(keyName = "brightness", name = "Brightness (percent)", position = 27,
		description = "Adjust world brightness with a gamma curve. 100 keeps the normal look. The interface is not changed.")
	default int brightness()
	{
		return 100;
	}

	@Range(min = HdSettings.MIN_SATURATION, max = HdSettings.MAX_SATURATION)
	@ConfigItem(keyName = "saturation", name = "Saturation (percent)", position = 28,
		description = "Adjust color strength in the world. Zero is grayscale. 100 keeps the normal look.")
	default int saturation()
	{
		return 100;
	}

	@Range(min = HdSettings.MIN_CONTRAST, max = HdSettings.MAX_CONTRAST)
	@ConfigItem(keyName = "contrast", name = "Contrast (percent)", position = 29,
		description = "Adjust the range between dark and bright tones in the world. 100 keeps the normal look.")
	default int contrast()
	{
		return 100;
	}

	@Range(min = 0, max = 100)
	@ConfigItem(keyName = "snowfall", name = "Snowfall", position = 30,
		description = "Snow replaces rain and builds up on exposed HD terrain. Set to zero to let fresh snow melt.")
	default int snowfall()
	{
		return 0;
	}

	@ConfigItem(keyName = "quality", name = "Rendering quality", position = 10,
		description = "Adjust bloom resolution, ambient occlusion, sunlight and depth of field samples, and the shadow caster limit.")
	default HdSettings.Quality quality()
	{
		return HdSettings.Quality.BALANCED;
	}
}
