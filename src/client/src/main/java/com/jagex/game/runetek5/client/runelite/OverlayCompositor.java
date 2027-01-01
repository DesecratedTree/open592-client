package com.jagex.game.runetek5.client.runelite;

import java.awt.Canvas;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.awt.image.DirectColorModel;
import java.awt.image.Raster;
import java.awt.image.WritableRaster;
import java.util.Arrays;
import java.util.Hashtable;
import java.util.function.Consumer;

import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.opengl.GL;
import org.lwjgl.opengl.GL14;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL30;
import org.lwjgl.opengl.GL21;
import org.lwjgl.opengl.GL33;

import jaggl.OpenGL;
import org.lwjgl.opengl.EXTFramebufferObject;

import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.graphics.Toolkit;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;

/**
 * Draws the ported RuneLite overlays into the frame the game presents.
 *
 * <p>The overlays are Java2D, but this client draws through OpenGL: the canvas
 * is a window the GL context owns, and the frame ends in a buffer swap. Painting
 * onto the canvas' AWT graphics therefore lands on the front buffer *after* the
 * swap, and the next swap wipes it, so the overlays blink at the frame rate.
 *
 * <p>Instead the overlays are rendered here into an off-screen ARGB image while
 * the frame is still being built, and that image is drawn over the frame as one
 * screen-aligned, alpha-blended quad. Every layer has the seam upstream gives
 * it: {@code ABOVE_SCENE} once the 3D scene is complete, {@code UNDER_WIDGETS}
 * after the overheads, an interface's overlays once that interface is drawn, and
 * the rest at the end of the frame before it is presented - on every present
 * path, the rectangle update and the full swap alike. Because every pass lands
 * in the frame being built, the overlays are part of the presented frame:
 * nothing can erase them between frames, and they keep working while the scene
 * redraws underneath them.
 *
 * <p>Every entry point is inert while the shell is off: one volatile read per
 * frame, no allocation, no GL call, so the stock path is untouched. The
 * software toolkit, which paints the canvas through AWT, keeps the old
 * paint-onto-the-canvas route because it has no GL frame to composite into.
 */
public final class OverlayCompositor {

	/** The overlay image, backed by {@link #pixels}; replaced when the canvas resizes. */
	private static BufferedImage surface;

	/** The image's pixels, in the {@code 0xAARRGGBB} order the overlay renderer writes. */
	private static int[] pixels;

	private static int width;

	private static int height;

	/** The GL texture the overlay image is uploaded to, or -1 before the first frame. */
	private static int texture = -1;
	private static GlToolkit owner;

	/** Called while the owning context is still current, even on same-size switches. */
	public static void onToolkitStopping(GlToolkit toolkit) {
		if (owner == toolkit) {
			if (texture != -1) GL11.glDeleteTextures(texture);
			texture = -1;
			owner = null;
			failed = false;
		}
	}

	/** Holds one pass' painted region while it is uploaded, reused across passes. */
	private static int[] scratch;

	/** Set when compositing has failed once, so a broken GL state cannot spam or break the loop. */
	private static boolean failed;

	/** {@code GL_ACTIVE_TEXTURE}: which unit fixed-function texturing is configured on. */
	private static final int ACTIVE_TEXTURE = 0x84E0;

	/** {@code GL_CURRENT_PROGRAM}: the shader program bound to the context. */
	private static final int CURRENT_PROGRAM = 0x8B8D;

	/** {@code GL_READ_FRAMEBUFFER_EXT}: the client's read half of the framebuffer binding. */
	private static final int READ_FRAMEBUFFER = 36008;

	/** {@code GL_READ_FRAMEBUFFER_BINDING_EXT}: the framebuffer the client reads from. */
	private static final int READ_FRAMEBUFFER_BINDING = 0x8CAA;

	/** {@code GL_TEXTURE0}. */
	private static final int TEXTURE_UNIT_0 = 33984;

	/** {@code GL_MAX_TEXTURE_UNITS}: how many fixed-function texture units the GL has. */
	private static final int MAX_TEXTURE_UNITS = 0x84E2;

	/** Upper bound on the units the compositor touches, so a bogus limit cannot loop forever. */
	private static final int MAX_UNITS = 16;

	/** {@code GL_VERTEX_PROGRAM_ARB}. */
	private static final int VERTEX_PROGRAM_ARB = 0x8620;

