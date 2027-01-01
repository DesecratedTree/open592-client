package com.jagex.game.runetek5.client.render.hd;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.Charset;

/** Loads the packaged 117 HD GLSL sources from the classpath. */
public final class HdShaderSource {

	public static final String TERRAIN_VERTEX = "net/runelite/client/plugins/hd/shaders/terrain.vert";

	public static final String TERRAIN_FRAGMENT = "net/runelite/client/plugins/hd/shaders/terrain.frag";

	public static final String MIRROR_VERTEX = "net/runelite/client/plugins/hd/shaders/mirror.vert";
	public static final String MIRROR_FRAGMENT = "net/runelite/client/plugins/hd/shaders/mirror.frag";
	public static final String WATER_VERTEX = "net/runelite/client/plugins/hd/shaders/water.vert";

	public static final String WATER_FRAGMENT = "net/runelite/client/plugins/hd/shaders/water.frag";

	public static final String MODEL_VERTEX = "net/runelite/client/plugins/hd/shaders/model.vert";

	public static final String MODEL_FRAGMENT = "net/runelite/client/plugins/hd/shaders/model.frag";

	public static final String SHADOW_VERTEX = "net/runelite/client/plugins/hd/shaders/shadow.vert";

	public static final String SHADOW_FRAGMENT = "net/runelite/client/plugins/hd/shaders/shadow.frag";

	public static final String SKY_FRAGMENT = "net/runelite/client/plugins/hd/shaders/sky.frag";
	public static final String POST_VERTEX = "net/runelite/client/plugins/hd/shaders/post.vert";

	public static final String POST_FRAGMENT = "net/runelite/client/plugins/hd/shaders/post.frag";

	private static final Charset UTF_8 = Charset.forName("UTF-8");

	private HdShaderSource() {
	}

	public static String load(String resource) throws IOException {
		ClassLoader loader = HdShaderSource.class.getClassLoader();
		InputStream stream = loader == null ? null : loader.getResourceAsStream(resource);
		if (stream == null) {
			throw new IOException("Missing shader resource: " + resource);
		}
		try {
			ByteArrayOutputStream output = new ByteArrayOutputStream();
			byte[] buffer = new byte[4096];
			int read;
			while ((read = stream.read(buffer)) != -1) {
				output.write(buffer, 0, read);
			}
			String source = new String(output.toByteArray(), UTF_8);
			if (source.contains("#include \"caustics.glsl\"")) {
				source = source.replace("#include \"caustics.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/caustics.glsl"));
			}
			if (source.contains("#include \"water_wakes.glsl\"")) {
				source = source.replace("#include \"water_wakes.glsl\"",
						"#define WAKE_LIMIT " + HdWaterWakes.LIMIT + "\n"
						+ load("net/runelite/client/plugins/hd/shaders/water_wakes.glsl"));
			}
			if (source.contains("#include \"water_contact.glsl\"")) {
				source = source.replace("#include \"water_contact.glsl\"",
						"#define MIRROR_SIZE " + HdWaterMirror.SIZE + ".0\n"
						+ load("net/runelite/client/plugins/hd/shaders/water_contact.glsl"));
			}
			if (source.contains("#include \"puddles.glsl\"")) {
				source = source.replace("#include \"puddles.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/puddles.glsl"));
			}
			if (source.contains("#include \"rain_ring.glsl\"")) {
				source = source.replace("#include \"rain_ring.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/rain_ring.glsl"));
			}
			if (source.contains("#include \"wet_ground.glsl\"")) {
				source = source.replace("#include \"wet_ground.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/wet_ground.glsl"));
			}
			if (source.contains("#include \"shelter.glsl\"")) {
				source = source.replace("#include \"shelter.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/shelter.glsl"));
			}
			if (source.contains("#include \"moonlight.glsl\"")) {
				source = source.replace("#include \"moonlight.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/moonlight.glsl"));
			}
			if (source.contains("#include \"lightning.glsl\"")) {
				source = source.replace("#include \"lightning.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/lightning.glsl"));
			}
			if (source.contains("#include \"clouds.glsl\"")) {
				String scale = "#define CLOUD_SCALE (1.0 / vec2(" + HdCloudShadows.X_TILES * 128
						+ ".0, " + HdCloudShadows.Z_TILES * 128 + ".0))\n";
				source = source.replace("#include \"clouds.glsl\"",
						scale + load("net/runelite/client/plugins/hd/shaders/clouds.glsl"));
			}
			if (source.contains("#include \"atmosphere.glsl\"")) {
				source = source.replace("#include \"atmosphere.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/atmosphere.glsl"));
			}
			if (source.contains("#include \"scenery_snow.glsl\"")) {
				source = source.replace("#include \"scenery_snow.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/scenery_snow.glsl"));
			}
			if (source.contains("#include \"season_ground.glsl\"")) {
				source = source.replace("#include \"season_ground.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/season_ground.glsl"));
			}
			if (source.contains("#include \"water_specular.glsl\"")) {
				source = source.replace("#include \"water_specular.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/water_specular.glsl"));
			}
			if (source.contains("#include \"light_grid.glsl\"")) {
				source = source.replace("#include \"light_grid.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/light_grid.glsl"));
			}
			if (source.contains("#include \"point_light.glsl\"")) {
				source = source.replace("#include \"point_light.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/point_light.glsl"));
			}
			if (source.contains("#include \"depth_of_field.glsl\"")) {
				source = source.replace("#include \"depth_of_field.glsl\"",
						"#define DOF_MAX_SAMPLES " + HdDepthOfField.MAX_SAMPLES + "\n"
						+ load("net/runelite/client/plugins/hd/shaders/depth_of_field.glsl"));
			}
			if (source.contains("#include \"shadow_depth.glsl\"")) {
				source = source.replace("#include \"shadow_depth.glsl\"",
						load("net/runelite/client/plugins/hd/shaders/shadow_depth.glsl"));
			}
			if (source.contains("#include \"shadow_filter.glsl\"")) {
				String filter = load("net/runelite/client/plugins/hd/shaders/shadow_filter.glsl");
				return source.replace("#include \"shadow_filter.glsl\"",
						"#define SHADOW_SIZE " + HdShadowMap.SIZE + ".0\n" + filter);
			}
			return source;
		} finally {
			stream.close();
		}
	}
}
