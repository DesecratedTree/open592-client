package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.ModeWhere;
import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class229;
import com.jagex.game.runetek5.deob.Class30;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.graphics.gl.OpenGlCubeTextureGenerator;
import com.jagex.game.runetek5.graphics.texture.Class6;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ComponentModelOpcodes {
	private ComponentModelOpcodes() {
	}

	static void execute(int opcode, Component component) {
		int local25;
		int local19;
		Class4_Sub12_Sub1.method1142(component);
		if (opcode == 1200 || opcode == 1205 || opcode == 1208 || opcode == 1209 || opcode == 1212 || opcode == 1213) {
			intStackPtr -= 2;
			local19 = intStack[intStackPtr];
			local25 = intStack[intStackPtr + 1];
			if (component.anInt6865 == -1) {
				Class30.method750(component.anInt6809);
				ModeWhere.method4942(component.anInt6809);
				OpenGlCubeTextureGenerator.method2667(component.anInt6809);
			}
			if (local19 == -1) {
				component.anInt6796 = 1;
				component.anInt6781 = -1;
				component.anInt6779 = -1;
				return;
			}
			component.anInt6779 = local19;
			component.anInt6832 = local25;
			if (opcode == 1208 || opcode == 1209) {
				component.aBoolean613 = true;
			} else {
				component.aBoolean613 = false;
			}
			ItemType local1630 = Terrain.aClass206_3.method4703(local19);
			component.anInt6844 = local1630.anInt6133;
			component.anInt6858 = local1630.anInt6122;
			component.anInt6843 = local1630.anInt6135;
			component.anInt6814 = local1630.anInt6152;
			component.anInt6826 = local1630.lb;
			component.spriteScale = local1630.anInt6137;
			if (opcode == 1205 || opcode == 1209) {
				component.anInt6828 = 0;
			} else if (opcode == 1212 || opcode == 1213) {
				component.anInt6828 = 1;
			} else {
				component.anInt6828 = 2;
			}
			if (component.anInt6822 > 0) {
				component.spriteScale = component.spriteScale * 32 / component.anInt6822;
				return;
			}
			if (component.anInt6816 > 0) {
				component.spriteScale = component.spriteScale * 32 / component.anInt6816;
			}
			return;
		}
		if (opcode == 1201) {
			component.anInt6796 = 2;
			component.anInt6781 = intStack[--intStackPtr];
			if (component.anInt6865 == -1) {
				Class229.method5086(component.anInt6809);
			}
			return;
		}
		if (opcode == 1202) {
			component.anInt6796 = 3;
			component.anInt6781 = -1;
			if (component.anInt6865 == -1) {
				Class229.method5086(component.anInt6809);
			}
			return;
		}
		if (opcode == 1203) {
			component.anInt6796 = 6;
			component.anInt6781 = intStack[--intStackPtr];
			if (component.anInt6865 == -1) {
				Class229.method5086(component.anInt6809);
			}
			return;
		}
		if (opcode == 1204) {
			component.anInt6796 = 5;
			component.anInt6781 = intStack[--intStackPtr];
			if (component.anInt6865 == -1) {
				Class229.method5086(component.anInt6809);
			}
			return;
		}
		if (opcode == 1206) {
			intStackPtr -= 4;
			component.anInt6780 = intStack[intStackPtr];
			component.lightPositionX = intStack[intStackPtr + 1];
			component.lightPositionY = intStack[intStackPtr + 2];
			component.lightPositionZ = intStack[intStackPtr + 3];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1207) {
			intStackPtr -= 2;
			component.sunRotationX = intStack[intStackPtr];
			component.sunRotationY = intStack[intStackPtr + 1];
			Class4_Sub12_Sub1.method1142(component);
			return;
		}
		if (opcode == 1210) {
			intStackPtr -= 4;
			component.anInt6781 = intStack[intStackPtr];
			component.anInt6848 = intStack[intStackPtr + 1];
			if (intStack[intStackPtr + 2] == 1) {
				component.anInt6796 = 9;
			} else {
				component.anInt6796 = 8;
			}
			if (intStack[intStackPtr + 3] == 1) {
				component.aBoolean613 = true;
			} else {
				component.aBoolean613 = false;
			}
			if (component.anInt6865 == -1) {
				Class229.method5086(component.anInt6809);
			}
			return;
		}
		if (opcode == 1211) {
			component.anInt6796 = 5;
			component.anInt6781 = Class6.anInt5452;
			component.anInt6848 = 0;
			if (component.anInt6865 == -1) {
				Class229.method5086(component.anInt6809);
			}
			return;
		}
		throw new IllegalStateException();
	}
}
