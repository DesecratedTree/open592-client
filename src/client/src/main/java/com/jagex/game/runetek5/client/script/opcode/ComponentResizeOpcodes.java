package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMandelbrot;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ComponentResizeOpcodes {
	private ComponentResizeOpcodes() {
	}

	static void execute(int opcode, Component component) {
		if (hookRequestCount >= 10) {
			throw new RuntimeException("C29xx-1");
		}
		if (opcode == 1927) {
			if (component.anObjectArray7 == null) {
				return;
			}
			HookRequest hook = new HookRequest();
			hook.source = component;
			hook.params = component.anObjectArray7;
			hook.id = hookRequestCount + 1;
			TextureOpMandelbrot.aClass183_35.method4137(hook);
			return;
		}
		throw new IllegalStateException();
	}
}
