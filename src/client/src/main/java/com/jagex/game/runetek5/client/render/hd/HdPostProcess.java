package com.jagex.game.runetek5.client.render.hd;

import java.io.IOException;
import java.nio.ByteBuffer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL13;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL30;
import com.jagex.game.runetek5.client.render.gpu.GpuController;

/** Context-owned world resolve and composition. Never replaces the toolkit's render target. */
final class HdPostProcess {
	private static final long MAX_BYTES = 64L * 1024 * 1024;
	private final HdProgram program;
	private final int scene, halo, stage, step, bloom, grade, fxaa, colorAdjust;
	private final int colorMode, intensity, depthSampler, aoParams, aoPairs, ray, dofParams, dofSamples;
	final float[] projection = new float[16];
	private int occlusionFrames;
	private int depthFrames;
	private int colorFrames;
	final HdVolumetricSunlight sunlight;
	final HdGroundMist mist;
	private final int maxSize;
	private final int[] viewport = new int[4];
	private Target world, ping, pong;
	private int frames;
	private int allocations;

	HdPostProcess() throws IOException, HdProgram.HdShaderException {
		maxSize = GL11.glGetInteger(GL11.GL_MAX_TEXTURE_SIZE);
		program = HdProgram.compile(HdShaderSource.load(HdShaderSource.POST_VERTEX),
				HdShaderSource.load(HdShaderSource.POST_FRAGMENT));
		sunlight = new HdVolumetricSunlight(program);
	mist = new HdGroundMist(program);
	ray = program.uniform("cameraRay");
		depthSampler = program.uniform("worldDepth");
		aoParams = program.uniform("aoParams");
		aoPairs = program.uniform("aoPairs");
		dofParams = program.uniform("dofParams");
		dofSamples = program.uniform("dofSamples");
		scene = program.uniform("scene");
		halo = program.uniform("halo");
		stage = program.uniform("stage");
		step = program.uniform("stepUV");
		bloom = program.uniform("bloom");
		grade = program.uniform("grade");
		fxaa = program.uniform("fxaa");
		colorAdjust = program.uniform("colorAdjust");
		colorMode = program.uniform("colorMode");
		intensity = program.uniform("intensity");
	}

	boolean needsDepth(HdSettings options) {
		return options.isEnabled() && (options.ambientOcclusion > 0 || options.depthOfField > 0
				|| sunlight.ready() || mist.ready());
	}

	static long bytes(int width, int height, int divisor) {
		long pixels = (long) width * height;
		if (divisor > 0) pixels += 2L * reduced(width, divisor) * reduced(height, divisor);
		return pixels * 4;
	}

	static boolean fitsDepth(int width, int height, int divisor) {
		return fits(width, height, divisor, Integer.MAX_VALUE)
				&& bytes(width, height, divisor) + 4L * width * height <= MAX_BYTES;
	}

	private static int reduced(int size, int divisor) {
		return (size - 1) / divisor + 1;
	}

	static boolean fits(int w, int h, int divisor, int limit) {
		return w > 0 && h > 0 && w <= limit && h <= limit
				&& (long) w * h <= MAX_BYTES / 4 && bytes(w, h, divisor) <= MAX_BYTES;
	}