	/** {@code GL_FRAGMENT_PROGRAM_ARB}. */
	private static final int FRAGMENT_PROGRAM_ARB = 0x8804;

	/** {@code GL_TEXTURE_RECTANGLE_ARB}: a target the client's own textures use. */
	private static final int TEXTURE_RECTANGLE = 0x84F5;

	/** {@code GL_TEXTURE_3D}. */
	private static final int TEXTURE_3D = 0x806F;

	/** {@code GL_TEXTURE_CUBE_MAP}. */
	private static final int TEXTURE_CUBE_MAP = 0x8513;

	/** {@code GL_UNPACK_ROW_LENGTH}: the stride GL reads a row of texels with. */
	private static final int UNPACK_ROW_LENGTH = 0x0CF2;

	/** {@code GL_UNPACK_SKIP_ROWS}: rows to step over before the first one read. */
	private static final int UNPACK_SKIP_ROWS = 0x0CF3;

	/** {@code GL_UNPACK_SKIP_PIXELS}: texels to step over before the first one read. */
	private static final int UNPACK_SKIP_PIXELS = 0x0CF4;

	/** {@code GL_UNPACK_ALIGNMENT}: the row alignment GL reads a row with. */
	private static final int UNPACK_ALIGNMENT = 0x0CF5;

	private OverlayCompositor() {
	}

	/**
	 * Composites the layers the end of the frame still owns - {@code ABOVE_WIDGETS}
	 * and {@code ALWAYS_ON_TOP} - into the frame that is about to be presented.
	 *
	 * <p>Called from the client's frame, immediately before the toolkit presents
	 * it, which is the only point where the frame is complete and nothing has
	 * been swapped yet. Every present path goes through here first.
	 *
	 * @param toolkit the toolkit that is about to present the frame
	 */
	public static void compose(Toolkit toolkit) {
		composePass(toolkit, ShellCallbacks::endFrameRemainder, true);
	}

	/**
	 * Composites {@code ABOVE_SCENE} onto the finished 3D scene, before anything
	 * that belongs over the world is drawn.
	 *
	 * @param toolkit the toolkit drawing the scene
	 */
	public static void composeScene(Toolkit toolkit) {
		composePass(toolkit, ShellCallbacks::scene, false);
	}

	/**
	 * Composites {@code UNDER_WIDGETS} after the overheads and chat heads and
	 * before the widgets that sit over them.
	 *
	 * @param toolkit the toolkit drawing the scene
	 */
	public static void composeAboveOverheads(Toolkit toolkit) {
		composePass(toolkit, ShellCallbacks::aboveOverheads, false);
	}

	/**
	 * Composites the overlays pinned to the interface that has just been drawn.
	 *
	 * @param toolkit     the toolkit that drew the interface
	 * @param interfaceId the interface whose draw is complete
	 */
	public static void composeInterface(Toolkit toolkit, int interfaceId) {
		composePass(toolkit, graphics -> ShellCallbacks.interfaceDrawn(graphics, interfaceId), false);
	}

	/**
	 * One layer pass: the caller paints its layers into a cleared image, which is
	 * then drawn into the frame at that layer's seam.
	 *
	 * @param softwareFallback whether the software toolkit, which has no GL frame to
	 *                         composite into, paints every layer in this pass; the
	 *                         scene and interface seams never do, because on that
	 *                         toolkit the end-of-frame pass paints those layers too
	 */
	private static void composePass(Toolkit toolkit, Consumer<Graphics2D> painter, boolean softwareFallback) {
		if (!RuneLiteBootstrap.isRunning() || !ShellCallbacks.isInstalled()) {
			return;
		}
		Canvas canvas = Class164.aCanvas5;
		if (canvas == null) {
			return;
		}
		if (!(toolkit instanceof GlToolkit)) {
			if (softwareFallback) {
				paintOntoCanvas(canvas);
			}
			return;
		}
		if (owner != toolkit) {
			// A numeric name can already belong to a scene texture in a new context.
			// Never upload to or delete the previous context's name here.
			owner = (GlToolkit) toolkit;
			texture = -1;
			failed = false;
		}
		if (failed) return;
		int frameWidth = canvas.getWidth() > 0 ? canvas.getWidth() : GpuPointLight.anInt2881;
		int frameHeight = canvas.getHeight() > 0 ? canvas.getHeight() : EffectiveVertex.anInt5346;
		if (frameWidth <= 0 || frameHeight <= 0) {
			return;
		}
		try {
			int[] painted = paintPass(frameWidth, frameHeight, painter);
			if (painted == null) {
				return;
			}
			blit(frameWidth, frameHeight, painted);
		} catch (Throwable error) {
			// A GL state this does not understand must not take the game down, and
			// the old route still shows the overlays, so use it from here on.
			failed = true;
			System.err.println("[runelite] overlay compositing failed, falling back to canvas painting: " + error);
			error.printStackTrace();
			paintOntoCanvas(canvas);
		}
	}

