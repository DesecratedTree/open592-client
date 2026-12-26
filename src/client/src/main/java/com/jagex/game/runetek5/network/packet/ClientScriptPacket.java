package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.client.script.ClientScriptEngine;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import java.util.function.Consumer;

final class ClientScriptPacket {
	private ClientScriptPacket() {
	}

	static void apply(Packet packet) {
		apply(packet, ClientScriptEngine::executeHook);
	}

	static void apply(Packet packet, Consumer<HookRequest> execute) {
		int sequence = packet.method2536();
		String types = packet.method2537();
		Object[] arguments = new Object[types.length() + 1];
		// The wire stores the last argument first and the script ID last.
		for (int i = types.length() - 1; i >= 0; i--) {
			arguments[i + 1] = types.charAt(i) == 's' ? packet.method2537() : Integer.valueOf(packet.method2529());
		}
		arguments[0] = packet.method2529();
		if (GLBillowTextureData.method4415(sequence)) {
			HookRequest hook = new HookRequest();
			hook.params = arguments;
			execute.accept(hook);
		}
	}
}
