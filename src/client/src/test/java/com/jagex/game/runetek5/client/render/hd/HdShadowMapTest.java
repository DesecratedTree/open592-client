package com.jagex.game.runetek5.client.render.hd;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("117 HD directional shadow map math")
class HdShadowMapTest {

	private static final float EPSILON = 0.0005F;

	@Test
	@DisplayName("valid sun direction produces an orthonormal basis centered on the box")
	void select_shouldBuildOrthonormalBasis() {
		HdShadowMap.ShadowView view = HdShadowMap.select(new float[] {0.0F, 0.6F, 0.8F},
				10.0F, 20.0F, 30.0F, 100.0F, 200.0F, 400.0F);
		assertEquals(0.0F, view.getSunX(), EPSILON);
		assertEquals(0.6F, view.getSunY(), EPSILON);
		assertEquals(0.8F, view.getSunZ(), EPSILON);
		assertEquals(1.0F, view.getRightX(), EPSILON);
		assertEquals(0.0F, view.getRightY(), EPSILON);
		assertEquals(0.0F, view.getRightZ(), EPSILON);
		assertEquals(0.0F, dot(view.getRightX(), view.getRightY(), view.getRightZ(),
				view.getSunX(), view.getSunY(), view.getSunZ()), EPSILON);
		assertEquals(0.0F, dot(view.getRightX(), view.getRightY(), view.getRightZ(),
				view.getUpX(), view.getUpY(), view.getUpZ()), EPSILON);
		assertEquals(0.0F, dot(view.getUpX(), view.getUpY(), view.getUpZ(),
				view.getSunX(), view.getSunY(), view.getSunZ()), EPSILON);
		assertEquals(1.0F, length(view.getRightX(), view.getRightY(), view.getRightZ()), EPSILON);
		assertEquals(1.0F, length(view.getUpX(), view.getUpY(), view.getUpZ()), EPSILON);
		float[] centre = view.project(10.0F, 20.0F, 30.0F);
		assertEquals(0.5F, centre[0], EPSILON);
		assertEquals(0.5F, centre[1], EPSILON);
		assertEquals(0.5F, centre[2], EPSILON);
	}

	@Test
	@DisplayName("downward and invalid sun vectors are flipped upward or defaulted")
	void select_shouldFlipDownwardAndDefaultInvalid() {
		HdShadowMap.ShadowView flipped = HdShadowMap.select(new float[] {0.0F, -0.6F, -0.8F},
				0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 10.0F);
		assertEquals(0.0F, flipped.getSunX(), EPSILON);
		assertEquals(0.6F, flipped.getSunY(), EPSILON);
		assertEquals(0.8F, flipped.getSunZ(), EPSILON);

		HdShadowMap.ShadowView fallback = HdShadowMap.select(new float[] {Float.NaN, 0.0F, 0.0F},
				0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 10.0F);
		assertTrue(fallback.getSunY() > 0.0F);
		HdShadowMap.ShadowView zero = HdShadowMap.select(new float[] {0.0F, 0.0F, 0.0F},
				0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 10.0F);
		assertTrue(zero.getSunY() > 0.0F);
	}

	@Test
	@DisplayName("vertical and low sun angles stay stable")
	void select_shouldHandleVerticalAndLowSun() {
		HdShadowMap.ShadowView vertical = HdShadowMap.select(new float[] {0.0F, 1.0F, 0.0F},
				0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 10.0F);
		assertEquals(1.0F, vertical.getRightX(), EPSILON);
		assertEquals(0.0F, dot(vertical.getRightX(), vertical.getRightY(), vertical.getRightZ(),
				vertical.getUpX(), vertical.getUpY(), vertical.getUpZ()), EPSILON);
		assertEquals(1.0F, length(vertical.getUpX(), vertical.getUpY(), vertical.getUpZ()), EPSILON);

		HdShadowMap.ShadowView low = HdShadowMap.select(new float[] {1.0F, 0.01F, 0.0F},
				0.0F, 0.0F, 0.0F, 10.0F, 10.0F, 10.0F);
		assertTrue(low.getSunY() > 0.0F);
		assertEquals(0.0F, dot(low.getRightX(), low.getRightY(), low.getRightZ(),
				low.getSunX(), low.getSunY(), low.getSunZ()), EPSILON);
	}

