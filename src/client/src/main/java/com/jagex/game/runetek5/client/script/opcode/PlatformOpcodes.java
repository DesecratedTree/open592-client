package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.client.window.Static458;
import com.jagex.game.runetek5.ModeWhere;
import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.PointLight;
import com.jagex.game.runetek5.cache.node.lru.OpenGlRenderBuffer;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.config.flo.FloTypeList;
import com.jagex.game.runetek5.config.loctype.LocTypeList;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub15;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpDiagonalWaves;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTile;
import com.jagex.game.runetek5.config.midi.SoundBankCache;
import com.jagex.game.runetek5.config.quickchat.QuickChatCategoryType;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageType;
import com.jagex.game.runetek5.config.sequence.PathingEntitySequence;
import com.jagex.game.runetek5.config.sequence.frameset.AnimBase;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class30;
import com.jagex.game.runetek5.deob.Class4_Sub29;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.QuickChatValueType;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.entity.EntityNodeList;
import com.jagex.game.runetek5.graphics.FramebufferCompositor;
import com.jagex.game.runetek5.graphics.JavaBillboardAttributes;
import com.jagex.game.runetek5.graphics.model.billboard.Class85;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.graphics.texture.Class27_Sub2;
import com.jagex.game.runetek5.graphics.texture.Class6;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.scene.render.Class70_Sub1;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub1;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.sign.SignLink;
import com.jagex.game.runetek5.sound.jagtheora.MidiPcmStream;
import com.jagex.game.runetek5.toolkit.opengl.buffer.AbstractArbBufferGL;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlVboArrayBuffer;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlVboElementsArrayBuffer;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class9_Sub3;
import com.jagex.game.runetek5.toolkit.opengl.effect.StillWaterEffect;

import static com.jagex.game.runetek5.client.script.opcode.ScriptState.*;

final class PlatformOpcodes {
	private PlatformOpcodes() {
	}

