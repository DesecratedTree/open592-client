package com.jagex.game.runetek5.network.packet;
import com.jagex.game.runetek5.cache.node.lru.ProjectileAnimationNode;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;
import com.jagex.game.runetek5.config.idktype.IDKTypeList;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageTypeList;
import com.jagex.game.runetek5.js5.request.Js5ResourceRequest;
import com.jagex.game.runetek5.deob.Class58;
import com.jagex.game.runetek5.client.camera.Class3_Sub4;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class25;

import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.objtype.ObjTypeList;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class22;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub12;
import com.jagex.game.runetek5.deob.Static380;
import com.jagex.game.runetek5.deob.Static410;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlBitBuffer;
import com.jagex.game.runetek5.js5.Js5MasterIndex;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class InboundPacketsTest {

	@Test
	void failedReadHandsSocketToReconnectAndEndsOnTheNextAttempt() throws IOException {
		BufferedSocket active = QuickchatMessageTypeList.aClass11_5;
		BufferedSocket reconnect = IDKTypeList.aClass11_6;
		int timer = ProjectileAnimationNode.anInt1910;
		int state = VertexDeclarationComponent.anInt6667;
		BufferedSocket failed = new BufferedSocket(new Socket() {
			@Override public java.io.InputStream getInputStream() {
				return new java.io.InputStream() {
					@Override public int read() { return -1; }
					@Override public int available() throws IOException { throw new IOException("disconnected"); }
				};
			}
			@Override public ByteArrayOutputStream getOutputStream() { return new ByteArrayOutputStream(); }
		}, null);
		try {
			// Already reconnecting so the test doesn't initialize the login UI.
			VertexDeclarationComponent.anInt6667 = 40;
			ProjectileAnimationNode.anInt1910 = 0;
			QuickchatMessageTypeList.aClass11_5 = failed;
			assertTrue(InboundPackets.processSafely());
			assertSame(failed, IDKTypeList.aClass11_6);
			assertNull(QuickchatMessageTypeList.aClass11_5);
			assertFalse(InboundPackets.processSafely());
		} finally {
			QuickchatMessageTypeList.aClass11_5 = active;
			IDKTypeList.aClass11_6 = reconnect;
			ProjectileAnimationNode.anInt1910 = timer;
			VertexDeclarationComponent.anInt6667 = state;
			failed.method138();
		}
	}

	@Test
	void tickStopsOnFalseAndNeverAttemptsA101stRead() {
		for (int stop : new int[]{1, 2, 99, 100, 101}) {
			int[] attempts = {0};
			InboundPackets.processTick(() -> ++attempts[0] != stop);
			assertEquals(Math.min(stop, 100), attempts[0]);
		}
	}

	@Test
	void scriptHookReadsReverseArgumentsAndWrapsSequenceBeforeCallback() {
		int previous = Js5ResourceRequest.mediumPos;
		boolean pending = Class58.aBoolean159;
		try {
			byte[] wire = {-1, -1, 's', 'i', 's', 0, 'B', 0, 0, 0, 1, 2, 'A', 0, 0, 0, 0, 42};
			Class4_Sub12_Sub1 packet = new Class4_Sub12_Sub1(wire.length);
			System.arraycopy(wire, 0, packet.buffer, 0, wire.length);
			int[] calls = {0};
			ClientScriptPacket.apply(packet, hook -> {
				assertEquals(wire.length, packet.currentPosition);
				assertArrayEquals(new Object[]{42, "A", 258, "B"}, hook.params);
				assertEquals(0, Js5ResourceRequest.mediumPos);
				assertTrue(Class58.aBoolean159);
				calls[0]++;
			});
			assertEquals(1, calls[0]);
		} finally {
			Js5ResourceRequest.mediumPos = previous;
			Class58.aBoolean159 = pending;
		}
	}

	@Test
	void fragmentedOpcodeLengthsAndPayloadsAdvanceHistoryOnlyOnCompletion() throws IOException {
		Class22 current = IdkType.aClass22_246;
		Class22 last = Class25.aClass22_42;
		Class22 previous = Static380.aClass22_294;
		Class22 oldest = Class190.aClass22_257;
		boolean first = OggOtherStream.aBoolean513;
		int length = PointEntity.anInt4075;
		int idle = Static410.anInt6735;
		int bytes = Class4_Sub6_Sub12.anInt2826;
		try {
			Class4_Sub12_Sub1 wire = new Class4_Sub12_Sub1(32);
			Class4_Sub12_Sub1 packet = new Class4_Sub12_Sub1(32);
			wire.method1139(new int[4]);
			packet.method1139(new int[4]);
			// Two-byte opcode, byte length, then a one-byte opcode and short length.
			wire.method1133(128);
			wire.method1133(74);
			wire.method2551(2);
			wire.method2524(1234);
			Class22[] protocol = GlBitBuffer.method2553();
			Class22 variable = find(protocol, -2);
			Class22 fixed = find(protocol, 0);
			wire.method1133(variable.method527());
			wire.method2524(1);
			wire.method2551(42);
			wire.method1133(fixed.method527());
			Fragments input = new Fragments(wire.buffer);
			BufferedSocket socket = new BufferedSocket(new Socket() {
				@Override public ByteArrayInputStream getInputStream() { return input; }
				@Override public ByteArrayOutputStream getOutputStream() { return new ByteArrayOutputStream(); }
			}, null);
			IdkType.aClass22_246 = null;
			OggOtherStream.aBoolean513 = true;
			for (int i = 1; i < 5; i++) {
				input.show(i);
				assertFalse(InboundPackets.readFrame(socket, packet));
				assertSame(last, Class25.aClass22_42);
			}
			input.show(7);
			assertTrue(InboundPackets.readFrame(socket, packet));
			assertEquals(1234, packet.method2536());
			assertSame(protocol[74], Class25.aClass22_42);
			IdkType.aClass22_246 = null;
			assertFalse(InboundPackets.readFrame(socket, packet));
			input.show(10);
			assertTrue(InboundPackets.readFrame(socket, packet));
			assertEquals(42, packet.method2490());
			IdkType.aClass22_246 = null;
			assertTrue(InboundPackets.readFrame(socket, packet));
			assertSame(fixed, Class25.aClass22_42);
			assertSame(variable, Static380.aClass22_294);
			assertSame(protocol[74], Class190.aClass22_257);
			assertEquals(bytes + 10, Class4_Sub6_Sub12.anInt2826);
			assertEquals(0, packet.currentPosition);
			socket.method138();
		} finally {
			IdkType.aClass22_246 = current;
			Class25.aClass22_42 = last;
			Static380.aClass22_294 = previous;
			Class190.aClass22_257 = oldest;
			OggOtherStream.aBoolean513 = first;
			PointEntity.anInt4075 = length;
			Static410.anInt6735 = idle;
			Class4_Sub6_Sub12.anInt2826 = bytes;
		}
	}

	private static Class22 find(Class22[] protocol, int length) {
		return Arrays.stream(protocol).filter(p -> p.anInt468 == length && p.method527() < 128)
				.findFirst().orElseThrow(AssertionError::new);
	}

	private static final class Fragments extends ByteArrayInputStream {
		Fragments(byte[] data) {
			super(data);
		}

		void show(int length) {
			count = length;
		}
	}

	@Test
	void playerMenuReadsWholeRecordEvenForInvalidSlots() throws IOException {
		Class22 current = IdkType.aClass22_246;
		String label = ObjTypeList.aStringArray29[0];
		int cursor = GlRectangleTexture.anIntArray333[0];
		boolean priority = Class3_Sub4.aBooleanArray13[0];
		try {
			byte[] records = {127, 0, 0, -127, 'A', 0,
					(byte) 128, 0, 0, 0, 'B', 0, 127, -1, -1, 127, 'N', 'u', 'L', 'l', 0};
			Class4_Sub12_Sub1 packet = new Class4_Sub12_Sub1(records.length);
			System.arraycopy(records, 0, packet.buffer, 0, records.length);
			IdkType.aClass22_246 = Js5MasterIndex.aClass22_281;
			assertTrue(ServerPacketDispatcher.dispatch(packet));
			assertNull(IdkType.aClass22_246);
			assertEquals(1, GlRectangleTexture.anIntArray333[0]);
			assertTrue(Class3_Sub4.aBooleanArray13[0]);
			PlayerMenuPacket.apply(packet);
			assertEquals("A", ObjTypeList.aStringArray29[0]);
			PlayerMenuPacket.apply(packet);
			assertNull(ObjTypeList.aStringArray29[0]);
			assertEquals(-1, GlRectangleTexture.anIntArray333[0]);
			assertFalse(Class3_Sub4.aBooleanArray13[0]);
			assertEquals(packet.buffer.length, packet.currentPosition);
		} finally {
			IdkType.aClass22_246 = current;
			ObjTypeList.aStringArray29[0] = label;
			GlRectangleTexture.anIntArray333[0] = cursor;
			Class3_Sub4.aBooleanArray13[0] = priority;
		}
	}
}
