package com.jagex.game.runetek5.client.render.hd;

import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.ByteBuffer;
import java.util.Arrays;
import javax.imageio.ImageIO;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;

/** Real GPU checks on a horizontal ground mesh, independent of a game login. */
final class HdSurfaceCheck {
	private static final int SIZE = 96;
	private static final HdSettings SETTINGS = new HdSettings(true, true, true, true, true, 100, 100);
	private static final File DIR = new File("build/hd-verify");

	static void run(HdProgram terrain) throws Exception {
		HdProgram water = HdProgram.compile(HdShaderSource.load(HdShaderSource.WATER_VERTEX),
				HdShaderSource.load(HdShaderSource.WATER_FRAGMENT));
		System.out.println("117 HD GPU " + GL11.glGetString(GL11.GL_RENDERER)
				+ " GL " + GL11.glGetString(GL11.GL_VERSION) + " GLSL " + GL11.glGetString(0x8B8C));
		int cube = GL11.glGenTextures();
		int texture = GL11.glGenTextures();
		try {
			GL11.glViewport(0, 0, SIZE, SIZE);
			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glLoadIdentity();
			GL11.glOrtho(-256, 256, -256, 256, 1, 1000);
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glLoadIdentity();
			GL11.glTranslatef(0, 0, -260);
			GL11.glRotatef(-90, 1, 0, 0);
			GL11.glFogf(GL11.GL_FOG_START, 500);
			GL11.glFogf(GL11.GL_FOG_END, 900);
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glEnable(GL11.GL_DEPTH_TEST);
			GL11.glDepthMask(true);
			GL13.glActiveTexture(GL13.GL_TEXTURE1);
			GL11.glBindTexture(GL13.GL_TEXTURE_CUBE_MAP, cube);
			GL11.glEnable(GL13.GL_TEXTURE_CUBE_MAP);
			GL11.glTexParameteri(GL13.GL_TEXTURE_CUBE_MAP, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
			ByteBuffer red = ByteBuffer.allocateDirect(4);
			red.putInt(0, 0xff0000ff);
			for (int face = 0; face < 6; face++) {
				GL11.glTexImage2D(GL13.GL_TEXTURE_CUBE_MAP_POSITIVE_X + face, 0, GL11.GL_RGBA,
						1, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, red);
			}
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			terrain.bind();
			int[] base = water(water, 0, false, 0, false, 669, 1F);
			checkLightWall(water, base);
			checkCrowdedLights(water, base);
			GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
			HdPointLights redLight = HdPointLights.select(new float[]{0, -80, 0, 1, 0, 0, 160}, 1, 4);
			HdWater.draw(water, SETTINGS, HdEnvironment.DEFAULT, 0, false, false, 669, null,
					redLight, () -> quad(1, 1, true));
			int[] lit = pixels();
			int centre = SIZE * (SIZE / 2) + SIZE / 2;
			if ((lit[centre] >> 16) <= (base[centre] >> 16) + 4 || lit[0] != base[0]
					|| !Arrays.equals(base, water(water, 0, false, 0, false, 669, 1F))) {
				throw new AssertionError("Water light radius or reset");
			}
			int[] next = water(water, 2600, false, 0, false, 669, 1F);
			int[] reflected = water(water, 0, true, 0, false, 669, 1F);
			int[] overWhite = water(water, 0, false, 1, false, 669, 1F);
			if (Arrays.equals(base, water(water, 16000, false, 0, false, 669, 1F))) {
				throw new AssertionError("Water still repeats after 16 seconds");
			}
			if (!Arrays.equals(base, water(water, 4_200_000, false, 0, false, 669, 1F))) {
				throw new AssertionError("Water phase did not repeat");
			}
			int animated = 0;
			int redder = 0;
			for (int i = 0; i < base.length; i++) {
				if (base[i] != next[i]) animated++;
				if ((reflected[i] >> 16) > (base[i] >> 16) + 5) redder++;
			}
			int shore = SIZE * 48;
			int deep = shore + 84;
			int through = (overWhite[deep] & 255) - (base[deep] & 255);
			if (animated < 3000 || redder < 3000 || through <= 0 || through >= 200
					|| (overWhite[shore] & 255) < 245 || (base[shore] & 255) > 10) {
				throw new AssertionError("Water motion=" + animated + " reflected=" + redder + " transmission=" + through);
			}
			// An existing opaque surface in front of the water must remain visible.
			GL11.glClearDepth(0);
			int[] occluded = water(water, 0, true, 0, false, 669, 1F);
			GL11.glClearDepth(1);
			for (int pixel : occluded) {
				if (pixel != 0) throw new AssertionError("Water overpainted an opaque surface");
			}
			int[] flat = water(water, 0, false, 0, true, 137, 0.5F);
			int[] flatNext = water(water, 2600, false, 0, true, 137, 0.5F);
			int[] flatWhite = water(water, 0, false, 1, true, 137, 0.5F);
			int flatAnimated = 0;
			for (int i = 0; i < flat.length; i++) {
				if (flat[i] != flatNext[i]) flatAnimated++;
				for (int shift = 0; shift <= 16; shift += 8) {
					int delta = (flatWhite[i] >> shift & 255) - (flat[i] >> shift & 255);
					if (Math.abs(delta - 128) > 2) throw new AssertionError("Flat water alpha " + delta);
				}
			}
			if (flatAnimated < 3000 || Arrays.equals(flat, base)) {
				throw new AssertionError("Flat water motion=" + flatAnimated);
			}
			save("water", base);
			save("water-flat", flat);
			System.out.println("117 HD water motion=" + animated + " reflected=" + redder
					+ " transmission=" + through + " flatMotion=" + flatAnimated);
			checkWaterScene(water);
			checkGround(terrain, texture);
			int error = GL11.glGetError();
			if (error != 0) throw new AssertionError("Surface GL error " + Integer.toHexString(error));
		} finally {
			water.unbind(0);
			water.destroy();
			GL11.glDeleteTextures(cube);
			GL11.glDeleteTextures(texture);
		}
	}

	private static void checkCrowdedLights(HdProgram water, int[] base) {
		if (!org.lwjgl.opengl.GL.getCapabilities().OpenGL30) return;
		HdLightAtlas atlas = new HdLightAtlas();
		HdLightGrid grid = new HdLightGrid();
		int[] reference = null;
		try {
			for (int pass = 0; pass < 3; pass++) {
				grid.reset();
				grid.begin(0, 0, 0, null);
				if (pass == 1) grid.offer(grid, HdLightSelection.OBJECT, -32, -70, 32, 0xff0000, 1, 280);
				if (pass < 2) {
					grid.offer(atlas, HdLightSelection.NATIVE, -32, -70, 32, 0xff0000, 1, 280);
				} else {
					// Four red lights win on the left and four blue on the right.
					for (int i = 0; i < 8; i++) grid.offer(new Object(), HdLightSelection.NATIVE,
							i < 4 ? -32 : 32, -70, 32, i < 4 ? 0xff0000 : 255, .25F, 280);
				}
				grid.finish(20);
				GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
				HdWater.draw(water, SETTINGS, HdEnvironment.DEFAULT, 0, false, false, 669,
						() -> atlas.draw(water, grid, 0, 100, () -> quad(1, 1, true)));
				int[] result = pixels();
				int left = SIZE * (SIZE / 2 + 6) + SIZE / 2 - 1;
				if (pass == 0) {
					reference = result;
					if ((result[left] >> 16) - (base[left] >> 16) < 8) throw new AssertionError("Unlit reference");
				} else if (pass == 1) {
					if (grid.overlaps == 0 || !java.util.Arrays.equals(reference, result))
						throw new AssertionError("Native lamp doubled");
				} else {
					int a = (result[left] >> 16) - (base[left] >> 16);
					int b = (result[left + 1] >> 16) - (base[left + 1] >> 16);
					System.out.println("Native overlap matched, crowded edge red gain=" + a + "/" + b);
					if (grid.crowded == 0 || Math.min(a, b) < 5 || Math.abs(a - b) > 15)
						throw new AssertionError("Abrupt crowded zone transition");
				}
			}
		} finally {
			atlas.destroy();
		}
	}

	private static void checkLightWall(HdProgram water, int[] base) {
		if (!org.lwjgl.opengl.GL.getCapabilities().OpenGL30) return;
		HdLightGrid grid = new HdLightGrid();
		HdLightAtlas atlas = new HdLightAtlas();
		com.jagex.game.runetek5.scene.CollisionMap map = new com.jagex.game.runetek5.scene.CollisionMap();
		map.collisionFlags = new int[4][4];
		map.anInt6230 = map.anInt6235 = -2;
		Object light = new Object();
		// The wall at x=0 also coincides with an 8-tile zone boundary.
		int near = SIZE * (SIZE / 2 + 6) + SIZE / 2 - 6;
		int far = near + 12;
		try {
			for (int frame = 0; frame < 3; frame++) {
				map.collisionFlags[1][2] = frame == 1 ? 4096 : 0;
				grid.begin(0, 0, 0, map);
				grid.offer(light, HdLightSelection.OBJECT, -32, -70, 32, 0xff0000, 1, 280);
				grid.finish(20);
				GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
				HdWater.draw(water, SETTINGS, HdEnvironment.DEFAULT, 0, false, false, 669,
						() -> atlas.draw(water, grid, 0, 100, () -> quad(1, 1, true)));
				int[] result = pixels();
				int sameSide = (result[near] >> 16) - (base[near] >> 16);
				int across = (result[far] >> 16) - (base[far] >> 16);
				System.out.println("Light wall " + frame + " same=" + sameSide + " across=" + across);
				if (sameSide < 4 || (frame == 1 ? across != 0 : across < 4))
					throw new AssertionError("Zone boundary or light visibility");
			}
		} finally {
			atlas.destroy();
		}
	}

	private static int[] water(HdProgram program, int time, boolean sky, float background,
			boolean flat, int material, float alpha) {
		GL11.glClearColor(background, background, background, 1);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		int previous = GL11.glGetInteger(0x8B8D);
		HdWater.draw(program, SETTINGS, HdEnvironment.DEFAULT, time, sky, flat, material, () -> {
			if (GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK) != flat || !GL11.glIsEnabled(GL11.GL_BLEND)) {
				throw new AssertionError("Water depth or blending");
			}
			quad(alpha, alpha, true);
		});
		if (GL11.glGetInteger(0x8B8D) != previous || GL11.glIsEnabled(GL11.GL_BLEND)
				|| !GL11.glGetBoolean(GL11.GL_DEPTH_WRITEMASK)
				|| GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE) != GL13.GL_TEXTURE0) {
			throw new AssertionError("Water leaked render state");
		}
		return pixels();
	}

	private static void checkWaterScene(HdProgram water) {
		HdWaterScene scene = new HdWaterScene();
		try {
			int[] black = resolvedWater(water, scene, false, false);
			int[] stripes = resolvedWater(water, scene, true, false);
			int[] shallow = resolvedWater(water, scene, true, false, 0.260);
			int[] wall = resolvedWater(water, scene, false, true);
			int transmitted = 0, reflected = 0, shallowShift = 0;
			for (int i = 0; i < black.length; i++) {
				// Even columns were black. Only refraction can move green into them.
				if (i % 2 == 0 && (shallow[i] >> 8 & 255) > (black[i] >> 8 & 255) + 5) shallowShift++;
				if (i % 2 == 0 && (stripes[i] >> 8 & 255) > (black[i] >> 8 & 255) + 5) transmitted++;
				// The red wall occupies columns 72..95. Count only pixels away from it.
				if (i % SIZE < 64 && (wall[i] >> 16) > (black[i] >> 16) + 3) reflected++;
			}
			System.out.println("117 HD scene water refracted=" + transmitted + " reflected=" + reflected + " shallow=" + shallowShift);
			if (transmitted < 100 || reflected < 10 || shallowShift >= transmitted / 10 || scene.captures != 4) throw new AssertionError("Scene water");
			checkMirror(water, scene, black);
			if (scene.captures != 5) throw new AssertionError("Expected one fresh snapshot for the mirror");
		} finally {
			scene.destroy();
			GL11.glClearDepth(1);
			GL11.glClearColor(0, 0, 0, 1);
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
		}
	}

	// The red object lies completely above the ordinary orthographic view.
	// Reflect it about Y=0, then use the normal water shader to read the result.
	private static void checkMirror(HdProgram water, HdWaterScene scene, int[] black) {
		try {
			scene.mirror = new HdWaterMirror();
		} catch (Exception error) {
			throw new AssertionError(error);
		}
		resolvedWater(water, scene, false, false);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		GL11.glOrtho(-256, 256, 0, 512, 1, 1000);
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		for (int height : new int[]{0, 64}) scene.mirror.render(height, () -> {
			scene.mirror.place(0, 0, -260);
			scene.mirror.transform(new float[]{1,0,0,0, 0,1,0,0, 0,0,1,0, 0,2 * height,0,1});
			GL11.glColor4f(height == 0 ? 1 : 0, height == 0 ? 0 : 1, 0, 1);
			GL11.glBegin(GL11.GL_QUADS);
			GL11.glVertex3f(-192, -64, 0);
			GL11.glVertex3f(192, -64, 0);
			GL11.glVertex3f(192, -448, 0);
			GL11.glVertex3f(-192, -448, 0);
			GL11.glEnd();
		});
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPopMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		HdWater.draw(water, SETTINGS, HdEnvironment.DEFAULT, 0, false, false, 669, scene, () -> quad(1, 1, true));
		int[] mirrored = pixels();
		int redder = 0;
		for (int i = 0; i < black.length; i++) if ((mirrored[i] >> 16) > (black[i] >> 16) + 4) redder++;
		if (redder < 1200) throw new AssertionError("Missing offscreen reflection " + redder);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glPushMatrix();
		GL11.glTranslatef(0, -64, 0);
		HdWater.draw(water, SETTINGS, HdEnvironment.DEFAULT, 0, false, false, 669, scene, () -> {
			GL11.glBegin(GL11.GL_QUADS);
			vertex(-256, -256, 1, true, 64);
			vertex(256, -256, 1, true, 64);
			vertex(256, 256, 1, true, 64);
			vertex(-256, 256, 1, true, 64);
			GL11.glEnd();
		});
		GL11.glPopMatrix();
		int[] elevated = pixels();
		int green = 0;
		for (int i = 0; i < black.length; i++) {
			if ((elevated[i] >> 8 & 255) > (mirrored[i] >> 8 & 255) + 4
					&& (mirrored[i] >> 16) > (elevated[i] >> 16) + 4) green++;
		}
		if (green < 1200 || scene.mirror.secondPasses != 1) throw new AssertionError("Second plane " + green);
		scene.begin();
		if (scene.mirror.ready) throw new AssertionError("Old mirror survived pass change");
		System.out.println("117 HD offscreen reflection pixels=" + redder);
	}

	private static int[] resolvedWater(HdProgram water, HdWaterScene scene, boolean stripes, boolean wall) {
		return resolvedWater(water, scene, stripes, wall, 0.7);
	}

	private static int[] resolvedWater(HdProgram water, HdWaterScene scene, boolean stripes, boolean wall, double bed) {
		GL11.glClearColor(0, 0, 0, 1);
		// A submerged floor. Clear depth (1.0) is intentionally not a hit.
		GL11.glClearDepth(bed);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		if (stripes) {
			GL11.glClearColor(0, 1, 0, 1);
			for (int x = 1; x < SIZE; x += 2) {
				GL11.glScissor(x, 0, 1, SIZE);
				GL11.glClear(GL11.GL_COLOR_BUFFER_BIT);
			}
		}
		if (wall) {
			GL11.glScissor(72, 0, 24, SIZE);
			GL11.glClearColor(1, 0, 0, 1);
			GL11.glClearDepth(0.13);
			GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		}
		scene.begin();
		if (!scene.capture(0, 0, SIZE, SIZE) || !scene.capture(0, 0, SIZE, SIZE)
				|| !GL11.glIsEnabled(GL11.GL_SCISSOR_TEST)) throw new AssertionError("World resolve");
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
		int binding = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		HdWater.draw(water, SETTINGS, HdEnvironment.DEFAULT, 0, false, false, 669, scene, () -> quad(1, 1, true));
		if (binding != GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D)
				|| GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE) != GL13.GL_TEXTURE0) throw new AssertionError("Water binding");
		return pixels();
	}

	private static void checkGround(HdProgram terrain, int texture) throws Exception {
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
		GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
		GL11.glEnable(GL11.GL_BLEND);
		GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
		GL11.glDepthFunc(GL11.GL_LEQUAL);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		terrain.bind();
		terrain.setLighting(SETTINGS, HdEnvironment.DEFAULT);
		terrain.setShadow(null);
		terrain.setPointLights(HdPointLights.NONE);
		GL11.glNormal3f(0, -1, 0);
		checkCornerShares(terrain);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		terrain.setLighting(SETTINGS, HdEnvironment.DEFAULT);
		ground(terrain, 276, 1, 1);
		int[] grass = pixels();
		ground(terrain, 181, 0, 1);
		int[] transition = pixels();
		ground(terrain, 181, 1, 1);
		int[] path = pixels();
		HdGroundTextures choices = new HdGroundTextures();
		choices.bindChoices(HdEnvironment.DEFAULT);
		ground(terrain, 276, 1, 1, false);
		int[] uniformGrass = pixels();
		ground(terrain, 276, 1, 1, true);
		int[] variedGrass = pixels();
		int varied = 0;
		for (int i = 0; i < uniformGrass.length; i++) {
			if (uniformGrass[i] != variedGrass[i]) varied++;
		}
		if (varied < 2000) throw new AssertionError("Missing native grass variation " + varied);
		save("grass-varied", variedGrass);
		ground(terrain, 154, 1, 1, false);
		int[] plainDirt = pixels();
		ground(terrain, 154, 1, 1, true);
		if (Arrays.equals(plainDirt, pixels())) throw new AssertionError("Missing dirt variation");
		save("dirt-varied", pixels());
		ground(terrain, 276, 1, 1, true);
		if (!Arrays.equals(variedGrass, pixels())) throw new AssertionError("Unstable variation");
		int distinct = 0;
		for (int i = 0; i < grass.length; i++) {
			float weight = (i % SIZE + 0.5F) / SIZE;
			if (grass[i] != path[i]) distinct++;
			for (int shift = 0; shift <= 16; shift += 8) {
				float expected = (grass[i] >> shift & 255) * (1 - weight) + (path[i] >> shift & 255) * weight;
				if (Math.abs((transition[i] >> shift & 255) - expected) > 2) {
					throw new AssertionError("Incorrect material coverage at " + i);
				}
			}
		}
		if (distinct < 5000) throw new AssertionError("Missing ground contrast");
		save("grass-path", transition);
		HdGroundTextures pack = new HdGroundTextures();
		try {
			for (HdGroundTextures.Material m : HdGroundTextures.Material.values()) {
				ground(terrain, 276, 1, 1, true);
				pack.bind(m);
				terrain.setTerrainMaterial(0, 1f / 256, true, m, 0, true);
				quad(0, 1, false);
				int[] edge = pixels();
				quad(1, 1, false);
				int[] surface = pixels();
				for (int i = 0; i < edge.length; i++) {
					float coverage = Math.max(0, 2 * ((i % SIZE + 0.5f) / SIZE) - 1);
					for (int shift = 0; shift <= 16; shift += 8) {
						float expected = (variedGrass[i] >> shift & 255) * (1 - coverage)
								+ (surface[i] >> shift & 255) * coverage;
						if (Math.abs((edge[i] >> shift & 255) - expected) > 2) {
							throw new AssertionError("Overlay coverage " + m + " pixel " + i);
						}
					}
				}
				if (m == HdGroundTextures.Material.GRAVEL) save("grass-gravel", edge);
				// Turn off the highlight alone, leaving the replacement and normal intact.
				terrain.uniform3f(terrain.uniform("materialParams"), m.gain, 0, m.gloss);
				quad(1, 1, false);
				int[] matte = pixels();
				int highlights = 0;
				for (int i = 0; i < matte.length; i++) {
					if ((surface[i] & 255) > (matte[i] & 255) + 1) highlights++;
				}
				if (highlights == 0) throw new AssertionError("No highlights on " + m);
				System.out.println("117 HD highlights " + m + "=" + highlights);
				pack.restore();
				if (GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D) != texture
						|| Arrays.stream(surface).distinct().count() < 32 || Arrays.equals(surface, path)) {
					throw new AssertionError("Bad ground material " + m);
				}
				save(m.name, surface);
			}
			checkRebase(terrain, choices);
		} finally {
			pack.destroy();
			choices.restore();
			choices.destroy();
		}
		System.out.println("117 HD ground coverage verified for " + grass.length + " pixels");
	}

	private static void checkRebase(HdProgram terrain, HdGroundTextures choices) throws Exception {
		for (int id : new int[]{276, 154}) {
			ground(terrain, id, 1, 1, true);
			int[] before = worldPatch(terrain, choices, 3200, 0, 0);
			int[] after = worldPatch(terrain, choices, 3208, 1, 0);
			int[] deck = worldPatch(terrain, choices, 3208, 1, 1);
			if (Arrays.equals(deck, after)) throw new AssertionError("Missing bridge plane " + id);
			for (int i = 0; i < before.length; i++) {
				for (int bit = 0; bit <= 16; bit += 8) {
					if (Math.abs((before[i] >> bit & 255) - (after[i] >> bit & 255)) > 2) {
						throw new AssertionError("Region seam id=" + id + " pixel=" + i);
					}
				}
			}
		}
		System.out.println("117 HD grass/dirt rebase and independent bridge planes passed");
	}

	// Same world patch at two different scene origins, with an independent player plane.
	private static int[] worldPatch(HdProgram terrain, HdGroundTextures choices, int base, int player, int plane) {
		HdEnvironment env = HdEnvironment.select(base, base, player, false, 1, null);
		choices.bindChoices(env, plane);
		terrain.uniform2f(terrain.uniform("sceneBase"), base, base);
		terrain.uniform1f(terrain.uniform("terrainUvScale"), 192);
		int origin = (3216 - base) * 128;
		GL11.glPushMatrix();
		GL11.glTranslatef(-origin, 0, -origin);
		GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
		GL11.glBegin(GL11.GL_QUADS);
		for (int x = origin - 256; x < origin + 256; x += 128) {
			for (int z = origin - 256; z < origin + 256; z += 128) {
				vertex(x, z, 1, false);
				vertex(x + 128, z, 1, false);
				vertex(x + 128, z + 128, 1, false);
				vertex(x, z + 128, 1, false);
			}
		}
		GL11.glEnd();
		GL11.glPopMatrix();
		choices.restore();
		return pixels();
	}

	// Render RGB owners over a white texture. Check the final framebuffer
	// against the analytical barycentric mix, independent of draw order.
	private static void checkCornerShares(HdProgram terrain) {
		ByteBuffer white = ByteBuffer.allocateDirect(4);
		white.putInt(0, -1);
		GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, 1, 1, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, white);
		terrain.uniform3f(terrain.uniform("ambientColor"), 1, 1, 1);
		terrain.uniform3f(terrain.uniform("sunColor"), 0, 0, 0);
		for (int mode = 0; mode < 3; mode++) {
			for (int first = 0; first < 3; first++) {
				for (int step = 1; step <= 2; step++) {
					int[] rank = new int[3];
					for (int i = 0; i < 3; i++) rank[(first + i * step) % 3] = i;
					GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
					for (int draw = 0; draw < 3; draw++) {
						int id = (first + draw * step) % 3;
						if (mode == 2 && id == 1) continue;
						terrain.setTerrainMaterial(0, 1F / 64, true, null, 0, false, false, 128, draw, true);
						GL11.glColor4f(id == 0 ? 1 : 0, id == 1 ? 1 : 0, id == 2 ? 1 : 0, 1);
						GL11.glBegin(GL11.GL_TRIANGLES);
						for (int c = 0; c < 3; c++) {
							int owner = mode == 2 && c == 1 ? 0 : c;
							GL13.glMultiTexCoord2f(GL13.GL_TEXTURE1, mode != 0 && c != 0 ? 1 : 0, rank[owner]);
							GL11.glVertex3f(c == 1 ? 256 : -256, 0, c == 2 ? 256 : -256);
						}
						GL11.glEnd();
					}
					int[] rgb = pixels();
					for (int y = 0; y < SIZE; y++) {
						for (int x = 0; x + y < SIZE - 1; x++) {
							float g = (x + .5F) / SIZE, b = (y + .5F) / SIZE;
							float blend = mode == 0 ? g + b : Math.max(0, 2 * (g + b) - 1);
							float blue = blend * b / (g + b);
							float green = mode == 2 ? 0 : blend - blue;
							int pixel = rgb[y * SIZE + x];
							if (Math.abs((pixel & 255) - 255 * blue) > 2
									|| Math.abs((pixel >> 8 & 255) - 255 * green) > 2
									|| Math.abs((pixel >> 16) - 255 * (1 - green - blue)) > 2) {
								throw new AssertionError("Corner blend mode=" + mode + " order=" + Arrays.toString(rank)
										+ " at " + x + "," + y + " rgb=" + Integer.toHexString(pixel));
							}
						}
					}
				}
			}
		}
		GL13.glMultiTexCoord2f(GL13.GL_TEXTURE1, 0, 0);
		System.out.println("117 HD corner blends verified in all six orders for same, mixed and shared roles");
	}

	private static void ground(HdProgram terrain, int id, float left, float right) throws Exception {
		ground(terrain, id, left, right, false);
	}

	private static void ground(HdProgram terrain, int id, float left, float right, boolean vary) throws Exception {
		File file = new File(DIR, "materials/material-" + id + ".png");
		BufferedImage tile = file.isFile() ? ImageIO.read(file) : null;
		int size = tile == null ? 64 : tile.getWidth();
		ByteBuffer data = ByteBuffer.allocateDirect(size * size * 4);
		for (int i = 0; i < size * size; i++) {
			int pattern = ((i % size) * 11 + (i / size) * 3) & 31;
			int rgb = tile != null ? tile.getRGB(i % size, i / size)
					: (id == 276 ? 0x408020 : 0xd0a088) + pattern * 0x010101;
			data.putInt(rgb << 8 | 255);
		}
		data.flip();
		GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, size, size, 0, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, data);
		terrain.setTerrainMaterial(HdTerrainMaterial.normalStrength(id), 1.0F / size, true, null,
				HdTerrainMaterial.variants(id, vary), false, HdTerrainMaterial.isDirt(id));
		GL11.glNormal3f(0, -1, 0);
		quad(left, right, false);
	}

	private static void quad(float left, float right, boolean water) {
		if (!water) {
			// Use the client tile size and independent triangles. A single quad
			// only exercises four seeds, which can all choose the same variant.
			GL11.glBegin(GL11.GL_TRIANGLES);
			for (int x = -256; x < 256; x += 128) {
				float a = left + (right - left) * ((x + 256) / 512f);
				float b = left + (right - left) * ((x + 384) / 512f);
				for (int z = -256; z < 256; z += 128) {
					vertex(x, z, a, false);
					vertex(x + 128, z, b, false);
					vertex(x, z + 128, a, false);
					vertex(x + 128, z, b, false);
					vertex(x + 128, z + 128, b, false);
					vertex(x, z + 128, a, false);
				}
			}
			GL11.glEnd();
			return;
		}
		GL11.glBegin(GL11.GL_QUADS);
		vertex(-256, -256, left, water);
		vertex(256, -256, right, water);
		vertex(256, 256, right, water);
		vertex(-256, 256, left, water);
		GL11.glEnd();
	}

	private static void vertex(float x, float z, float alpha, boolean water) {
		vertex(x, z, alpha, water, 0);
	}

	private static void vertex(float x, float z, float alpha, boolean water, float height) {
		if (water) GL11.glColor4f(0.2F, 0.58F, 0.75F, alpha);
		else GL11.glColor4f(1, 1, 1, alpha);
		GL11.glTexCoord3f(x / 256, z / 256, (x + 256) / 3);
		GL11.glVertex3f(x, height, z);
	}

	private static int[] pixels() {
		ByteBuffer data = ByteBuffer.allocateDirect(SIZE * SIZE * 4);
		GL11.glReadPixels(0, 0, SIZE, SIZE, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, data);
		int[] rgb = new int[SIZE * SIZE];
		for (int i = 0; i < rgb.length; i++) rgb[i] = data.getInt() >>> 8;
		return rgb;
	}

	private static void save(String name, int[] rgb) throws Exception {
		DIR.mkdirs();
		BufferedImage image = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
		image.setRGB(0, 0, SIZE, SIZE, rgb, 0, SIZE);
		ImageIO.write(image, "png", new File(DIR, "hd6-" + name + ".png"));
	}
}
