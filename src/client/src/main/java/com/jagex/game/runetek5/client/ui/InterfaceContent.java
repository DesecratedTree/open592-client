package com.jagex.game.runetek5.client.ui;
import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.client.input.keyboard.KeyState;
import com.jagex.game.runetek5.client.camera.Class3_Sub4;

import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.FixedFunctionSpecularPass;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.StackFrame;
import com.jagex.game.runetek5.cache.node.GlGroundLayer;
import com.jagex.game.runetek5.cache.node.GlMemoryPool;
import com.jagex.game.runetek5.cache.node.lru.CacheableNode;
import com.jagex.game.runetek5.cache.node.lru.LRUCache;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.TextureOpFlip;
import com.jagex.game.runetek5.config.material.texture.TextureType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpConstant;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMonochromeEdgeDetector;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageType;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.sequence.SeqTypeList;
import com.jagex.game.runetek5.config.sequence.frameset.AnimBase;
import com.jagex.game.runetek5.deob.Class101;
import com.jagex.game.runetek5.deob.Class145_Sub1;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class230;
import com.jagex.game.runetek5.scene.Class243;
import com.jagex.game.runetek5.deob.Class269;
import com.jagex.game.runetek5.scene.Class28;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.deob.Class4_Sub17;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.deob.Class4_Sub21_Sub2;
import com.jagex.game.runetek5.deob.Class4_Sub25;
import com.jagex.game.runetek5.deob.Class4_Sub45;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub25;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub7;
import com.jagex.game.runetek5.deob.Class50_Sub1;
import com.jagex.game.runetek5.graphics.texture.Class79_Sub1;
import com.jagex.game.runetek5.deob.Huffman;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.deob.Static102;
import com.jagex.game.runetek5.deob.Static105;
import com.jagex.game.runetek5.deob.Static107;
import com.jagex.game.runetek5.deob.Static148;
import com.jagex.game.runetek5.deob.Static14;
import com.jagex.game.runetek5.deob.Static167;
import com.jagex.game.runetek5.deob.Static368;
import com.jagex.game.runetek5.deob.Static380;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;
import com.jagex.game.runetek5.deob.TileMessage;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.font.AbstractFontRenderer;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.graphics.model.particle.EmissiveTriangle;
import com.jagex.game.runetek5.graphics.texture.OpenGl2DImageTexture;
import com.jagex.game.runetek5.js5.Js5WorkerThread;
import com.jagex.game.runetek5.toolkit.opengl.buffer.AbstractArbBufferGL;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;
import org.openrs2.deob.annotation.Pc;

/** Built-in content handlers return true when they consume the rest of this component's processing. */
final class InterfaceContent {

	private InterfaceContent() {
	}

	static boolean handle(Component component, int x, int y, int pointerX, int pointerY,
			boolean inside, boolean hovered, boolean held, boolean pressed, Class4_Sub5 click) {
		if (component.anInt6842 == QuickchatMessageType.anInt295 || component.anInt6842 == Class28.anInt671) {
			ParticleProducerType.aClass247_7 = component;
			if (GlMemoryPool.aClass242_1 != null) {
				GlMemoryPool.aClass242_1.method5248(component.anInt6805, MonoStereoData.aClass19_16);
			}
			if (component.anInt6842 == QuickchatMessageType.anInt295) {
				if (!Class4_Sub6_Sub22.aBoolean411 && inside) {
					TextureOpFlip.method2920(MonoStereoData.aClass19_16, pointerX, pointerY);
					for (@Pc(598) Class3_Sub4 target = (Class3_Sub4) LRUCache.aClass84_5.method2312(); target != null; target = (Class3_Sub4) LRUCache.aClass84_5.method2309()) {
						if (pointerX >= target.anInt4019 && pointerX < target.anInt4022 && pointerY >= target.anInt4023 && pointerY < target.anInt4021) {
							OpenGl2DImageTexture.method4198();
							Class4_Sub18.method2032(target.aClass16_Sub1_Sub5_1);
						}
					}
				}
				Class79_Sub1.method4870(y, component, x);
				return true;
			}
		}
		if (component.anInt6842 == Class16_Sub4.anInt3645) {
			minimap(component, x, y, pointerX, pointerY, inside);
			return true;
		}
		if (component.anInt6842 == Class196.anInt5689) {
			worldMap(component, x, y, hovered, held, pressed, click);
			return true;
		}
		if (component.anInt6842 == Class4_Sub25.anInt3548) {
			if (held) {
				SeqTypeList.method1395(component.anInt6833, MaterialType.aClass80_1.method2234() - x, component.anInt6805, MaterialType.aClass80_1.getDefaultValue() - y);
			}
			return true;
		}
		if (component.anInt6842 == AnimBase.anInt4982) {
			EmissiveTriangle.method697(component, y, x);
			return true;
		}
		return false;
	}

