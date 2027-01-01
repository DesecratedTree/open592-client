package com.jagex.game.runetek5.client.render.hd;

import java.io.IOException;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HdCloudShadowsTest {
	private static HdSettings settings(int strength) {
		return new HdSettings(true, true, true, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, HdSettings.Sky.CLOUDY, -1, 0, strength);
	}

	@Test
	void legacyProfilesOptOutAndStrengthIsBounded() {
		HdSettings old = new HdSettings(true, true, true, true, false, 100, 100,
				false, false, false, false, null, null, 100, 0, 0, HdSettings.Sky.CLOUDY, -1, 0);
		assertEquals(old, settings(-1));
		assertNotEquals(old, settings(1));
		assertEquals(100, settings(200).cloudShadows);
		assertEquals(settings(100).hashCode(), settings(200).hashCode());
	}

	@Test
	void sceneRebaseCancelsLocalTranslationAcrossLatticeWraps() {
		for (int tiles : new int[] {HdCloudShadows.X_TILES, HdCloudShadows.Z_TILES}) {
			for (int base : new int[] {-8, 0, 3064, 3128, 3200}) {
				float before = HdCloudShadows.phase(base, tiles) + 49f / tiles;
				float after = HdCloudShadows.phase(base + 8, tiles) + 41f / tiles;
				assertEquals(before % 32f, after % 32f, 0.00001f);
			}
		}
	}

	@Test
	void onlyWindMovesTheFieldWhenCameraTurns() {
		HdCloudShadows clouds = new HdCloudShadows();
		float[] camera = HdShadowMap.identity();
		camera[12] = -400;
		clouds.prepare(settings(50), HdEnvironment.DEFAULT, camera, 0);
		assertEquals(400, clouds.eyeX);
		assertEquals(0.5f, clouds.strength);
		camera[0] = camera[10] = 0;
		camera[2] = -1;
		camera[8] = 1;
		clouds.prepare(settings(50), HdEnvironment.DEFAULT, camera, HdSky.drift(50000));
		assertEquals(1f, clouds.x);
		assertEquals(0f, clouds.z);
		assertEquals(400f, clouds.eyeZ);
		assertEquals(1f, clouds.rotation[6]);
		clouds.prepare(settings(0), HdEnvironment.DEFAULT, camera, 0);
		assertEquals(0f, clouds.strength);
	}

	@Test
	void allReceiversExpandTheSameCloudSource() throws IOException {
		for (String name : new String[] {"sky", "water", "terrain", "model", "post", "mirror"}) {
			String shader = HdShaderSource.load("net/runelite/client/plugins/hd/shaders/" + name + ".frag");
			assertFalse(shader.contains("#include"), name);
			assertEquals(shader.indexOf("float cloudNoise("), shader.lastIndexOf("float cloudNoise("), name);
			assertTrue(shader.contains("vec2(2048.0, 1536.0)"), name);
		}
	}
}
