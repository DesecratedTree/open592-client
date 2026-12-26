package com.jagex.game.runetek5.deob;
import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.scene.tile.Class7;

import com.jagex.game.runetek5.client.window.GameCanvas;

import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.MapRegion;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.GlMemoryPool;
import com.jagex.game.runetek5.cache.node.MemoryPool;
import com.jagex.game.runetek5.cache.node.StringNode;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.config.idktype.IDKTypeList;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpDiagonalWaves;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.mec.MECTypeList;
import com.jagex.game.runetek5.config.npc.NPCType;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.graphics.gl.GlCubeTexture;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.graphics.model.particle.EmissiveTriangle;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.js5.Js5MasterIndex;
import com.jagex.game.runetek5.js5.Js5WorkerThread;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import com.jagex.game.runetek5.js5.request.remote.RemoteArchiveWorker;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.toolkit.opengl.GlParticleRenderer;
import com.jagex.game.runetek5.toolkit.opengl.OpenGLTextureCache;
import com.jagex.game.runetek5.toolkit.opengl.effect.CubeMapSpecularEffect;
import com.jagex.game.runetek5.toolkit.opengl.effect.StillWaterEffect;
import com.jagex.game.runetek5.vardomain.PlayerVarDomain;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;

@OriginalClass("client!lv")
public final class RemoteFileWorker extends RemoteArchiveWorker {
	@OriginalMember(owner = "client!lv", name = "<init>", descriptor = "(ILclient!st;Lclient!st;Lclient!vn;Lclient!vl;IIZ)V")
	public RemoteFileWorker(@OriginalArg(0) int arg0, @OriginalArg(1) Class222 arg1, @OriginalArg(2) Class222 arg2, @OriginalArg(3) Js5WorkerThread arg3, @OriginalArg(4) LocalRequester arg4, @OriginalArg(5) int arg5, @OriginalArg(6) int arg6, @OriginalArg(7) boolean arg7) {
		super(arg0, arg1, arg2, arg3, arg4, arg5, arg6, arg7);
	}

	@OriginalMember(owner = "client!lv", name = "b", descriptor = "(B)I")
	public int method3517() {
		return groupCount();
	}

	@OriginalMember(owner = "client!lv", name = "d", descriptor = "(I)V")
	public void method3520() {
		processBackgroundRequests();
	}

	@OriginalMember(owner = "client!lv", name = "a", descriptor = "(Z)I")
	public int method3521() {
		return verificationProgress();
	}

	@OriginalMember(owner = "client!lv", name = "c", descriptor = "(B)V")
	public void method3522() {
		processPrefetchEntries();
	}

	@OriginalMember(owner = "client!lv", name = "f", descriptor = "(I)I")
	public int method3525() {
		return indexLoadPercentage();
	}

	@OriginalMember(owner = "client!lv", name = "d", descriptor = "(B)V")
	public void method3526() {
		prefetchAll();
	}

	@OriginalMember(owner = "client!lv", name = "g", descriptor = "(I)I")
	public int method3527() {
		return cachedGroupCount();
	}

	@OriginalMember(owner = "client!lv", name = "E", descriptor = "I")
	public static int anInt4487;

	@OriginalMember(owner = "client!lv", name = "r", descriptor = "[I")
	public static final int[] anIntArray299 = new int[1];