	static void execute(int opcode) {
		int local157;
		boolean local1313;
		int local89;
		String local75;
		int local192;
		int local95;
		String local81;
		int local2691;
		String local3345;
		if (opcode == 5400) {
			stringStackPtr -= 2;
			local75 = stringStack[stringStackPtr];
			local81 = stringStack[stringStackPtr + 1];
			local89 = intStack[--intStackPtr];
			PingWorker.method5476(AbstractArbBufferGL.aClass215_87);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(JavaBillboardAttributes.method3856(local75) + JavaBillboardAttributes.method3856(local81) + 1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(local75);
			ParticleNode.aClass4_Sub12_Sub1_5.method2518(local81);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(local89);
			return;
		}
		if (opcode == 5401) {
			intStackPtr -= 2;
			GlVboArrayBuffer.aShortArray151[intStack[intStackPtr]] = (short) AnimBase.method3825(intStack[intStackPtr + 1]);
			Terrain.aClass206_3.method4710();
			Terrain.aClass206_3.method4701();
			Class196.aClass240_1.method5223();
			ModeWhere.method4940();
			return;
		}
		if (opcode == 5405) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			if (local157 >= 0 && local157 < 2) {
				Class27_Sub2.anIntArrayArrayArray3[local157] = new int[local192 << 1][4];
			}
			return;
		}
		if (opcode == 5406) {
			intStackPtr -= 7;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1] << 1;
			local89 = intStack[intStackPtr + 2];
			local95 = intStack[intStackPtr + 3];
			local2691 = intStack[intStackPtr + 4];
			int local3105 = intStack[intStackPtr + 5];
			int local3111 = intStack[intStackPtr + 6];
			if (local157 >= 0 && local157 < 2 && Class27_Sub2.anIntArrayArrayArray3[local157] != null && local192 >= 0 && local192 < Class27_Sub2.anIntArrayArrayArray3[local157].length) {
				Class27_Sub2.anIntArrayArrayArray3[local157][local192] = new int[] { (local89 >> 14 & 0x3FFF) << 7, local95, (local89 & 0x3FFF) << 7, local3111 };
				Class27_Sub2.anIntArrayArrayArray3[local157][local192 + 1] = new int[] { (local2691 >> 14 & 0x3FFF) << 7, local3105, (local2691 & 0x3FFF) << 7 };
			}
			return;
		}
		if (opcode == 5407) {
			local157 = Class27_Sub2.anIntArrayArrayArray3[intStack[--intStackPtr]].length >> 1;
			intStack[intStackPtr++] = local157;
			return;
		}
		if (opcode == 5411) {
			if (BillowNoiseGenerator.aFrame3 != null) {
				Class120.method4107(TextureOpBrightness.aClass50_Sub1_1.anInt3447, -1, -1, false);
			}
			if (ModelNormalsGL.aFrame1 != null) {
				Class190.method4216();
				System.exit(0);
				return;
			}
			local75 = Class16_Sub2.aString45 == null ? Class16_Sub1_Sub1.method298() : Class16_Sub2.aString45;
			PathingEntitySequence.method3929(Class126.aClass66_4, local75, Packet.anInt2973 == 1, false);
			return;
		}
		if (opcode == 5419) {
			local75 = "";
			if (TextureOpDiagonalWaves.aClass199_7 != null) {
				if (TextureOpDiagonalWaves.aClass199_7.anObject29 == null) {
					local75 = Class164.method3913(TextureOpDiagonalWaves.aClass199_7.anInt5758);
				} else {
					local75 = (String) TextureOpDiagonalWaves.aClass199_7.anObject29;
				}
			}
			stringStack[stringStackPtr++] = local75;
			return;
		}
		if (opcode == 5420) {
			intStack[intStackPtr++] = SignLink.anInt1987 == 3 ? 1 : 0;
			return;
		}
		if (opcode == 5421) {
			if (BillowNoiseGenerator.aFrame3 != null) {
				Class120.method4107(TextureOpBrightness.aClass50_Sub1_1.anInt3447, -1, -1, false);
			}
			local75 = stringStack[--stringStackPtr];
			local1313 = intStack[--intStackPtr] == 1;
			local3345 = Class16_Sub1_Sub1.method298() + local75;
			PathingEntitySequence.method3929(Class126.aClass66_4, local3345, Packet.anInt2973 == 1, local1313);
			return;
		}
		if (opcode == 5422) {
			stringStackPtr -= 2;
			local75 = stringStack[stringStackPtr];
			local81 = stringStack[stringStackPtr + 1];
			local89 = intStack[--intStackPtr];
			if (local75.length() > 0) {
				if (LocTypeList.aStringArray40 == null) {
					LocTypeList.aStringArray40 = new String[Class9_Sub3.anIntArray116[DynamicWall.aClass121_3.anInt3570]];
				}
				LocTypeList.aStringArray40[local89] = local75;
			}
			if (local81.length() > 0) {
				if (FramebufferCompositor.aStringArray39 == null) {
					FramebufferCompositor.aStringArray39 = new String[Class9_Sub3.anIntArray116[DynamicWall.aClass121_3.anInt3570]];
				}
				FramebufferCompositor.aStringArray39[local89] = local81;
			}
			return;
		}
		if (opcode == 5423) {
			System.out.println(stringStack[--stringStackPtr]);
			return;
		}
		if (opcode == 5424) {
			intStackPtr -= 11;
			LocalRequester.anInt7011 = intStack[intStackPtr];
			TextureOpTile.anInt6373 = intStack[intStackPtr + 1];
			QuickChatValueType.anInt3062 = intStack[intStackPtr + 2];
			EntityNodeList.anInt2738 = intStack[intStackPtr + 3];
			FloTypeList.anInt3850 = intStack[intStackPtr + 4];
			StillWaterEffect.anInt6931 = intStack[intStackPtr + 5];
			QuickChatCategoryType.anInt5073 = intStack[intStackPtr + 6];
			Class4_Sub6_Sub15.anInt3601 = intStack[intStackPtr + 7];
			Terrain.anInt7297 = intStack[intStackPtr + 8];
			Class3_Sub3.anInt2387 = intStack[intStackPtr + 9];
			SoundBankCache.anInt5199 = intStack[intStackPtr + 10];
			GlGround.aClass76_60.method2125(FloTypeList.anInt3850);
			GlGround.aClass76_60.method2125(StillWaterEffect.anInt6931);
			GlGround.aClass76_60.method2125(QuickChatCategoryType.anInt5073);
			GlGround.aClass76_60.method2125(Class4_Sub6_Sub15.anInt3601);
			GlGround.aClass76_60.method2125(Terrain.anInt7297);
			Class4_Sub6_Sub24.aClass57_19 = null;
			Class85.aClass57_12 = null;
			Class93.aClass57_15 = null;
			Class177.aClass57_20 = null;
			PointLight.aClass57_17 = null;
			QuickchatMessageType.aClass57_4 = null;
			MidiPcmStream.aClass57_9 = null;
			ModeWhere.aClass57_21 = null;
			Class177.aBoolean481 = true;
			return;
		}
		if (opcode == 5425) {
			Class4_Sub29.method3601();
			Class177.aBoolean481 = false;
			return;
		}
		if (opcode == 5426) {
			intStackPtr -= 2;
			Class30.anInt770 = intStack[intStackPtr];
			Class6.anInt5453 = intStack[intStackPtr + 1];
			return;
		}
		if (opcode == 5427) {
			intStackPtr -= 2;
			Class70_Sub1.anInt2066 = intStack[intStackPtr + 1];
			return;
		}
		if (opcode == 5428) {
			intStackPtr -= 2;
			local157 = intStack[intStackPtr];
			local192 = intStack[intStackPtr + 1];
			intStack[intStackPtr++] = OpenGlRenderBuffer.method2771(local157, local192) ? 1 : 0;
			return;
		}
		if (opcode == 5429) {
			GlVboElementsArrayBuffer.method5186(stringStack[--stringStackPtr], false);
			return;
		}
		if (opcode == 5430) {
			try {
				Static458.method2593(Class126.aClass66_4.anApplet1, "accountcreated");
				return;
			} catch (Throwable local3639) {
				return;
			}
		}
		throw new IllegalStateException();
	}

	static void capabilities(int opcode) {
		if (opcode == 6405) {
			intStack[intStackPtr++] = GlVboElementsArrayBuffer.method5187() ? 1 : 0;
			return;
		}
		if (opcode == 6406) {
			intStack[intStackPtr++] = EffectiveVertex.method4105() ? 1 : 0;
			return;
		}
		throw new IllegalStateException();
	}
}
