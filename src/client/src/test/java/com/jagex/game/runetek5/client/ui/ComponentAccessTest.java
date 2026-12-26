package com.jagex.game.runetek5.client.ui;

import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub36;
import org.junit.jupiter.api.Test;

class ComponentAccessTest {
	@Test
	void distinguishesCachedGroupsFromDynamicSlots() {
		Component[][] previous = Class4_Sub36.aClass247ArrayArray2;
		try {
			Class4_Sub36.aClass247ArrayArray2 = null;
			assertNull(ComponentAccess.cachedGroup(1));
			Component parent = new Component();
			Component child = new Component();
			parent.slotChildren = new Component[] {null, child};
			Component[] group = {parent};
			Class4_Sub36.aClass247ArrayArray2 = new Component[][] {null, group};
			assertNull(ComponentAccess.cachedGroup(0));
			assertNull(ComponentAccess.cachedGroup(2));
			assertSame(group, ComponentAccess.cachedGroup(1));
			int packedId = 1 << 16;
			assertSame(parent, ComponentAccess.lookup(packedId, -1));
			assertNull(ComponentAccess.lookup(packedId, 0));
			assertSame(child, ComponentAccess.lookup(packedId, 1));
			assertNull(ComponentAccess.lookup(packedId, 2));
		} finally {
			Class4_Sub36.aClass247ArrayArray2 = previous;
		}
	}
}
