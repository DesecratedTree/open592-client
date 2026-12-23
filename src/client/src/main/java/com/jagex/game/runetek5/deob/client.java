package com.jagex.game.runetek5.deob;

import com.jagex.game.runetek5.client.lifecycle.ClientResources;
import com.jagex.game.runetek5.client.login.LoginController;
import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.client.ui.InterfaceProcessor;
import com.jagex.game.runetek5.client.scene.EntityPlacement;
import com.jagex.game.runetek5.client.bootstrap.StartupParameters;
import com.jagex.game.runetek5.client.loading.ClientLoading;
import com.jagex.game.runetek5.client.input.ClientInput;
import jagex3.jagmisc.jagmisc;
import java.awt.Container;
import java.awt.Frame;
import java.awt.Insets;
import java.awt.Rectangle;
import java.io.IOException;
import java.net.Socket;
import java.util.GregorianCalendar;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;


import com.jagex.game.runetek5.Js5TextureSource;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.FileOnDisk;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.config.objtype.ObjTypeList;
import com.jagex.game.runetek5.config.sequence.SeqTypeList;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationTypeList;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.js5.Js5WorkerThread;
import com.jagex.game.runetek5.js5.request.RequestManager;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import com.jagex.game.runetek5.ModeWhere;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.graphics.map.worldmap.WorldMapElement;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;
import com.jagex.game.runetek5.deob.*;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpPerlinNoise;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub8_Sub1;
import com.jagex.game.runetek5.deob.Class70_Sub2;
import com.jagex.game.runetek5.config.enumtype.EnumType;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.JavaMatrix;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.deob.Class120;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.deob.Class210;
import com.jagex.game.runetek5.config.sequence.SeqType;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.deob.Class168;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub37;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpSquareWaveform;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub11;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub5;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteType;
import com.jagex.game.runetek5.deob.Class164;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub8;
import com.jagex.game.runetek5.deob.Class222;
import com.jagex.game.runetek5.deob.Class48;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub31;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.toolkit.opengl.OpenGLTextureCache;
import com.jagex.game.runetek5.js5.request.FileWorker;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub7;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpBrightness;
import com.jagex.game.runetek5.entity.pathingentity.player.PlayerAppearance;
import com.jagex.game.runetek5.toolkit.opengl.GlRenderList;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.config.staticelements.StaticElements;
import com.jagex.game.runetek5.deob.TextureOpBoxBlur;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlVboArrayBuffer;
import com.jagex.game.runetek5.graphics.shader.Texture3DShaderGL;
import com.jagex.game.runetek5.deob.Class16_Sub2;
import com.jagex.game.runetek5.graphics.model.GlModel;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub12;
import com.jagex.game.runetek5.deob.Class191;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTexture;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.graphics.texture.RectangularTextureGL;
import com.jagex.game.runetek5.entity.EntityNode;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import com.jagex.game.runetek5.graphics.gl.GlCubeTexture;
import com.jagex.game.runetek5.sign.SignLink;
import com.jagex.game.runetek5.deob.SpotAnimation;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.config.midi.SoundBankCache;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub2;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.deob.Class269;
import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationType;
import com.jagex.game.runetek5.deob.Resampler;
import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.cache.node.lru.StructType;
import com.jagex.game.runetek5.deob.Class16_Sub4_Sub3;
import com.jagex.game.runetek5.toolkit.opengl.EffectManagerGL;
import com.jagex.game.runetek5.deob.Class64_Sub1;
import com.jagex.game.runetek5.deob.Class6;
import com.jagex.game.runetek5.toolkit.vertexdeclaration.VertexDeclarationComponent;
import com.jagex.game.runetek5.deob.Class136;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub25;
import com.jagex.game.runetek5.deob.Class95;
import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.EnvironmentContext;
import com.jagex.game.runetek5.deob.TileMessage;
import com.jagex.game.runetek5.deob.Class4_Sub6_Sub33;
import com.jagex.game.runetek5.toolkit.opengl.effect.ReflectiveRipplingWaterEffect;
import com.jagex.game.runetek5.deob.Class177;
import com.jagex.game.runetek5.config.material.texture.TextureType;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.deob.Class60;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.deob.Class120_Sub1;
import com.jagex.game.runetek5.deob.Class193;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;
import com.jagex.game.runetek5.deob.Class174;
import com.jagex.game.runetek5.deob.Class50_Sub1;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.toolkit.opengl.effect.BreakingWaterEffect;
import com.jagex.game.runetek5.deob.TextureCombinerOp;
import com.jagex.game.runetek5.graphics.model.particle.ParticleBinaryTree;
import com.jagex.game.runetek5.deob.Class95_Sub2;
import com.jagex.game.runetek5.deob.Class180;
import com.jagex.game.runetek5.FixedFunctionSpecularPass;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.deob.Class217;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import com.jagex.game.runetek5.deob.Class259;
import com.jagex.game.runetek5.config.particle.ParticleType;
import com.jagex.game.runetek5.client.frame.FramePresentation;
import com.jagex.game.runetek5.client.features.ClientFeatures;

