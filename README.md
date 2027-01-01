# Open592 Client

A Java client for RuneScape revision 592 with a RuneLite-based interface, GPU rendering, and optional 117 HD lighting, shadows, and water reflections.

## Run the client

Install JDK 8 and Gradle 8.14.6. From the repository root, run the client against a compatible server. The default address is `127.0.0.1:43594`.

```sh
gradle runClient
```

For rs-majula, check `server.host` and `server.port` in [config/majula.properties](config/majula.properties), then run the Majula profile.

```sh
gradle runMajula
```

## Sky

In **117 HD → Sky**, choose **Clear** for a sunlit gradient or **Cloudy** for drifting clouds. Both follow the camera and use the region’s horizon color. Enable **Water** to reflect the same sky between scenery reflections.

**Native** is the default. Interiors, underwater views, and areas with custom skyboxes keep their original backgrounds.

### Water sun and moon reflections

Enable **117 HD → Water**; **Water sun & moon reflections** is on by default. Sunlight forms a warm, sharp path across rippled water. **Moonlight** forms a wider, cool blue path. **Clear** skies give the strongest sun path; clouds in **Cloudy** and **Sunset** partly hide it.

The effect works outdoors. Interiors, underwater views, and scenes with their own skybox skip the moonlight path. Turn the option off to remove the extra path.

### Sunset and Moonlight

Choose **Sunset** for a low orange sun and drifting clouds or **Moonlight** for a starry sky and cool blue lighting. Both presets change outdoor HD lighting, shadows, fog, and reflections. Your custom fog color takes priority. Select **Clear**, **Cloudy**, or **Native** to restore regional lighting.

### Cloud shadows

Choose **Cloudy** or **Sunset** and try **Cloud shadows** at **40**. Moving clouds soften direct sunlight on HD terrain, shaded models, water, and reflections. Higher values block more sunlight. Local lights and ambient lighting keep their original strength.

The effect works independently of **Shadows**. Set the slider to **0** (the default) to restore the original sky and lighting. Clear, Moonlight, and native skyboxes ignore the slider.

## Seasonal themes

In **117 HD → Seasonal theme**, choose **Summer** (default), **Autumn**, **Winter**, or **Automatic**. Summer keeps the normal colors. Autumn adds warm golden fog and drier grass and paths. Winter immediately covers exposed HD terrain with snow, even with **Snowfall** at zero. Grass holds more snow than stone. Steep banks, sheltered ground and water stay clear. HD water reflections show the same cover.

**Snowfall** controls falling flakes and fresh accumulation in any season. At 100, full coverage takes about 45 seconds. Set it to zero to melt fresh snow over a minute. Rain speeds up melting, and Winter keeps its base layer. Snowfall takes priority over rain and lightning. Fresh snow lasts for the current HD session.

Walking or running on snow leaves up to 12 alternating boot prints. Visible NPCs on your plane share another 12 prints. Prints fade over 16 seconds in clear weather or 4 seconds in heavy snow. Snow thins gradually along canopy edges.

**Automatic** uses the UTC calendar: September to November is Autumn, December to February is Winter, and March to August is Summer. **Seasonal hemisphere** shifts these months by six for the southern hemisphere. Seasonal ground cover needs **Terrain shading**. **Sunset** and **Moonlight** sky presets take priority over the seasonal lighting and fog palette, but snow and autumn ground colors still apply. Your custom fog color still wins. Enable **Model shading** for snow on exposed roof slopes, tree crowns and other upward-facing scenery. Characters and steep trunks stay clear.

## Depth of field

In **117 HD → Depth of field**, set a value above **0** (try **50**) to soften distant scenery. Higher values blur more. The focus point follows camera zoom, so nearby scenery stays sharp. The effect uses the shared world depth buffer and HD post resolve. Rendering quality uses 5, 8, or 12 blur samples. Set it to **0** (the default) to restore the sharp image. Frames without a supported depth buffer skip the effect.

## Color adjustments

In **117 HD**, use **Brightness (percent)**, **Saturation (percent)**, and **Contrast (percent)** to tune the world image. Each slider starts at **100** and keeps the normal look at that value. **Brightness** uses a gamma curve; values above **100** brighten the world and values below **100** darken it. **Saturation** at **0** turns the world grayscale. **Contrast** spreads or flattens light and dark tones around mid-gray. The controls run in the HD post resolve, never change the interface, and return to the stock image when all three are **100**.