	/**
	 * Paints one layer pass into the overlay image.
	 *
	 * <p>The image is cleared first, so it holds only what this painter drew; it
	 * is exactly the buffer the quad uploads, which is also what makes a pass
	 * renderable to a file without a GL context.
	 *
	 * @return the region the pass painted, as {minX, minY, maxX, maxY}, or null
	 *         for a layer that drew nothing: an empty layer has nothing to
	 *         upload and nothing to blend, and most frames leave one or two of
	 *         them empty
	 */
	static int[] paintPass(int frameWidth, int frameHeight, Consumer<Graphics2D> painter) {
		ensureSurface(frameWidth, frameHeight);
		Arrays.fill(pixels, 0);
		Graphics2D graphics = surface.createGraphics();
		try {
			painter.accept(graphics);
		} finally {
			graphics.dispose();
		}
		return contentBounds(pixels, frameWidth, frameHeight);
	}

	/**
	 * The region an image holds anything in, as {minX, minY, maxX, maxY}.
	 *
	 * <p>A pass uploads and draws exactly this region. Overlay artwork covers a
	 * small part of the frame, while the frame-sized texture upload it replaces
	 * costs tens of megabytes per pass at 1080p.
	 *
	 * @return the region, or null when every pixel is transparent
	 */
	static int[] contentBounds(int[] buffer, int frameWidth, int frameHeight) {
		if (buffer == null) {
			return null;
		}
		int end = frameWidth * frameHeight;
		int first = firstVisible(buffer, 0, end);
		if (first == end) return null;
		int last = lastVisible(buffer, first, end);
		int top = first / frameWidth, bottom = last / frameWidth;
		int left = first % frameWidth, right = last % frameWidth;
		// Only pixels outside the known horizontal range can expand it.
		for (int row = top * frameWidth; row <= bottom * frameWidth; row += frameWidth) {
			if (left > 0) left = firstVisible(buffer, row, row + left) - row;
			if (right < frameWidth - 1) right = lastVisible(buffer, row + right + 1, row + frameWidth) - row;
			if (left == 0 && right == frameWidth - 1) break;
		}
		return new int[] {left, top, right, bottom};
	}

	// Skip transparent runs eight pixels per branch. RGB may be nonzero at zero alpha.
	private static boolean transparent(int[] p, int i) {
		return ((p[i] | p[i + 1] | p[i + 2] | p[i + 3]
				| p[i + 4] | p[i + 5] | p[i + 6] | p[i + 7]) >>> 24) == 0;
	}

	private static int firstVisible(int[] pixels, int start, int end) {
		while (start <= end - 8 && transparent(pixels, start)) start += 8;
		while (start < end && (pixels[start] >>> 24) == 0) start++;
		return start;
	}

	private static int lastVisible(int[] pixels, int start, int end) {
		while (end - 8 >= start && transparent(pixels, end - 8)) end -= 8;
		while (end > start && (pixels[end - 1] >>> 24) == 0) end--;
		return end - 1;
	}

	/**
	 * The off-screen overlay image for the given frame size, allocating it (and
	 * its pixel buffer) when the size changes.
	 */
	static void ensureSurface(int frameWidth, int frameHeight) {
		if (surface != null && width == frameWidth && height == frameHeight) {
			return;
		}
		pixels = new int[frameWidth * frameHeight];
		DataBufferInt buffer = new DataBufferInt(pixels, pixels.length);
		DirectColorModel model = new DirectColorModel(32, 0xff0000, 0xff00, 0xff, 0xff000000);
		WritableRaster raster = Raster.createWritableRaster(
			model.createCompatibleSampleModel(frameWidth, frameHeight), buffer, null);
		surface = new BufferedImage(model, raster, false, new Hashtable<>());
		width = frameWidth;
		height = frameHeight;
		if (texture != -1) {
			// Only reachable with a live context: the texture exists once a frame has
			// been uploaded, which needs GL.
			GL11.glDeleteTextures(texture);
			texture = -1;
		}
	}