import com.jagex.game.runetek5.client.input.mouse.MiddleMouseCamera;
import com.jagex.game.runetek5.deob.Class10;
import com.jagex.game.runetek5.LocEntity;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.config.sequence.PathingEntitySequence;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.js5.request.Js5WorkerRequestMessage;
import com.jagex.game.runetek5.config.rsinterface.Component;
@OriginalClass("client!client")
public final class client extends GameShell {

	@OriginalMember(owner = "client!client", name = "main", descriptor = "([Ljava/lang/String;)V")
	public static void main(@OriginalArg(0) String[] arg0) {
		try {
			StartupParameters.standalone(arg0);
			@Pc(130) client local130 = new client();
			ClientScript.aClient1 = local130;
			local130.method885(DynamicWall.aClass121_3.aString36, Class95.aClass117_9.method2865() + 32);
			ModelNormalsGL.aFrame1.setLocation(40, 40);
		} catch (@Pc(153) Exception local153) {
			Class64_Sub1.method1654(local153, null);
		}
	}

	@OriginalMember(owner = "client!client", name = "i", descriptor = "(I)V")
	private void method893() {
		if (MECType.aClass255_2.errors > Class190.anInt5505) {
			ParticleBinaryTree.anInt6543 = (MECType.aClass255_2.errors * 50 - 50) * 5;
			if (Skybox.anInt6723 == Class189.anInt5436) {
				Skybox.anInt6723 = Class4_Sub6_Sub8.anInt1949;
			} else {
				Skybox.anInt6723 = Class189.anInt5436;
			}
			if (ParticleBinaryTree.anInt6543 > 3000) {
				ParticleBinaryTree.anInt6543 = 3000;
			}
			if (MECType.aClass255_2.errors >= 2 && MECType.aClass255_2.response == 6) {
				this.raiseErrorScreen("js5connect_outofdate");
				VertexDeclarationComponent.anInt6667 = 1000;
				return;
			}
			if (MECType.aClass255_2.errors >= 4 && MECType.aClass255_2.response == -1) {
				this.raiseErrorScreen("js5crc");
				VertexDeclarationComponent.anInt6667 = 1000;
				return;
			}
			if (MECType.aClass255_2.errors >= 4 && (VertexDeclarationComponent.anInt6667 == 0 || VertexDeclarationComponent.anInt6667 == 5)) {
				if (MECType.aClass255_2.response == 7 || MECType.aClass255_2.response == 9) {
					this.raiseErrorScreen("js5connect_full");
				} else if (MECType.aClass255_2.response <= 0) {
					this.raiseErrorScreen("js5io");
				} else {
					this.raiseErrorScreen("js5connect");
				}
				VertexDeclarationComponent.anInt6667 = 1000;
				return;
			}
		}
		Class190.anInt5505 = MECType.aClass255_2.errors;
		if (ParticleBinaryTree.anInt6543 > 0) {
			ParticleBinaryTree.anInt6543--;
			return;
		}
		try {
			if (Static78.anInt1567 == 0) {
				LocEntity.aClass199_2 = Class126.aClass66_4.method1728(Class191.aString54, Skybox.anInt6723);
				Static78.anInt1567++;
			}
			if (Static78.anInt1567 == 1) {
				if (LocEntity.aClass199_2.anInt5760 == 2) {
					this.method903(1000);
					return;
				}
				if (LocEntity.aClass199_2.anInt5760 == 1) {
					Static78.anInt1567++;
				}
			}
			if (Static78.anInt1567 == 2) {
				EntityNode.aClass11_14 = new BufferedSocket((Socket) LocEntity.aClass199_2.anObject29, Class126.aClass66_4);
				@Pc(194) Packet local194 = new Packet(5);
				local194.method2551(Class4_Sub1_Sub11.aClass60_2.anInt1812);
				local194.method2531(592);
				EntityNode.aClass11_14.method142(5, local194.buffer);
				Static78.anInt1567++;
				SpotAnimationTypeList.aLong189 = Class168.method3962();
			}
			if (Static78.anInt1567 == 3) {
				if (VertexDeclarationComponent.anInt6667 == 0 || VertexDeclarationComponent.anInt6667 == 5 || EntityNode.aClass11_14.method133() > 0) {
					@Pc(259) int local259 = EntityNode.aClass11_14.method139();
					if (local259 != 0) {
						this.method903(local259);
						return;
					}
					Static78.anInt1567++;
				} else if (Class168.method3962() - SpotAnimationTypeList.aLong189 > 30000L) {
					this.method903(1001);
					return;
				}
			}
			if (Static78.anInt1567 == 4) {
				@Pc(293) boolean local293 = VertexDeclarationComponent.anInt6667 == 5 || VertexDeclarationComponent.anInt6667 == 10 || VertexDeclarationComponent.anInt6667 == 28;
				MECType.aClass255_2.method5461(EntityNode.aClass11_14, !local293);
				LocEntity.aClass199_2 = null;
				Static78.anInt1567 = 0;
				EntityNode.aClass11_14 = null;
			}
		} catch (@Pc(312) IOException local312) {
			this.method903(1002);
		}
	}

	@OriginalMember(owner = "client!client", name = "e", descriptor = "(I)V")
	@Override
	protected void method886() {
		ClientResources.release();
	}

