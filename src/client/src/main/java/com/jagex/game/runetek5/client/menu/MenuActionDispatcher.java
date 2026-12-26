package com.jagex.game.runetek5.client.menu;

import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.client.scene.SceneAccess;
import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.client.input.keyboard.KeyState;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.ChatFilter;
import com.jagex.game.runetek5.EnvironmentSampler;
import com.jagex.game.runetek5.LocType;
import com.jagex.game.runetek5.StackFrame;
import com.jagex.game.runetek5.cache.node.lru.GlShadow;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.cache.node.lru.ProjectileAnimationNode;
import com.jagex.game.runetek5.client.PingWorker;
import com.jagex.game.runetek5.client.runelite.MenuEventHook;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteTypeList;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub33;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpColorGradient;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpDiagonalWaves;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpSprite;
import com.jagex.game.runetek5.config.midi.SoundBankCache;
import com.jagex.game.runetek5.config.npc.NPCType;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.sequence.frameset.AnimBase;
import com.jagex.game.runetek5.core.io.DummyInputStream;
import com.jagex.game.runetek5.deob.Class135;
import com.jagex.game.runetek5.deob.Class180;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class215;
import com.jagex.game.runetek5.deob.Class230;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub17;
import com.jagex.game.runetek5.deob.Class4_Sub21_Sub2;
import com.jagex.game.runetek5.deob.Class56;
import com.jagex.game.runetek5.deob.Class75;
import com.jagex.game.runetek5.deob.DequeIterator;
import com.jagex.game.runetek5.deob.Static14;
import com.jagex.game.runetek5.deob.Static166;
import com.jagex.game.runetek5.deob.Static173;
import com.jagex.game.runetek5.deob.Static331;
import com.jagex.game.runetek5.deob.Static368;
import com.jagex.game.runetek5.deob.client;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.graphics.Toolkit;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.loginscreen.Class78_Sub1;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.graphics.shadow.ShadowTileGL;
import com.jagex.game.runetek5.graphics.software.JavaFallbackSurface;
import com.jagex.game.runetek5.graphics.texture.Class27_Sub4;
import com.jagex.game.runetek5.graphics.texture.Class4_Sub10;
import com.jagex.game.runetek5.graphics.texture.Class6;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.js5.request.RequestManager;
import com.jagex.game.runetek5.scene.Class243;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.scene.tile.Class16_Sub5;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatchInfo;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import com.jagex.game.runetek5.sound.player.PcmPlayer;
import com.jagex.game.runetek5.toolkit.opengl.buffer.AbstractArbBufferGL;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.toolkit.opengl.effect.StillWaterEffect;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;
import org.openrs2.deob.annotation.OriginalMember;

/** Dispatches a selected menu entry after plugins have had a chance to consume it. */
public final class MenuActionDispatcher {
	private MenuActionDispatcher() {
	}

	@OriginalMember(owner = "client!ml", name = "D", descriptor = "Lclient!sl;")
	private static final Class215 aClass215_51 = new Class215(26, 7);

