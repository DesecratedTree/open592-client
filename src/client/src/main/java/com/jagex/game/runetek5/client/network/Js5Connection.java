package com.jagex.game.runetek5.client.network;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.LocEntity;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.client.runelite.GameStateHook;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationTypeList;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.scene.light.Class191;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub8;
import com.jagex.game.runetek5.deob.Static78;
import com.jagex.game.runetek5.entity.EntityNode;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;
import java.io.IOException;
import java.net.Socket;
import java.util.function.Consumer;
import java.util.function.IntConsumer;

/** Advances the 592 archive connection. Ready stages can complete in the same tick. */
public final class Js5Connection {

	private Js5Connection() {
	}

	public static void poll(Runnable connect) {
		if (!MECType.aClass255_2.loop()) {
			connect.run();
		}
	}

	public static void connect(Consumer<String> reportError, IntConsumer fail) {
		int errors = MECType.aClass255_2.errors;
		if (errors > Class190.anInt5505) {
			ParticleBinaryTree.anInt6543 = Js5RetryPolicy.delayTicks(errors);
			Skybox.anInt6723 = Js5RetryPolicy.nextPort(Skybox.anInt6723, Class189.anInt5436, Class4_Sub6_Sub8.anInt1949);
			String error = Js5RetryPolicy.fatalError(errors, MECType.aClass255_2.response, GameState.current());
			if (error != null) {
				reportError.accept(error);
				VertexDeclarationComponent.anInt6667 = GameState.FATAL_ERROR;
				GameStateHook.post(GameState.FATAL_ERROR);
				return;
			}
		}
		Class190.anInt5505 = MECType.aClass255_2.errors;
		if (ParticleBinaryTree.anInt6543 > 0) {
			ParticleBinaryTree.anInt6543--;
			return;
		}
		try {
			if (Static78.anInt1567 == 0) {
				LocEntity.aClass199_2 = Class126.aClass66_4.method1728(Class191.aString54, Skybox.anInt6723);
				Static78.anInt1567++;
			}
			if (Static78.anInt1567 == 1) {
				if (LocEntity.aClass199_2.anInt5760 == 2) {
					fail.accept(1000);
					return;
				}
				if (LocEntity.aClass199_2.anInt5760 == 1) {
					Static78.anInt1567++;
				}
			}
			if (Static78.anInt1567 == 2) {
				sendHandshake();
			}
			if (Static78.anInt1567 == 3) {
				if (GameState.loading(GameState.current()) || EntityNode.aClass11_14.method133() > 0) {
					int response = EntityNode.aClass11_14.method139();
					if (response != 0) {
						fail.accept(response);
						return;
					}
					Static78.anInt1567++;
				} else if (timedOut(Class168.now() - SpotAnimationTypeList.aLong189)) {
					fail.accept(1001);
					return;
				}
			}
			if (Static78.anInt1567 == 4) {
				MECType.aClass255_2.method5461(EntityNode.aClass11_14, !GameState.title(GameState.current()));
				reset();
			}
		} catch (IOException ignored) {
			fail.accept(1002);
		}
	}

	static boolean timedOut(long elapsedMillis) {
		return elapsedMillis > 30000L;
	}

	private static void sendHandshake() throws IOException {
		EntityNode.aClass11_14 = new BufferedSocket((Socket) LocEntity.aClass199_2.anObject29, Class126.aClass66_4);
		Packet handshake = new Packet(5);
		handshake.method2551(Class4_Sub1_Sub11.aClass60_2.anInt1812);
		handshake.method2531(592);
		EntityNode.aClass11_14.method142(5, handshake.buffer);
		Static78.anInt1567++;
		SpotAnimationTypeList.aLong189 = Class168.now();
	}

	public static void failed(int response) {
		reset();
		MECType.aClass255_2.errors++;
		MECType.aClass255_2.response = response;
	}

	private static void reset() {
		EntityNode.aClass11_14 = null;
		LocEntity.aClass199_2 = null;
		Static78.anInt1567 = 0;
	}
}