	@OriginalMember(owner = "client!client", name = "j", descriptor = "(I)V")
	private void method894() {
		if (VertexDeclarationComponent.anInt6667 == 1000) {
			return;
		}
		@Pc(19) long local19 = Class4_Sub1_Sub11.method2607() / 1000000L - Class4_Sub1_Sub11.aLong107;
		Class4_Sub1_Sub11.aLong107 = Class4_Sub1_Sub11.method2607() / 1000000L;
		// Presentation only: game state still advances in the tick alone.
		this.presentation.beginFrame(local19);
		@Pc(27) boolean local27 = Class120_Sub1.method4111();
		if (local27 && TextureOpSquareWaveform.aBoolean666 && Class4_Sub43.aClass49_2 != null) {
			Class4_Sub43.aClass49_2.method2064();
		}
		if (VertexDeclarationComponent.anInt6667 == 30 || VertexDeclarationComponent.anInt6667 == 10) {
			if (TileMessage.aLong223 != 0L && Class168.method3962() > TileMessage.aLong223) {
				Class120.method4107(Class269.method5664(), TextureOpBrightness.aClass50_Sub1_1.anInt3450, TextureOpBrightness.aClass50_Sub1_1.anInt3431, false);
			} else if (!MonoStereoData.aClass19_16.method4258() && Js5WorkerRequestMessage.aBoolean383) {
				ObjTypeList.method4711();
			}
		}
		@Pc(98) int local98;
		@Pc(102) int local102;
		if (BillowNoiseGenerator.aFrame3 == null) {
			@Pc(89) Container local89;
			if (ModelNormalsGL.aFrame1 == null) {
				local89 = Class126.aClass66_4.anApplet1;
			} else {
				local89 = ModelNormalsGL.aFrame1;
			}
			local98 = local89.getSize().width;
			local102 = local89.getSize().height;
			if (local89 == ModelNormalsGL.aFrame1) {
				@Pc(108) Insets local108 = ModelNormalsGL.aFrame1.getInsets();
				local102 -= local108.bottom + local108.top;
				local98 -= local108.left + local108.right;
			}
			if (local98 != Class4_Sub6_Sub37.anInt7000 || Static17.anInt222 != local102) {
				if (MonoStereoData.aClass19_16 == null || MonoStereoData.aClass19_16.method4245()) {
					TextureCombinerOp.method3938();
				} else {
					Static17.anInt222 = local102;
					Class4_Sub6_Sub37.anInt7000 = local98;
				}
				TileMessage.aLong223 = Class168.method3962() + 500L;
			}
		}
		if (BillowNoiseGenerator.aFrame3 != null && !RequestManager.aBoolean457 && (VertexDeclarationComponent.anInt6667 == 30 || VertexDeclarationComponent.anInt6667 == 10)) {
			Class120.method4107(TextureOpBrightness.aClass50_Sub1_1.anInt3447, -1, -1, false);
		}
		@Pc(176) boolean local176 = false;
		if (TextureOpIrregularBricks.aBoolean189) {
			TextureOpIrregularBricks.aBoolean189 = false;
			local176 = true;
		}
		if (local176) {
			Class4_Sub6_Sub31.method4697();
		}
		if (MonoStereoData.aClass19_16 != null && MonoStereoData.aClass19_16.method4258() || Class269.method5664() != 1) {
			ModeWhere.method4940();
		}
		if (VertexDeclarationComponent.anInt6667 == 0) {
			EnvironmentContext.method4604(GlModel.aColorArray5[StructType.anInt5940], Class16_Sub2.aColorArray6[StructType.anInt5940], SpotAnimation.aColorArray3[StructType.anInt5940], GlFramebuffer.anInt4590, local176, Shadow.aString53);
		} else if (VertexDeclarationComponent.anInt6667 == 5) {
			Class4_Sub1_Sub8_Sub1.method3773(Class16_Sub2.aColorArray6[StructType.anInt5940].getRGB(), local176 | MonoStereoData.aClass19_16.method4258(), SpotAnimation.aColorArray3[StructType.anInt5940].getRGB(), GlModel.aColorArray5[StructType.anInt5940].getRGB(), Static331.aClass46_10, MonoStereoData.aClass19_16);
		} else if (VertexDeclarationComponent.anInt6667 == 10) {
			Static298.method4085();
		} else if (VertexDeclarationComponent.anInt6667 == 25 || VertexDeclarationComponent.anInt6667 == 28) {
			if (PlayerAppearance.anInt883 == 1) {
				if (TextureOpIrregularBricks.lastMiscUpdateTick > KeyRecordEntry.anInt448) {
					KeyRecordEntry.anInt448 = TextureOpIrregularBricks.lastMiscUpdateTick;
				}
				local98 = (KeyRecordEntry.anInt448 - TextureOpIrregularBricks.lastMiscUpdateTick) * 50 / KeyRecordEntry.anInt448;
				TextureOpSquareWaveform.method5519(true, Resampler.aClass83_148.method2267(NativeBillboardFace.anInt3423) + "<br>(" + local98 + "%)", Class6.aClass46_9);
			} else if (PlayerAppearance.anInt883 == 2) {
				if (Terrain.anInt7298 < PathingEntitySequence.anInt5144) {
					Terrain.anInt7298 = PathingEntitySequence.anInt5144;
				}
				local98 = (Terrain.anInt7298 - PathingEntitySequence.anInt5144) * 50 / Terrain.anInt7298 + 50;
				TextureOpSquareWaveform.method5519(true, Resampler.aClass83_148.method2267(NativeBillboardFace.anInt3423) + "<br>(" + local98 + "%)", Class6.aClass46_9);
			} else {
				TextureOpSquareWaveform.method5519(true, Resampler.aClass83_148.method2267(NativeBillboardFace.anInt3423), Class6.aClass46_9);
			}
		} else if (VertexDeclarationComponent.anInt6667 == 30) {
			Static45.method764(local19);
		} else if (VertexDeclarationComponent.anInt6667 == 40) {
			TextureOpSquareWaveform.method5519(true, Terrain.aClass83_150.method2267(NativeBillboardFace.anInt3423) + "<br>" + GlCubeTexture.aClass83_69.method2267(NativeBillboardFace.anInt3423), Class6.aClass46_9);
		}
		if (GlGround.lastSentMouseX == 3) {
			for (local98 = 0; local98 < SeqType.p12FullIndex; local98++) {
				@Pc(394) Rectangle local394 = Class4_Sub6_Sub23.aRectangleArray1[local98];
				if (Texture3DShaderGL.aBooleanArray9[local98]) {
					MonoStereoData.aClass19_16.method4293(local394.x, local394.width, local394.y, -1996553985, local394.height);
				} else if (Class4_Sub6_Sub25.aBooleanArray15[local98]) {
					MonoStereoData.aClass19_16.method4293(local394.x, local394.width, local394.y, -1996554240, local394.height);
				}
			}
		}
		if (LocalRequester.method5440()) {
			Static433.method5498(MonoStereoData.aClass19_16);
		}
		if ((VertexDeclarationComponent.anInt6667 == 30 || VertexDeclarationComponent.anInt6667 == 10) && GlGround.lastSentMouseX == 0 && Class269.method5664() == 1 && !local176 && SignLink.aString24.equals("1.1")) {
			local98 = 0;
			for (local102 = 0; local102 < SeqType.p12FullIndex; local102++) {
				if (Class4_Sub6_Sub25.aBooleanArray15[local102]) {
					Class4_Sub6_Sub25.aBooleanArray15[local102] = false;
					Class217.aRectangleArray2[local98++] = Class4_Sub6_Sub23.aRectangleArray1[local102];
				}
			}
			MonoStereoData.aClass19_16.method4290(Class217.aRectangleArray2, local98);
		} else if (VertexDeclarationComponent.anInt6667 != 0) {
			MonoStereoData.aClass19_16.method4247();
			for (local98 = 0; local98 < SeqType.p12FullIndex; local98++) {
				Class4_Sub6_Sub25.aBooleanArray15[local98] = false;
			}
		}
		if (TextureOpBrightness.aClass50_Sub1_1.anInt3437 == 0) {
			Class259.method5503(15L);
		} else if (TextureOpBrightness.aClass50_Sub1_1.anInt3437 == 1) {
			Class259.method5503(10L);
		} else if (TextureOpBrightness.aClass50_Sub1_1.anInt3437 == 2) {
			Class259.method5503(5L);
		} else if (TextureOpBrightness.aClass50_Sub1_1.anInt3437 == 3) {
			Class259.method5503(2L);
		}
		if (ParticleType.aBoolean10) {
			ParticleProducerType.method3117();
		}
		if (TextureOpBrightness.aClass50_Sub1_1.aBoolean297 && VertexDeclarationComponent.anInt6667 == 10 && EnumType.anInt5766 != -1) {
			TextureOpBrightness.aClass50_Sub1_1.aBoolean297 = false;
			TextureOpBrightness.aClass50_Sub1_1.method2856(Class126.aClass66_4);
		}
	}