	public static void execute(int mouseX, int mouseY, OggOtherStream entry) {
		if (entry == null || entry == MenuState.entries().aClass4_207) {
			return;
		}
		int param0 = entry.anInt5696;
		int param1 = entry.anInt5697;
		int action = entry.anInt5699;
		int identifier = (int) entry.aLong192;
		if (action >= 2000) {
			action -= 2000;
		}
		long key = entry.aLong192;
		if (MenuEventHook.postOptionClicked(entry.anInt5699, entry.aString55, entry.aString56, identifier, param0, param1)) {
			return;
		}
		if (action == 1004 || action == 1012 || action == 1008 || action == 1001 || action == 1006) {
			Class4_Sub6_Sub33.method5043(action, param0, identifier);
		}
		if (action == 45) {
			Static14.anInt191 = mouseX;
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpColorGradient.anInt1764 = 2;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			PingWorker.method5476(Class186.aClass215_68);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(param0 + SceneAccess.baseX());
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(SceneAccess.baseY() + param1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(Integer.MAX_VALUE & (int) (key >>> 32));
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
			MapSpriteTypeList.method5589(key, param0, param1);
		}
		PlayerEntity player;
		if (action == 10) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				TextureOpColorGradient.anInt1764 = 2;
				ShadowTileGL.anInt3911 = mouseY;
				Static14.anInt191 = mouseX;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(TextureOpDiagonalWaves.aClass215_43);
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(identifier);
				ParticleNode.aClass4_Sub12_Sub1_5.method2495(KeyState.isHeld(82) ? 1 : 0);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		NPCEntity npc;
		if (action == 15) {
			npc = SceneEntities.npc(identifier);
			if (npc != null) {
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				TextureOpColorGradient.anInt1764 = 2;
				ShadowTileGL.anInt3911 = mouseY;
				Static14.anInt191 = mouseX;
				PingWorker.method5476(Class78_Sub1.aClass215_40);
				ParticleNode.aClass4_Sub12_Sub1_5.method2521(KeyState.isHeld(82) ? 1 : 0);
				ParticleNode.aClass4_Sub12_Sub1_5.method2524(identifier);
				Static166.method2734(0, npc.movementBaseY[0], npc.movementBaseX[0], npc.getSize(), true, npc.getSize(), 0, -2);
			}
		}
		if (action == 46) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				TextureOpColorGradient.anInt1764 = 2;
				ShadowTileGL.anInt3911 = mouseY;
				Static14.anInt191 = mouseX;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(JavaFallbackSurface.aClass215_80);
				ParticleNode.aClass4_Sub12_Sub1_5.method2513(Class243.anInt6726);
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(identifier);
				ParticleNode.aClass4_Sub12_Sub1_5.method2524(ChatFilter.anInt3179);
				ParticleNode.aClass4_Sub12_Sub1_5.method2524(StackFrame.anInt350);
				ParticleNode.aClass4_Sub12_Sub1_5.method2495(KeyState.isHeld(82) ? 1 : 0);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		if (action == 6) {
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpColorGradient.anInt1764 = 2;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			Static14.anInt191 = mouseX;
			PingWorker.method5476(OggOtherStream.aClass215_77);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2513(Class243.anInt6726);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(SceneAccess.baseY() + param1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(identifier);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(ChatFilter.anInt3179);
			ParticleNode.aClass4_Sub12_Sub1_5.method2494(param0 + SceneAccess.baseX());
			ParticleNode.aClass4_Sub12_Sub1_5.method2494(StackFrame.anInt350);
			ProjectileAnimationNode.method1664(param0, param1);
		}
		if (action == 59) {
			if (GlToolkit.activeChildCount > 0 && KeyState.isHeld(82) && KeyState.isHeld(81)) {
				Class4_Sub21_Sub2.method3168(SceneEntities.localPlayer().aByte82, SceneAccess.baseY() + param1, param0 + SceneAccess.baseX());
			} else {
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpColorGradient.anInt1764 = 1;
				Static14.anInt191 = mouseX;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(Static173.aClass215_38);
				ParticleNode.aClass4_Sub12_Sub1_5.method2505(param0 + SceneAccess.baseX());
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(param1 + SceneAccess.baseY());
			}
		}
		if (action == 58) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				ShadowTileGL.anInt3911 = mouseY;
				Static14.anInt191 = mouseX;
				TextureOpColorGradient.anInt1764 = 2;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(Class3_Sub3.aClass215_28);
				ParticleNode.aClass4_Sub12_Sub1_5.method2505(identifier);
				ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		if (action == 8) {
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			TextureOpColorGradient.anInt1764 = 2;
			Static14.anInt191 = mouseX;
			ShadowTileGL.anInt3911 = mouseY;
			PingWorker.method5476(JavaFallbackSurface.aClass215_80);
			ParticleNode.aClass4_Sub12_Sub1_5.method2513(Class243.anInt6726);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(SceneEntities.localPlayer().anInt6037);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(ChatFilter.anInt3179);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(StackFrame.anInt350);
			ParticleNode.aClass4_Sub12_Sub1_5.method2495(KeyState.isHeld(82) ? 1 : 0);
		}
		if (action == 21) {
			npc = SceneEntities.npc(identifier);
			if (npc != null) {
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpColorGradient.anInt1764 = 2;
				Static14.anInt191 = mouseX;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(AnimBase.aClass215_61);
				ParticleNode.aClass4_Sub12_Sub1_5.method2495(KeyState.isHeld(82) ? 1 : 0);
				ParticleNode.aClass4_Sub12_Sub1_5.method2494(identifier);
				Static166.method2734(0, npc.movementBaseY[0], npc.movementBaseX[0], npc.getSize(), true, npc.getSize(), 0, -2);
			}
		}
		if (action == 23) {
			TextureOpColorGradient.anInt1764 = 2;
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			Static14.anInt191 = mouseX;
			PingWorker.method5476(Toolkit.aClass215_73);
			ParticleNode.aClass4_Sub12_Sub1_5.method2494(SceneAccess.baseX() + param0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(SceneAccess.baseY() + param1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(Integer.MAX_VALUE & (int) (key >>> 32));
			MapSpriteTypeList.method5589(key, param0, param1);
		}
		if (action == 25) {
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			ShadowTileGL.anInt3911 = mouseY;
			Static14.anInt191 = mouseX;
			TextureOpColorGradient.anInt1764 = 2;
			PingWorker.method5476(Static331.aClass215_78);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(param1 + SceneAccess.baseY());
			ParticleNode.aClass4_Sub12_Sub1_5.method2505((int) (key >>> 32) & Integer.MAX_VALUE);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(SceneAccess.baseX() + param0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2533(KeyState.isHeld(82) ? 1 : 0);
			MapSpriteTypeList.method5589(key, param0, param1);
		}
		if (action == 49) {
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			TextureOpColorGradient.anInt1764 = 2;
			Static14.anInt191 = mouseX;
			PingWorker.method5476(Toolkit.aClass215_72);
			ParticleNode.aClass4_Sub12_Sub1_5.method2521(KeyState.isHeld(82) ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(SceneAccess.baseY() + param1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2494(identifier);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(SceneAccess.baseX() + param0);
			ProjectileAnimationNode.method1664(param0, param1);
		}
		if (action == 1007) {
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			Static14.anInt191 = mouseX;
			TextureOpColorGradient.anInt1764 = 2;
			PingWorker.method5476(GLBillowTextureData.aClass215_75);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2494(param1 + SceneAccess.baseY());
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(Integer.MAX_VALUE & (int) (key >>> 32));
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(param0 + SceneAccess.baseX());
			MapSpriteTypeList.method5589(key, param0, param1);
		}
		if (action == 16) {
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			Static14.anInt191 = mouseX;
			TextureOpColorGradient.anInt1764 = 2;
			PingWorker.method5476(Class64_Sub1.aClass215_21);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(identifier);
			ParticleNode.aClass4_Sub12_Sub1_5.method2533(KeyState.isHeld(82) ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(SceneAccess.baseX() + param0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(param1 + SceneAccess.baseY());
			ProjectileAnimationNode.method1664(param0, param1);
		}
		if (action == 60 && Class180.aClass247_16 == null) {
			DequeIterator.method1617(param1, param0);
			Class180.aClass247_16 = ComponentAccess.lookup(param1, param0);
			Class4_Sub12_Sub1.method1142(Class180.aClass247_16);
		}
		com.jagex.game.runetek5.config.rsinterface.Component component;
		if (action == 9) {
			component = ComponentAccess.lookup(param1, param0);
			if (component != null) {
				Class16_Sub5.method5139();
				GlRectangleTexture local902 = client.method900(component);
				SoundBankCache.method3975(local902.anInt5110, local902.method3911(), component);
				Class230.aString62 = Class196.method4431(component);
				if (Class230.aString62 == null) {
					Class230.aString62 = "Null";
				}
				Class4_Sub10.aString28 = component.aString66 + "<col=ffffff>";
			}
			return;
		}
		if (action == 12) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpColorGradient.anInt1764 = 2;
				Static14.anInt191 = mouseX;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(GlShadow.aClass215_34);
				ParticleNode.aClass4_Sub12_Sub1_5.method2521(KeyState.isHeld(82) ? 1 : 0);
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(identifier);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		if (action == 57) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpColorGradient.anInt1764 = 2;
				Static14.anInt191 = mouseX;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(MonoStereoData.aClass215_32);
				ParticleNode.aClass4_Sub12_Sub1_5.method2521(KeyState.isHeld(82) ? 1 : 0);
				ParticleNode.aClass4_Sub12_Sub1_5.method2505(identifier);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		if (action == 30) {
			TextureOpColorGradient.anInt1764 = 2;
			ShadowTileGL.anInt3911 = mouseY;
			Static14.anInt191 = mouseX;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			PingWorker.method5476(DummyInputStream.aClass215_53);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(param0 + SceneAccess.baseX());
			ParticleNode.aClass4_Sub12_Sub1_5.method2513(Class243.anInt6726);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(StackFrame.anInt350);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(ChatFilter.anInt3179);
			ParticleNode.aClass4_Sub12_Sub1_5.method2533(KeyState.isHeld(82) ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(SceneAccess.baseY() + param1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(Integer.MAX_VALUE & (int) (key >>> 32));
			MapSpriteTypeList.method5589(key, param0, param1);
		}
		if (action == 19) {
			Static14.anInt191 = mouseX;
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpColorGradient.anInt1764 = 1;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			PingWorker.method5476(PcmPlayer.aClass215_29);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(param0 + SceneAccess.baseX());
			ParticleNode.aClass4_Sub12_Sub1_5.method2513(Class243.anInt6726);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(ChatFilter.anInt3179);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(StackFrame.anInt350);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(SceneAccess.baseY() + param1);
			Static166.method2734(0, param1, param0, 1, true, 1, 0, -4);
		}
		if (action == 47) {
			component = ComponentAccess.lookup(param1, param0);
			if (component != null) {
				Class6.method4182(component);
			}
		}
		if (action == 50) {
			npc = SceneEntities.npc(identifier);
			if (npc != null) {
				Static14.anInt191 = mouseX;
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				TextureOpColorGradient.anInt1764 = 2;
				PingWorker.method5476(RequestManager.aClass215_60);
				ParticleNode.aClass4_Sub12_Sub1_5.method2495(KeyState.isHeld(82) ? 1 : 0);
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(identifier);
				Static166.method2734(0, npc.movementBaseY[0], npc.movementBaseX[0], npc.getSize(), true, npc.getSize(), 0, -2);
			}
		}
		if (action == 5) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				TextureOpColorGradient.anInt1764 = 2;
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				Static14.anInt191 = mouseX;
				PingWorker.method5476(Class56.aClass215_18);
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(identifier);
				ParticleNode.aClass4_Sub12_Sub1_5.method2521(KeyState.isHeld(82) ? 1 : 0);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		if (action == 22) {
			npc = SceneEntities.npc(identifier);
			if (npc != null) {
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				Static14.anInt191 = mouseX;
				TextureOpColorGradient.anInt1764 = 2;
				ShadowTileGL.anInt3911 = mouseY;
				PingWorker.method5476(Class4_Sub6_Sub24.aClass215_58);
				ParticleNode.aClass4_Sub12_Sub1_5.method2505(identifier);
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(ChatFilter.anInt3179);
				ParticleNode.aClass4_Sub12_Sub1_5.method2531(Class243.anInt6726);
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(StackFrame.anInt350);
				ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
				Static166.method2734(0, npc.movementBaseY[0], npc.movementBaseX[0], npc.getSize(), true, npc.getSize(), 0, -2);
			}
		}
		if (action == 48 || action == 1002) {
			Component.method5309(identifier, entry.aString56, param1, param0);
		}
		if (action == 2) {
			Static14.anInt191 = mouseX;
			TextureOpColorGradient.anInt1764 = 2;
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			PingWorker.method5476(aClass215_51);
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(identifier);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(param0 + SceneAccess.baseX());
			ParticleNode.aClass4_Sub12_Sub1_5.method2505(param1 + SceneAccess.baseY());
			ParticleNode.aClass4_Sub12_Sub1_5.method2495(KeyState.isHeld(82) ? 1 : 0);
			ProjectileAnimationNode.method1664(param0, param1);
		}
		if (action == 18) {
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpColorGradient.anInt1764 = 2;
			Static14.anInt191 = mouseX;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			PingWorker.method5476(TextureOpIrregularBricks.aClass215_22);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(param0 + SceneAccess.baseX());
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524((int) (key >>> 32) & Integer.MAX_VALUE);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(param1 + SceneAccess.baseY());
			MapSpriteTypeList.method5589(key, param0, param1);
		}
		if (action == 3) {
			npc = SceneEntities.npc(identifier);
			if (npc != null) {
				Static14.anInt191 = mouseX;
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpColorGradient.anInt1764 = 2;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(MusicPatchInfo.aClass215_93);
				ParticleNode.aClass4_Sub12_Sub1_5.method2496(identifier);
				ParticleNode.aClass4_Sub12_Sub1_5.method2521(KeyState.isHeld(82) ? 1 : 0);
				Static166.method2734(0, npc.movementBaseY[0], npc.movementBaseX[0], npc.getSize(), true, npc.getSize(), 0, -2);
			}
		}
		if (action == 17) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				Static14.anInt191 = mouseX;
				TextureOpColorGradient.anInt1764 = 2;
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				PingWorker.method5476(GlFramebuffer.aClass215_52);
				ParticleNode.aClass4_Sub12_Sub1_5.method2495(KeyState.isHeld(82) ? 1 : 0);
				ParticleNode.aClass4_Sub12_Sub1_5.method2524(identifier);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		if (action == 1003) {
			Static14.anInt191 = mouseX;
			TextureOpColorGradient.anInt1764 = 2;
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			npc = SceneEntities.npc(identifier);
			if (npc != null) {
				NPCType local1653 = npc.npcType;
				if (local1653.anIntArray544 != null) {
					local1653 = local1653.method5574(Class4_Sub6_Sub24.aClass114_1);
				}
				if (local1653 != null) {
					PingWorker.method5476(TextureOpBrightness.aClass215_74);
					ParticleNode.aClass4_Sub12_Sub1_5.method2524(local1653.id);
				}
			}
		}
		if (action == 13) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				Static14.anInt191 = mouseX;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				TextureOpColorGradient.anInt1764 = 2;
				ShadowTileGL.anInt3911 = mouseY;
				PingWorker.method5476(Class27_Sub4.aClass215_63);
				ParticleNode.aClass4_Sub12_Sub1_5.method2505(identifier);
				ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		if (action == 44) {
			if (GlToolkit.activeChildCount > 0 && KeyState.isHeld(82) && KeyState.isHeld(81)) {
				Class4_Sub21_Sub2.method3168(SceneEntities.localPlayer().aByte82, param1 + SceneAccess.baseY(), param0 + SceneAccess.baseX());
			} else {
				StillWaterEffect.method5383(param0, identifier, param1);
				if (identifier == 1) {
					ParticleNode.aClass4_Sub12_Sub1_5.method2551(-1);
					ParticleNode.aClass4_Sub12_Sub1_5.method2551(-1);
					ParticleNode.aClass4_Sub12_Sub1_5.method2524((int) Static368.aFloat192);
					ParticleNode.aClass4_Sub12_Sub1_5.method2551(57);
					ParticleNode.aClass4_Sub12_Sub1_5.method2551(PlayerVarDomain.anInt3399);
					ParticleNode.aClass4_Sub12_Sub1_5.method2551(Class4_Sub17.anInt2374);
					ParticleNode.aClass4_Sub12_Sub1_5.method2551(89);
					ParticleNode.aClass4_Sub12_Sub1_5.method2524(SceneEntities.localPlayer().anInt6893);
					ParticleNode.aClass4_Sub12_Sub1_5.method2524(SceneEntities.localPlayer().anInt6892);
					ParticleNode.aClass4_Sub12_Sub1_5.method2551(63);
				} else {
					TextureOpColorGradient.anInt1764 = 1;
					TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
					ShadowTileGL.anInt3911 = mouseY;
					Static14.anInt191 = mouseX;
				}
				Static166.method2734(0, param1, param0, 1, true, 1, 0, -4);
			}
		}
		if (action == 51) {
			TextureOpColorGradient.anInt1764 = 2;
			Static14.anInt191 = mouseX;
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			PingWorker.method5476(Class75.aClass215_31);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(identifier);
			ParticleNode.aClass4_Sub12_Sub1_5.method2521(KeyState.isHeld(82) ? 1 : 0);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(param0 + SceneAccess.baseX());
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(param1 + SceneAccess.baseY());
			ProjectileAnimationNode.method1664(param0, param1);
		}
		if (action == 1010) {
			TextureOpColorGradient.anInt1764 = 2;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			Static14.anInt191 = mouseX;
			ShadowTileGL.anInt3911 = mouseY;
			PingWorker.method5476(Class4_Sub17.aClass215_27);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(identifier);
		}
		if (action == 1009) {
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			ShadowTileGL.anInt3911 = mouseY;
			TextureOpColorGradient.anInt1764 = 2;
			Static14.anInt191 = mouseX;
			PingWorker.method5476(Class135.aClass215_45);
			ParticleNode.aClass4_Sub12_Sub1_5.method2524(identifier);
		}
		if (action == 4) {
			TextureOpColorGradient.anInt1764 = 2;
			TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
			Static14.anInt191 = mouseX;
			ShadowTileGL.anInt3911 = mouseY;
			PingWorker.method5476(LocType.aClass215_79);
			ParticleNode.aClass4_Sub12_Sub1_5.method2494(param0 + SceneAccess.baseX());
			ParticleNode.aClass4_Sub12_Sub1_5.method2494(SceneAccess.baseY() + param1);
			ParticleNode.aClass4_Sub12_Sub1_5.method2496(identifier);
			ParticleNode.aClass4_Sub12_Sub1_5.method2551(KeyState.isHeld(82) ? 1 : 0);
			ProjectileAnimationNode.method1664(param0, param1);
		}
		if (action == 20) {
			player = SceneEntities.player(identifier);
			if (player != null) {
				TextureOpColorGradient.anInt1764 = 2;
				Static14.anInt191 = mouseX;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				ShadowTileGL.anInt3911 = mouseY;
				PingWorker.method5476(SpotAnimation.aClass215_12);
				ParticleNode.aClass4_Sub12_Sub1_5.method2495(KeyState.isHeld(82) ? 1 : 0);
				ParticleNode.aClass4_Sub12_Sub1_5.method2494(identifier);
				Static166.method2734(0, player.movementBaseY[0], player.movementBaseX[0], player.getSize(), true, player.getSize(), 0, -2);
			}
		}
		if (action == 11) {
			npc = SceneEntities.npc(identifier);
			if (npc != null) {
				ShadowTileGL.anInt3911 = mouseY;
				TextureOpDiagonalWaves.LOGIN_PACKET_CURSOR_POS = 0;
				Static14.anInt191 = mouseX;
				TextureOpColorGradient.anInt1764 = 2;
				PingWorker.method5476(ItemType.aClass215_83);
				ParticleNode.aClass4_Sub12_Sub1_5.method2521(KeyState.isHeld(82) ? 1 : 0);
				ParticleNode.aClass4_Sub12_Sub1_5.method2524(identifier);
				Static166.method2734(0, npc.movementBaseY[0], npc.movementBaseX[0], npc.getSize(), true, npc.getSize(), 0, -2);
			}
		}
		if (AbstractArbBufferGL.aBoolean599) {
			Class16_Sub5.method5139();
		}
		if (EnvironmentSampler.aClass247_8 != null && TextureOpSprite.anInt1087 == 0) {
			Class4_Sub12_Sub1.method1142(EnvironmentSampler.aClass247_8);
		}
	}
}
