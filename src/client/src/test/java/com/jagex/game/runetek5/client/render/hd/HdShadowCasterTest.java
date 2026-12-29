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
			assertEquals(599, HdShadowCaster.limit(list, 3, 1000, 0));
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
