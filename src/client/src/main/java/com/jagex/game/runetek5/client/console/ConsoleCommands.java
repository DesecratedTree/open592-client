package com.jagex.game.runetek5.client.console;

import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.client.features.FeatureCommands;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.config.struct.StructTypeList;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.deob.Static441;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;
import org.openrs2.deob.annotation.Pc;

/** Original console routing, including the server fallback for unhandled commands. */
public final class ConsoleCommands {

	private ConsoleCommands() {
	}

	static boolean allowed(boolean restrictedWorld, int rights) {
		return !restrictedWorld || rights >= 2;
	}

	public static void execute(String command, boolean generated) {
		if (!allowed(GlToolkit.aClass219_2 == Class222.aClass219_6, GlToolkit.activeChildCount)) {
			return;
		}
		if (command.equalsIgnoreCase("errortest")) {
			throw new RuntimeException();
		}
		if (command.equals("nativememerror")) {
			throw new OutOfMemoryError("native(MPR");
		}
		try {
			String response = FeatureCommands.execute(command);
			if (response != null) {
				Static441.method5568(response);
				return;
			}
			if (SystemCommands.execute(command)
					|| DisplayCommands.execute(command) || GraphicsCommands.execute(command)
					|| SceneCommands.execute(command) || DiagnosticCommands.execute(command)) {
				return;
			}
			forward(command, generated);
		} catch (@Pc(1681) Exception ignored) {
			Static441.method5568("Whoops, something went wrong.");
		}
	}

	// The legacy fps command also reaches the server when logged in.
	private static void forward(String command, boolean generated) {
		if (VertexDeclarationComponent.anInt6667 == 30) {
			PingWorker.method5476(StructTypeList.aClass215_26);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(command.length() + 2);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(generated ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(command);
		}
		if (command.startsWith("fps ") && Class222.aClass219_6 != GlToolkit.aClass219_2) {
			BufferedSocket.method136(ParticleProducerType.method3113(command.substring(4)));
			return;
		}
		if (VertexDeclarationComponent.anInt6667 != 30) {
			Static441.method5568("Unrecogonised commmand when not logged in: " + command);
		}
	}
}
