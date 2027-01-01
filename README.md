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
