package com.jagex.game.runetek5.client.render.hd;

import java.io.IOException;
import java.util.Random;
import jaggl.OpenGL;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL20;

/** One immutable drop field, advanced from the presentation clock on the GPU. */
final class HdRain {
	static final int PERIOD = 4096;
	private static final int DROPS = 12288;
	private final HdProgram program;
	final HdRainShelter shelter = new HdRainShelter();
	private final int eye;
	private float eyeX, eyeY, eyeZ;
	private final int list, offset, right, down, forward, lens, clip;
	private final float[] rotation = new float[9];
	final float[] projection = new float[16];
	private final int[] viewport = new int[4];
	private float x, y, z;
	float intensity, rippleTime;
	int frames;

	HdRain() throws IOException, HdProgram.HdShaderException {
		String path = "net/runelite/client/plugins/hd/shaders/rain.";
		program = HdProgram.compile(HdShaderSource.load(path + "vert"), HdShaderSource.load(path + "frag"));
		eye = program.uniform("rainEye");
		offset = program.uniform("rainOffset");
		right = program.uniform("rainRight");
		down = program.uniform("rainDown");
		forward = program.uniform("rainForward");
		lens = program.uniform("rainLens");
		clip = program.uniform("rainClip");
		list = GL11.glGenLists(1);
		if (list == 0) {
			program.destroy();
			throw new IllegalStateException("Could not allocate rain geometry");
		}
		Random random = new Random(592);
		GL11.glNewList(list, GL11.GL_COMPILE);
		GL11.glBegin(GL11.GL_LINES);
		for (int i = 0; i < DROPS; i++) {
			float a = random.nextFloat() * PERIOD, b = random.nextFloat() * PERIOD, c = random.nextFloat() * PERIOD;
			float seed = (i + 0.5f) / DROPS;
			GL11.glVertex4f(a, b, c, seed);
			GL11.glVertex4f(a, b, c, -seed);
		}
		GL11.glEnd();
		GL11.glEndList();
	}

	static float phase(long millis, int periodMillis) {
		return Math.floorMod(millis, (long) periodMillis) / (float) periodMillis;
	}

	static float relative(float eye, int baseTile, float travel) {
		float p = travel - eye - Math.floorMod(baseTile, PERIOD / 128) * 128;
		return p - PERIOD * (float) Math.floor(p / PERIOD);
	}

	void begin(HdEnvironment env, int amount, long millis, float[] camera) {
		intensity = env.getKind() == HdEnvironment.Kind.OUTDOOR ? amount * 0.01f : 0;
		if (intensity == 0) return;
		shelter.update(env);
		eyeX = HdGroundMist.cameraCoordinate(camera, 0);
		eyeY = HdGroundMist.cameraCoordinate(camera, 4);
		eyeZ = HdGroundMist.cameraCoordinate(camera, 8);
		// Native Y points down. A shared wind carries the drops west and slightly north.
		x = relative(eyeX, env.getRegionX(), -PERIOD * phase(millis, 32000));
		y = relative(eyeY, 0, PERIOD * phase(millis, 2560));
		z = relative(eyeZ, env.getRegionY(), PERIOD * phase(millis, 64000));
		rippleTime = phase(millis, 64000) * 100;
		for (int i = 0; i < 3; i++) {
			rotation[i * 3] = camera[i];
			rotation[i * 3 + 1] = camera[i + 4];
			rotation[i * 3 + 2] = camera[i + 8];
		}
	}

	void draw(int left, int top, int width, int height) {
		if (intensity == 0 || !HdAmbientOcclusion.perspective(projection)) return;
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
			program.uniform4f(offset, x, y, z, intensity);
			program.uniform3f(right, rotation[0], rotation[1], rotation[2]);
			program.uniform3f(down, rotation[3], rotation[4], rotation[5]);
			program.uniform3f(forward, rotation[6], rotation[7], rotation[8]);
			program.uniform4f(lens, projection[0], projection[5], projection[8], projection[9]);
			program.uniform2f(clip, projection[10], projection[14]);
			program.uniform3f(eye, eyeX, eyeY, eyeZ);
			int previousMap = shelter.bind(program);
			try {
				GL11.glCallList(list);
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
		shelter.destroy();
		GL11.glDeleteLists(list, 1);
		program.destroy();
	}
}
