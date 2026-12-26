package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class95;
import com.jagex.game.runetek5.graphics.shader.Texture3DShaderGL;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

/** Routes 592 extended commands. Explicit component commands retain their full opcode. */
final class OpcodeDispatcher {
	private OpcodeDispatcher() {
	}

	// Explicit setters and resize hooks pop a packed component ID before any arguments.
	private static Component target(int opcode, boolean secondary) {
		if (opcode >= 2000) {
			return ComponentAccess.lookup(ScriptState.intStack[--ScriptState.intStackPtr]);
		}
		return secondary ? ScriptState.activeComponent2 : ScriptState.activeComponent;
	}

	private static int componentOpcode(int opcode) {
		return opcode >= 2000 ? opcode - 1000 : opcode;
	}

	static void execute(int opcode, boolean secondary) {
		if (opcode < 5000) {
			executeOpBelow5000(opcode, secondary);
		} else if (opcode < 10000) {
			method3898(opcode, secondary);
		} else {
			throw new IllegalStateException("Command: " + opcode);
		}
	}

	@OriginalMember(owner = "client!nr", name = "a", descriptor = "(IZ)V")
	private static void executeOpBelow5000(@OriginalArg(0) int opcode, @OriginalArg(1) boolean secondary) {
		switch (opcode / 100) {
			case 1:
			case 2:
				ComponentTreeOpcodes.execute(opcode, secondary);
				return;
			case 4:
				AppearanceOpcodes.execute(opcode);
				return;
			case 10:
			case 20:
				ComponentLayoutOpcodes.execute(componentOpcode(opcode), target(opcode, secondary));
				return;
			case 11:
			case 21:
				ComponentStyleOpcodes.execute(componentOpcode(opcode), target(opcode, secondary));
				return;
			case 12:
			case 22:
				ComponentModelOpcodes.execute(componentOpcode(opcode), target(opcode, secondary));
				return;
			case 13:
			case 23:
				ComponentActionOpcodes.execute(componentOpcode(opcode), target(opcode, secondary));
				return;
			case 14:
			case 24:
				ComponentHookOpcodes.execute(componentOpcode(opcode), target(opcode, secondary));
				return;
			case 15:
				ActiveComponentOpcodes.geometry(opcode, secondary);
				return;
			case 16:
				ActiveComponentOpcodes.properties(opcode, secondary);
				return;
			case 17:
				ActiveComponentOpcodes.item(opcode, secondary);
				return;
			case 18:
				ActiveComponentOpcodes.actions(opcode, secondary);
				return;
			case 19:
			case 29:
				ComponentResizeOpcodes.execute(componentOpcode(opcode), target(opcode, secondary));
				return;
			case 25:
				ExplicitComponentOpcodes.geometry(opcode);
				return;
			case 26:
				ExplicitComponentOpcodes.properties(opcode);
				return;
			case 27:
				ExplicitComponentOpcodes.item(opcode);
				return;
			case 28:
				ExplicitComponentOpcodes.actions(opcode);
				return;
			case 31:
				ClientActionOpcodes.execute(opcode, secondary);
				return;
			case 32:
				SoundOpcodes.execute(opcode);
				return;
			case 33:
				GameStateOpcodes.execute(opcode);
				return;
			case 34:
				EnumOpcodes.execute(opcode);
				return;
			case 36:
				SocialOpcodes.execute(opcode);
				return;
			case 39:
				ExchangeOpcodes.execute(opcode);
				return;
			case 40:
				ArithmeticOpcodes.execute(opcode);
				return;
			case 41:
				StringOpcodes.execute(opcode);
				return;
			case 42:
				ItemOpcodes.execute(opcode);
				return;
			case 43:
				DefinitionOpcodes.npc(opcode);
				return;
			case 44:
				DefinitionOpcodes.location(opcode);
				return;
			case 45:
				DefinitionOpcodes.struct(opcode);
				return;
			case 46:
				DefinitionOpcodes.animation(opcode);
				return;
			default:
				throw new IllegalStateException();
		}
	}

	@OriginalMember(owner = "client!nr", name = "c", descriptor = "(IZ)V")
	private static void method3898(@OriginalArg(0) int opcode, @OriginalArg(1) boolean secondary) {
		switch (opcode / 100) {
			case 50:
				if (opcode < 5050) {
					ChatOpcodes.execute(opcode);
				} else {
					QuickChatOpcodes.execute(opcode);
				}
				return;
			case 51:
				KeyboardOpcodes.execute(opcode);
				return;
			case 52:
				WorldMapOpcodes.execute(opcode);
				return;
			case 53:
				DisplayOpcodes.execute(opcode);
				return;
			case 54:
				PlatformOpcodes.execute(opcode);
				return;
			case 55:
				CameraOpcodes.execute(opcode);
				return;
			case 56:
				LoginOpcodes.execute(opcode);
				return;
			case 60:
				PreferenceOpcodes.set(opcode);
				return;
			case 61:
				PreferenceOpcodes.get(opcode);
				return;
			case 62:
				ViewportOpcodes.execute(opcode);
				return;
			case 63:
				CalendarOpcodes.execute(opcode);
				return;
			case 64:
				PlatformOpcodes.capabilities(opcode);
				return;
			case 65:
				WorldListOpcodes.execute(opcode);
				return;
			case 66:
				PreferenceOpcodes.toggle(opcode);
				return;
			case 67:
				if (Class95.aClass117_9 != Texture3DShaderGL.aClass117_1) {
					throw new IllegalStateException();
				}
				InterfaceOpcodes.execute(opcode);
				return;
			case 68:
				MapElementOpcodes.execute(opcode);
				return;
			default:
				throw new IllegalStateException();
		}
	}
}
