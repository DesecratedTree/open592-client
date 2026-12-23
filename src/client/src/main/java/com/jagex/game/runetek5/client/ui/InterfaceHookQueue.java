package com.jagex.game.runetek5.client.ui;

import com.jagex.game.runetek5.config.material.texture.operation.TextureOpCurve;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMandelbrot;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.rsinterface.ComponentSurface;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Static271;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;

/** Timer, deferred mouse, then general hooks. A completed queue is not revisited this tick. */
public final class InterfaceHookQueue {

	private InterfaceHookQueue() {
	}

	public static void drain() {
		drain(ComponentSurface.aClass183_52);
		drain(TextureOpCurve.aClass183_3);
		drain(TextureOpMandelbrot.aClass183_35);
	}

	private static void drain(Class183 queue) {
		HookRequest hook;
		while ((hook = (HookRequest) queue.method4136()) != null) {
			Component source = hook.source;
			if (source.anInt6865 < 0 || attached(source, ParticleBinaryTree.method5121(source.anInt6850))) {
				Static271.executeHookInner(hook);
			}
		}
	}

	static boolean attached(Component source, Component parent) {
		int slot = source.anInt6865;
		return parent != null && parent.slotChildren != null && slot >= 0
				&& slot < parent.slotChildren.length && parent.slotChildren[slot] == source;
	}
}
