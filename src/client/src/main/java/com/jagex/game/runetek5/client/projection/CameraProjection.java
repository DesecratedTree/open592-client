package com.jagex.game.runetek5.client.projection;

import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.entity.ProjectileAnimation;
import com.jagex.game.runetek5.graphics.font.AbstractFontRenderer;
import com.jagex.game.runetek5.scene.ground.Ground;

/**
 * The client's own world-to-canvas projection, for callers that need to put
 * something on the pixels the game drew.
 *
 * <p>The scene is not projected in Java: the client builds a camera matrix
 * ({@code JavaMatrix.s}, called from {@code Skybox} into
 * {@link Class3_Sub3#aClass31_1}) and hands it to the toolkit, which then maps
 * camera space to pixels as
 * {@code screenX = centreX + x * scale / depth} and
 * {@code screenY = centreY + y * scale / depth} (see {@code JavaModel}'s draw,
 * which uses exactly those four numbers as {@code projectionCenterX},
 * {@code anInt422}, {@code anInt416} and {@code anInt417}).
 *
 * <p>Rather than re-derive that matrix, this class asks the live one to transform
 * the point ({@link Ground#method5660}), so a projected marker lands on the same
 * pixel the geometry it describes does. Only the final division is pure, and that
 * part is {@link #fromCameraSpace}.
 */
public final class CameraProjection {

	/** {@code Toolkit.anInt406}: the depth at which the client stops drawing. */
	public static final int NEAR_PLANE = 50;

	private CameraProjection() {
	}

	/**
	 * The centre x of the scene viewport, as {@code Skybox} passes it to
	 * {@code Toolkit.H}: half the viewport's width, shifted by its letterbox
	 * offset.
	 */
	public static int centreX() {
		return ProjectileAnimation.anInt2600 + Class196.anInt5685 / 2;
	}

	/** The centre y of the scene viewport, the way {@code Skybox} passes it. */
	public static int centreY() {
		return ProjectileAnimation.anInt2574 + Class16_Sub4_Sub2.anInt2527 / 2;
	}

	/**
	 * The pixels one camera-space unit covers at depth one: {@code anInt416} and
	 * {@code anInt417}, which {@code Skybox} sets to {@code anInt6458 << 1}.
	 *
	 * @return the scale, or zero before the first frame has computed it
	 */
	public static int scale() {
		return AbstractFontRenderer.anInt6458 << 1;
	}

	/**
	 * Projects one local point with the frame's live scene camera.
	 *
	 * @param localX the point's local x (128 units to a tile)
	 * @param localY the point's local y on the ground
	 * @param height the point's height above the scene's origin
	 * @return {x, y} on the canvas, or null when the point is at or behind the
	 *         near plane, where the client would not draw it either
	 */
	public static int[] project(int localX, int localY, int height) {
		return project(Class3_Sub3.aClass31_1, localX, localY, height,
			centreX(), centreY(), scale(), NEAR_PLANE);
	}

	/**
	 * Projects one local point with a given camera.
	 *
	 * @param camera the camera matrix the scene is being drawn with
	 * @see #project(int, int, int)
	 */
	public static int[] project(Ground camera, int localX, int localY, int height,
			int centreX, int centreY, int scale, int nearPlane) {
		if (camera == null || scale <= 0) {
			return null;
		}
		int[] cameraSpace = new int[3];
		// The camera matrix carries its own translation, so the point goes in as
		// the world position the scene draws it at.
		camera.method5660(localX, height, localY, cameraSpace);
		return fromCameraSpace(cameraSpace[0], cameraSpace[1], cameraSpace[2],
			centreX, centreY, scale, nearPlane);
	}

	/**
	 * The client's own division of a camera-space point onto the canvas.
	 *
	 * @param viewX  camera-space x, positive to the right
	 * @param viewY  camera-space y, positive downwards on the canvas
	 * @param depth  camera-space depth
	 * @return {x, y} on the canvas, or null at or behind the near plane
	 */
	public static int[] fromCameraSpace(int viewX, int viewY, int depth,
			int centreX, int centreY, int scale, int nearPlane) {
		if (scale <= 0 || depth < nearPlane) {
			return null;
		}
		// The client divides in ints; the long keeps a point just inside the near
		// plane from overflowing into a nonsense pixel.
		return new int[] {
			centreX + (int) ((long) viewX * scale / depth),
			centreY + (int) ((long) viewY * scale / depth)
		};
	}
}