	@OriginalMember(owner = "client!client", name = "a", descriptor = "(B)V")
	@Override
	protected void cleanup() {
		try {
			this.method899();
		} catch (@Pc(14) OutOfMemoryError local14) {
			if (local14.getMessage() == null || !local14.getMessage().startsWith("native")) {
				throw local14;
			}
			ParticleList.method3551(0);
			Class64_Sub1.method1654(local14, local14.getMessage() + " (Recovered) " + this.method887());
		}
	}

	@OriginalMember(owner = "client!client", name = "e", descriptor = "(B)Ljava/lang/String;")
	@Override
	protected String method887() {
		@Pc(5) String local5 = null;
		try {
			local5 = "[1)" + Class50_Sub1.anInt3453 + "," + OpenGLTextureCache.anInt1771 + "," + GLBillowTextureData.anInt5666 + "," + Static283.anInt5187 + "|";
			if (Static1.aClass16_Sub1_Sub5_Sub1_1 != null) {
				local5 = local5 + "2)" + Class4_Sub6_Sub25.anInt4963 + "," + (Class50_Sub1.anInt3453 + Static1.aClass16_Sub1_Sub5_Sub1_1.movementBaseX[0]) + "," + (Static1.aClass16_Sub1_Sub5_Sub1_1.movementBaseY[0] + OpenGLTextureCache.anInt1771) + "|";
			}
			local5 = local5 + "3)" + Packet.anInt2973 + "|4)" + TextureOpBrightness.aClass50_Sub1_1.anInt3440 + "|5)" + Class269.method5664() + "|6)" + GpuPointLight.anInt2881 + "," + EffectiveVertex.anInt5346 + "|";
			local5 = local5 + "7)" + TextureOpBrightness.aClass50_Sub1_1.method2854(Packet.anInt2973) + "|";
			local5 = local5 + "8)" + TextureOpBrightness.aClass50_Sub1_1.method2850(Packet.anInt2973) + "|";
			local5 = local5 + "9)" + TextureOpBrightness.aClass50_Sub1_1.aBoolean294 + "|";
			local5 = local5 + "10)" + TextureOpBrightness.aClass50_Sub1_1.aBoolean307 + "|";
			local5 = local5 + "11)" + TextureOpBrightness.aClass50_Sub1_1.aBoolean300 + "|";
			local5 = local5 + "12)" + TextureOpBrightness.aClass50_Sub1_1.method2861(Packet.anInt2973) + "|";
			local5 = local5 + "13)" + BreakingWaterEffect.anInt1503 + "|";
			try {
				local5 = local5 + "|15)" + jagmisc.getTotalPhysicalMemory();
			} catch (@Pc(212) Throwable local212) {
			}
			local5 = local5 + "]";
		} catch (@Pc(223) Throwable local223) {
		}
		return local5;
	}

