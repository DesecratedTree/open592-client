package com.jagex.game.runetek5.client.render.hd;

import java.io.IOException;
import java.util.Random;
import jaggl.OpenGL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

/** Rain and snow share a shader and allocate their particle batches on first use. */
final class HdRain {
	static final int PERIOD = 4096;
	private static final int DROPS = 12288;
	private static final int BATCHES = 8;
	private final HdProgram program;
	private final HdRainShelter shelter;
	private final int flurry;
	private int flakes, drops;
	private float snowfall, drift;
	private final int eye;
	private float eyeX, eyeY, eyeZ;
	private final int offset, right, down, forward, lens, clip;
	private final float[] rotation = new float[9];
	final float[] projection = new float[16];
	private final int[] viewport = new int[4];
	private float x, y, z;
	float intensity, rippleTime;
	int frames;

	HdRain(HdRainShelter shelter) throws IOException, HdProgram.HdShaderException {
		this.shelter = shelter;
		String path = "net/runelite/client/plugins/hd/shaders/rain.";
		program = HdProgram.compile(HdShaderSource.load(path + "vert"), HdShaderSource.load(path + "frag"));
		eye = program.uniform("rainEye");
		flurry = program.uniform("flurry");
		offset = program.uniform("rainOffset");
		right = program.uniform("rainRight");
		down = program.uniform("rainDown");
		forward = program.uniform("rainForward");
		lens = program.uniform("rainLens");
		clip = program.uniform("rainClip");
	}

	static float phase(long millis, int periodMillis) {
		return Math.floorMod(millis, (long) periodMillis) / (float) periodMillis;
	}

	static float relative(float eye, int baseTile, float travel) {
		float p = travel - eye - Math.floorMod(baseTile, PERIOD / 128) * 128;
		return p - PERIOD * (float) Math.floor(p / PERIOD);
	}

	// Seed order matches the intensity threshold. Skip whole batches on light weather.
	static int batches(float intensity) {
		return (int) Math.ceil(intensity * BATCHES);
	}

	private static int geometry(boolean snow) {
		int first = GL11.glGenLists(BATCHES);
		if (first == 0) throw new IllegalStateException("Could not allocate precipitation geometry");
		Random random = new Random(592);
		for (int batch = 0; batch < BATCHES; batch++) {
			GL11.glNewList(first + batch, GL11.GL_COMPILE);
			GL11.glBegin(snow ? GL11.GL_QUADS : GL11.GL_LINES);
			for (int i = batch * DROPS / BATCHES; i < (batch + 1) * DROPS / BATCHES; i++) {
				float a = random.nextFloat() * PERIOD, b = random.nextFloat() * PERIOD, c = random.nextFloat() * PERIOD;
				float seed = (i + 0.5f) / DROPS;
				if (snow) {
					for (int corner = 0; corner < 4; corner++) {
						GL11.glTexCoord2f(corner == 1 || corner == 2 ? 1 : -1, corner < 2 ? -1 : 1);
						GL11.glVertex4f(a, b, c, seed);
					}
				} else {
					GL11.glVertex4f(a, b, c, seed);
					GL11.glVertex4f(a, b, c, -seed);
				}
			}
			GL11.glEnd();
			GL11.glEndList();
		}
		return first;
	}

	boolean falling() {
		return intensity > 0 || snowfall > 0;
	}

	void begin(HdEnvironment env, int amount, int snow, long millis, float[] camera) {
		boolean outdoor = env.getKind() == HdEnvironment.Kind.OUTDOOR;
		snowfall = outdoor ? snow * 0.01f : 0;
		intensity = outdoor && snow == 0 ? amount * 0.01f : 0;
		if (!falling()) return;
		eyeX = HdGroundMist.cameraCoordinate(camera, 0);
		eyeY = HdGroundMist.cameraCoordinate(camera, 4);
		eyeZ = HdGroundMist.cameraCoordinate(camera, 8);
		// Native Y points down. A shared wind carries the drops west and slightly north.
		drift = phase(millis, 8000) * 6.2831853f;
		x = relative(eyeX, env.getRegionX(), -PERIOD * phase(millis, snow > 0 ? 96000 : 32000));
		y = relative(eyeY, 0, PERIOD * phase(millis, snow > 0 ? 26000 : 2560));
		z = relative(eyeZ, env.getRegionY(), PERIOD * phase(millis, snow > 0 ? 192000 : 64000));
		rippleTime = phase(millis, 64000) * 100;
		for (int i = 0; i < 3; i++) {
			rotation[i * 3] = camera[i];
			rotation[i * 3 + 1] = camera[i + 4];
			rotation[i * 3 + 2] = camera[i + 8];
		}
	}

	void draw(int left, int top, int width, int height) {
		if (!falling() || !HdAmbientOcclusion.perspective(projection)) return;
		GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
		if (left < 0 || top < 0 || width <= 0 || height <= 0
				|| left > viewport[2] - width || top > viewport[3] - height) return;
		int previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT
				| GL11.GL_LINE_BIT | GL11.GL_SCISSOR_BIT | GL11.GL_CURRENT_BIT);
		try {
			GL11.glEnable(GL11.GL_SCISSOR_TEST);
			GL11.glScissor(viewport[0] + left, viewport[1] + viewport[3] - top - height, width, height);
			GL11.glEnable(GL11.GL_DEPTH_TEST);
			GL11.glDepthFunc(GL11.GL_LEQUAL);
			GL11.glDepthMask(false);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glDisable(GL11.GL_LINE_STIPPLE);
			GL11.glLineWidth(1);
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glColorMask(true, true, true, false);
			program.bind();
			program.uniform4f(offset, x, y, z, intensity + snowfall);
			program.uniform2f(flurry, snowfall, snowfall > 0 ? drift : 0);
			program.uniform3f(right, rotation[0], rotation[1], rotation[2]);
			program.uniform3f(down, rotation[3], rotation[4], rotation[5]);
			program.uniform3f(forward, rotation[6], rotation[7], rotation[8]);
			program.uniform4f(lens, projection[0], projection[5], projection[8], projection[9]);
			program.uniform2f(clip, projection[10], projection[14]);
			program.uniform3f(eye, eyeX, eyeY, eyeZ);
			int previousMap = shelter.bind(program);
			try {
				if (snowfall > 0) {
					GL11.glDisable(GL11.GL_CULL_FACE);
					if (flakes == 0) flakes = geometry(true);
				} else if (drops == 0) {
					drops = geometry(false);
				}
				int first = snowfall > 0 ? flakes : drops;
				int count = batches(intensity + snowfall);
				for (int i = 0; i < count; i++) GL11.glCallList(first + i);
			} finally {
				HdRainShelter.restore(previousMap);
			}
			frames++;
		} finally {
			OpenGL.glUseProgramObjectARB(previous);
			GL11.glPopAttrib();
		}
	}

	void destroy() {
		if (flakes != 0) GL11.glDeleteLists(flakes, BATCHES);
		if (drops != 0) GL11.glDeleteLists(drops, BATCHES);
		program.destroy();
	}
}
