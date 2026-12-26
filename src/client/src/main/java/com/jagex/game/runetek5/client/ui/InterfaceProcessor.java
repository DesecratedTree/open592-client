package com.jagex.game.runetek5.client.ui;

import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.cache.node.StringNode;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMandelbrot;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMonochromeEdgeDetector;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTexture;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTiledSprite;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import com.jagex.game.runetek5.deob.CacheableNodeByteArray;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.deob.Class249;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub17;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub7;
import com.jagex.game.runetek5.deob.Class50;
import com.jagex.game.runetek5.graphics.texture.Class79_Sub1;
import com.jagex.game.runetek5.deob.Class95_Sub2;
import com.jagex.game.runetek5.deob.Class95_Sub3;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.deob.Static232;
import com.jagex.game.runetek5.deob.Static281;
import com.jagex.game.runetek5.deob.Static57;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.graphics.Toolkit;
import com.jagex.game.runetek5.graphics.font.AbstractFontRenderer;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.texture.OpenGl2DImageTexture;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import com.jagex.game.runetek5.toolkit.opengl.buffer.AbstractArbBufferGL;
import org.openrs2.deob.annotation.Pc;

/** Walks the 592 component tree in paint order, including dynamic slots and attached interfaces. */
public final class InterfaceProcessor {

	private InterfaceProcessor() {
	}

	static boolean contains(int x, int y, int left, int top, int right, int bottom) {
		return x >= left && y >= top && x < right && y < bottom;
	}

	public static void process(Component[] components, int parent, int clipLeft, int clipTop,
			int clipRight, int clipBottom, int offsetX, int offsetY, int pointerX, int pointerY) {
		for (Component component : components) {
			if (component == null || component.anInt6850 != parent) {
				continue;
			}
			int x = component.anInt6836 + offsetX;
			int y = component.anInt6859 + offsetY;
			// Inventory grids inherit their parent's clip. Lines include their final pixel.
			boolean grid = component.anInt6840 == 2;
			int extra = component.anInt6840 == 9 ? 1 : 0;
			int left = grid ? clipLeft : Math.max(x, clipLeft);
			int top = grid ? clipTop : Math.max(y, clipTop);
			int right = grid ? clipRight : Math.min(x + component.anInt6833 + extra, clipRight);
			int bottom = grid ? clipBottom : Math.min(y + component.anInt6805 + extra, clipBottom);
			boolean visible = left < right && top < bottom;
			if (!interactive(component)) {
				if (visible) {
					Class50.method2851(component);
				}
				continue;
			}
			if (ComponentAccess.hidden(component)) {
				continue;
			}
			if (component == Static281.aClass247_12) {
				Class79_Sub1.aBoolean570 = true;
				GlFramebuffer.totalTransitionDuration = x;
				Class95_Sub3_Sub1.anInt6394 = y;
			}
			if (!component.aBoolean624 && !visible) {
				continue;
			}
			boolean inside = contains(pointerX, pointerY, left, top, right, bottom);
			if (component.aBoolean622 && inside) {
				blockUnderlyingInput();
			}
			boolean hovered = contains(MaterialType.aClass80_1.method2234(), MaterialType.aClass80_1.getDefaultValue(),
					left, top, right, bottom);
			if (!AbstractArbBufferGL.aBoolean599 && hovered) {
				if (component.anInt6789 >= 0) {
					HashTable.anInt3147 = component.anInt6789;
				} else if (component.aBoolean622) {
					HashTable.anInt3147 = -1;
				}
			}
			if (!Class4_Sub6_Sub22.aBoolean411 && inside) {
				Class95_Sub2.method5013(component, pointerX - x, pointerY - y);
			}
			boolean held = MaterialType.aClass80_1.method2235() && hovered;
			Class4_Sub5 click = (Class4_Sub5) Component.aClass183_47.method4140();
			boolean pressed = click != null && click.method515() == 0
					&& contains(click.method518(), click.method519(), left, top, right, bottom);
			InterfaceKeys.process(component);
			if (pressed) {
				Class4_Sub6_Sub7.method1680(click.method519() - y, component, click.method518() - x);
			}
			if (Static281.aClass247_12 != null && Static281.aClass247_12 != component && hovered && ComponentAccess.properties(component).method3904()) {
				Static232.aClass247_9 = component;
			}
			if (component == Static57.aClass247_1) {
				Class95_Sub3.aBoolean584 = true;
				Toolkit.anInt5535 = x;
				Class222.anInt6383 = y;
			}
			if (component.aBoolean612 || component.anInt6842 != 0) {
				InterfaceHooks.wheel(component, hovered);
				if (Static281.aClass247_12 != null || Class4_Sub6_Sub22.aBoolean411 || component.anInt6842 != Class196.anInt5689 && SpotAnimation.anInt1367 > 0) {
					pressed = false;
					held = false;
					hovered = false;
				}
				if (component.anInt6842 != 0 && InterfaceContent.handle(component, x, y, pointerX, pointerY,
						inside, hovered, held, pressed, click)) {
					continue;
				}
				InterfaceHooks.pointer(component, x, y, hovered, held, pressed, click);
				InterfaceHooks.changes(component);
			}
			if (component.anInt6840 == 5 && component.anInt6780 != -1) {
				component.method5311(CacheableNodeByteArray.aClass226_1, StringNode.aClass217_1).method5248(component.anInt6805, MonoStereoData.aClass19_16);
			}
			Class50.method2851(component);
			if (component.anInt6840 == 0) {
				process(components, component.anInt6809, left, top, right, bottom, x - component.anInt6825, y - component.anInt6849, pointerX, pointerY);
				if (component.slotChildren != null) {
					process(component.slotChildren, component.anInt6809, left, top, right, bottom, x - component.anInt6825, y - component.anInt6849, pointerX, pointerY);
				}
				@Pc(2073) Class4_Sub43 attachment = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) component.anInt6809);
				if (attachment != null) {
					if (DynamicWall.aClass121_3 == TextureOpTexture.aClass121_1 && attachment.anInt6981 == 0 && !Class4_Sub6_Sub22.aBoolean411 && hovered && !Class249.aBoolean626) {
						OpenGl2DImageTexture.method4198();
					}
					TextureOpTiledSprite.method988(left, y, right, attachment.anInt6979, top, x, bottom, pointerY, pointerX);
				}
			}
		}
	}

	private static boolean interactive(Component component) {
		return component.anInt6840 == 0 || component.aBoolean612 || ComponentAccess.properties(component).anInt5105 != 0
				|| component == Static57.aClass247_1 || component.anInt6842 == Class16_Sub4.anInt3645;
	}

	private static void blockUnderlyingInput() {
		for (@Pc(148) HookRequest hook = (HookRequest) TextureOpMandelbrot.aClass183_35.method4140(); hook != null; hook = (HookRequest) TextureOpMandelbrot.aClass183_35.method4144()) {
			if (hook.hasMousePosition) {
				hook.method5684();
				hook.source.aBoolean611 = false;
			}
		}
		if (Class4_Sub1_Sub17.anInt5487 == 0) {
			Static281.aClass247_12 = null;
			Static57.aClass247_1 = null;
		}
		SpotAnimation.anInt1367 = 0;
		TextureOpMonochromeEdgeDetector.aBoolean653 = false;
		AbstractFontRenderer.aBoolean588 = false;
		if (!Class4_Sub6_Sub22.aBoolean411) {
			OpenGl2DImageTexture.method4198();
		}
	}
}
