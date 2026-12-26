package com.jagex.game.runetek5.client.projection;

import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.scene.ground.Ground;

/**
 * The canvas hull of an entity's model, the shape RuneLite's NPC indicator
 * fills.
 *
 * <p>592 does not rotate a model into the world before drawing it: the entity's
 * placement matrix on its {@link Ground} carries the yaw and the position, and
 * the client's camera matrix carries the view. This walks the model's vertices
 * through those same two matrices - the entity's, exactly as the renderer was
 * given it, and the frame's own camera - and then divides them onto the canvas
 * with {@link CameraProjection}. Nothing here re-derives a rotation, so the hull
 * wraps the faces of the model the client has just drawn.
 */
public final class ModelHull {

	private ModelHull() {
	}

	/**
	 * Projects a model placed by the entity whose placement matrix this is.
	 *
	 * @param model     the model the entity built this frame
	 * @param placement the entity's matrix, already turned to its yaw and moved
	 *                  to its position by {@code Ground.ra} and {@code Ground.o}
	 * @return the canvas hull, or null when the model keeps no vertices a caller
	 *         can read, or when nothing of it is in front of the camera
	 */
	public static int[] of(Model model, Ground placement) {
		Ground camera = Class3_Sub3.aClass31_1;
		if (camera == null) {
			return null;
		}
		return hull(model, placement, camera,
			CameraProjection.centreX(), CameraProjection.centreY(),
			CameraProjection.scale(), CameraProjection.NEAR_PLANE);
	}

	/**
	 * @param placement  the entity's placement matrix
	 * @param camera     the camera matrix the scene is being drawn with
	 * @return the canvas hull, or null when it covers no area
	 */
	public static int[] hull(Model model, Ground placement, Ground camera,
			int centreX, int centreY, int scale, int nearPlane) {
		if (model == null || placement == null || camera == null) {
			return null;
		}
		int count = model.hullVertexCount();
		int[] vertexX = model.hullVertexX();
		int[] vertexY = model.hullVertexY();
		int[] vertexZ = model.hullVertexZ();
		if (count <= 0 || vertexX == null || vertexY == null || vertexZ == null) {
			return null;
		}
		int vertices = Math.min(count, Math.min(vertexX.length, Math.min(vertexY.length, vertexZ.length)));
		if (vertices <= 0) {
			return null;
		}

		int[] pointsX = new int[vertices];
		int[] pointsY = new int[vertices];
		int[] world = new int[3];
		int[] cameraSpace = new int[3];
		int inFront = 0;
		for (int i = 0; i < vertices; i++) {
			// The entity's matrix, then the camera's: the two transforms the
			// renderer applies to this vertex, in the order it applies them.
			placement.method5660(vertexX[i], vertexY[i], vertexZ[i], world);
			camera.method5660(world[0], world[1], world[2], cameraSpace);
			int[] projected = CameraProjection.fromCameraSpace(cameraSpace[0], cameraSpace[1],
				cameraSpace[2], centreX, centreY, scale, nearPlane);
			if (projected != null) {
				pointsX[inFront] = projected[0];
				pointsY[inFront] = projected[1];
				inFront++;
			}
		}

		return ConvexHull.hull(pointsX, pointsY, inFront);
	}
}