	@OriginalMember(owner = "client!client", name = "l", descriptor = "(I)V")
	private void method897() {
		LoginController.tick();
	}

	private final MiddleMouseCamera middleMouseCamera = new MiddleMouseCamera();

	/** Per-frame presentation boundary; see {@code client.frame.FramePresentation}. */
	private final FramePresentation presentation = new FramePresentation(this.middleMouseCamera);

	@OriginalMember(owner = "client!client", name = "m", descriptor = "(I)V")
	private void method899() {
		if (VertexDeclarationComponent.anInt6667 == 1000) {
			return;
		}
		Shadow.anInt5323++;
		if (Shadow.anInt5323 % 1000 == 1) {
			@Pc(24) GregorianCalendar local24 = new GregorianCalendar();
			ParticleList.anInt4519 = local24.get(11) * 600 + local24.get(12) * 10 + local24.get(13) / 6;
			MusicPatch.aRandom1.setSeed((long) ParticleList.anInt4519);
		}
		if (Shadow.anInt5323 % 50 == 0) {
			Static449.anInt7316 = GlRenderList.anInt1097;
			WorldMapElement.anInt1020 = Class4_Sub6_Sub12.anInt2826;
			GlRenderList.anInt1097 = 0;
			Class4_Sub6_Sub12.anInt2826 = 0;
		}
		this.method912();
		if (Class64_Sub1.aClass159_1 != null) {
			Class64_Sub1.aClass159_1.method3819();
		}
		Class136.method3438();
		ClientInput.pollDevices();

		if (MonoStereoData.aClass19_16 != null) {
			MonoStereoData.aClass19_16.tick((int) Class168.method3962());
		}
		EnvironmentContext.method4605();
		ClientInput.dispatchEvents();
		if (VertexDeclarationComponent.anInt6667 == 0) {
			this.method910();
			GlVboArrayBuffer.method3660();
		} else if (VertexDeclarationComponent.anInt6667 == 5) {
			this.method910();
			GlVboArrayBuffer.method3660();
		} else if (VertexDeclarationComponent.anInt6667 == 25 || VertexDeclarationComponent.anInt6667 == 28) {
			TextureType.method3275();
		}
		if (VertexDeclarationComponent.anInt6667 == 10) {
			this.method897();
		} else if (VertexDeclarationComponent.anInt6667 == 30) {
			Class174.method4042();
		} else if (VertexDeclarationComponent.anInt6667 == 40) {
			LoginController.reconnect();
		}
		SeqTypeList.method1400(MonoStereoData.aClass19_16);
		Component.aClass183_47.method4136();
	}

	@OriginalMember(owner = "client!client", name = "init", descriptor = "()V")
	@Override
	public void init() {
		// Not part of the original client. Restore local settings before initialization.
		ClientFeatures.loadPreferences();
		StartupParameters.applet(this::getParameter);
		ClientScript.aClient1 = this;
		if (TextureOpTexture.aClass121_1 == DynamicWall.aClass121_3) {
			Class210.anInt6121 = 765;
			HashTable.anInt3148 = 503;
		} else if (FixedFunctionSpecularPass.WRITE_PING == DynamicWall.aClass121_3) {
			HashTable.anInt3148 = 480;
			Class210.anInt6121 = 640;
		}
		this.method881(Class95.aClass117_9.method2865() + 32, HashTable.anInt3148, Class210.anInt6121);
	}

