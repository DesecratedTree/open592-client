package com.jagex.game.runetek5.client.bootstrap;

import com.jagex.game.runetek5.client.input.CanvasInput;
import com.jagex.game.runetek5.client.features.DebugOverlay;
import com.jagex.game.runetek5.client.menu.MenuState;
import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.FixedFunctionSpecularPass;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpPerlinNoise;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTexture;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationType;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub2;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub7;
import com.jagex.game.runetek5.deob.Class50_Sub1;
import com.jagex.game.runetek5.scene.render.Class70_Sub2;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.deob.Static166;
import com.jagex.game.runetek5.deob.Static78;
import com.jagex.game.runetek5.graphics.texture.TextureCombinerOp;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.entity.EntityNode;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.graphics.shader.Texture3DShaderGL;
import com.jagex.game.runetek5.graphics.texture.RectangularTextureGL;
import com.jagex.game.runetek5.js5.Js5WorkerThread;
import com.jagex.game.runetek5.js5.request.Js5WorkerRequestMessage;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.sign.SignLink;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlVboArrayBuffer;
import com.jagex.game.runetek5.toolkit.opengl.effect.BreakingWaterEffect;
import java.awt.Frame;

/** Initializes game services after the shell has created the canvas. */
public final class ClientBootstrap {

	private ClientBootstrap() {
	}

	public static void initialize(GameShell shell) {
		Frame probe = new Frame("Jagex");
		probe.pack();
		probe.dispose();
		TextureCombinerOp.method3938();
		Class70_Sub2.aClass254_3 = new LocalRequester(Class126.aClass66_4);
		MECType.aClass255_2 = new Js5WorkerThread();
		if (Class222.aClass219_6 != GlToolkit.aClass219_2) {
			ParticleBinaryTree.aByteArrayArray28 = new byte[50][];
		}
		TextureOpBrightness.aClass50_Sub1_1 = new Class50_Sub1(Class126.aClass66_4);
		ConnectionSettings.configure(shell);
		initializePalettes();
		Skybox.anInt6723 = Class189.anInt5435;
		CanvasInput.start();
		Class4_Sub6_Sub7.anInt1932 = SignLink.anInt1987;
		CacheBootstrap.open();
		if (Class222.aClass219_6 != GlToolkit.aClass219_2) {
			DebugOverlay.setFpsVisible(true);
		}
		TextureOpPerlinNoise.aString30 = (TextureOpTexture.aClass121_1 == DynamicWall.aClass121_3 ? SpotAnimationType.aClass83_104 : Class95_Sub3_Sub1.aClass83_129).method2267(NativeBillboardFace.anInt3423);
	}

	private static void initializePalettes() {
		GlVboArrayBuffer.aShortArray151 = OggOtherStream.aShortArray196 = Static78.aShortArray46 = Static166.aShortArray97 = new short[256];
		if (FixedFunctionSpecularPass.WRITE_PING == DynamicWall.aClass121_3) {
			Class4_Sub1_Sub2.aShortArrayArray1 = Static78.aShortArrayArray4;
			Class177.aShortArray179 = EntityNode.aShortArray251;
			Texture3DShaderGL.anInt1369 = 16777215;
			FixedFunctionSpecularPass.anInt5521 = 0;
			MenuState.setShiftClickEnabled(true);
			Country.aShortArray252 = BreakingWaterEffect.aShortArray43;
			KeyRecordEntry.aShortArrayArray2 = Js5WorkerRequestMessage.aShortArrayArray8;
		} else {
			KeyRecordEntry.aShortArrayArray2 = BreakingWaterEffect.aShortArrayArray3;
			Class4_Sub1_Sub2.aShortArrayArray1 = RectangularTextureGL.aShortArrayArray6;
			Country.aShortArray252 = GlGround.aShortArray175;
			Class177.aShortArray179 = ItemType.aShortArray210;
		}
	}
}
