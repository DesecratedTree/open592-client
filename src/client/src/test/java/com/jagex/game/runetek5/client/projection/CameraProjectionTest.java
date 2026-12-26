package com.jagex.game.runetek5.client.projection;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

import com.jagex.game.runetek5.JavaMatrix;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The projection has to answer the way the client's own toolkit does: a point on
 * the view's axis lands on the viewport's centre, a point beside it lands beside
 * the centre in proportion to the same scale and depth the client divides with,
 * and nothing at or behind the near plane is drawn at all.
 */
class CameraProjectionTest {

	private static final int CENTRE_X = 400;
	private static final int CENTRE_Y = 300;
	/** What Skybox passes to Toolkit.H: the pixels a camera-space unit covers at depth one. */
	private static final int SCALE = 1000;

	@Test
	@DisplayName("a point down the view's axis projects to the viewport's centre")
	void fromCameraSpace_shouldPutTheViewAxisAtTheCentre() {
		assertArrayEquals(new int[] {CENTRE_X, CENTRE_Y},
			CameraProjection.fromCameraSpace(0, 0, 1000,
				CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE));
	}

	@Test
	@DisplayName("the client's own ratio, x * scale / depth, places a point beside the axis")
	void fromCameraSpace_shouldScaleByDepth() {
		// Half a depth to the right is half a scale in pixels; twice the depth is
		// half as far from the centre.
		assertAll(
			() -> assertArrayEquals(new int[] {CENTRE_X + SCALE / 2, CENTRE_Y},
				CameraProjection.fromCameraSpace(500, 0, 1000,
					CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE),
				"500 units across at depth 1000 is half a scale"),
			() -> assertArrayEquals(new int[] {CENTRE_X + SCALE / 4, CENTRE_Y},
				CameraProjection.fromCameraSpace(500, 0, 2000,
					CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE),
				"twice as deep is half as far from the centre")
		);
	}

	@Test
	@DisplayName("camera-space y is already canvas y, which grows downwards")
	void fromCameraSpace_shouldAddCanvasY() {
		// This is the direction the client's own draw uses (screenY = centre + y *
		// scale / depth), so the projection must not flip it.
		assertArrayEquals(new int[] {CENTRE_X, CENTRE_Y + SCALE},
			CameraProjection.fromCameraSpace(0, 1000, 1000,
				CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE));
	}

	@Test
	@DisplayName("the near plane is where the client stops drawing")
	void fromCameraSpace_shouldRefuseTheNearPlane() {
		assertAll(
			() -> assertNull(CameraProjection.fromCameraSpace(0, 0,
					CameraProjection.NEAR_PLANE - 1, CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE),
				"a point in front of the near plane is drawn"),
			() -> assertNotNull(CameraProjection.fromCameraSpace(0, 0,
					CameraProjection.NEAR_PLANE, CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE),
				"a point on the near plane is"),
			() -> assertNull(CameraProjection.fromCameraSpace(0, 0, -1,
					CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE),
				"a point behind the camera has no canvas position")
		);
	}

	@Test
	@DisplayName("no scale is no projection, and neither is no camera")
	void project_shouldRefuseWhatItCannotProject() {
		JavaMatrix camera = new JavaMatrix();
		assertAll(
			() -> assertNull(CameraProjection.fromCameraSpace(0, 0, 1000,
					CENTRE_X, CENTRE_Y, 0, CameraProjection.NEAR_PLANE),
				"a scale of zero would divide the canvas away"),
			() -> assertNull(CameraProjection.project(null, 3200, 3200, 1000,
					CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE),
				"a missing camera projects nothing"),
			() -> assertNull(CameraProjection.project(camera, 3200, 3200, 1000,
					CENTRE_X, CENTRE_Y, 0, CameraProjection.NEAR_PLANE),
				"a camera with no scale projects nothing")
		);
	}

	@Test
	@DisplayName("a point goes through the camera matrix, translation and all")
	void project_shouldUseTheCameraMatrix() {
		// An identity camera at (1000, 500, 1000) in (x, height, z). The client's
		// camera matrix carries its translation the way JavaMatrix.s builds it:
		// the negated camera position, so a world point arrives relative to it.
		JavaMatrix camera = new JavaMatrix();
		camera.o(-1000, -500, -1000);

		int[] projected = CameraProjection.project(camera, 2000, 2000, 1500,
			CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE);

		assertArrayEquals(new int[] {CENTRE_X + SCALE, CENTRE_Y + SCALE}, projected);
	}

	@Test
	@DisplayName("a point level with the camera is on the near plane, not on the canvas")
	void project_shouldRefuseAPointWithNoDepth() {
		JavaMatrix camera = new JavaMatrix();
		camera.o(-1000, -500, -1000);

		assertNull(CameraProjection.project(camera, 1000, 1000, 500,
			CENTRE_X, CENTRE_Y, SCALE, CameraProjection.NEAR_PLANE));
	}
}
