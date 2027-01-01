package com.jagex.game.runetek5.client.render.hd;

import com.jagex.game.runetek5.buffer.ArrayBufferGL;
import com.jagex.game.runetek5.buffer.ElementsBufferGL;
import com.jagex.game.runetek5.deob.Class177;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HdShadowCasterTest {
	@Test
	void lightBoxKeepsIntersectingBoundsAndUnknownGeometry() {
		Buffer buffer = new Buffer();
		Class177 layout = new Class177(buffer, 5126, 3, 0);
		HdShadowMap.ShadowView view = HdShadowMap.select(new float[] {0, 1, 0}, 100, 0, 200, 40, 60, 100);
		float[] m = HdShadowMap.identity();
		m[12] = 150;
		m[14] = 200;
		HdShadowCaster caster = new HdShadowCaster(layout, buffer, 0, 3, m, 10, -20, 0);
		assertFalse(caster.outside(view));
		m[12]++;
		assertTrue(caster.outside(view));
		m[0] = 2;
		assertFalse(caster.outside(view));
		m[14] = 129;
		assertTrue(caster.outside(view));
		m[6] = -1;
		assertFalse(caster.outside(view));
		m[12] = -1000;
		assertFalse(new HdShadowCaster(layout, buffer, 0, 3, m).outside(view));
		assertFalse(new HdShadowCaster(layout, buffer, 0, 3, null).outside(view));
	}
	@Test
	void streamedPositionCopiesAreBoundedAndContainCompleteVertices() {
		assertTrue(HdShadowStreams.fits(0, 36, 12));
		assertTrue(HdShadowStreams.fits(63, 128 * 1024, 32));
		assertFalse(HdShadowStreams.fits(64, 36, 12));
		assertFalse(HdShadowStreams.fits(0, 128 * 1024 + 32, 32));
		assertFalse(HdShadowStreams.fits(0, 35, 12));
		assertFalse(HdShadowStreams.fits(0, 0, 12));
		assertFalse(HdShadowStreams.fits(0, 12, 0));
	}

	@Test
	void mergesOnlyAdjacentTrianglesFromOneUnchangedSubmission() {
		Buffer buffer = new Buffer();
		Class177 layout = new Class177(buffer, 5126, 3, 4);
		float[] matrix = HdShadowMap.identity();
		HdShadowCaster caster = new HdShadowCaster(layout, buffer, 3, 6, matrix);
		assertFalse(caster.append(layout, buffer, 12, 3, matrix));
		assertFalse(caster.append(layout, buffer, 9, 3, matrix.clone()));
		assertFalse(caster.append(layout, new Buffer(), 9, 3, matrix));
		assertTrue(caster.append(layout, buffer, 9, 3, matrix));
		assertEquals(9, caster.count);
		buffer.method3657(new byte[6], 6);
		assertFalse(caster.append(layout, buffer, 12, 3, matrix));
	}

	@Test
	void closestCurrentModelsAndTerrainSurviveEitherDrawOrder() {
		Buffer buffer = new Buffer();
		Class177 layout = new Class177(buffer, 5126, 3, 4);
		Buffer stream = new Buffer();
		HdShadowCaster stale = new HdShadowCaster(layout, stream, 0, 3, null);
		stream.method3657(new byte[6], 6);
		HdShadowCaster ground = new HdShadowCaster(layout, buffer, 0, 3, null);
		for (int direction : new int[] {1, -1}) {
			java.util.List<HdShadowCaster> list = new java.util.ArrayList<>();
			list.add(stale);
			for (int i = -300; i <= 300; i++) {
				float[] matrix = HdShadowMap.identity();
				matrix[12] = 1000 + direction * i;
				list.add(new HdShadowCaster(layout, buffer, 0, 3, matrix));
			}
			list.add(ground);
			HdShadowSelection selection = new HdShadowSelection();
			selection.select(list, null, 3, 1000, 0);
			assertEquals(1, selection.staleTerrain);
			assertEquals(599, selection.dropped);
			assertEquals(3, list.size());
			assertSame(ground, list.get(0));
			assertEquals(1000f, list.get(1).worldMatrix[12]);
			assertEquals(999f, list.get(2).worldMatrix[12]);
		}
	}

	@Test
	void rejectsRewrittenIndicesOrPositionsEvenWhenStorageIsReused() {
		Buffer positions = new Buffer();
		Buffer indices = new Buffer();
		Class177 layout = new Class177(positions, 5126, 3, 4);
		HdShadowCaster caster = new HdShadowCaster(layout, indices, 0, 12, null);
		assertTrue(caster.isCurrent());
		indices.method3657(new byte[6], 6);
		assertFalse(caster.isCurrent());

		caster = new HdShadowCaster(layout, indices, 0, 3, null);
		assertTrue(caster.isCurrent());
		layout.anInterface11_7 = null;
		layout.aByte55 = 0;
		assertSame(positions, caster.vertices.anInterface11_7);
		assertEquals(4, caster.vertices.aByte55);
		positions.method5184(48, 16, new byte[48]);
		assertFalse(caster.isCurrent());
	}

	@Test
	void reflectedPoseKeepsColourLayoutAndRejectsReusedBuffers() {
		Buffer vertices = new Buffer();
		Buffer colours = new Buffer();
		Class177 colour = new Class177(colours, 5121, 4, 12);
		HdShadowCaster mesh = new HdShadowCaster(new Class177(vertices, 5126, 3, 0),
				vertices, 0, 3, HdShadowMap.identity());
		HdAnimatedReflections.Pose pose = new HdAnimatedReflections.Pose(mesh, colour);
		colour.anInterface11_7 = null;
		assertTrue(pose.current());
		assertSame(colours, mesh.colours.anInterface11_7);
		colours.method5184(48, 16, new byte[48]);
		assertFalse(pose.current());
	}

	@Test
	void entityReflectionsCanUseStableUnstreamedGeometryAndExpireAtSceneChanges() {
		HdAnimatedReflections reflections = new HdAnimatedReflections();
		HdShadowStreams streams = new HdShadowStreams();
		Buffer positions = new Buffer(), colours = new Buffer(), indices = new Buffer();
		Class177 vertex = new Class177(positions, 5126, 3, 0);
		Class177 colour = new Class177(colours, 5121, 4, 0);
		float[] matrix = HdShadowMap.identity();
		matrix[12] = 128;
		reflections.addEntity(streams, vertex, colour, indices, 9, matrix, 32, -100, 0);
		assertTrue(reflections.active.isEmpty());
		reflections.advance(true);
		assertEquals(1, reflections.active.size());
		HdAnimatedReflections.Pose pose = reflections.active.get(0);
		assertTrue(pose.entity);
		assertTrue(pose.current());
		assertEquals(9, pose.mesh.count);
		assertEquals(128, pose.mesh.worldMatrix[12]);
		indices.method3657(new byte[6], 6);
		assertFalse(pose.current());
		reflections.addEntity(streams, vertex, colour, indices, 9, matrix, 32, -100, 0);
		reflections.advance(false);
		assertTrue(reflections.active.isEmpty());
	}

	@Test
	void entityReflectionCaptureIsBoundedAndAllowsColourOnlyStreams() {
		assertTrue(HdShadowStreams.fitsLayout(0, 16, 4));
		assertFalse(HdShadowStreams.fits(0, 16, 4));
		assertFalse(HdShadowStreams.fitsLayout(0, 15, 4));
		assertFalse(HdShadowStreams.fitsLayout(HdShadowStreams.SLOTS, 16, 4));
		HdAnimatedReflections reflections = new HdAnimatedReflections();
		HdShadowStreams streams = new HdShadowStreams();
		Buffer buffer = new Buffer();
		Class177 layout = new Class177(buffer, 5126, 3, 0);
		reflections.addEntity(streams, null, layout, buffer, 3, HdShadowMap.identity(), 0, 0, 0);
		for (int i = 0; i < HdShadowStreams.SLOTS + 10; i++) {
			reflections.addEntity(streams, layout, layout, buffer, 3, HdShadowMap.identity(), 0, 0, 0);
		}
		reflections.advance(true);
		assertEquals(HdShadowStreams.SLOTS, reflections.active.size());
	}

	@Test void sceneryKeepsMaterialBoundariesAndRejectsStaleCutouts() {
		HdStaticScene scene = new HdStaticScene();
		Buffer positions = new Buffer(), colours = new Buffer(), uv = new Buffer();
		Class177 texture = new Class177(uv, 5126, 2, 0);
		scene.batch(new Class177(positions, 5126, 3, 0), new Class177(colours, 5121, 4, 0),
				texture, false, new Buffer(), new int[]{0, 1, 2, 3, 4}, new short[]{-1, 900, 900, 901},
				128, -32, 256, 60, -100, 0, true);
		assertEquals(3, scene.objects.size());
		HdShadowCaster fence = scene.objects.get(1);
		assertTrue(fence.nativeOnly);
		assertEquals(6, fence.count);
		assertEquals(900, fence.material);
		texture.anInterface11_7 = null;
		assertTrue(fence.isCurrent());
		uv.method5184(0, 0, null);
		assertFalse(fence.isCurrent());
		assertTrue(scene.objects.get(0).isCurrent());
		colours.method5184(0, 0, null);
		assertFalse(scene.objects.get(0).isCurrent());
	}

	@Test
	void selectionMatchesStableSortAcrossBudgetsAndDenseTies() {
		HdShadowSelection selection = new HdShadowSelection();
		java.util.Random random = new java.util.Random(592);
		Buffer buffer = new Buffer();
		Class177 layout = new Class177(buffer, 5126, 3, 0);
		for (int size : new int[] {17, 1400, 47, 800}) {
			java.util.List<HdShadowCaster> scene = new java.util.ArrayList<>();
			for (int i = 0; i < size; i++) {
				float[] m = HdShadowMap.identity();
				int range = i % 2 == 0 ? 1 : 100;
				m[12] = random.nextBoolean() ? range : -range;
				m[13] = random.nextInt(9) - 4;
				m[14] = random.nextBoolean() ? range : -range;
				scene.add(new HdShadowCaster(layout, buffer, 0, 3, i < 2 ? null : m));
			}
			java.util.List<HdShadowCaster> sorted = new java.util.ArrayList<>(scene);
			sorted.sort((a, b) -> {
				int cmp = Float.compare(a.distanceSquared(0, 0), b.distanceSquared(0, 0));
				for (int axis = 12; axis <= 14 && cmp == 0; axis++)
					cmp = Float.compare(a.worldMatrix[axis], b.worldMatrix[axis]);
				return cmp;
			});
			for (int budget : new int[] {0, 1, 13, 640, size, size + 1}) {
				java.util.List<HdShadowCaster> actual = new java.util.ArrayList<>(scene);
				selection.select(actual, null, budget, 0, 0);
				int kept = Math.min(budget, size);
				assertEquals(size - kept, selection.dropped);
				assertEquals(kept, actual.size());
				assertEquals(new java.util.HashSet<>(sorted.subList(0, kept)), new java.util.HashSet<>(actual));
				if (budget >= size) assertEquals(scene, actual);
			}
		}
	}

	@Test
	void textureScrollMatchesNativeSizesAndWraps() {
		assertEquals(0.5f, HdSilhouette.phase(1600, true));
		assertEquals(0f, HdSilhouette.phase(3200, true));
		assertEquals(0.5f, HdSilhouette.phase(3200, false));
		assertEquals(0f, HdSilhouette.phase(6400, false));
		assertEquals(-0.25f, HdSilhouette.phase(-1600, false));
	}

	@Test
	void staticBatchesReuseOnlyMatchingLiveBuffers() {
		Buffer buffer = new Buffer();
		Class177 layout = new Class177(buffer, 5126, 3, 0);
		HdStaticScene scene = new HdStaticScene();
		int[] ranges = {0, 1, 2};
		short[] materials = {10, 10};
		Runnable collect = () -> scene.batch(layout, layout, layout, true, buffer, ranges, materials,
				10, 20, 30, 4, -2, 0, true);
		collect.run();
		assertEquals(1, scene.objects.size());
		HdShadowCaster original = scene.objects.get(0);
		assertEquals(6, original.count);
		scene.clear();
		scene.clear();
		collect.run();
		assertSame(original, scene.objects.get(0));
		buffer.method3657(new byte[6], 6);
		scene.clear();
		collect.run();
		HdShadowCaster fresh = scene.objects.get(0);
		assertNotSame(original, fresh);
		assertFalse(original.isCurrent());
		assertTrue(fresh.isCurrent());
		materials[1] = 20;
		scene.clear();
		collect.run();
		assertEquals(2, scene.objects.size());
		assertNotSame(fresh, scene.objects.get(0));
		assertEquals(6, fresh.count);
		scene.release();
	}

	@Test
	void equalDistancesStillUseCurrentTransformsAtTheBudgetBoundary() {
		Buffer buffer = new Buffer();
		Class177 layout = new Class177(buffer, 5126, 3, 0);
		HdShadowSelection selection = new HdShadowSelection();
		for (int sign : new int[] {1, -1, 1}) {
			java.util.List<HdShadowCaster> list = new java.util.ArrayList<>();
			for (int x : new int[] {sign, -sign}) {
				float[] matrix = HdShadowMap.identity();
				matrix[12] = x;
				list.add(new HdShadowCaster(layout, buffer, 0, 3, matrix));
			}
			HdShadowCaster expected = list.get(sign > 0 ? 1 : 0);
			selection.select(list, null, 1, 0, 0);
			assertSame(expected, list.get(0));
		}
	}

	private static final class Buffer implements ArrayBufferGL, ElementsBufferGL {
		private long revision;

		public long contentRevision() { return revision; }
		public void method3657(byte[] bytes, int size) { revision++; }
		public void method5184(int size, int stride, byte[] bytes) { revision++; }
		public int getId() { return 0; }
		public long getAddress() { return 0; }
		public int getStride() { return 5123; }
		public int method5181() { return 0; }
		public int method5182() { return 16; }
	}
}
