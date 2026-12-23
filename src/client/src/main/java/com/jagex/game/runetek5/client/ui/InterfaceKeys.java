package com.jagex.game.runetek5.client.ui;

import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.config.midi.SoundBankCache;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class16_Sub5;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class230;
import com.jagex.game.runetek5.deob.Class4_Sub10;
import com.jagex.game.runetek5.deob.Static384;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;
import org.openrs2.deob.annotation.Pc;

final class InterfaceKeys {

	private InterfaceKeys() {
	}

	static int nextCycle(int current, int delay) {
		return delay == 0 ? Integer.MAX_VALUE : current + delay;
	}

	static void process(Component component) {
		if (component.keyTriggeringAction == null) {
			return;
		}
		for (int action = 0; action < component.keyTriggeringAction.length; action++) {
			if (!Static384.aClass244_1.method5489(component.keyTriggeringAction[action])) {
				if (component.cycles != null) {
					component.cycles[action] = 0;
				}
				continue;
			}
			if (component.cycles != null && Shadow.anInt5323 < component.cycles[action]) {
				continue;
			}
			if (!modifiersMatch(component.keyTriggerParams[action])) {
				continue;
			}
			if (action < 10) {
				Component.method5309(action + 1, "", component.anInt6809, -1);
			} else if (action == 10) {
				Class16_Sub5.method5139();
				@Pc(399) GlRectangleTexture properties = ComponentAccess.properties(component);
				SoundBankCache.method3975(properties.anInt5110, properties.method3911(), component);
				Class230.aString62 = Class196.method4431(component);
				if (Class230.aString62 == null) {
					Class230.aString62 = "Null";
				}
				Class4_Sub10.aString28 = component.aString66 + "<col=ffffff>";
			}
			int delay = component.anIntArray523[action];
			if (component.cycles == null) {
				component.cycles = new int[component.keyTriggeringAction.length];
			}
			component.cycles[action] = nextCycle(Shadow.anInt5323, delay);
		}
	}

	private static boolean modifiersMatch(int mask) {
		return ((mask & 8) == 0 || !Static384.aClass244_1.method5489(86)
				&& !Static384.aClass244_1.method5489(82) && !Static384.aClass244_1.method5489(81))
				&& ((mask & 2) == 0 || Static384.aClass244_1.method5489(86))
				&& ((mask & 1) == 0 || Static384.aClass244_1.method5489(82))
				&& ((mask & 4) == 0 || Static384.aClass244_1.method5489(81));
	}
}