	@OriginalMember(owner = "client!client", name = "g", descriptor = "(I)V")
	@Override
	protected void method891() {
		try {
			this.method894();
		} catch (@Pc(13) OutOfMemoryError local13) {
			if (local13.getMessage() == null || !local13.getMessage().startsWith("native")) {
				throw local13;
			}
			ParticleList.method3551(0);
			Class64_Sub1.method1654(local13, local13.getMessage() + " (Recovered) " + this.method887());
		}
	}

	@OriginalMember(owner = "client!client", name = "a", descriptor = "(Z)V")
	@Override
	protected void method880() {
	}

	@OriginalMember(owner = "client!client", name = "a", descriptor = "(II)V")
	private void method903(@OriginalArg(1) int arg0) {
		EntityNode.aClass11_14 = null;
		LocEntity.aClass199_2 = null;
		MECType.aClass255_2.errors++;
		MECType.aClass255_2.response = arg0;
		Static78.anInt1567 = 0;
	}

	@OriginalMember(owner = "client!client", name = "d", descriptor = "(I)V")
	@Override
	protected void maininit() {
		@Pc(10) Frame local10 = new Frame("Jagex");
		local10.pack();
		local10.dispose();
		TextureCombinerOp.method3938();
		Class70_Sub2.aClass254_3 = new LocalRequester(Class126.aClass66_4);
		MECType.aClass255_2 = new Js5WorkerThread();
		if (Class222.aClass219_6 != GlToolkit.aClass219_2) {
			ParticleBinaryTree.aByteArrayArray28 = new byte[50][];
		}
		TextureOpBrightness.aClass50_Sub1_1 = new Class50_Sub1(Class126.aClass66_4);
		if (GlToolkit.aClass219_2 == Class222.aClass219_6) {
			BufferedSocket.aString4 = this.getCodeBase().getHost();
			Static133.anInt2755 = 43594;
			ReflectiveRipplingWaterEffect.anInt154 = 43594; // 443
		} else if (Class16_Sub4_Sub3.method3034(GlToolkit.aClass219_2)) {
			BufferedSocket.aString4 = this.getCodeBase().getHost();
			Static133.anInt2755 = Static107.anInt2335 + 40000;
			ReflectiveRipplingWaterEffect.anInt154 = Static107.anInt2335 + 50000;
		} else if (GlToolkit.aClass219_2 == SoundBankCache.MODE_WHERE_WTQA) {
			Static133.anInt2755 = Static107.anInt2335 + 40000;
			BufferedSocket.aString4 = "127.0.0.1";
			ReflectiveRipplingWaterEffect.anInt154 = Static107.anInt2335 + 50000;
		}
		Class189.anInt5435 = Static133.anInt2755;
		Class191.aString54 = BufferedSocket.aString4;
		Class4_Sub6_Sub8.anInt1949 = ReflectiveRipplingWaterEffect.anInt154;
		Class189.anInt5436 = Static133.anInt2755;
		if (SignLink.anInt1987 == 3) {
			MapSpriteType.anInt1028 = Static107.anInt2335;
		}
		GlVboArrayBuffer.aShortArray151 = OggOtherStream.aShortArray196 = Static78.aShortArray46 = Static166.aShortArray97 = new short[256];
		if (FixedFunctionSpecularPass.WRITE_PING == DynamicWall.aClass121_3) {
			Class4_Sub1_Sub2.aShortArrayArray1 = Static78.aShortArrayArray4;
			Class177.aShortArray179 = EntityNode.aShortArray251;
			Texture3DShaderGL.anInt1369 = 16777215;
			FixedFunctionSpecularPass.anInt5521 = 0;
			Country.aBoolean692 = true;
			Country.aShortArray252 = BreakingWaterEffect.aShortArray43;
			KeyRecordEntry.aShortArrayArray2 = Js5WorkerRequestMessage.aShortArrayArray8;
		} else {
			KeyRecordEntry.aShortArrayArray2 = BreakingWaterEffect.aShortArrayArray3;
			Class4_Sub1_Sub2.aShortArrayArray1 = RectangularTextureGL.aShortArrayArray6;
			Country.aShortArray252 = GlGround.aShortArray175;
			Class177.aShortArray179 = ItemType.aShortArray210;
		}
		Skybox.anInt6723 = Class189.anInt5435;
		Static384.aClass244_1 = Js5TextureSource.method2398(Class164.aCanvas5);
		MaterialType.aClass80_1 = Model.method4882(Class164.aCanvas5);
		PlayerEntity.aClass14_1 = StaticElements.method4424();
		if (PlayerEntity.aClass14_1 != null) {
			PlayerEntity.aClass14_1.attachTo(Class164.aCanvas5);
		}
		Class4_Sub6_Sub7.anInt1932 = SignLink.anInt1987;
		try {
			if (Class126.aClass66_4.aClass207_3 != null) {
				Class60.aClass139_1 = new FileOnDisk(Class126.aClass66_4.aClass207_3, 5200, 0);
				for (@Pc(169) int local169 = 0; local169 < 30; local169++) {
					OpenGLTextureCache.aClass139Array1[local169] = new FileOnDisk(Class126.aClass66_4.aClass207Array1[local169], 6000, 0);
				}
				Class4_Sub6_Sub37.aClass139_5 = new FileOnDisk(Class126.aClass66_4.cacheIndex255, 6000, 0);
				Class136.aClass222_2 = new Class222(255, Class60.aClass139_1, Class4_Sub6_Sub37.aClass139_5, 500000);
				JavaMatrix.aClass139_4 = new FileOnDisk(Class126.aClass66_4.aClass207_2, 24, 0);
				Class126.aClass66_4.cacheIndex255 = null;
				Class126.aClass66_4.aClass207_2 = null;
				Class126.aClass66_4.aClass207_3 = null;
				Class126.aClass66_4.aClass207Array1 = null;
			}
		} catch (@Pc(227) IOException local227) {
			JavaMatrix.aClass139_4 = null;
			Class60.aClass139_1 = null;
			Class136.aClass222_2 = null;
			Class4_Sub6_Sub37.aClass139_5 = null;
		}
		if (Class222.aClass219_6 != GlToolkit.aClass219_2) {
			MusicPatch.aBoolean507 = true;
		}
		TextureOpPerlinNoise.aString30 = (TextureOpTexture.aClass121_1 == DynamicWall.aClass121_3 ? SpotAnimationType.aClass83_104 : Class95_Sub3_Sub1.aClass83_129).method2267(NativeBillboardFace.anInt3423);
	}