	private static void minimap(Component component, int x, int y, int pointerX, int pointerY, boolean inside) {
		if (component.method5312(MonoStereoData.aClass19_16) == null || TextureOpFlip.anInt3532 != 0 && TextureOpFlip.anInt3532 != 3 || Class4_Sub6_Sub22.aBoolean411 || !inside) {
			return;
		}
		int dx = pointerX - x;
		int dy = pointerY - y;
		int rowStart = component.anIntArray524[dy];
		if (dx < rowStart || dx > rowStart + component.anIntArray519[dy]) {
			return;
		}
		dx -= component.anInt6833 / 2;
		dy -= component.anInt6805 / 2;
		int angle;
		if (Class3_Sub3.anInt2386 == 4) {
			angle = (int) Static368.aFloat192 & 0x3FFF;
		} else {
			angle = (int) Static368.aFloat192 + PlayerVarDomain.anInt3399 & 0x3FFF;
		}
		@Pc(721) int sin = Class50_Sub1.anIntArray225[angle];
		@Pc(725) int cos = Class50_Sub1.anIntArray224[angle];
		if (Class3_Sub3.anInt2386 != 4) {
			sin = sin * (Class4_Sub17.anInt2374 + 256) >> 8;
			cos = cos * (Class4_Sub17.anInt2374 + 256) >> 8;
		}
		@Pc(754) int rotatedX = dy * sin + dx * cos >> 15;
		@Pc(764) int rotatedY = dy * cos - dx * sin >> 15;
		@Pc(775) int tileX;
		@Pc(783) int tileY;
		if (Class3_Sub3.anInt2386 == 4) {
			tileX = (Js5WorkerThread.anInt7059 >> 7) + (rotatedX >> 2);
			tileY = (Class4_Sub45.anInt7360 >> 7) - (rotatedY >> 2);
		} else {
			@Pc(792) int offset = (SceneEntities.localPlayer().getSize() - 1) * 64;
			tileX = (SceneEntities.localPlayer().anInt6893 - offset >> 7) + (rotatedX >> 2);
			tileY = (SceneEntities.localPlayer().anInt6892 - offset >> 7) - (rotatedY >> 2);
		}
		if (AbstractArbBufferGL.aBoolean599 && (Country.anInt7378 & 0x40) != 0) {
			@Pc(825) Component selected = ComponentAccess.lookup(Class243.anInt6726, StackFrame.anInt350);
			if (selected == null) {
				Class16_Sub5.method5139();
			} else {
				Static380.method5017(19, false, 1L, tileX, " ->", true, Class230.aString62, tileY, component.anInt6779, Class164.anInt5120);
			}
			return;
		}
		if (DynamicWall.aClass121_3 == FixedFunctionSpecularPass.WRITE_PING) {
			Static380.method5017(59, false, 1L, tileX, "", true, TextureType.aClass83_83.method2267(NativeBillboardFace.anInt3423), tileY, -1, -1);
		}
		Static380.method5017(44, false, 1L, tileX, "", true, Static167.aString35, tileY, -1, TextureOpConstant.anInt4097);
	}

	private static void worldMap(Component component, int x, int y, boolean hovered, boolean held,
			boolean pressed, Class4_Sub5 click) {
		GlGroundLayer.aClass247_2 = component;
		if (hovered) {
			TextureOpMonochromeEdgeDetector.aBoolean653 = true;
		}
		if (pressed) {
			int dx = (int) ((double) (click.method518() - x - component.anInt6833 / 2) * 2.0D / (double) Static148.mapZoom);
			int dy = (int) -((double) (click.method519() - y - component.anInt6805 / 2) * 2.0D / (double) Static148.mapZoom);
			int mapX = OpenGl2DImageTexture.anInt5471 + dx + Static148.anInt5732;
			int mapY = TextureCombinerOp.anInt5156 + dy + Static148.anInt5724;
			@Pc(939) WorldMapElement area = Static107.method1990();
			if (area == null) {
				return;
			}
			@Pc(944) int[] coordinates = new int[3];
			area.method930(mapX, coordinates, mapY);
			if (coordinates != null) {
				if (KeyState.isHeld(82) && GlToolkit.activeChildCount > 0) {
					Class4_Sub21_Sub2.method3168(coordinates[0], coordinates[2], coordinates[1]);
					return;
				}
				AbstractFontRenderer.aBoolean588 = true;
				Class16_Sub4.anInt3644 = coordinates[0];
				Class4_Sub6_Sub25.anInt4958 = coordinates[1];
				Class145_Sub1.anInt7274 = coordinates[2];
			}
			SpotAnimation.anInt1367 = 1;
			Static105.aBoolean218 = false;
			Huffman.anInt3559 = MaterialType.aClass80_1.method2234();
			Class4_Sub45.anInt7359 = MaterialType.aClass80_1.getDefaultValue();
			return;
		}
		if (held && SpotAnimation.anInt1367 > 0) {
			if (SpotAnimation.anInt1367 == 1 && (Huffman.anInt3559 != MaterialType.aClass80_1.method2234() || Class4_Sub45.anInt7359 != MaterialType.aClass80_1.getDefaultValue())) {
				Class269.anInt7339 = OpenGl2DImageTexture.anInt5471;
				Class4_Sub6_Sub7.anInt1933 = TextureCombinerOp.anInt5156;
				SpotAnimation.anInt1367 = 2;
			}
			if (SpotAnimation.anInt1367 == 2) {
				Static105.aBoolean218 = true;
				CacheableNode.method4663(Class269.anInt7339 + (int) ((double) (Huffman.anInt3559 - MaterialType.aClass80_1.method2234()) * 2.0D / (double) Static148.requestedMapZoom));
				TileMessage.method5679(Class4_Sub6_Sub7.anInt1933 - (int) ((double) (Class4_Sub45.anInt7359 - MaterialType.aClass80_1.getDefaultValue()) * 2.0D / (double) Static148.requestedMapZoom));
			}
			return;
		}
		if (SpotAnimation.anInt1367 > 0 && !Static105.aBoolean218) {
			if ((SpotAnimation.anInt1361 == 1 || Class101.method2677()) && Skybox.anInt6710 > 2) {
				Static102.method1794(Huffman.anInt3559, Class4_Sub45.anInt7359);
			} else if (Static14.method143()) {
				Static102.method1794(Huffman.anInt3559, Class4_Sub45.anInt7359);
			}
		}
		SpotAnimation.anInt1367 = 0;
	}
}
