package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.*;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import org.junit.jupiter.api.Test;

class HdCompositionTest {
	@Test
	void effectsAreIndependentAndNeedBlitSupport() {
		HdCapabilities full = new HdCapabilities(3, 0, true, true, true, true, true, true, true);
		HdCapabilities legacy = new HdCapabilities(2, 1, true, true, true, true, true, true, true);
		for (int mask = 0; mask < 8; mask++) {
			HdSettings settings = new HdSettings(true, false, false, false, false, 100, 100,
					false, (mask & 1) != 0, (mask & 2) != 0, (mask & 4) != 0, null);
			assertEquals(mask != 0, HdPlan.plan(settings, full).postProcessing());
			assertEquals(mask == 0, HdPlan.NONE.equals(HdPlan.plan(settings, full)));
			assertFalse(HdPlan.plan(settings, legacy).isAnyEnabled());
			assertFalse(HdPlan.plan(settings, full).withoutPost().isAnyEnabled());
			assertEquals(HdSettings.Quality.BALANCED, settings.quality);
		}
		assertFalse(new HdSettings(false, true, true, true, true, 100, 100, true, true, true, true, null).postProcessing());
	}

	@Test
	void targetsRoundUpAndRespectBudget() {
		assertEquals(4 * 15, HdPostProcess.bytes(5, 3, 0));
		assertEquals(4 * (15 + 2 * 2), HdPostProcess.bytes(5, 3, 4));
		assertTrue(HdPostProcess.fits(4096, 4096, 0, 4096));
		assertFalse(HdPostProcess.fits(4096, 4096, 8, 4096));
		assertFalse(HdPostProcess.fits(4097, 1, 0, 4096));
		assertFalse(HdPostProcess.fits(0, 1, 4, 4096));
		assertFalse(HdPostProcess.fits(Integer.MAX_VALUE, Integer.MAX_VALUE, 2, Integer.MAX_VALUE));
	}

	@Test
	void qualityCostsIncreaseWithinLimits() {
		long previous = 0;
		int casters = 0;
		for (HdSettings.Quality q : HdSettings.Quality.values()) {
			long bytes = HdPostProcess.bytes(3840, 2160, q.bloomDivisor);
			assertTrue(bytes > previous && bytes <= 64L * 1024 * 1024);
			assertTrue(q.casterBudget > casters && q.casterBudget <= HdShadowMap.MAX_CASTERS);
			previous = bytes;
			casters = q.casterBudget;
		}
	}

	@Test
	void onlyMappedMaterialsUseReplacements() {
		assertEquals(HdGroundTextures.Material.GRAVEL, HdGroundTextures.material(181));
		assertEquals(HdGroundTextures.Material.ROCK_3, HdGroundTextures.material(408));
		assertEquals(HdGroundTextures.Material.ROCK_4, HdGroundTextures.material(501));
		assertEquals(HdGroundTextures.Material.CONCRETE, HdGroundTextures.material(424));
		for (int id : new int[]{-1, 43, 154, 276, 600, 9999}) assertNull(HdGroundTextures.material(id));
	}

	@Test
	void pinnedMaterialResponses() {
		for (HdGroundTextures.Material material : HdGroundTextures.Material.values()) {
			boolean concrete = material == HdGroundTextures.Material.CONCRETE;
			boolean gravel = material == HdGroundTextures.Material.GRAVEL;
			assertEquals(concrete ? 0.3f : 0.4f, material.strength, 0.0001f);
			assertEquals(gravel ? 130f : 20f, material.gloss, 0.0001f);
			assertEquals(gravel ? 1f : concrete ? 0.881f : 1.083f, material.gain, 0.0001f);
		}
	}

	@Test
	void matchesPinnedRlhdTextureBlobs() throws Exception {
		checkBlob("gravel.jpg", "a7c8b31ed3fe166648753080b9a0cff5f7b7a26a");
		checkBlob("gravel_n.png", "7af3d66c724c767f820d4f4b0d3e70e9979ebdc2");
		checkBlob("hd_concrete.jpg", "d38f817473d584d087bb30a74395a95b7adac815");
		checkBlob("hd_concrete_n.png", "4f3e24ecc37b1b31ee64b7995946d9e942edcf2b");
		checkBlob("rock_3.jpg", "c8eaeb529db09a287207ce4e85bc43565ac048af");
		checkBlob("rock_3_n.png", "d6856a5858730ee4d84af201666481fc4da69f7f");
		checkBlob("rock_4.jpg", "df34a5ba7e012d10d8aff2ac5c8b006dfebd9d0e");
		checkBlob("rock_4_n.png", "2dd8f4e60cb66ba3338c8c23602d00dab7a2632e");
	}

	private void checkBlob(String file, String expected) throws Exception {
		try (InputStream in = getClass().getResourceAsStream("/net/runelite/client/plugins/hd/textures/" + file)) {
			assertNotNull(in, file);
			ByteArrayOutputStream bytes = new ByteArrayOutputStream();
			byte[] buf = new byte[8192];
			int count;
			while ((count = in.read(buf)) > 0) bytes.write(buf, 0, count);
			MessageDigest sha = MessageDigest.getInstance("SHA-1");
			sha.update(("blob " + bytes.size() + (char) 0).getBytes(StandardCharsets.US_ASCII));
			StringBuilder hash = new StringBuilder();
			for (byte b : sha.digest(bytes.toByteArray())) hash.append(String.format("%02x", b & 255));
			assertEquals(expected, hash.toString(), file);
		}
	}
}
