package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.config.rsinterface.HookRequest;

/** Expands the hook argument placeholders before the interpreter copies them into locals. */
public final class HookArguments {

	public static final int MOUSE_X = -2147483647;
	public static final int MOUSE_Y = -2147483646;
	public static final int SOURCE_COMPONENT = -2147483645;
	public static final int MOUSE_BUTTON = -2147483644;
	public static final int SOURCE_SLOT = -2147483643;
	public static final int TARGET_COMPONENT = -2147483642;
	public static final int TARGET_SLOT = -2147483641;
	public static final int KEY_CODE = -2147483640;
	public static final int KEY_CODE2 = -2147483639;

	private HookArguments() {
	}

	public static int resolveInt(int value, HookRequest hook) {
		if (value == MOUSE_X) {
			value = hook.anInt5254;
		}
		if (value == MOUSE_Y) {
			value = hook.anInt5252;
		}
		if (value == SOURCE_COMPONENT) {
			value = hook.source == null ? -1 : hook.source.anInt6809;
		}
		if (value == MOUSE_BUTTON) {
			value = hook.anInt5250;
		}
		if (value == SOURCE_SLOT) {
			value = hook.source == null ? -1 : hook.source.anInt6865;
		}
		if (value == TARGET_COMPONENT) {
			value = hook.targetComponent == null ? -1 : hook.targetComponent.anInt6809;
		}
		if (value == TARGET_SLOT) {
			value = hook.targetComponent == null ? -1 : hook.targetComponent.anInt6865;
		}
		if (value == KEY_CODE) {
			value = hook.typedKeyCode;
		}
		if (value == KEY_CODE2) {
			value = hook.anInt5251;
		}
		return value;
	}

	public static String resolveString(String value, HookRequest hook) {
		return "event_opbase".equals(value) ? hook.aString50 : value;
	}
}
