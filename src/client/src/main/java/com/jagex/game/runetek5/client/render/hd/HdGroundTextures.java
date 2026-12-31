package com.jagex.game.runetek5.client.render.hd;

import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import javax.imageio.ImageIO;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL30;

/** Opaque ground only. Keep GlGround's layer weights. */
final class HdGroundTextures {
	enum Material {
		GRAVEL("gravel", 1f, 0.4f, 130), ROCK_3("rock_3", 1.083f, 0.4f, 20),
		ROCK_4("rock_4", 1.083f, 0.4f, 20), CONCRETE("hd_concrete", 0.881f, 0.3f, 20);

		final String name;
		final float gain, strength, gloss;

		Material(String name, float gain, float strength, float gloss) {
			this.name = name;
			this.gain = gain;
			this.strength = strength;
			this.gloss = gloss;
		}
	}

	// Local correspondences from the 592 floor contact sheet, not OSRS IDs.
	static Material material(int id) {
		switch (id) {
		case 181: case 499: case 508: case 515: case 425: return Material.GRAVEL;
		case 408: case 593: case 400: return Material.ROCK_3;
		case 501: case 602: case 506: case 422: return Material.ROCK_4;
		case 424: return Material.CONCRETE;
		default: return null;
		}
	}

	private final int[] textures = new int[Material.values().length * 2];
	private int previousColour, previousNormal;
	private final int[] choices = new int[4];
	private final int[] originX = new int[4], originY = new int[4];
	private final ByteBuffer seeds = ByteBuffer.allocateDirect(256 * 256 * 4);
	private int draws;

	HdGroundTextures() throws IOException {
		int previous = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		try {
			ByteBuffer pixels = ByteBuffer.allocateDirect(256 * 256 * 4);
			for (Material m : Material.values()) {
				upload(m.ordinal() * 2, m.name + ".jpg", pixels);
				upload(m.ordinal() * 2 + 1, m.name + "_n.png", pixels);
			}
		} catch (IOException | RuntimeException | LinkageError e) {
			destroy();
			throw e;
		} finally {
			GL11.glBindTexture(GL11.GL_TEXTURE_2D, previous);
		}
	}

	private void upload(int index, String file, ByteBuffer pixels) throws IOException {
		BufferedImage image;
		try (InputStream in = getClass().getResourceAsStream("/net/runelite/client/plugins/hd/textures/" + file)) {
			if (in == null) throw new IOException("Missing " + file);
			image = ImageIO.read(in);
		}
		if (image == null || image.getWidth() != 256 || image.getHeight() != 256) {
			throw new IOException("Invalid " + file);
		}
		pixels.clear();
		for (int y = 0; y < 256; y++) {
			for (int x = 0; x < 256; x++) {
				pixels.putInt(image.getRGB(x, y) << 8 | 255);
			}
		}
		pixels.flip();
		textures[index] = GL11.glGenTextures();
		int target = GL11.GL_TEXTURE_2D;
		GL11.glBindTexture(target, textures[index]);
		GL11.glTexImage2D(target, 0, GL11.GL_RGBA8, 256, 256, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
		GL11.glTexParameteri(target, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR_MIPMAP_LINEAR);
		GL11.glTexParameteri(target, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
		GL30.glGenerateMipmap(target);
	}

	// The terrain pass enters on unit zero. Unit two belongs to shadows.
	// Native grass and dirt have no normal texture. Reuse that unit for a
	// nearest-sampled vertex lookup so GLSL 1.20 needn't emulate 48-bit math.
	void bindChoices(HdEnvironment env) {
		bindChoices(env, env.getPlane());
	}

	void bindChoices(HdEnvironment env, int plane) {
		previousColour = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		GL13.glActiveTexture(GL13.GL_TEXTURE1);
		previousNormal = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		boolean first = choices[plane] == 0;
		if (first) choices[plane] = GL11.glGenTextures();
		int target = GL11.GL_TEXTURE_2D;
		GL11.glBindTexture(target, choices[plane]);
		int baseX = env.getRegionX(), baseY = env.getRegionY();
		if (first || originX[plane] != baseX || originY[plane] != baseY) {
			originX[plane] = baseX;
			originY[plane] = baseY;
			seeds.clear();
			for (int y = -8; y < 248; y++) {
				for (int x = -8; x < 248; x++) {
					int slot = HdTerrainMaterial.variantSeed(baseX + x, baseY + y, plane) % 3;
					// R and G carry the second and third variant weights. Grass and
					// dirt groups are both three entries upstream, so one lookup
					// serves both. B keeps the legacy two-view bit for tests.
					seeds.put((byte) (slot == 1 ? 255 : 0));
					seeds.put((byte) (slot == 2 ? 255 : 0));
					seeds.put((byte) ((slot == 1 ? 1 : 0) * 255)).put((byte) 255);
				}
			}
			seeds.flip();
			GL11.glTexImage2D(target, 0, GL11.GL_RGBA8, 256, 256, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, seeds);
			GL11.glTexParameteri(target, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
			GL11.glTexParameteri(target, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
		}
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
	}

	int colourTexture(Material material) { return textures[material.ordinal() * 2]; }

	void bind(Material m) {
		previousColour = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		GL13.glActiveTexture(GL13.GL_TEXTURE1);
		previousNormal = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, textures[m.ordinal() * 2 + 1]);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, textures[m.ordinal() * 2]);
		draws++;
	}

	void restore() {
		GL13.glActiveTexture(GL13.GL_TEXTURE1);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, previousNormal);
		GL13.glActiveTexture(GL13.GL_TEXTURE0);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, previousColour);
	}

	int draws() {
		return draws;
	}

	void destroy() {
		for (int texture : choices) if (texture != 0) GL11.glDeleteTextures(texture);
		for (int texture : textures) if (texture != 0) GL11.glDeleteTextures(texture);
	}
}