	@OriginalMember(owner = "client!lv", name = "c", descriptor = "(I)V")
	public static void method3519() {
		if (GlCubeTexture.anInt3253 < 0) {
			return;
		}
		@Pc(16) long local16 = Class168.now();
		GlCubeTexture.anInt3253 = (int) ((long) GlCubeTexture.anInt3253 + NPCType.aLong219 - local16);
		if (GlCubeTexture.anInt3253 <= 0) {
			Country.aFloat228 = StillWaterEffect.aClass155_2.aFloat151;
			Js5MasterIndex.anInt6110 = StillWaterEffect.aClass155_2.anInt4774;
			Class7.anInt116 = StillWaterEffect.aClass155_2.anInt4777;
			MemoryPool.aClass99_4 = StillWaterEffect.aClass155_2.aClass99_3;
			Class95_Sub3_Sub1.aFloat194 = StillWaterEffect.aClass155_2.aFloat146;
			Class208.aFloat187 = StillWaterEffect.aClass155_2.aFloat150;
			Static231.aFloat138 = StillWaterEffect.aClass155_2.aFloat147;
			Static398.anInt6606 = StillWaterEffect.aClass155_2.anInt4773;
			GlCubeTexture.anInt3253 = -1;
			TextureOpDiagonalWaves.aFloat131 = StillWaterEffect.aClass155_2.aFloat149;
			GlParticleRenderer.aFloat31 = StillWaterEffect.aClass155_2.aFloat148;
		} else {
			@Pc(67) int local67 = (GlCubeTexture.anInt3253 << 8) / ParticleBinaryTree.anInt6542;
			@Pc(72) int local72 = 255 - local67;
			@Pc(77) float local77 = (float) local67 / 255.0F;
			Static398.anInt6606 = (local72 * (StillWaterEffect.aClass155_2.anInt4773 & 0xFF00) + local67 * (OutputStream_Sub1.anInt2675 & 0xFF00) & 0xFF0000) + ((StillWaterEffect.aClass155_2.anInt4773 & 0xFF00FF) * local72 + (OutputStream_Sub1.anInt2675 & 0xFF00FF) * local67 & 0xFF00FF00) >>> 8;
			@Pc(114) float local114 = 1.0F - local77;
			Class208.aFloat187 = Class4_Sub1_Sub9_Sub2.aFloat103 + (StillWaterEffect.aClass155_2.aFloat150 - Class4_Sub1_Sub9_Sub2.aFloat103) * local114;
			Class7.anInt116 = local67 * PlayerEntity.anInt4343 + local72 * StillWaterEffect.aClass155_2.anInt4777 >> 8;
			Static231.aFloat138 = GameCanvas.aFloat190 + (StillWaterEffect.aClass155_2.aFloat147 - GameCanvas.aFloat190) * local114;
			Js5MasterIndex.anInt6110 = ((EmissiveTriangle.anInt715 & 0xFF00) * local67 + (StillWaterEffect.aClass155_2.anInt4774 & 0xFF00) * local72 & 0xFF0000) + ((EmissiveTriangle.anInt715 & 0xFF00FF) * local67 + ((StillWaterEffect.aClass155_2.anInt4774 & 0xFF00FF) * local72) & 0xFF00FF00) >>> 8;
			TextureOpDiagonalWaves.aFloat131 = local114 * (StillWaterEffect.aClass155_2.aFloat149 - Static105.aFloat78) + Static105.aFloat78;
			Class95_Sub3_Sub1.aFloat194 = Class50_Sub1.aFloat114 + (StillWaterEffect.aClass155_2.aFloat146 - Class50_Sub1.aFloat114) * local114;
			Country.aFloat228 = ModelNormalsGL.aFloat136 + local114 * (StillWaterEffect.aClass155_2.aFloat151 - ModelNormalsGL.aFloat136);
			GlParticleRenderer.aFloat31 = (StillWaterEffect.aClass155_2.aFloat148 - MECTypeList.aFloat169) * local114 + MECTypeList.aFloat169;
			if (GlGround.aClass99_6 != StillWaterEffect.aClass155_2.aClass99_3) {
				MemoryPool.aClass99_4 = Static57.aClass19_7.drawQuad(GlGround.aClass99_6, StillWaterEffect.aClass155_2.aClass99_3, local114, MemoryPool.aClass99_4);
			}
		}
		NPCType.aLong219 = local16;
	}

	@OriginalMember(owner = "client!lv", name = "a", descriptor = "(Lclient!wn;[[BI)V")
	public static void method3523(@OriginalArg(0) MapRegion arg0, @OriginalArg(1) byte[][] arg1) {
		@Pc(12) int[] local12 = new int[] { -1, 0, 0, 0, 0 };
		@Pc(15) int local15 = arg1.length;
		@Pc(36) int local36;
		for (@Pc(17) int local17 = 0; local17 < local15; local17++) {
			@Pc(23) byte[] local23 = arg1[local17];
			if (local23 != null) {
				@Pc(30) Packet local30 = new Packet(local23);
				local36 = Static308.anIntArray372[local17] >> 8;
				@Pc(42) int local42 = Static308.anIntArray372[local17] & 0xFF;
				@Pc(49) int local49 = local36 * 64 - Class50_Sub1.anInt3453;
				@Pc(55) int local55 = local42 * 64 - OpenGLTextureCache.anInt1771;
				CubeMapSpecularEffect.method2701();
				arg0.method5634(Class50_Sub1.anInt3453, OpenGLTextureCache.anInt1771, local30, local49, PlayerVarDomain.aClass213Array1, local55);
				arg0.method5644(local12, local55, MonoStereoData.aClass19_16, local49, local30);
				if (!arg0.underwater && local36 == IDKTypeList.anInt3265 / 8 && local42 == TileMessage.anInt7373 / 8 && local12[0] != -1) {
					GlMemoryPool.aClass242_1 = StringNode.aClass217_1.method4934(local12[1], local12[0], local12[2], local12[3], CacheableNodeByteArray.aClass226_1);
					TextureOpIrregularBricks.anInt2023 = local12[4];
				}
			}
		}
		for (@Pc(136) int local136 = 0; local136 < local15; local136++) {
			@Pc(149) int local149 = (Static308.anIntArray372[local136] >> 8) * 64 - Class50_Sub1.anInt3453;
			local36 = (Static308.anIntArray372[local136] & 0xFF) * 64 - OpenGLTextureCache.anInt1771;
			@Pc(164) byte[] local164 = arg1[local136];
			if (local164 == null && TileMessage.anInt7373 < 800) {
				CubeMapSpecularEffect.method2701();
				arg0.method5630(local149, local36);
			}
		}
	}
}
