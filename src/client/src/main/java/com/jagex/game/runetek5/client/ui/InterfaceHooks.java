package com.jagex.game.runetek5.client.ui;
import com.jagex.game.runetek5.scene.tile.Class7;

import com.jagex.game.runetek5.Js5TextureSource;
import com.jagex.game.runetek5.cache.node.PointLight;
import com.jagex.game.runetek5.cache.node.StringNode;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.TextureType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpCurve;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMandelbrot;
import com.jagex.game.runetek5.config.param.ParamTypeList;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.rsinterface.ComponentSurface;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5_Sub2;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Class204;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub9;
import com.jagex.game.runetek5.deob.Class4_Sub29;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub15;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Static277;
import com.jagex.game.runetek5.deob.Static308;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.graphics.texture.OpenGl2DImageTexture;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import org.openrs2.deob.annotation.Pc;

/** Queues input and script events in the order expected by the interface interpreter. */
final class InterfaceHooks {

	private InterfaceHooks() {
	}

	static void wheel(Component component, boolean hovered) {
		if (hovered && PointLight.pendingWheelDelta != 0 && component.anObjectArray24 != null) {
			HookRequest hook = new HookRequest();
			hook.hasMousePosition = true;
			hook.source = component;
			hook.anInt5252 = PointLight.pendingWheelDelta;
			hook.params = component.anObjectArray24;
			TextureOpMandelbrot.aClass183_35.method4137(hook);
		}
	}

	static void pointer(Component component, int x, int y, boolean hovered, boolean held, boolean pressed, Class4_Sub5 click) {
		if (!component.aBoolean617 && pressed) {
			component.aBoolean617 = true;
			if (component.anObjectArray12 != null) {
				mouse(component, component.anObjectArray12, click.method518() - x, click.method519() - y, TextureOpMandelbrot.aClass183_35);
			}
		}
		if (component.aBoolean617 && held) {
			currentMouse(component, component.anObjectArray23, x, y, false);
		}
		if (component.aBoolean617 && !held) {
			component.aBoolean617 = false;
			currentMouse(component, component.anObjectArray33, x, y, true);
		}
		if (held) {
			currentMouse(component, component.anObjectArray22, x, y, false);
		}
		if (!component.aBoolean611 && hovered) {
			component.aBoolean611 = true;
			currentMouse(component, component.anObjectArray32, x, y, false);
		}
		if (component.aBoolean611 && hovered) {
			currentMouse(component, component.anObjectArray27, x, y, false);
		}
		if (component.aBoolean611 && !hovered) {
			component.aBoolean611 = false;
			currentMouse(component, component.anObjectArray9, x, y, true);
		}
		if (component.anObjectArray8 != null) {
			ComponentSurface.aClass183_52.method4137(request(component, component.anObjectArray8));
		}
	}

	private static HookRequest request(Component component, Object[] params) {
		HookRequest hook = new HookRequest();
		hook.source = component;
		hook.params = params;
		return hook;
	}

	private static void currentMouse(Component component, Object[] params, int x, int y, boolean deferred) {
		if (params != null) {
			mouse(component, params, MaterialType.aClass80_1.method2234() - x, MaterialType.aClass80_1.getDefaultValue() - y,
					deferred ? TextureOpCurve.aClass183_3 : TextureOpMandelbrot.aClass183_35);
		}
	}

	private static void mouse(Component component, Object[] params, int x, int y, Class183 queue) {
		HookRequest hook = request(component, params);
		hook.hasMousePosition = true;
		hook.anInt5254 = x;
		hook.anInt5252 = y;
		queue.method4137(hook);
	}

	private static void queue(Component component, Object[] params) {
		TextureOpMandelbrot.aClass183_35.method4137(request(component, params));
	}

	// A listener older than the ring must fire because its changes may have been overwritten.
	static boolean matches(int previous, int current, int[] filters, int[] history) {
		if (current <= previous) {
			return false;
		}
		if (filters == null || current - previous > 32) {
			return true;
		}
		for (int i = previous; i < current; i++) {
			int changed = history[i & 31];
			for (int filter : filters) {
				if (changed == filter) {
					return true;
				}
			}
		}
		return false;
	}

	static void changes(Component component) {
		if (component.anObjectArray30 != null && OpenGl2DImageTexture.anInt5473 > component.anInt6827) {
			if (matches(component.anInt6827, OpenGl2DImageTexture.anInt5473, component.anIntArray518, Class93.anIntArray184)) {
				queue(component, component.anObjectArray30);
			}
			component.anInt6827 = OpenGl2DImageTexture.anInt5473;
		}
		if (component.anObjectArray34 != null && TextureType.anInt4042 > component.anInt6806) {
			if (matches(component.anInt6806, TextureType.anInt4042, component.anIntArray517, Static277.anIntArray337)) {
				queue(component, component.anObjectArray34);
			}
			component.anInt6806 = TextureType.anInt4042;
		}
		if (component.anObjectArray18 != null && HookRequest.anInt5255 > component.anInt6847) {
			if (matches(component.anInt6847, HookRequest.anInt5255, component.anIntArray515, Class7.anIntArray7)) {
				queue(component, component.anObjectArray18);
			}
			component.anInt6847 = HookRequest.anInt5255;
		}
		if (component.anObjectArray19 != null && Js5TextureSource.anInt2841 > component.anInt6839) {
			if (matches(component.anInt6839, Js5TextureSource.anInt2841, component.anIntArray520, DynamicWall.anIntArray500)) {
				queue(component, component.anObjectArray19);
			}
			component.anInt6839 = Js5TextureSource.anInt2841;
		}
		if (component.anObjectArray36 != null && Class204.anInt5948 > component.anInt6820) {
			if (matches(component.anInt6820, Class204.anInt5948, component.anIntArray522, TextureOpCurve.anIntArray40)) {
				queue(component, component.anObjectArray36);
			}
			component.anInt6820 = Class204.anInt5948;
		}
		if (StringNode.anInt5303 > component.anInt6824 && component.anObjectArray11 != null) {
			queue(component, component.anObjectArray11);
		}
		if (Class4_Sub1_Sub9.anInt3027 > component.anInt6824 && component.anObjectArray35 != null) {
			queue(component, component.anObjectArray35);
		}
		if (ParamTypeList.anInt6418 > component.anInt6824 && component.anObjectArray31 != null) {
			queue(component, component.anObjectArray31);
		}
		if (Class4_Sub29.anInt4589 > component.anInt6824 && component.anObjectArray13 != null) {
			queue(component, component.anObjectArray13);
		}
		if (Static308.anInt5413 > component.anInt6824 && component.anObjectArray14 != null) {
			queue(component, component.anObjectArray14);
		}
		component.anInt6824 = MusicPatch.anInt5640;
		if (component.anObjectArray20 != null) {
			for (int index = 0; index < Class4_Sub6_Sub15.anInt3602; index++) {
				@Pc(1951) HookRequest keyHook = new HookRequest();
				keyHook.source = component;
				keyHook.typedKeyCode = Class16_Sub2.aClass30Array4[index].method746();
				keyHook.anInt5251 = Class16_Sub2.aClass30Array4[index].method749();
				keyHook.params = component.anObjectArray20;
				TextureOpMandelbrot.aClass183_35.method4137(keyHook);
			}
		}
		if (Class16_Sub5_Sub2.aBoolean549 && component.anObjectArray6 != null) {
			queue(component, component.anObjectArray6);
		}
	}
}
