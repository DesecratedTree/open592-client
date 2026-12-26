package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.LocType;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.PcmPlayerThread;
import com.jagex.game.runetek5.cache.node.CacheableNodeQueue;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub26;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.CacheableNodeByteArray;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub17;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub6_Sub2;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.Class95_Sub2;
import com.jagex.game.runetek5.deob.Resampler;
import com.jagex.game.runetek5.deob.Static102;
import com.jagex.game.runetek5.deob.Static347;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.deob.Static433;
import com.jagex.game.runetek5.deob.Static57;
import com.jagex.game.runetek5.entity.PositionedGfx;
import com.jagex.game.runetek5.graphics.JavaBillboardAttributes;
import com.jagex.game.runetek5.graphics.model.Mesh;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.graphics.shader.Class267;
import com.jagex.game.runetek5.graphics.texture.Class4_Sub10;
import com.jagex.game.runetek5.graphics.texture.Class79_Sub1;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.scene.Class103;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2_Sub1;
import com.jagex.game.runetek5.toolkit.opengl.EffectManagerGL;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class9;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class9_Sub4;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class SocialOpcodes {
	private SocialOpcodes() {
	}

	static void execute(int opcode) {
		int local19;
		int local13;
		String local3888;
		if (opcode == 3600) {
			if (Model.anInt6277 == 0) {
				intStack[intStackPtr++] = -2;
				return;
			}
			if (Model.anInt6277 == 1) {
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = Class4_Sub10.anInt2346;
			return;
		}
		if (opcode == 3601) {
			local13 = intStack[--intStackPtr];
			if (Model.anInt6277 == 2 && local13 < Class4_Sub10.anInt2346) {
				stringStack[stringStackPtr++] = Mesh.aStringArray14[local13];
				if (Static57.aStringArray6[local13] != null) {
					stringStack[stringStackPtr++] = Static57.aStringArray6[local13];
					return;
				}
				stringStack[stringStackPtr++] = "";
				return;
			}
			stringStack[stringStackPtr++] = "";
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 3602) {
			local13 = intStack[--intStackPtr];
			if (Model.anInt6277 == 2 && local13 < Class4_Sub10.anInt2346) {
				intStack[intStackPtr++] = Class9.anIntArray536[local13];
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3603) {
			local13 = intStack[--intStackPtr];
			if (Model.anInt6277 == 2 && local13 < Class4_Sub10.anInt2346) {
				intStack[intStackPtr++] = Class4_Sub6_Sub26.anIntArray339[local13];
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3604) {
			local3888 = stringStack[--stringStackPtr];
			local19 = intStack[--intStackPtr];
			CacheableNodeByteArray.method3544(local3888, local19);
			return;
		}
		if (opcode == 3605) {
			local3888 = stringStack[--stringStackPtr];
			CacheableNodeQueue.method3478(local3888);
			return;
		}
		if (opcode == 3606) {
			local3888 = stringStack[--stringStackPtr];
			PcmPlayerThread.method5070(local3888);
			return;
		}
		if (opcode == 3607) {
			local3888 = stringStack[--stringStackPtr];
			LocType.method4595(false, local3888);
			return;
		}
		if (opcode == 3608) {
			local3888 = stringStack[--stringStackPtr];
			Resampler.method5549(local3888);
			return;
		}
		if (opcode == 3609) {
			local3888 = stringStack[--stringStackPtr];
			if (local3888.startsWith("<img=0>") || local3888.startsWith("<img=1>")) {
				local3888 = local3888.substring(7);
			}
			intStack[intStackPtr++] = PositionedGfx.method2458(local3888) ? 1 : 0;
			return;
		}
		if (opcode == 3610) {
			local13 = intStack[--intStackPtr];
			if (Model.anInt6277 == 2 && local13 < Class4_Sub10.anInt2346) {
				stringStack[stringStackPtr++] = Static433.aStringArray38[local13];
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 3611) {
			if (Class4_Sub1_Sub6_Sub2.aString39 != null) {
				stringStack[stringStackPtr++] = Static347.method4680(Class4_Sub1_Sub6_Sub2.aString39);
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 3612) {
			if (Class4_Sub1_Sub6_Sub2.aString39 != null) {
				intStack[intStackPtr++] = Class95_Sub2.anInt6410;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3613) {
			local13 = intStack[--intStackPtr];
			if (Class4_Sub1_Sub6_Sub2.aString39 != null && local13 < Class95_Sub2.anInt6410) {
				stringStack[stringStackPtr++] = GameShell.aClass15Array2[local13].aString8;
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 3614) {
			local13 = intStack[--intStackPtr];
			if (Class4_Sub1_Sub6_Sub2.aString39 != null && local13 < Class95_Sub2.anInt6410) {
				intStack[intStackPtr++] = GameShell.aClass15Array2[local13].anInt272;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3615) {
			local13 = intStack[--intStackPtr];
			if (Class4_Sub1_Sub6_Sub2.aString39 != null && local13 < Class95_Sub2.anInt6410) {
				intStack[intStackPtr++] = GameShell.aClass15Array2[local13].aByte1;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3616) {
			intStack[intStackPtr++] = Class267.aByte103;
			return;
		}
		if (opcode == 3617) {
			local3888 = stringStack[--stringStackPtr];
			JavaBillboardAttributes.method3853(local3888);
			return;
		}
		if (opcode == 3618) {
			intStack[intStackPtr++] = Class103.aByte18;
			return;
		}
		if (opcode == 3619) {
			local3888 = stringStack[--stringStackPtr];
			Class9_Sub4.method1601(local3888);
			return;
		}
		if (opcode == 3620) {
			Class79_Sub1.method4872();
			return;
		}
		if (opcode == 3621) {
			if (Model.anInt6277 == 0) {
				intStack[intStackPtr++] = -1;
				return;
			}
			intStack[intStackPtr++] = Component.anInt6823;
			return;
		}
		if (opcode == 3622) {
			local13 = intStack[--intStackPtr];
			if (Model.anInt6277 != 0 && local13 < Component.anInt6823) {
				stringStack[stringStackPtr++] = GLBillowTextureData.aStringArray27[local13];
				if (Class4_Sub1_Sub17.aStringArray26[local13] != null) {
					stringStack[stringStackPtr++] = Class4_Sub1_Sub17.aStringArray26[local13];
					return;
				}
				stringStack[stringStackPtr++] = "";
				return;
			}
			stringStack[stringStackPtr++] = "";
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 3623) {
			local3888 = stringStack[--stringStackPtr];
			if (local3888.startsWith("<img=0>") || local3888.startsWith("<img=1>")) {
				local3888 = local3888.substring(7);
			}
			intStack[intStackPtr++] = ParticleList.method3549(local3888) ? 1 : 0;
			return;
		}
		if (opcode == 3624) {
			local13 = intStack[--intStackPtr];
			if (GameShell.aClass15Array2 != null && local13 < Class95_Sub2.anInt6410 && GameShell.aClass15Array2[local13].aString7.equalsIgnoreCase(SceneEntities.localPlayer().aString44)) {
				intStack[intStackPtr++] = 1;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3625) {
			if (Static395.aString63 != null) {
				stringStack[stringStackPtr++] = Static395.aString63;
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 3626) {
			local13 = intStack[--intStackPtr];
			if (Class4_Sub1_Sub6_Sub2.aString39 != null && local13 < Class95_Sub2.anInt6410) {
				stringStack[stringStackPtr++] = GameShell.aClass15Array2[local13].aString5;
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 3627) {
			local13 = intStack[--intStackPtr];
			if (Model.anInt6277 == 2 && local13 >= 0 && local13 < Class4_Sub10.anInt2346) {
				intStack[intStackPtr++] = Class4_Sub43.aBooleanArray23[local13] ? 1 : 0;
				return;
			}
			intStack[intStackPtr++] = 0;
			return;
		}
		if (opcode == 3628) {
			local3888 = stringStack[--stringStackPtr];
			if (local3888.startsWith("<img=0>") || local3888.startsWith("<img=1>")) {
				local3888 = local3888.substring(7);
			}
			intStack[intStackPtr++] = Class16_Sub2_Sub1.method573(local3888);
			return;
		}
		if (opcode == 3629) {
			intStack[intStackPtr++] = ModelNormalsGL.anInt4373;
			return;
		}
		if (opcode == 3630) {
			local3888 = stringStack[--stringStackPtr];
			LocType.method4595(true, local3888);
			return;
		}
		if (opcode == 3631) {
			local13 = intStack[--intStackPtr];
			intStack[intStackPtr++] = EffectManagerGL.aBooleanArray20[local13] ? 1 : 0;
			return;
		}
		if (opcode == 3632) {
			local13 = intStack[--intStackPtr];
			if (Class4_Sub1_Sub6_Sub2.aString39 != null && local13 < Class95_Sub2.anInt6410) {
				stringStack[stringStackPtr++] = GameShell.aClass15Array2[local13].aString7;
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		if (opcode == 3633) {
			local13 = intStack[--intStackPtr];
			if (Model.anInt6277 != 0 && local13 < Component.anInt6823) {
				stringStack[stringStackPtr++] = Static102.aStringArray7[local13];
				return;
			}
			stringStack[stringStackPtr++] = "";
			return;
		}
		throw new IllegalStateException();
	}
}