	@Test
	@DisplayName("projection depth decreases toward the sun and stays in range at the centre")
	void project_shouldOrderDepthAlongSunDirection() {
		HdShadowMap.ShadowView view = HdShadowMap.select(new float[] {0.0F, 0.6F, 0.8F},
				0.0F, 0.0F, 0.0F, 100.0F, 100.0F, 400.0F);
		float[] towardSun = view.project(0.0F, 60.0F, 80.0F);
		float[] awayFromSun = view.project(0.0F, -60.0F, -80.0F);
		assertTrue(towardSun[2] < 0.5F);
		assertTrue(awayFromSun[2] > 0.5F);
	}

	@Test
	@DisplayName("camera position inverts the view matrix and scene view is centred there")
	void cameraPosition_shouldInvertViewTranslation() {
		float[] view = new float[] {
			1.0F, 0.0F, 0.0F, 0.0F,
			0.0F, 1.0F, 0.0F, 0.0F,
			0.0F, 0.0F, 1.0F, 0.0F,
			0.0F, 0.0F, -5.0F, 1.0F
		};
		float[] position = HdShadowMap.cameraPosition(view);
		assertEquals(0.0F, position[0], EPSILON);
		assertEquals(0.0F, position[1], EPSILON);
		assertEquals(5.0F, position[2], EPSILON);
		HdShadowMap.ShadowView scene = HdShadowMap.forScene(new float[] {0.0F, 1.0F, 0.0F}, view);
		assertEquals(8.0F, scene.getCentreZ(), EPSILON);
		assertEquals(HdShadowMap.SCENE_EXTENT, scene.getExtentX(), EPSILON);
		assertEquals(HdShadowMap.SCENE_DEPTH_RANGE, scene.getDepthRange(), EPSILON);
	}

	@Test
	void cameraMotionOnlyTranslatesTheGridByWholeTexels() {
		float[] sun = {0.53f, 0.65f, 0.53f};
		float[] camera = HdShadowMap.identity();
		float[] origin = HdShadowMap.forScene(sun, camera, 3200, 3200).project(50, -12, 110);
		for (int i = -128; i <= 128; i++) {
			camera[12] = i * 0.75f;
			camera[14] = i * 0.25f;
			float[] next = HdShadowMap.forScene(sun, camera, 3200, 3200).project(50, -12, 110);
			for (int axis = 0; axis < 2; axis++) {
				float shift = (next[axis] - origin[axis]) * HdShadowMap.SIZE;
				assertEquals(Math.round(shift), shift, 0.001f);
			}
		}
		camera[12] = 1024;
		camera[14] = 0;
		float[] moved = HdShadowMap.forScene(sun, camera, 3208, 3200).project(50 - 1024, -12, 110);
		for (int axis = 0; axis < 3; axis++) assertEquals(origin[axis], moved[axis], 0.000001f);
	}

	@Test
	@DisplayName("affine inverse and multiplication round-trip")
	void invertAffine_shouldRoundTrip() {
		// Column-major rotation about Y plus translation.
		float[] matrix = new float[] {
			0.0F, 0.0F, -1.0F, 0.0F,
			0.0F, 1.0F, 0.0F, 0.0F,
			1.0F, 0.0F, 0.0F, 0.0F,
			5.0F, 6.0F, 7.0F, 1.0F
		};
		float[] product = HdShadowMap.multiply(matrix, HdShadowMap.invertAffine(matrix));
		float[] identity = HdShadowMap.identity();
		for (int index = 0; index < 16; index++) {
			assertEquals(identity[index], product[index], EPSILON);
		}
	}

	private static float dot(float ax, float ay, float az, float bx, float by, float bz) {
		return ax * bx + ay * by + az * bz;
	}

	private static float length(float x, float y, float z) {
		return (float) Math.sqrt(x * x + y * y + z * z);
	}
}