	// Input coordinates are relative to the top left of the toolkit viewport.
	void render(int x, int y, int width, int height, HdSettings options, int cameraPitch) {
		int divisor = options.bloom ? options.quality.bloomDivisor : 0;
		int mode = GpuController.colorMode();
		if ((!options.postProcessing(sunlight.ready()) && mode == 0) || !fits(width, height, divisor, maxSize)) return;
		GL11.glGetIntegerv(GL11.GL_VIEWPORT, viewport);
		if (x < 0 || y < 0 || x > viewport[2] - width || y > viewport[3] - height) return;
		int left = viewport[0] + x;
		int bottom = viewport[1] + viewport[3] - y - height;
		int draw = GL11.glGetInteger(GL30.GL_DRAW_FRAMEBUFFER_BINDING);
		if (draw != 0 && GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
			return;
		}
		int depthFormat = 0;
		if (needsDepth(options) && HdAmbientOcclusion.perspective(projection)
				&& fitsDepth(width, height, divisor)) {
			depthFormat = HdAmbientOcclusion.depthFormat(GL11.glGetInteger(GL11.GL_DEPTH_BITS),
					GL11.glGetInteger(GL11.GL_STENCIL_BITS));
		}
		int read = GL11.glGetInteger(GL30.GL_READ_FRAMEBUFFER_BINDING);
		int previous = GL11.glGetInteger(GL20.GL_CURRENT_PROGRAM);
		int unit = GL11.glGetInteger(GL13.GL_ACTIVE_TEXTURE);
		GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_COLOR_BUFFER_BIT
				| GL11.GL_TEXTURE_BIT | GL11.GL_VIEWPORT_BIT);
		try {
			GL13.glActiveTexture(GL13.GL_TEXTURE0);
			resize(width, height, divisor);
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			GL11.glDisable(GL11.GL_DEPTH_TEST);
			GL11.glDepthMask(false);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glDisable(GL11.GL_BLEND);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glDisable(GL11.GL_STENCIL_TEST);
			GL11.glDisable(GL11.GL_DITHER);
			GL11.glColorMask(true, true, true, true);
			GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, draw);
			GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, world.fbo);
			boolean hasDepth = world.depth.prepare(width, height, depthFormat);
			boolean ao = hasDepth && options.ambientOcclusion > 0;
			int mask = GL11.GL_COLOR_BUFFER_BIT | (hasDepth ? GL11.GL_DEPTH_BUFFER_BIT : 0);
			GL30.glBlitFramebuffer(left, bottom, left + width, bottom + height,
					0, 0, width, height, mask, GL11.GL_NEAREST);
			program.bind();
			program.uniform1i(scene, 0);
			program.uniform1i(depthSampler, 2);
			program.uniform1i(aoPairs, ao ? HdAmbientOcclusion.pairs(options.quality) : 0);
			if (hasDepth) {
				world.depth.bind();
				float focal = Math.abs(projection[5]) * viewport[3] * 0.5f;
				program.uniform4f(aoParams, projection[10], projection[14], focal, options.ambientOcclusion * 0.01f);
				if (ao) occlusionFrames++;
			}
			boolean dof = HdDepthOfField.active(options, hasDepth);
			program.uniform1i(dofSamples, dof ? HdDepthOfField.samples(options.quality) : 0);
			if (dof) {
				float focus = HdDepthOfField.focusDistance(cameraPitch);
				program.uniform4f(dofParams, HdDepthOfField.maxBlurPixels(height, options.depthOfField),
						focus, HdDepthOfField.range(focus), 0F);
				depthFrames++;
			}
			boolean rays = hasDepth && projection[0] != 0;
			if (rays && (sunlight.ready() || mist.ready())) {
				// The world rectangle may be offset inside the viewport. Native Y points down.
				float sx = 2f / viewport[2], sy = 2f / viewport[3];
				program.uniform4f(ray, width * sx / projection[0], -height * sy / projection[5],
						((left - viewport[0]) * sx - 1 + projection[8]) / projection[0],
						-((bottom - viewport[1]) * sy - 1 + projection[9]) / projection[5]);
			}
			sunlight.bind(rays, options.quality);
			mist.bind(program, rays);
			program.uniform1i(halo, 1);
			program.uniform1i(bloom, options.bloom ? 1 : 0);
			program.uniform1i(grade, options.colorGrading ? 1 : 0);
			program.uniform3f(colorAdjust, HdColorAdjust.saturation(options.saturation),
					HdColorAdjust.contrast(options.contrast), HdColorAdjust.gamma(options.brightness));
			if (HdColorAdjust.active(options)) colorFrames++;
			program.uniform1i(fxaa, options.fxaa ? 1 : 0);
			program.uniform1i(colorMode, mode);
			program.uniform1f(intensity, GpuController.intensity());
			if (options.bloom) {
				GL11.glViewport(0, 0, ping.w, ping.h);
				pass(world, ping.fbo, 1, 1f / ping.w, 1f / ping.h);
				pass(ping, pong.fbo, 2, 1f / ping.w, 0);
				pass(pong, ping.fbo, 2, 0, 1f / ping.h);
				GL13.glActiveTexture(GL13.GL_TEXTURE1);
				GL11.glBindTexture(GL11.GL_TEXTURE_2D, ping.texture);
				GL13.glActiveTexture(GL13.GL_TEXTURE0);
			}
			GL11.glViewport(left, bottom, width, height);
			pass(world, draw, 0, 1f / width, 1f / height);
			frames++;
		} finally {
			GL30.glBindFramebuffer(GL30.GL_READ_FRAMEBUFFER, read);
			GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, draw);
			GL20.glUseProgram(previous);
			GL11.glPopAttrib();
			GL13.glActiveTexture(unit);
		}
	}

	private void pass(Target source, int target, int mode, float dx, float dy) {
		GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, target);
		GL11.glBindTexture(GL11.GL_TEXTURE_2D, source.texture);
		program.uniform1i(stage, mode);
		program.uniform2f(step, dx, dy);
		GL11.glBegin(GL11.GL_TRIANGLES);
		GL11.glVertex2f(-1, -1);
		GL11.glVertex2f(3, -1);
		GL11.glVertex2f(-1, 3);
		GL11.glEnd();
	}

	private void resize(int w, int h, int divisor) {
		if (world == null || world.w != w || world.h != h) {
			releaseTargets();
			world = new Target(w, h);
			allocations++;
		}
		if (divisor == 0) {
			releaseBlur();
			return;
		}
		int bw = reduced(w, divisor), bh = reduced(h, divisor);
		if (ping == null || ping.w != bw || ping.h != bh) {
			releaseBlur();
			ping = new Target(bw, bh);
			pong = new Target(bw, bh);
			allocations += 2;
		}
	}

	String summary() {
		return "postFrames=" + frames + " aoFrames=" + occlusionFrames + " dofFrames=" + depthFrames
				+ " colorFrames=" + colorFrames
				+ " sunlightFrames=" + sunlight.frames + " mistFrames=" + mist.frames + " targetsCreated=" + allocations + " targetBytes=" +
				(world == null ? 0 : world.w * world.h * 4 + world.depth.bytes(world.w, world.h) + (ping == null ? 0 : ping.w * ping.h * 8));
	}

	private void releaseBlur() {
		if (ping != null) ping.destroy();
		if (pong != null) pong.destroy();
		ping = pong = null;
	}

	private void releaseTargets() {
		releaseBlur();
		if (world != null) world.destroy();
		world = null;
	}

	void destroy() {
		releaseTargets();
		program.destroy();
	}

	private static final class Target {
		final int w, h, texture, fbo;
		final HdAmbientOcclusion depth = new HdAmbientOcclusion();

		Target(int w, int h) {
			this.w = w;
			this.h = h;
			texture = GL11.glGenTextures();
			fbo = GL30.glGenFramebuffers();
			try {
				GL11.glBindTexture(GL11.GL_TEXTURE_2D, texture);
				GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_LINEAR);
				GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_LINEAR);
				GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, GL12.GL_CLAMP_TO_EDGE);
				GL11.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, GL12.GL_CLAMP_TO_EDGE);
				GL11.glTexImage2D(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA8, w, h, 0, GL11.GL_RGBA,
						GL11.GL_UNSIGNED_BYTE, (ByteBuffer) null);
				GL30.glBindFramebuffer(GL30.GL_DRAW_FRAMEBUFFER, fbo);
				GL30.glFramebufferTexture2D(GL30.GL_DRAW_FRAMEBUFFER, GL30.GL_COLOR_ATTACHMENT0,
						GL11.GL_TEXTURE_2D, texture, 0);
				if (GL30.glCheckFramebufferStatus(GL30.GL_DRAW_FRAMEBUFFER) != GL30.GL_FRAMEBUFFER_COMPLETE) {
					throw new IllegalStateException("Incomplete 117 HD scene target");
				}
			} catch (RuntimeException | LinkageError error) {
				destroy();
				throw error;
			}
		}

		void destroy() {
			GL30.glDeleteFramebuffers(fbo);
			depth.destroy();
			GL11.glDeleteTextures(texture);
		}
	}
}
