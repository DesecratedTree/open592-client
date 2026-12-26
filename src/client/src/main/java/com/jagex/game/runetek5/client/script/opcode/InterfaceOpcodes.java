package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.client.script.ScriptInterface;
import com.jagex.game.runetek5.config.enumtype.EnumType;
import com.jagex.game.runetek5.config.midi.SoundBankCache;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.client;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class InterfaceOpcodes {
	private InterfaceOpcodes() {
	}

	static void execute(int opcode) {
		int interfaceId;
		int slot;
		int componentId;
		if (opcode == 6700) {
			interfaceId = MusicPatch.aClass102_29.method2698();
			if (EnumType.anInt5766 != -1) {
				interfaceId++;
			}
			intStack[intStackPtr++] = interfaceId;
			return;
		}
		if (opcode == 6701) {
			interfaceId = intStack[--intStackPtr];
			if (EnumType.anInt5766 != -1) {
				if (interfaceId == 0) {
					intStack[intStackPtr++] = EnumType.anInt5766;
					return;
				}
				interfaceId--;
			}
			Class4_Sub43 local6786 = (Class4_Sub43) MusicPatch.aClass102_29.method2705();
			while (interfaceId-- > 0) {
				local6786 = (Class4_Sub43) MusicPatch.aClass102_29.method2704();
			}
			intStack[intStackPtr++] = local6786.anInt6979;
			return;
		}
		if (opcode == 6702) {
			interfaceId = intStack[--intStackPtr];
			stringStack[stringStackPtr++] = ScriptInterface.title(ComponentAccess.cachedGroup(interfaceId));
			return;
		}
		if (opcode == 6703) {
			interfaceId = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptInterface.count(ComponentAccess.cachedGroup(interfaceId));
			return;
		}
		if (opcode == 6704) {
			intStackPtr -= 2;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			stringStack[stringStackPtr++] = ScriptInterface.name(ComponentAccess.cachedGroup(interfaceId), componentId);
			return;
		}
		if (opcode == 6705) {
			intStackPtr -= 2;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = ScriptInterface.serverTriggers(ComponentAccess.cachedGroup(interfaceId), componentId);
			return;
		}
		if (opcode == 6706) {
			return;
		}
		if (opcode == 6707) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(1, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6708) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(2, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6709) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(3, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6710) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(4, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6711) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(5, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6712) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(6, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6713) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(7, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6714) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(8, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6715) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(9, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6716) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component.method5309(10, "", ScriptInterface.pack(interfaceId, componentId), slot);
			return;
		}
		if (opcode == 6717) {
			intStackPtr -= 3;
			interfaceId = intStack[intStackPtr];
			componentId = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			Component local7374 = ComponentAccess.lookup(ScriptInterface.pack(interfaceId, componentId), slot);
			Class16_Sub5.method5139();
			GlRectangleTexture local7379 = client.method900(local7374);
			SoundBankCache.method3975(local7379.anInt5110, local7379.method3911(), local7374);
			return;
		}
		throw new IllegalStateException();
	}
}
