package com.jagex.game.runetek5.client.ui;

import java.awt.Rectangle;

import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub2;
import com.jagex.game.runetek5.deob.Class95_Sub3;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.deob.Static281;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.texture.Class79_Sub1;

/** Reads the same drag and original component position as the 592 interface handler. */
public final class InventoryGridLayout {
	private static final int INVENTORY = 149;
	private static final int SLOTS = 28;

	private InventoryGridLayout() {
	}

	public static Rectangle[] dragSlots() {
		Component source = Static281.aClass247_12;
		if (source == null || source.anInt6809 != (INVENTORY << 16) || source.anInt6865 < 0
				|| !Class4_Sub1_Sub2.aBoolean22 || !Class79_Sub1.aBoolean570 || !Class95_Sub3.aBoolean584) {
			return null;
		}
		Component[] group = ComponentAccess.cachedGroup(INVENTORY);
		if (group == null || group.length == 0 || group[0] == null || group[0].hidden) {
			return null;
		}
		Component[] children = group[0].slotChildren;
		int index = source.anInt6865;
		if (children == null || index >= children.length || children[index] != source) {
			return null;
		}

		// InterfaceProcessor records the slot before the renderer moves the dragged sprite.
		int originX = GlFramebuffer.totalTransitionDuration - source.anInt6836;
		int originY = Class95_Sub3_Sub1.anInt6394 - source.anInt6859;
		Rectangle[] bounds = new Rectangle[SLOTS];
		for (int i = 0; i < SLOTS; i++) {
			// Script 1613 creates two layers per slot. Empty slots still accept drops.
			Component slot = child(children, i + SLOTS);
			if (slot == null || slot.hidden) {
				slot = child(children, i);
			}
			if (slot != null && slot.anInt6833 > 0 && slot.anInt6805 > 0) {
				bounds[i] = new Rectangle(originX + slot.anInt6836, originY + slot.anInt6859,
						slot.anInt6833, slot.anInt6805);
			}
		}
		return bounds;
	}

	private static Component child(Component[] children, int index) {
		return index < children.length ? children[index] : null;
	}
}