	@OriginalMember(owner = "client!client", name = "a", descriptor = "([BB)V")
	private void method908(@OriginalArg(0) byte[] arg0) {
		@Pc(10) Packet local10 = new Packet(arg0);
		while (true) {
			@Pc(18) int local18;
			@Pc(42) int local42;
			@Pc(37) int local37;
			label45: do {
				while (true) {
					while (true) {
						local18 = local10.method2490();
						if (local18 == 0) {
							return;
						}
						if (local18 == 1) {
							@Pc(106) int[] local106 = Class4_Sub6_Sub33.anIntArray491 = new int[6];
							local106[0] = local10.method2536();
							local106[1] = local10.method2536();
							local106[2] = local10.method2536();
							local106[3] = local10.method2536();
							local106[4] = local10.method2536();
							local106[5] = local10.method2536();
						} else {
							if (local18 != 4) {
								continue label45;
							}
							local37 = local10.method2490();
							Class95_Sub2.anIntArray490 = new int[local37];
							for (local42 = 0; local42 < local37; local42++) {
								Class95_Sub2.anIntArray490[local42] = local10.method2536();
								if (Class95_Sub2.anIntArray490[local42] == 65535) {
									Class95_Sub2.anIntArray490[local42] = -1;
								}
							}
						}
					}
				}
			} while (local18 != 5);
			local37 = local10.method2490();
			GlModel.anIntArray217 = new int[local37];
			for (local42 = 0; local42 < local37; local42++) {
				GlModel.anIntArray217[local42] = local10.method2536();
				if (GlModel.anIntArray217[local42] == 65535) {
					GlModel.anIntArray217[local42] = -1;
				}
			}
		}
	}

	@OriginalMember(owner = "client!client", name = "p", descriptor = "(I)V")
	private void method910() {
		ClientLoading.step(this::method908, this::raiseErrorScreen);
	}

