package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.cache.compression.GzipDecompressor;
import com.jagex.game.runetek5.client.script.ScriptScene;
import com.jagex.game.runetek5.client.script.ScriptWorldMap;
import com.jagex.game.runetek5.config.material.texture.TextureOpKaleidoscope;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub12;
import com.jagex.game.runetek5.config.npctype.NPCTypeList;
import com.jagex.game.runetek5.deob.Class120_Sub1;
import com.jagex.game.runetek5.deob.Class15;
import com.jagex.game.runetek5.deob.Class230;
import com.jagex.game.runetek5.deob.Class50;
import com.jagex.game.runetek5.deob.Huffman;
import com.jagex.game.runetek5.deob.Static107;
import com.jagex.game.runetek5.deob.Static148;
import com.jagex.game.runetek5.deob.Static17;
import com.jagex.game.runetek5.deob.Static231;
import com.jagex.game.runetek5.deob.Static384;
import com.jagex.game.runetek5.graphics.map.worldmap.Class4_Sub3;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.graphics.model.Mesh;
import com.jagex.game.runetek5.graphics.texture.OpenGl2DImageTexture;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;
import com.jagex.game.runetek5.toolkit.opengl.effect.ReflectiveRipplingWaterEffect;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class WorldMapOpcodes {
	private WorldMapOpcodes() {
	}

	static void execute(int opcode) {
		int local157;
		boolean local1313;
		int local89;
		int local192;
		int local95;
		int local2691;
		if (opcode == 5200) {
			GzipDecompressor.method4169(intStack[--intStackPtr]);
			return;
		}
		if (opcode == 5201) {
			intStack[intStackPtr++] = Mesh.method3048();
			return;
		}
		if (opcode == 5205) {
			Static231.method3474(-1, -1, intStack[--intStackPtr], false);
			return;
		}
		WorldMapElement area;
		if (opcode == 5206) {
			local157 = intStack[--intStackPtr];
			area = Static148.method4494(ScriptScene.x(local157), ScriptScene.y(local157));
			intStack[intStackPtr++] = ScriptWorldMap.elementId(area);
			return;
		}
		WorldMapElement otherArea;
		if (opcode == 5207) {
			otherArea = Static148.method4511(intStack[--intStackPtr]);
			stringStack[stringStackPtr++] = ScriptWorldMap.elementName(otherArea);
			return;
		}
		if (opcode == 5208) {
			intStack[intStackPtr++] = Static17.anInt220;
			intStack[intStackPtr++] = Static384.anInt6470;
			return;
		}
		if (opcode == 5209) {
			intStack[intStackPtr++] = OpenGl2DImageTexture.anInt5471 + Static148.anInt5732;
			intStack[intStackPtr++] = TextureCombinerOp.anInt5156 + Static148.anInt5724;
			return;
		}
		if (opcode == 5210) {
			local157 = intStack[--intStackPtr];
			area = Static148.method4511(local157);
			intStack[intStackPtr++] = ScriptWorldMap.elementX(area);
			intStack[intStackPtr++] = ScriptWorldMap.elementY(area);
			return;
		}
		if (opcode == 5211) {
			local157 = intStack[--intStackPtr];
			area = Static148.method4511(local157);
			intStack[intStackPtr++] = ScriptWorldMap.elementWidth(area);
			intStack[intStackPtr++] = ScriptWorldMap.elementHeight(area);
			return;
		}
		Class4_Sub3 local1777;
		if (opcode == 5212) {
			local1777 = VertexDeclarationComponent.method5217();
			if (local1777 == null) {
				intStack[intStackPtr++] = -1;
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = local1777.anInt234;
			local192 = ScriptWorldMap.pack(local1777.anInt236, local1777.anInt233 + Static148.anInt5732, local1777.anInt228 + Static148.anInt5724);
			intStack[intStackPtr++] = local192;
			return;
		}
		if (opcode == 5213) {
			local1777 = Huffman.method2937();
			if (local1777 == null) {
				intStack[intStackPtr++] = -1;
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = local1777.anInt234;
			local192 = ScriptWorldMap.pack(local1777.anInt236, local1777.anInt233 + Static148.anInt5732, local1777.anInt228 + Static148.anInt5724);
			intStack[intStackPtr++] = local192;
			return;
		}
		boolean local1925;
		if (opcode == 5214) {
			local157 = intStack[--intStackPtr];
			area = Static107.method1990();
			if (area != null) {
				local1925 = area.method935(coordConversionBuffer, local157 >> 28 & 0x3, local157 & 0x3FFF, local157 >> 14 & 0x3FFF);
				if (local1925) {
					Class15.method215(coordConversionBuffer[2], coordConversionBuffer[1]);
				}
			}
			return;
		}
		if (opcode == 5215) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = ScriptWorldMap.containsElement(Static148.getRenderedElements(local157 >> 14 & 0x3FFF, local157 & 0x3FFF), local192) ? 1 : 0;
			return;
		}
		if (opcode == 5218) {
			local157 = intStack[--intStackPtr];
			area = Static148.method4511(local157);
			intStack[intStackPtr++] = ScriptWorldMap.elementZoom(area);
			return;
		}
		if (opcode == 5220) {
			intStack[intStackPtr++] = ScriptWorldMap.isMapLoaded(Class50.anInt3429) ? 1 : 0;
			return;
		}
		if (opcode == 5221) {
			local157 = intStack[--intStackPtr];
			Class15.method215(local157 & 0x3FFF, local157 >> 14 & 0x3FFF);
			return;
		}
		if (opcode == 5222) {
			otherArea = Static107.method1990();
			if (otherArea != null) {
				local1313 = otherArea.method930(OpenGl2DImageTexture.anInt5471 + Static148.anInt5732, coordConversionBuffer, TextureCombinerOp.anInt5156 + Static148.anInt5724);
				if (local1313) {
					intStack[intStackPtr++] = coordConversionBuffer[1];
					intStack[intStackPtr++] = coordConversionBuffer[2];
					return;
				}
				intStack[intStackPtr++] = -1;
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = -1;
			intStack[intStackPtr++] = -1;
			return;
		}
		if (opcode == 5223) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			Static231.method3474(local192 >> 14 & 0x3FFF, local192 & 0x3FFF, local157, false);
			return;
		}
		if (opcode == 5224) {
			local157 = intStack[--intStackPtr];
			area = Static107.method1990();
			if (area != null) {
				local1925 = area.method935(coordConversionBuffer, local157 >> 28 & 0x3, local157 & 0x3FFF, local157 >> 14 & 0x3FFF);
				if (local1925) {
					intStack[intStackPtr++] = coordConversionBuffer[1];
					intStack[intStackPtr++] = coordConversionBuffer[2];
					return;
				}
				intStack[intStackPtr++] = -1;
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = -1;
			intStack[intStackPtr++] = -1;
			return;
		}
		if (opcode == 5225) {
			local157 = intStack[--intStackPtr];
			area = Static107.method1990();
			if (area != null) {
				local1925 = area.method930(local157 >> 14 & 0x3FFF, coordConversionBuffer, local157 & 0x3FFF);
				if (local1925) {
					intStack[intStackPtr++] = coordConversionBuffer[1];
					intStack[intStackPtr++] = coordConversionBuffer[2];
					return;
				}
				intStack[intStackPtr++] = -1;
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = -1;
			intStack[intStackPtr++] = -1;
			return;
		}
		if (opcode == 5226) {
			NPCTypeList.method5231(intStack[--intStackPtr]);
			return;
		}
		if (opcode == 5227) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			Static231.method3474(local192 >> 14 & 0x3FFF, local192 & 0x3FFF, local157, true);
			return;
		}
		if (opcode == 5228) {
			Class120_Sub1.aBoolean482 = intStack[--intStackPtr] == 1;
			return;
		}
		if (opcode == 5229) {
			intStack[intStackPtr++] = Class120_Sub1.aBoolean482 ? 1 : 0;
			return;
		}
		if (opcode == 5230) {
			local157 = intStack[--intStackPtr];
			TextureOpKaleidoscope.method2336(local157);
			return;
		}
		Country local2483;
		if (opcode == 5231) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local1313 = intStack[intStackPtr + 1] == 1;
			ScriptWorldMap.setCountry(ReflectiveRipplingWaterEffect.aClass102_1, local157, local1313);
			return;
		}
		if (opcode == 5232) {
			local157 = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptWorldMap.hasCountry(ReflectiveRipplingWaterEffect.aClass102_1, local157) ? 1 : 0;
			return;
		}
		if (opcode == 5233) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local1313 = intStack[intStackPtr + 1] == 1;
			ScriptWorldMap.setCountry(Class4_Sub6_Sub12.aClass102_12, local157, local1313);
			return;
		}
		if (opcode == 5234) {
			local157 = intStack[--intStackPtr];
			intStack[intStackPtr++] = ScriptWorldMap.hasCountry(Class4_Sub6_Sub12.aClass102_12, local157) ? 1 : 0;
			return;
		}
		if (opcode == 5235) {
			intStack[intStackPtr++] = ScriptWorldMap.elementId(Static148.area);
			return;
		}
		if (opcode == 5236) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			local89 = local192 >> 14 & 0x3FFF;
			local95 = local192 & 0x3FFF;
			local2691 = Class230.method5096(local89, local95, local157);
			if (local2691 < 0) {
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = local2691;
			return;
		}
		throw new IllegalStateException();
	}
}
