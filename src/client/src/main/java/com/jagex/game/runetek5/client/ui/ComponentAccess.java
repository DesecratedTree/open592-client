package com.jagex.game.runetek5.client.ui;

import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.deob.Class4_Sub36;
import com.jagex.game.runetek5.EnvironmentSampler;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class249;
import com.jagex.game.runetek5.deob.Static211;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;

/** Server-provided overrides take precedence over the component's own interaction settings. */
public final class ComponentAccess {

	private ComponentAccess() {
	}

	/** Resolve a packed component ID, loading the group on demand. */
	public static Component lookup(int packedId) {
		return ParticleBinaryTree.method5121(packedId);
	}

	/** Slot -1 addresses the parent itself. */
	public static Component lookup(int packedId, int slot) {
		return EnvironmentSampler.method3230(packedId, slot);
	}

	/** Original component order. Never triggers a group load or an interface hook. */
	public static Component[] cachedGroup(int group) {
		Component[][] groups = Class4_Sub36.aClass247ArrayArray2;
		return groups == null || group < 0 || group >= groups.length ? null : groups[group];
	}

	public static GlRectangleTexture properties(Component component) {
		long key = ((long) component.anInt6809 << 32) + component.anInt6865;
		GlRectangleTexture override = (GlRectangleTexture) Static211.aClass102_18.method2700(key);
		return override == null ? component.aClass4_Sub33_2 : override;
	}

	public static Component ancestor(Component component) {
		int depth = properties(component).method3910();
		if (depth == 0) {
			return null;
		}
		for (int i = 0; i < depth && component != null; i++) {
			component = ComponentAccess.lookup(component.anInt6850);
		}
		return component;
	}

	public static boolean hidden(Component component) {
		if (Class249.aBoolean626 && (properties(component).anInt5105 != 0 || component.anInt6840 == 0)) {
			return false;
		}
		return component.hidden;
	}
}
