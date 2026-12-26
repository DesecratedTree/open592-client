package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.cache.node.lru.ParticleEffector;
import com.jagex.game.runetek5.config.bas.BasType;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub12;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageTypeList;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.Class14;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class22;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class50_Sub1;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.deob.Static380;
import com.jagex.game.runetek5.deob.Static410;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import com.jagex.game.runetek5.toolkit.opengl.OpenGLTextureCache;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlBitBuffer;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class25;
import java.io.IOException;
import java.util.function.BooleanSupplier;

/** Reads at most 100 frames per tick. Partial opcodes and lengths survive across game ticks. */
public final class InboundPackets {
	private InboundPackets() {
	}

	public static void processTick() {
		processTick(InboundPackets::processSafely);
	}

	// A partial frame, logout or region change stops this tick immediately.
	static void processTick(BooleanSupplier readNext) {
		for (int count = 0; count < 100; count++) {
			if (!readNext.getAsBoolean()) {
				return;
			}
		}
	}

	public static boolean processSafely() {
		try {
			return processNext();
		} catch (IOException disconnected) {
			ParticleEffector.method2731();
			return true;
		} catch (Exception failure) {
			StringBuilder context = new StringBuilder("T2 - ");
			context.append(opcode(IdkType.aClass22_246)).append(',')
					.append(opcode(Static380.aClass22_294)).append(',')
					.append(opcode(Class190.aClass22_257)).append(" - ")
					.append(PointEntity.anInt4075).append(',')
					.append(Static1.aClass16_Sub1_Sub5_Sub1_1.movementBaseX[0] + Class50_Sub1.anInt3453).append(',')
					.append(OpenGLTextureCache.anInt1771 + Static1.aClass16_Sub1_Sub5_Sub1_1.movementBaseY[0]).append(" - ");
			for (int i = 0; i < PointEntity.anInt4075 && i < 50; i++) {
				context.append(Class14.aClass4_Sub12_Sub1_3.buffer[i]).append(',');
			}
			Class64_Sub1.method1654(failure, context.toString());
			BasType.method3639();
			return true;
		}
	}

	static int opcode(Class22 type) {
		return type == null ? -1 : type.method527();
	}

	public static boolean processNext() throws IOException {
		return readFrame(QuickchatMessageTypeList.aClass11_5, Class14.aClass4_Sub12_Sub1_3)
				&& ServerPacketDispatcher.dispatch(Class14.aClass4_Sub12_Sub1_3);
	}

	static boolean readFrame(BufferedSocket socket, Class4_Sub12_Sub1 packet) throws IOException {
		if (socket == null) {
			return false;
		}
		int available = socket.method133();
		if (available == 0) {
			return false;
		}
		if (IdkType.aClass22_246 == null) {
			if (OggOtherStream.aBoolean513) {
				socket.method131(0, 1, packet.buffer);
				available--;
				OggOtherStream.aBoolean513 = false;
				Class4_Sub6_Sub12.anInt2826++;
			}
			packet.currentPosition = 0;
			if (packet.method1141()) {
				if (available == 0) {
					return false;
				}
				available--;
				socket.method131(1, 1, packet.buffer);
				Class4_Sub6_Sub12.anInt2826++;
			}
			OggOtherStream.aBoolean513 = true;
			Class22[] protocol = GlBitBuffer.method2553();
			int opcode = packet.method1140();
			if (opcode < 0 || opcode >= protocol.length) {
				throw new IOException("invo:" + opcode + " ip:" + packet.currentPosition);
			}
			IdkType.aClass22_246 = protocol[opcode];
			PointEntity.anInt4075 = IdkType.aClass22_246.anInt468;
		}
		if (PointEntity.anInt4075 == -1) {
			if (available <= 0) {
				return false;
			}
			socket.method131(0, 1, packet.buffer);
			available--;
			Class4_Sub6_Sub12.anInt2826++;
			PointEntity.anInt4075 = packet.buffer[0] & 0xFF;
		}
		if (PointEntity.anInt4075 == -2) {
			if (available <= 1) {
				return false;
			}
			socket.method131(0, 2, packet.buffer);
			packet.currentPosition = 0;
			available -= 2;
			PointEntity.anInt4075 = packet.method2536();
			Class4_Sub6_Sub12.anInt2826 += 2;
		}
		if (available < PointEntity.anInt4075) {
			return false;
		}
		packet.currentPosition = 0;
		socket.method131(0, PointEntity.anInt4075, packet.buffer);
		Class190.aClass22_257 = Static380.aClass22_294;
		Class4_Sub6_Sub12.anInt2826 += PointEntity.anInt4075;
		Static410.anInt6735 = 0;
		Static380.aClass22_294 = Class25.aClass22_42;
		Class25.aClass22_42 = IdkType.aClass22_246;
		return true;
	}
}
