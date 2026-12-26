package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.core.datastruct.Static459;
import com.jagex.game.runetek5.LocEntity;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ComponentTreeOpcodes {
	private ComponentTreeOpcodes() {
	}

	static void execute(int opcode, boolean secondary) {
		Component component;
		int slot;
		int index;
		int typeOrSlot;
		Component container;
		int componentId;
		Component child;
		Component parent;
		if (opcode == 100) {
			intStackPtr -= 3;
			componentId = intStack[intStackPtr];
			typeOrSlot = intStack[intStackPtr + 1];
			slot = intStack[intStackPtr + 2];
			if (typeOrSlot == 0) {
				throw new RuntimeException();
			}
			container = ComponentAccess.lookup(componentId);
			if (container.slotChildren == null) {
				container.slotChildren = new Component[slot + 1];
			}
			if (container.slotChildren.length <= slot) {
				Component[] children = new Component[slot + 1];
				for (index = 0; index < container.slotChildren.length; index++) {
					children[index] = container.slotChildren[index];
				}
				container.slotChildren = children;
			}
			if (slot > 0 && container.slotChildren[slot - 1] == null) {
				throw new RuntimeException("Gap at:" + (slot - 1));
			}
			Component newChild = new Component();
			newChild.anInt6840 = typeOrSlot;
			newChild.anInt6850 = newChild.anInt6809 = container.anInt6809;
			newChild.anInt6865 = slot;
			container.slotChildren[slot] = newChild;
			if (secondary) {
				activeComponent2 = newChild;
			} else {
				activeComponent = newChild;
			}
			Class4_Sub12_Sub1.method1142(container);
			return;
		}
		if (opcode == 101) {
			component = secondary ? activeComponent2 : activeComponent;
			if (component.anInt6865 == -1) {
				if (secondary) {
					throw new RuntimeException("Tried to .cc_delete static .active-component!");
				}
				throw new RuntimeException("Tried to cc_delete static active-component!");
			}
			parent = ComponentAccess.lookup(component.anInt6809);
			parent.slotChildren[component.anInt6865] = null;
			Class4_Sub12_Sub1.method1142(parent);
			return;
		}
		if (opcode == 102) {
			component = ComponentAccess.lookup(intStack[--intStackPtr]);
			component.slotChildren = null;
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 200) {
			intStackPtr -= 2;
			componentId = intStack[intStackPtr];
			typeOrSlot = intStack[intStackPtr + 1];
			child = ComponentAccess.lookup(componentId, typeOrSlot);
			if (child != null && typeOrSlot != -1) {
				intStack[intStackPtr++] = 1;
				if (secondary) {
					activeComponent2 = child;
					return;
				}
				activeComponent = child;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 201) {
			componentId = intStack[--intStackPtr];
			parent = ComponentAccess.lookup(componentId);
			if (parent != null) {
				intStack[intStackPtr++] = 1;
				if (secondary) {
					activeComponent2 = parent;
					return;
				}
				activeComponent = parent;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 202) {
			componentId = intStack[--intStackPtr];
			method3889(componentId);
			return;
		}
		if (opcode == 203) {
			componentId = intStack[--intStackPtr];
			method3890(componentId);
			return;
		}
		throw new IllegalStateException();
	}

	@OriginalMember(owner = "client!nr", name = "b", descriptor = "(I)V")
	private static void method3889(@OriginalArg(0) int arg0) {
		reorder(arg0, true);
	}

	@OriginalMember(owner = "client!nr", name = "c", descriptor = "(I)V")
	private static void method3890(@OriginalArg(0) int arg0) {
		reorder(arg0, false);
	}

	private static void reorder(int id, boolean toEnd) {
		Component target = ComponentAccess.lookup(id);
		if (target == null) {
			return;
		}
		int group = id >>> 16;
		Component[] ordered = LocEntity.aClass247ArrayArray1[group];
		if (ordered == null) {
			Component[] original = ComponentAccess.cachedGroup(group);
			int length = original.length;
			ordered = LocEntity.aClass247ArrayArray1[group] = new Component[length];
			Static459.copy(original, 0, ordered, 0, original.length);
		}
		int position;
		for (position = 0; position < ordered.length && ordered[position] != target; position++) {
		}
		if (position >= ordered.length) {
			return;
		}
		if (toEnd) {
			Static459.copy(ordered, position + 1, ordered, position, ordered.length - position - 1);
			ordered[ordered.length - 1] = target;
		} else {
			Static459.copy(ordered, 0, ordered, 1, position);
			ordered[0] = target;
		}
	}
}
