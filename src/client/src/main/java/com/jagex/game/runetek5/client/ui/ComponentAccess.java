package com.jagex.game.runetek5.client.ui;

import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class249;
import com.jagex.game.runetek5.deob.Static211;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;

/** Server-provided overrides take precedence over the component's own interaction settings. */
public final class ComponentAccess {

	private ComponentAccess() {
	}

	public static GlRectangleTexture properties(Component component) {
		long key = ((long) component.anInt6809 << 32) + component.anInt6865;
		GlRectangleTexture override = (GlRectangleTexture) Static211.aClass102_18.method2700(key);
		return override == null ? component.aClass4_Sub33_2 : override;
	}

	public static boolean hidden(Component component) {
		if (Class249.aBoolean626 && (properties(component).anInt5105 != 0 || component.anInt6840 == 0)) {
			return false;
		}
		return component.hidden;
	}
}
