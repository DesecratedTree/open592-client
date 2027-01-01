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

### Cloud shadows

Choose **Cloudy** and try **Cloud shadows** at **40**. Moving clouds soften direct sunlight on HD terrain, shaded models, water, and reflections. Higher values block more sunlight. Local lights and ambient lighting keep their original strength.

The effect works independently of **Shadows**. Set the slider to **0** (the default) to restore the original sky and lighting. Clear skies and native skyboxes ignore the slider.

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
