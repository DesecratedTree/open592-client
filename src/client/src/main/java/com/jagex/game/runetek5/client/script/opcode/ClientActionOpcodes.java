package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteTypeList;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub7;
import com.jagex.game.runetek5.config.mec.MECTypeList;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class149;
import com.jagex.game.runetek5.deob.Class249;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.Class60;
import com.jagex.game.runetek5.deob.Class62;
import com.jagex.game.runetek5.deob.Class83;
import com.jagex.game.runetek5.deob.Static449;
import com.jagex.game.runetek5.entity.EntityNodeList;
import com.jagex.game.runetek5.graphics.map.worldmap.Class4_Sub3;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import com.jagex.game.runetek5.toolkit.opengl.effect.Static242;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class ClientActionOpcodes {
	private ClientActionOpcodes() {
	}

	static void execute(int opcode, boolean secondary) {
		int local25;
		int local19;
		Component container;
		int local13;
		Component child;
		String local1488;
		String local1101;
		Class4_Sub43 local3751;
		Class4_Sub43 local3649;
		String local3888;
		if (opcode == 3100) {
			local3888 = stringStack[--stringStackPtr];
			Class249.method5323(local3888);
			return;
		}
		if (opcode == 3101) {
			intStackPtr -= 2;
			Class4_Sub3.method185(intStack[intStackPtr + 1], SceneEntities.localPlayer(), intStack[intStackPtr]);
			return;
		}
		if (opcode == 3103) {
			Static449.method5653();
			return;
		}
		if (opcode == 3104) {
			local3888 = stringStack[--stringStackPtr];
			local19 = 0;
			if (Class60.method1590(local3888)) {
				local19 = ParticleProducerType.method3113(local3888);
			}
			PingWorker.method5476(EntityNodeList.aClass215_35);
			ParticleNode.aClass4_Sub12_Sub1_5.method2531(local19);
			return;
		}
		if (opcode == 3105) {
			local3888 = stringStack[--stringStackPtr];
			PingWorker.method5476(Static242.aClass215_49);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(local3888.length() + 1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(local3888);
			return;
		}
		if (opcode == 3106) {
			local3888 = stringStack[--stringStackPtr];
			PingWorker.method5476(Class149.aClass215_50);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(local3888.length() + 1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(local3888);
			return;
		}
		if (opcode == 3107) {
			local13 = intStack[--intStackPtr];
			local1101 = stringStack[--stringStackPtr];
			MapSpriteTypeList.method5593(local1101, local13);
			return;
		}
		if (opcode == 3108) {
			intStackPtr -= 3;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local25 = intStack[intStackPtr + 2];
			container = ComponentAccess.lookup(local25);
			Class4_Sub6_Sub7.method1680(local19, container, local13);
			return;
		}
		if (opcode == 3109) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			child = secondary ? activeComponent2 : activeComponent;
			Class4_Sub6_Sub7.method1680(local19, child, local13);
			return;
		}
		if (opcode == 3110) {
			local13 = intStack[--intStackPtr];
			PingWorker.method5476(ParticleBinaryTree.aClass215_86);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(local13);
			return;
		}
		if (opcode == 3111) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local3751 = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) local13);
			if (local3751 != null) {
				Class62.method1606(local3751.anInt6979 != local19, local3751, true);
			}
			IdkType.method4092(local19, 3, true, local13);
			return;
		}
		if (opcode == 3112) {
			intStackPtr--;
			local13 = intStack[intStackPtr];
			local3649 = (Class4_Sub43) MusicPatch.aClass102_29.method2700((long) local13);
			if (local3649 != null && local3649.anInt6981 == 3) {
				Class62.method1606(true, local3649, true);
			}
			return;
		}
		if (opcode == 3113) {
			MECTypeList.method4130(stringStack[--stringStackPtr]);
			return;
		}
		if (opcode == 3114) {
			intStackPtr -= 2;
			local13 = intStack[intStackPtr];
			local19 = intStack[intStackPtr + 1];
			local1488 = stringStack[--stringStackPtr];
			Class83.method2268(local19, local13, local1488, "", "");
			return;
		}
		throw new IllegalStateException();
	}
}