## Water caustics

Enable **117 HD → Water** and try **Water caustics** at **65**. Moving patterns of sunlight appear on visible riverbeds in shallow outdoor water. Cloud shadows and dynamic shadows soften the light. Flat water without depth data, interiors, and deep water skip the effect. Set the slider to **0** (the default) to disable it.

## Player and NPC wakes

With **117 HD → Water** enabled, moving players and NPCs leave short trails of expanding ripples in shallow water. The ripples fade over 1.25 seconds. Standing still or crossing a raised bridge creates no new ripples. The effect uses level water tiles and keeps up to 12 ripples visible at once.

## Projectile splashes

With **117 HD → Water** enabled, a visible projectile crossing a level water surface from above creates a brief splash of foam and two expanding rings. Shots that stay above the water leave it undisturbed. Splashes share the 12-event limit with player and NPC wakes.

## Waterline foam

Enable **117 HD → Water** to see foam and moving crests around bridge supports and other objects at the waterline. Try the Wizards’ Tower causeway near **(3113, 3180)**. The effect uses visible geometry in the planar reflection, works in dry weather, and fades with distance.

## Rain

Try **117 HD → Rain** at **45** for outdoor showers. Raise the slider for heavier rain or set it to **0** (the default) to turn it off. Enable **Water** for expanding ripples. Rain works with any sky setting.

Rain stops at roof tiles, upper floors, and bridge decks, even when the camera hides a roof. Sheltered water stays free of rain ripples. The client also skips rain in interiors and underwater. Cover follows tile boundaries, so partially covered tiles and decorative awnings can be approximate.

With terrain shading enabled, rain darkens exposed ground. Stone and paths catch highlights from the sun and nearby lights. Dirt darkens more and grass stays mostly matte. Water reflections also show the darker ground. Set **Rain** to **0** to restore dry surfaces immediately.

Try **Rain** at **80** with **Cloudy** skies for shallow puddles with animated raindrop rings. Puddles form on flat, exposed stone above **25**, paths above **35**, and dirt above **55**. Grass stays puddle-free. Puddles reflect the HD sky or use the fog color on Native. They respond immediately to the slider.

## Lightning

Enable **Rain** (any value above **0**; try **45**), then raise **Lightning** to **50**. Bright strikes light the sky, clouds, terrain, models, water, and reflections. Custom skies also show a jagged bolt. Higher values make strikes more frequent and brighter. At least one HD effect must draw the world: **Terrain shading** is on by default, or enable **Model shading**, **Water**, or a custom **Sky**.

Lightning only flashes outdoors while rain is falling. Interiors, underwater views, and scenes with no rain stay dark. Strikes are spaced so no more than three flashes occur in one second. Lightning contains flashing lights; turn it off if bright flashes bother you. Set **Lightning** to **0** (the default) to turn it off.

## Fog and ground mist

In **117 HD**, enable **Custom fog color** and pick a **Fog color**. The color applies to distance fog, the horizon, and ground mist. Turn off the override to restore the current region’s color. Underwater fog keeps its native color.

Try **Ground mist** at **35** for a low outdoor haze. It uses the terrain height beneath the camera as its reference, shares the depth capture with ambient occlusion, and works with either regional or custom colors. Set it to **0** (the default) to disable it.

## Ambient occlusion

Open **117 HD → Ambient occlusion** and try **50** for contact shading around walls, steps, and scenery. Set it to **0** (the default) to turn it off. Rendering quality controls the number of depth samples. Performance uses 6, Balanced uses 10, and High uses 16.

The effect runs before overlays and only uses geometry visible on screen. It skips frames with unsupported depth buffers or when the combined post-processing targets would exceed 64 MiB.

## Volumetric sunlight

Enable **Shadows** and either terrain or model shading in **117 HD**, then set **Volumetric sunlight** to **35**. Outdoor sunlight scatters through gaps in the shadow map. Set the slider to **0** (the default) to turn it off.

Performance, Balanced, and High sample each camera ray 6, 10, and 16 times respectively. Higher settings reduce grain around light shafts. The effect shares the depth buffer and memory limit with ambient occlusion.

## Build and test

```sh
gradle test :compileClientJava
gradle clientJar
```

The second command creates `client-current.jar` in the repository root.