	/**
	 * Draws the painted region of the overlay image over the frame.
	 *
	 * <p>Only that region is uploaded and only that region is drawn, as the same
	 * sub-rectangle of the frame-sized texture: the ordered compositing is
	 * unchanged, because the quad covers exactly the pixels the pass painted.
	 *
	 * <p>The image is uploaded as {@code GL_BGRA} bytes: on a little-endian host
	 * an {@code 0xAARRGGBB} int is exactly B, G, R, A in memory, so the renderer's
	 * buffer is uploaded without a conversion pass.
	 *
	 * <p>The frame is finished here, so the client's state is whatever its last
	 * draw call left behind: 2D immediate mode, but with a texture unit, a shader
	 * program or a client vertex array potentially still live. The quad is drawn
	 * in a state of its own - texture unit 0 only, no shader program, no client
	 * arrays, no bound buffer objects - because any of those left live would bind
	 * the overlay to the client's own texture or draw it from the client's own
	 * vertices, which is exactly what showing garbled or nothing looks like. All
	 * of it is pushed and restored, because the client's next frame is drawn
	 * immediately after this.
	 */
	private static void blit(int frameWidth, int frameHeight, int[] painted) {
		boolean samplers = GL.getCapabilities().OpenGL33 || GL.getCapabilities().GL_ARB_sampler_objects;
		int sampler = samplers ? GL30.glGetIntegeri(GL33.GL_SAMPLER_BINDING, 0) : 0;
		int unpack = GL.getCapabilities().OpenGL21 ? GL11.glGetInteger(GL21.GL_PIXEL_UNPACK_BUFFER_BINDING) : 0;
		int matrixMode = GL11.glGetInteger(GL11.GL_MATRIX_MODE);
		GL11.glPushAttrib(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_CURRENT_BIT);
		try {
			if (sampler != 0) GL33.glBindSampler(0, 0);
			if (unpack != 0) GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, 0);
			GL14.glBlendEquation(GL14.GL_FUNC_ADD);
			drawOverlay(frameWidth, frameHeight, painted);
		} finally {
			GL11.glPopAttrib();
			GL11.glMatrixMode(matrixMode);
			if (unpack != 0) GL15.glBindBuffer(GL21.GL_PIXEL_UNPACK_BUFFER, unpack);
			if (sampler != 0) GL33.glBindSampler(0, sampler);
		}
	}

	private static void drawOverlay(int frameWidth, int frameHeight, int[] painted) {
		int left = painted[0];
		int top = painted[1];
		int regionWidth = painted[2] - left + 1;
		int regionHeight = painted[3] - top + 1;
		boolean depthTest = GL11.glIsEnabled(GL11.GL_DEPTH_TEST);
		boolean cullFace = GL11.glIsEnabled(GL11.GL_CULL_FACE);
		boolean scissorTest = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
		boolean alphaTest = GL11.glIsEnabled(GL11.GL_ALPHA_TEST);
		boolean stencilTest = GL11.glIsEnabled(GL11.GL_STENCIL_TEST);
		// Scene fog is enabled while the world draws. With the identity model view
		// the quad sits at eye z = 0, so linear fog replaces every overlay pixel with
		// the scene fog colour: a tooltip, and every other overlay, becomes a solid
		// pale box. Fog is put back after the draw, like the rest of the state.
		boolean fog = GL11.glIsEnabled(fogEnable());
		// The client's water and particle effects bind and enable ARB programs. A
		// live vertex program transforms this quad with its own matrix and a live
		// fragment program shades it. Disable both without changing their bindings.
		boolean vertexProgram = GL11.glIsEnabled(VERTEX_PROGRAM_ARB);
		boolean fragmentProgram = GL11.glIsEnabled(FRAGMENT_PROGRAM_ARB);
		int oldProgram = GL11.glGetInteger(CURRENT_PROGRAM);
		int oldActiveTexture = GL11.glGetInteger(ACTIVE_TEXTURE);
		// Select unit zero before reading its fixed-function state.
		OpenGL.glActiveTexture(TEXTURE_UNIT_0);
		boolean texturing = GL11.glIsEnabled(GL11.GL_TEXTURE_2D);
		// A unit samples through whichever texture target it has enabled. The
		// client's texture binder enables its target per unit - sprites on
		// GL_TEXTURE_2D, scene and depth captures on GL_TEXTURE_RECTANGLE,
		// volumetric effects on GL_TEXTURE_3D - and leaves the last one set, so
		// enabling 2D here can leave a second target live. With more than one
		// enabled the sampled target is undefined, and rectangle coordinates are
		// texels: our 0..1 coordinates then cover one depth texel of the capture
		// stretched over the whole quad, which is a solid white box.
		boolean rectangleTexture = GL11.glIsEnabled(TEXTURE_RECTANGLE);
		boolean texture3d = GL11.glIsEnabled(TEXTURE_3D);
		boolean cubeMap = GL11.glIsEnabled(TEXTURE_CUBE_MAP);
		boolean texGenS = GL11.glIsEnabled(GL11.GL_TEXTURE_GEN_S);
		boolean texGenT = GL11.glIsEnabled(GL11.GL_TEXTURE_GEN_T);
		boolean texGenQ = GL11.glIsEnabled(GL11.GL_TEXTURE_GEN_Q);
		int boundTexture = GL11.glGetInteger(GL11.GL_TEXTURE_BINDING_2D);
		int textureMode = GL11.glGetTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE);
		// Fixed-function texturing combines every enabled unit, not only unit 0. The
		// client can leave other units enabled (scrolling textures, shadows, the
		// sky cube), and their texture or combiner then replaces or mixes into the
		// overlay quad, so the overlay shows a game texture. Those units are
		// switched off for the draw and put back exactly as they were.
		int unitCount = textureUnitCount(GL11.glGetInteger(MAX_TEXTURE_UNITS));
		boolean[][] otherUnitTargets = new boolean[unitCount - 1][];
		for (int unit = 1; unit < unitCount; unit++) {
			otherUnitTargets[unit - 1] = new boolean[targetCapabilities.length];
		}

		// The overlays belong on the window, not wherever the frame was drawn: the
		// client may leave a framebuffer object bound and the viewport set to a
		// sub-rectangle of the canvas, and a quad drawn there would never be
		// presented. Both are restored before the client draws again.
		int previousFramebuffer = GL11.glGetInteger(EXTFramebufferObject.GL_FRAMEBUFFER_BINDING_EXT);
		// The client binds its targets' read and draw halves separately, so they
		// are saved and put back separately: rebinding only GL_FRAMEBUFFER would
		// move the read side onto the draw side.
		int previousReadFramebuffer = GL11.glGetInteger(READ_FRAMEBUFFER_BINDING);
		int[] previousViewport = new int[4];
		OpenGL.glGetIntegerv(GL11.GL_VIEWPORT, previousViewport, 0);
		// Binding a framebuffer does not reset its draw buffer, and a target the
		// client attached colour to leaves GL_COLOR_ATTACHMENT0 there. That is not
		// a buffer of the window, so a quad drawn with it is dropped with no error
		// anywhere the game would notice.
		int previousDrawBuffer = GL11.glGetInteger(GL11.GL_DRAW_BUFFER);
		OpenGL.glBindFramebufferEXT(EXTFramebufferObject.GL_FRAMEBUFFER_EXT, 0);
		GL11.glDrawBuffer(GL11.GL_BACK);
		OpenGL.glViewport(0, 0, frameWidth, frameHeight);
		GL11.glMatrixMode(GL11.GL_PROJECTION);
		GL11.glPushMatrix();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		GL11.glPushMatrix();
		// The quad's texture coordinates are already the overlay's own pixels. A
		// texture matrix the client left translated or scaled would sample the wrong
		// texels, so the texture matrix is saved and set to identity for the draw.
		GL11.glMatrixMode(GL11.GL_TEXTURE);
		GL11.glPushMatrix();
		GL11.glLoadIdentity();
		GL11.glMatrixMode(GL11.GL_MODELVIEW);
		try {
			for (int unit = 1; unit < unitCount; unit++) {
				OpenGL.glActiveTexture(TEXTURE_UNIT_0 + unit);
				boolean[] targets = otherUnitTargets[unit - 1];
				for (int target = 0; target < targetCapabilities.length; target++) {
					int capability = targetCapabilities[target];
					targets[target] = GL11.glIsEnabled(capability);
					if (targets[target]) {
						GL11.glDisable(capability);
					}
				}
			}
			OpenGL.glActiveTexture(TEXTURE_UNIT_0);
			if (texture == -1) {
				texture = GL11.glGenTextures();
				OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, texture);
				applySamplerState();
				// The whole image is uploaded, not just allocated: an empty allocation
				// (`null` data) leaves every texel undefined, and the quad samples the
				// whole painted region - the transparent pixels around a tooltip and
				// the gap between two overlays included. A driver that answers
				// undefined texels with white fills that region as a white box, and it
				// keeps doing it until the texture is recreated by a canvas resize.
				int[] unpacked = applyTightUnpackState();
				try {
					OpenGL.glTexImage2Di(GL11.GL_TEXTURE_2D, 0, GL11.GL_RGBA, frameWidth, frameHeight, 0,
						GL12.GL_BGRA, GL11.GL_UNSIGNED_BYTE, pixels, 0);
				} finally {
					restoreUnpackState(unpacked);
				}
			} else {
				OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, texture);
				// Re-applied every pass, not only at creation: the sampler state is
				// texture object state, so a texture that ended up with the wrong
				// filters or an incomplete wrap mode would otherwise stay broken until
				// something recreated it - which is what a canvas refresh does.
				applySamplerState();
				uploadRegion(left, top, regionWidth, regionHeight, frameWidth);
			}

			OpenGL.glUseProgramObjectARB(0L);
			GL11.glDisable(VERTEX_PROGRAM_ARB);
			GL11.glDisable(FRAGMENT_PROGRAM_ARB);

			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glLoadIdentity();
			OpenGL.glOrtho(0.0D, frameWidth, frameHeight, 0.0D, -1.0D, 1.0D);
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glLoadIdentity();
			GL11.glDisable(GL11.GL_DEPTH_TEST);
			GL11.glDisable(GL11.GL_CULL_FACE);
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			GL11.glDisable(GL11.GL_ALPHA_TEST);
			GL11.glDisable(GL11.GL_STENCIL_TEST);
			GL11.glDisable(fogEnable());
			// The uploaded pixels are straight (not premultiplied) ARGB, so the
			// texture's alpha is the coverage to blend with.
			GL11.glEnable(GL11.GL_BLEND);
			GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
			GL11.glDisable(GL11.GL_COLOR_LOGIC_OP);
			GL11.glColorMask(true, true, true, true);
			GL11.glDisable(GL11.GL_TEXTURE_GEN_S);
			GL11.glDisable(GL11.GL_TEXTURE_GEN_T);
			GL11.glDisable(GL11.GL_TEXTURE_GEN_Q);
			GL11.glDisable(TEXTURE_RECTANGLE);
			GL11.glDisable(TEXTURE_3D);
			GL11.glDisable(TEXTURE_CUBE_MAP);
			GL11.glEnable(GL11.GL_TEXTURE_2D);
			GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, GL11.GL_REPLACE);
			GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
			// The texture is the frame's size and the quad spans the region's own
			// pixels, so one texel is one pixel exactly as it was for the whole
			// frame: the region's texel boundaries land on its pixel boundaries.
			float u0 = left / (float) frameWidth;
			float u1 = (left + regionWidth) / (float) frameWidth;
			float v0 = top / (float) frameHeight;
			float v1 = (top + regionHeight) / (float) frameHeight;
			int right = left + regionWidth;
			int bottom = top + regionHeight;
			GL11.glBegin(GL11.GL_QUADS);
			GL11.glTexCoord2f(u0, v0);
			GL11.glVertex2i(left, top);
			GL11.glTexCoord2f(u1, v0);
			GL11.glVertex2i(right, top);
			GL11.glTexCoord2f(u1, v1);
			GL11.glVertex2i(right, bottom);
			GL11.glTexCoord2f(u0, v1);
			GL11.glVertex2i(left, bottom);
			GL11.glEnd();
		} finally {
			OpenGL.glUseProgramObjectARB(oldProgram);
			setEnabled(VERTEX_PROGRAM_ARB, vertexProgram);
			setEnabled(FRAGMENT_PROGRAM_ARB, fragmentProgram);
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			GL11.glPopMatrix();
			GL11.glMatrixMode(GL11.GL_TEXTURE);
			GL11.glPopMatrix();
			GL11.glMatrixMode(GL11.GL_PROJECTION);
			GL11.glPopMatrix();
			GL11.glMatrixMode(GL11.GL_MODELVIEW);
			OpenGL.glViewport(previousViewport[0], previousViewport[1], previousViewport[2], previousViewport[3]);
			OpenGL.glBindFramebufferEXT(EXTFramebufferObject.GL_FRAMEBUFFER_EXT, previousFramebuffer);
			if (previousReadFramebuffer != previousFramebuffer) {
				OpenGL.glBindFramebufferEXT(READ_FRAMEBUFFER, previousReadFramebuffer);
			}
			GL11.glDrawBuffer(previousDrawBuffer);
			setEnabled(GL11.GL_DEPTH_TEST, depthTest);
			setEnabled(GL11.GL_CULL_FACE, cullFace);
			setEnabled(GL11.GL_SCISSOR_TEST, scissorTest);
			setEnabled(GL11.GL_ALPHA_TEST, alphaTest);
			setEnabled(GL11.GL_STENCIL_TEST, stencilTest);
			setEnabled(fogEnable(), fog);
			setEnabled(GL11.GL_TEXTURE_GEN_S, texGenS);
			setEnabled(GL11.GL_TEXTURE_GEN_T, texGenT);
			setEnabled(GL11.GL_TEXTURE_GEN_Q, texGenQ);
			setEnabled(GL11.GL_TEXTURE_2D, texturing);
			setEnabled(TEXTURE_RECTANGLE, rectangleTexture);
			setEnabled(TEXTURE_3D, texture3d);
			setEnabled(TEXTURE_CUBE_MAP, cubeMap);
			GL11.glTexEnvi(GL11.GL_TEXTURE_ENV, GL11.GL_TEXTURE_ENV_MODE, textureMode);
			OpenGL.glBindTexture(GL11.GL_TEXTURE_2D, boundTexture);
			for (int unit = 1; unit < unitCount; unit++) {
				OpenGL.glActiveTexture(TEXTURE_UNIT_0 + unit);
				boolean[] targets = otherUnitTargets[unit - 1];
				for (int target = 0; target < targetCapabilities.length; target++) {
					if (targets[target]) {
						GL11.glEnable(targetCapabilities[target]);
					}
				}
			}
			OpenGL.glActiveTexture(oldActiveTexture);
		}
	}

	/**
	 * The wrap mode the overlay texture must be given.
	 *
	 * <p>The texture is the canvas' size, which is essentially never a power of
	 * two, and a non-power-of-two texture is only complete with
	 * {@code GL_CLAMP_TO_EDGE}: {@code GL_CLAMP} makes it incomplete, and an
	 * incomplete texture samples as solid white, so the whole painted region - a
	 * tooltip, and the gap between two overlays - is drawn as a white box.
	 *
	 * <p>Clamping at the edge also keeps the quad's own sampling right: it never
	 * reaches the texels outside the uploaded region, which still hold the
	 * previous pass' pixels.
	 */
	static int textureWrapMode() {
		return GL12.GL_CLAMP_TO_EDGE;
	}

	/** The texture targets an overlay draw switches off on the other texture units. */
	private static final int[] targetCapabilities = {
		GL11.GL_TEXTURE_1D, GL11.GL_TEXTURE_2D, TEXTURE_RECTANGLE, TEXTURE_3D, TEXTURE_CUBE_MAP,
	};

	/** The scene fog enable the overlay quad must draw without. */
	static int fogEnable() {
		return GL11.GL_FOG;
	}

	/**
	 * How many fixed-function texture units to switch off for an overlay draw.
	 * Unit 0 always stays on for the overlay's own texture; a driver reporting
	 * nothing sensible falls back to one unit, and the count is capped so a bad
	 * value cannot spin the loop.
	 */
	static int textureUnitCount(int maxTextureUnits) {
		return Math.max(1, Math.min(MAX_UNITS, maxTextureUnits));
	}

	/**
	 * Sets the overlay texture's own sampling state on the texture bound to
	 * {@code GL_TEXTURE_2D}.
	 *
	 * <p>One texel is one pixel and the quad is aligned to them, so nearest
	 * sampling is exact. Linear would read the texels just outside the uploaded
	 * region, which hold the previous pass' pixels.
	 */
	private static void applySamplerState() {
		OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MIN_FILTER, GL11.GL_NEAREST);
		OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_MAG_FILTER, GL11.GL_NEAREST);
		OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_S, textureWrapMode());
		OpenGL.glTexParameteri(GL11.GL_TEXTURE_2D, GL11.GL_TEXTURE_WRAP_T, textureWrapMode());
	}

	/**
	 * Uploads just the painted region into the frame-sized texture, at its own
	 * coordinates.
	 *
	 * <p>The rows of a region narrower than the frame are not contiguous in the
	 * image, so they are gathered into a scratch buffer first.
	 */
	private static void uploadRegion(int left, int top, int regionWidth, int regionHeight, int frameWidth) {
		int needed = regionWidth * regionHeight;
		if (scratch == null || scratch.length < needed) {
			scratch = new int[needed];
		}
		if (regionWidth == frameWidth) {
			System.arraycopy(pixels, top * frameWidth, scratch, 0, needed);
		} else {
			for (int row = 0; row < regionHeight; row++) {
				System.arraycopy(pixels, (top + row) * frameWidth + left, scratch, row * regionWidth, regionWidth);
			}
		}
		int[] unpacked = applyTightUnpackState();
		try {
			OpenGL.glTexSubImage2Di(GL11.GL_TEXTURE_2D, 0, left, top, regionWidth, regionHeight,
				GL12.GL_BGRA, GL11.GL_UNSIGNED_BYTE, scratch, 0);
		} finally {
			restoreUnpackState(unpacked);
		}
	}

	/**
	 * The pixel-unpack state a tightly packed upload is read with, as
	 * {@code {pname, value}} pairs: no row stride, no skipped rows or pixels, and
	 * four-byte alignment.
	 *
	 * <p>These are context state, not texture state: the client's own texture
	 * uploads change them (its 2D textures upload four-byte-aligned pixels at
	 * alignment 1 and set a row length), and a row length or a skip left behind
	 * makes GL read every row after the first from the wrong place in the buffer,
	 * which is a garbled or empty upload. Every pass forces its own state instead
	 * of trusting what the client left.
	 */
	static int[] tightUnpackState() {
		return new int[] {
			UNPACK_ROW_LENGTH, 0,
			UNPACK_SKIP_ROWS, 0,
			UNPACK_SKIP_PIXELS, 0,
			UNPACK_ALIGNMENT, 4,
		};
	}

	/** Forces {@link #tightUnpackState()}, returning the state it replaced. */
	private static int[] applyTightUnpackState() {
		int[] state = tightUnpackState();
		int[] previous = new int[state.length / 2];
		for (int i = 0; i < state.length; i += 2) {
			previous[i / 2] = GL11.glGetInteger(state[i]);
			OpenGL.glPixelStorei(state[i], state[i + 1]);
		}
		return previous;
	}

	private static void restoreUnpackState(int[] previous) {
		int[] state = tightUnpackState();
		for (int i = 0; i < state.length; i += 2) {
			OpenGL.glPixelStorei(state[i], previous[i / 2]);
		}
	}

	private static void setEnabled(int capability, boolean enabled) {
		if (enabled) {
			GL11.glEnable(capability);
		} else {
			GL11.glDisable(capability);
		}
	}

	/**
	 * The software toolkit's path: paint over the canvas it has just drawn, as the
	 * frame seam always did.
	 */
	private static void paintOntoCanvas(Canvas canvas) {
		Graphics graphics = canvas.getGraphics();
		if (graphics == null) {
			return;
		}
		try {
			ShellCallbacks.endFrame(graphics);
		} finally {
			graphics.dispose();
		}
	}

	/** Draws a prepared overlay pass into the current frame; for GPU checks. */
	static void blitForTest(int frameWidth, int frameHeight, int[] painted) {
		blit(frameWidth, frameHeight, painted);
	}

	/** The composited image, or null before the first frame. */
	static BufferedImage surfaceForTest() {
		return surface;
	}

	/** The composited image's pixels, or null before the first frame. */
	static int[] pixelsForTest() {
		return pixels;
	}

	static void resetForTest() {
		surface = null;
		pixels = null;
		width = 0;
		height = 0;
		texture = -1;
		failed = false;
	}
}