	@OriginalMember(owner = "client!client", name = "f", descriptor = "(B)V")
	private void method912() {
		@Pc(7) boolean local7 = MECType.aClass255_2.loop();
		if (!local7) {
			this.method893();
		}
	}

@OriginalMember(owner = "client!client", name = "fb", descriptor = "Lclient!sp;")
	public static final ModeWhere aClass219_1 = new ModeWhere("WTRC", 1);
@OriginalMember(owner = "client!client", name = "mb", descriptor = "Lclient!pn;")
	public static final Class186 aClass186_4 = new Class186("", 11);
@OriginalMember(owner = "client!client", name = "a", descriptor = "(Lclient!uu;)Z")
	public static boolean isComponentHidden(@OriginalArg(0) com.jagex.game.runetek5.config.rsinterface.Component component) {
		return ComponentAccess.hidden(component);
	}
@OriginalMember(owner = "client!client", name = "k", descriptor = "(I)V")
	public static void positionEntitiesOnPlane(@OriginalArg(0) int level) {
		EntityPlacement.positionEntitiesOnPlane(level);
	}
@OriginalMember(owner = "client!client", name = "b", descriptor = "(IB)I")
	public static int method898(@OriginalArg(0) int arg0) {
		if (arg0 < 96) {
			return 0;
		} else if (arg0 < 128) {
			return 2;
		} else {
			return 3;
		}
	}
@OriginalMember(owner = "client!client", name = "b", descriptor = "(Lclient!uu;)Lclient!ns;")
	public static GlRectangleTexture method900(@OriginalArg(0) com.jagex.game.runetek5.config.rsinterface.Component arg0) {
		return ComponentAccess.properties(arg0);
	}
@OriginalMember(owner = "client!client", name = "a", descriptor = "([Lclient!uu;IIIIIIIII)V")
	public static void method901(@OriginalArg(0) com.jagex.game.runetek5.config.rsinterface.Component[] arg0, @OriginalArg(1) int arg1, @OriginalArg(2) int arg2, @OriginalArg(3) int arg3, @OriginalArg(4) int arg4, @OriginalArg(5) int arg5, @OriginalArg(6) int arg6, @OriginalArg(7) int arg7, @OriginalArg(8) int arg8, @OriginalArg(9) int arg9) {
		InterfaceProcessor.process(arg0, arg1, arg2, arg3, arg4, arg5, arg6, arg7, arg8, arg9);
	}
@OriginalMember(owner = "client!client", name = "n", descriptor = "(I)V")
	public static void updateDrawPriority(@OriginalArg(0) int level) {
		EntityPlacement.updateDrawPriority(level);
	}
@OriginalMember(owner = "client!client", name = "b", descriptor = "()V")
	public static void method904() {
		@Pc(1) int local1 = Class4_Sub7.anInt606;
		@Pc(3) int[] local3 = Static99.anIntArray157;
		@Pc(11) int local11 = Class48.aBoolean508 ? local1 : local1 + Class10.anInt163;
		for (@Pc(13) int local13 = 0; local13 < local11; local13++) {
			@Pc(23) PathingEntity local23;
			if (local13 < local1) {
				local23 = Static267.aClass16_Sub1_Sub5_Sub1Array1[local3[local13]];
			} else {
				local23 = Class93.aClass16_Sub1_Sub5_Sub2Array1[TextureOpBoxBlur.anIntArray412[local13 - local1]];
			}
			if (local23.worldPriority >= 0) {
				@Pc(39) int local39 = local23.getSize();
				if ((local39 & 0x1) == 0) {
					if ((local23.anInt6893 & 0x7F) == 0 && (local23.anInt6892 & 0x7F) == 0) {
						continue;
					}
				} else if ((local23.anInt6893 & 0x7F) == 64 && (local23.anInt6892 & 0x7F) == 64) {
					continue;
				}
				if (local23 instanceof PlayerEntity && local23.aClass4_Sub23_3 != null && Shadow.anInt5323 >= local23.aClass4_Sub23_3.anInt3191 && Shadow.anInt5323 < local23.aClass4_Sub23_3.anInt3202) {
					((PlayerEntity) local23).shouldSuppressMovingAnimation = false;
				}
				local23.anInt6889 = BufferedSocket.method135(local23.anInt6893, local23.aByte82, local23.anInt6892);
				Class193.method4385(local23, true);
			}
		}
	}
@OriginalMember(owner = "client!client", name = "c", descriptor = "(Lclient!uu;)Lclient!uu;")
	public static com.jagex.game.runetek5.config.rsinterface.Component method906(@OriginalArg(0) com.jagex.game.runetek5.config.rsinterface.Component arg0) {
		@Pc(4) int local4 = method900(arg0).method3910();
		if (local4 == 0) {
			return null;
		}
		for (@Pc(10) int local10 = 0; local10 < local4; local10++) {
			arg0 = ParticleBinaryTree.method5121(arg0.anInt6850);
			if (arg0 == null) {
				return null;
			}
		}
		return arg0;
	}
@OriginalMember(owner = "client!client", name = "c", descriptor = "()V")
	public static void method907() {
		Class180.anInt5369 = 0;
		for (@Pc(3) int local3 = 0; local3 < Class10.anInt163; local3++) {
			@Pc(10) NPCEntity local10 = Class93.aClass16_Sub1_Sub5_Sub2Array1[TextureOpBoxBlur.anIntArray412[local3]];
			if (local10.isHidden && local10.getOverheadSprite() != -1) {
				@Pc(28) int local28 = (local10.getSize() - 1) * 64 + 60;
				@Pc(35) int local35 = local10.anInt6893 - local28 >> 7;
				@Pc(42) int local42 = local10.anInt6892 - local28 >> 7;
				@Pc(49) PathingEntity local49 = FileWorker.method3513(local42, local35, local10.aByte82);
				if (local49 != null) {
					@Pc(54) int local54 = local49.anInt6037;
					if (local49 instanceof NPCEntity) {
						local54 += 2048;
					}
					if (local49.overheadStackCount == 0 && local49.getOverheadSprite() != -1) {
						Class136.anIntArray290[Class180.anInt5369] = local54;
						EffectManagerGL.anIntArray525[Class180.anInt5369] = local54;
						Class180.anInt5369++;
						local49.overheadStackCount++;
					}
					Class136.anIntArray290[Class180.anInt5369] = local54;
					EffectManagerGL.anIntArray525[Class180.anInt5369] = local10.anInt6037 + 2048;
					Class180.anInt5369++;
					local49.overheadStackCount++;
				}
			}
		}
		Class4_Sub6_Sub5.method1387(EffectManagerGL.anIntArray525, 0, Class136.anIntArray290, Class180.anInt5369 - 1);
	}
@OriginalMember(owner = "client!client", name = "d", descriptor = "()V")
	public static void resetDrawPriorities() {
		EntityPlacement.resetDrawPriorities();
	}
@OriginalMember(owner = "client!client", name = "e", descriptor = "()V")
	public static void calculateEntityPriorities() {
		EntityPlacement.calculateEntityPriorities();
	}
}
