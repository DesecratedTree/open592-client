package com.jagex.game.runetek5.client.menu;

import com.jagex.game.runetek5.client.input.keyboard.KeyState;
import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.cache.node.DequeCursor;
import com.jagex.game.runetek5.client.runelite.MenuEventHook;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import com.jagex.game.runetek5.deob.Static173;
import com.jagex.game.runetek5.deob.Static281;
import com.jagex.game.runetek5.deob.Class101;
import com.jagex.game.runetek5.deob.Class111;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.deob.Class180;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.graphics.model.Mesh;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.scene.Class4_Sub37;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5_Sub2;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;

public final class MenuSelection {
	private MenuSelection() {
	}

	public static void process() {
		if (!Class4_Sub6_Sub22.aBoolean411) {
			MenuState.resetDefault();
			orderEntries(MenuState.entries(), Class180.aClass183_39);
			MenuEventHook.postMenuSort();
		}
		Class4_Sub5 click = (Class4_Sub5) Component.aClass183_47.method4140();
		int button = click == null ? -1 : click.method515();
		if (!Class4_Sub6_Sub22.aBoolean411) {
			handleClosed(button, click);
		} else if (button == -1) {
			int x = MaterialType.aClass80_1.method2234();
			int y = MaterialType.aClass80_1.getDefaultValue();
			if (outside(x, y, Class4_Sub37.anInt5424, Class111.anInt3367, Static173.anInt3370, Class4_Sub18.anInt2392)) {
				close();
			}
		} else if (button == 0) {
			selectRow(click.method518(), click.method519());
			close();
		}
	}

	// The tail is the default action. Keep both groups in insertion order.
	static void orderEntries(Class183 entries, Class183 priority) {
		priority.method4138();
		for (OggOtherStream entry = (OggOtherStream) entries.method4140(); entry != null; entry = (OggOtherStream) entries.method4144()) {
			if (entry.anInt5699 < 1000) {
				entry.method5684();
				priority.method4137(entry);
			}
		}
		priority.method4149(entries);
	}

	private static void handleClosed(int button, Class4_Sub5 click) {
		boolean open = button == 0 && (SpotAnimation.anInt1361 == 1 && Skybox.anInt6710 > 2 || Class101.method2677());
		MenuEventHook.postShouldLeftClick(open);
		if (open) {
			button = 2;
		}
		if (button == 2 && Skybox.anInt6710 > 0 && click != null) {
			if (Static281.aClass247_12 == null && SpotAnimation.anInt1367 == 0) {
				Class16_Sub5_Sub2.method4658(click.method519(), click.method518());
			} else {
				Mesh.anInt3685 = 2;
			}
		}
		if (button == 0 && Skybox.anInt6710 > 0) {
			selectDefault();
		}
		if (Static281.aClass247_12 == null && SpotAnimation.anInt1367 == 0) {
			Mesh.anInt3685 = 0;
			Component.aClass4_Sub39_2 = null;
		}
	}

	public static void selectDefault() {
		Class4_Sub5 click = (Class4_Sub5) Component.aClass183_47.method4140();
		boolean deferred = Static281.aClass247_12 != null || SpotAnimation.anInt1367 > 0;
		if (deferred) {
			Mesh.anInt3685 = 1;
		}
		OggOtherStream entry = defaultEntry();
		if (deferred) {
			Component.aClass4_Sub39_2 = entry;
		} else {
			MenuActionDispatcher.execute(click.method518(), click.method519(), entry);
		}
	}

	private static OggOtherStream defaultEntry() {
		boolean alternate = !MenuState.hasForcedDefault() && MenuState.isShiftClickEnabled() && KeyState.isHeld(81) && Skybox.anInt6710 > 2;
		Country last = MenuState.entries().aClass4_207.aClass4_261;
		return (OggOtherStream) (alternate ? last.aClass4_261 : last);
	}

	/** Read the menu under the tick-latched pointer without consuming a click. */
	public static int cursorId() {
		if (Static281.aClass247_12 != null || Skybox.anInt6710 == 0) {
			return -1;
		}
		if (!Class4_Sub6_Sub22.aBoolean411) {
			return defaultEntry().anInt5698;
		}
		int index = hoverRowAt(MaterialType.aClass80_1.method2234(), MaterialType.aClass80_1.getDefaultValue(),
				Class4_Sub37.anInt5424, Class111.anInt3367, Static173.anInt3370, Skybox.anInt6710, Class177.aBoolean481);
		OggOtherStream entry = entryAt(index);
		return entry == null ? -1 : entry.anInt5698;
	}

	static boolean outside(int x, int y, int left, int top, int width, int height) {
		return x < left - 10 || x > left + width + 10 || y < top - 10 || y > top + height + 10;
	}

	static int rowAt(int x, int y, int left, int top, int width, int count, boolean alternate) {
		return rowAt(x, y, left, top, width, count, alternate, false);
	}

	static int hoverRowAt(int x, int y, int left, int top, int width, int count, boolean alternate) {
		return rowAt(x, y, left, top, width, count, alternate, true);
	}

	private static int rowAt(int x, int y, int left, int top, int width, int count, boolean alternate, boolean hover) {
		if (x <= left || x >= left + width) {
			return -1;
		}
		// Hover includes baseline + 3 in both layouts. Standard clicks stop one pixel earlier.
		int firstBaseline = top + (alternate ? 33 : 31);
		for (int row = 0; row < count; row++) {
			int baseline = firstBaseline + row * 16;
			if (y > baseline - 13 && y < baseline + (hover || alternate ? 4 : 3)) {
				return count - row - 1;
			}
		}
		return -1;
	}

	private static void selectRow(int x, int y) {
		int index = rowAt(x, y, Class4_Sub37.anInt5424, Class111.anInt3367, Static173.anInt3370, Skybox.anInt6710, Class177.aBoolean481);
		OggOtherStream entry = entryAt(index);
		if (entry != null) {
			MenuActionDispatcher.execute(x, y, entry);
		}
	}

	private static OggOtherStream entryAt(int index) {
		if (index < 0) {
			return null;
		}
		DequeCursor cursor = new DequeCursor(MenuState.entries());
		for (OggOtherStream entry = (OggOtherStream) cursor.first(); entry != null; entry = (OggOtherStream) cursor.next()) {
			if (index-- == 0) {
				return entry;
			}
		}
		return null;
	}

	private static void close() {
		Class4_Sub6_Sub22.aBoolean411 = false;
		EffectiveVertex.method4103(Class4_Sub37.anInt5424, Class4_Sub18.anInt2392, Static173.anInt3370, Class111.anInt3367);
	}
}
