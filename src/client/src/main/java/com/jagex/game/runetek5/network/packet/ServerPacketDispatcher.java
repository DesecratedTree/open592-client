package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.ByteArrayWrapper;
import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.EnvironmentContext;
import com.jagex.game.runetek5.GlVolumeTexture;
import com.jagex.game.runetek5.GpuFaceNormal;
import com.jagex.game.runetek5.ModeWhere;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.QuickChatPhrase;
import com.jagex.game.runetek5.cache.FileOnDisk;
import com.jagex.game.runetek5.cache.compression.GzipDecompressor;
import com.jagex.game.runetek5.cache.node.CacheableNodeQueue;
import com.jagex.game.runetek5.cache.node.MemoryPool;
import com.jagex.game.runetek5.cache.node.StringNode;
import com.jagex.game.runetek5.cache.node.lru.CacheableNode;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.cache.node.lru.StructType;
import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.client.input.mouse.SimpleMouseLog;
import com.jagex.game.runetek5.client.loading.loader.Js5GroupLoader;
import com.jagex.game.runetek5.client.window.GameCanvas;
import com.jagex.game.runetek5.config.bas.BasType;
import com.jagex.game.runetek5.config.cursor.CursorType;
import com.jagex.game.runetek5.config.cursor.CursorTypeList;
import com.jagex.game.runetek5.config.enumtype.EnumTypeList;
import com.jagex.game.runetek5.config.flo.FloTypeList;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.idktype.IDKTypeList;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteTypeList;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.ColorImageCache;
import com.jagex.game.runetek5.config.material.texture.TextureOpFlip;
import com.jagex.game.runetek5.config.material.texture.TextureOpKaleidoscope;
import com.jagex.game.runetek5.config.material.texture.TextureOperation;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub16;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub24;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpMonochromeEdgeDetector;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTile;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.mec.MECTypeList;
import com.jagex.game.runetek5.config.npctype.NPCTypeList;
import com.jagex.game.runetek5.config.struct.StructTypeList;
import com.jagex.game.runetek5.deob.Class111;
import com.jagex.game.runetek5.deob.Class136;
import com.jagex.game.runetek5.deob.Class14;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.deob.Class190;
import com.jagex.game.runetek5.deob.Class193;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class21;
import com.jagex.game.runetek5.deob.Class22;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Class259;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub9;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.Class4_Sub45;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import com.jagex.game.runetek5.deob.Class53;
import com.jagex.game.runetek5.deob.Class56;
import com.jagex.game.runetek5.deob.Class75;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Class95_Sub3;
import com.jagex.game.runetek5.deob.Game;
import com.jagex.game.runetek5.deob.Huffman;
import com.jagex.game.runetek5.deob.QuickChatValueType;
import com.jagex.game.runetek5.deob.Static105;
import com.jagex.game.runetek5.deob.Static107;
import com.jagex.game.runetek5.deob.Static133;
import com.jagex.game.runetek5.deob.Static167;
import com.jagex.game.runetek5.deob.Static179;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.deob.Static211;
import com.jagex.game.runetek5.deob.Static214;
import com.jagex.game.runetek5.deob.Static277;
import com.jagex.game.runetek5.deob.Static331;
import com.jagex.game.runetek5.deob.Static380;
import com.jagex.game.runetek5.deob.Static410;
import com.jagex.game.runetek5.deob.Static433;
import com.jagex.game.runetek5.deob.Static45;
import com.jagex.game.runetek5.entity.EntityNodeList;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.entity.grounditem.ObjStackEntity;
import com.jagex.game.runetek5.graphics.JavaBillboardFace;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.gl.GlShadowMap;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.graphics.map.worldmap.Class4_Sub41;
import com.jagex.game.runetek5.graphics.model.Mesh;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.graphics.shader.Class225;
import com.jagex.game.runetek5.graphics.texture.Class27_Sub4;
import com.jagex.game.runetek5.graphics.texture.Class4_Sub10;
import com.jagex.game.runetek5.graphics.texture.Class6;
import com.jagex.game.runetek5.graphics.texture.OpenGl2DTexture;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;
import com.jagex.game.runetek5.graphics.texture.water.NativeWaterTexture;
import com.jagex.game.runetek5.js5.Js5MasterIndex;
import com.jagex.game.runetek5.js5.NamedFileReference;
import com.jagex.game.runetek5.js5.request.Js5ResourceRequest;
import com.jagex.game.runetek5.js5.request.RequestManager;
import com.jagex.game.runetek5.scene.Class28;
import com.jagex.game.runetek5.scene.Class4_Sub37;
import com.jagex.game.runetek5.scene.ground.Ground;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2;
import com.jagex.game.runetek5.scene.tile.Class16_Sub2_Sub3;
import com.jagex.game.runetek5.scene.tile.Class16_Sub4_Sub2;
import com.jagex.game.runetek5.scene.tile.Class7;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatchInfo;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import com.jagex.game.runetek5.toolkit.opengl.GlRenderList;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.toolkit.opengl.buffer.GlBitBuffer;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class25;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class9_Sub3;
import com.jagex.game.runetek5.toolkit.opengl.effect.ReflectiveRipplingWaterEffect;
import com.jagex.game.runetek5.tools.Isaac;
import java.io.IOException;

/** Dispatches a complete 592 payload. A false result ends this tick's read loop. */
final class ServerPacketDispatcher {
	private ServerPacketDispatcher() {
	}

	static boolean dispatch(Class4_Sub12_Sub1 packet) throws IOException {
		Class22 type = IdkType.aClass22_246;
		if (type == GlVolumeTexture.aClass22_53) {
			Class4_Sub1_Sub9.method2572(Class259.aClass21_17);
		} else if (type == Class93.aClass22_125) {
			ChatPackets.quickChat(packet);
		} else if (type == OpenGl2DTexture.aClass22_254) {
			ComponentPackets.scrollPosition(packet);
		} else if (type == PlayerEntity.aClass22_191) {
			ClientScriptPacket.apply(packet);
		} else if (type == StringNode.aClass22_241) {
			Class4_Sub1_Sub9.method2572(Class186.aClass21_13);
		} else if (type == Class4_Sub6_Sub16.aClass22_167) {
			FileOnDisk.method3470();
			IdkType.aClass22_246 = null;
			return false;
		} else if (type == Js5MasterIndex.aClass22_282) {
			AudioPackets.song(packet);
		} else if (type == ParticleList.aClass22_203) {
			AudioPackets.jingle(packet);
		} else if (type == Js5MasterIndex.aClass22_281) {
			PlayerMenuPacket.apply(packet);
		} else if (type == Class4_Sub43.aClass22_319) {
			EntityPackets.hintArrow(packet);
			return true;
		} else if (type == Class53.aClass22_73) {
			CameraPackets.angles(packet);
		} else if (type == ObjStackEntity.aClass22_45) {
			ChatPackets.privateQuickChatEcho(packet);
		} else if (type == Class27_Sub4.aClass22_232) {
			VariablePackets.integer(packet);
		} else if (type == Country.aClass22_336) {
			PlayerPackets.zoneFlags(packet);
		} else if (type == Class193.aClass22_261) {
			InterfacePackets.runCloseListeners();
		} else if (type == Static331.aClass22_268) {
			VariablePackets.smallVarbit(packet);
		} else if (type == Class4_Sub10.aClass22_98) {
			BasType.method3639();
			IdkType.aClass22_246 = null;
			return false;
		} else if (type == MECType.aClass22_218) {
			PlayerPackets.destination(packet);
		} else if (type == Model.aClass22_286) {
			PlayerPackets.skill(packet);
		} else if (type == TextureOpKaleidoscope.aClass22_120) {
			ComponentPackets.playerHead(packet);
		} else if (type == ColorImageCache.aClass22_209) {
			InterfacePackets.openRoot(packet);
		} else if (type == Class16_Sub4_Sub2.aClass22_106) {
			ComponentPackets.playerModel(packet);
		} else if (type == GlShadowMap.ALIGN_CENTER) {
			InterfacePackets.serverTriggers(packet);
		} else if (type == KeyRecordEntry.aClass22_32) {
			ChatPackets.privateQuickChat(packet);
		} else if (type == Class75.aClass22_102) {
			InventoryPackets.partial(packet);
		} else if (type == Huffman.aClass22_159) {
			SystemPackets.openUrl(packet);
		} else if (type == Class196.aClass22_264) {
			Class4_Sub1_Sub9.method2572(Static133.aClass21_8);
		} else if (type == Game.aClass22_160) {
			VariablePackets.smallVarp(packet);
		} else if (type == EffectiveVertex.aClass22_247) {
			InterfacePackets.openSub(packet);
		} else if (type == GzipDecompressor.aClass22_252) {
			Class4_Sub1_Sub9.method2572(Class14.aClass21_2);
		} else if (type == RequestManager.MAP_BUILD_COMPLETE) {
			ComponentPackets.animation(packet);
		} else if (type == QuickChatPhrase.OPNPC3) {
			InventoryPackets.clear(packet);
		} else if (type == GpuFaceNormal.aClass22_312) {
			ChatPackets.publicChat(packet);
		} else if (type == Class16_Sub2_Sub3.aClass22_205) {
			Class4_Sub1_Sub9.method2572(Js5ResourceRequest.aClass21_12);
		} else if (type == CacheableNodeQueue.aClass22_195) {
			SocialPackets.friends(packet);
		} else if (type == TextureOpMonochromeEdgeDetector.aClass22_317) {
			ComponentPackets.secondaryModel(packet);
		} else if (type == NativeWaterTexture.aClass22_200) {
			EntityPackets.players(packet);
		} else if (type == Class10.aClass22_17) {
			VariablePackets.largeVarbit(packet);
		} else if (type == MusicPatchInfo.aClass22_311) {
			InterfacePackets.accessMask(packet);
		} else if (type == Static107.aClass22_96) {
			ZonePackets.setOrigin(packet);
		} else if (type == Class4_Sub41.aClass22_306) {
			PlayerPackets.weight(packet);
		} else if (type == NativeBillboardFace.aClass22_152) {
			InterfacePackets.setMode(packet);
		} else if (type == TextureOpTile.aClass22_290) {
			EntityPackets.spotAnimation(packet);
		} else if (type == Class95_Sub3.aClass22_292) {
			InventoryPackets.full(packet);
		} else if (type == Class244.aClass22_325) {
			ChatPackets.privateEcho(packet);
		} else if (type == EffectiveVertex.aClass22_248) {
			ComponentPackets.item(packet);
		} else if (type == TextureOpFlip.aClass22_157) {
			ComponentPackets.appearance(packet);
		} else if (type == Class7.aClass22_11) {
			ComponentPackets.modelAngles(packet);
		} else if (type == Static105.aClass22_94) {
			NpcUpdates.decode(packet, PointEntity.anInt4075, true);
		} else if (type == Shadow.categoryIterator) {
			VariablePackets.largeVarp(packet);
		} else if (type == Class14.aClass22_23) {
			PlayerPackets.exchangeOffer(packet);
		} else if (type == Class111.aClass22_150) {
			ChatPackets.privateMessage(packet);
		} else if (type == Class4_Sub6_Sub24.aClass22_212) {
			EntityPackets.npcSequence(packet);
		} else if (type == Isaac.aClass22_72) {
			SocialPackets.ignoreList(packet);
			return true;
		} else if (type == Class259.aClass22_328) {
			ChatPackets.clanQuickChat(packet);
		} else if (type == NamedFileReference.aClass22_300) {
			EntityPackets.resetSequences();
		} else if (type == Class4_Sub37.aClass22_251) {
			CameraPackets.reset(packet);
		} else if (type == CacheableNode.aClass22_277) {
			SocialPackets.clanChannel(packet);
			return true;
		} else if (type == Class4_Sub41.aClass22_307) {
			VariablePackets.reset();
		} else if (type == CacheableNodeQueue.aClass22_196) {
			ComponentPackets.model(packet);
		} else if (type == Static433.aClass22_327) {
			ComponentPackets.localPlayer(packet);
		} else if (type == FloTypeList.aClass22_173) {
			CameraPackets.lookAt(packet);
		} else if (type == TextureOpMonochromeEdgeDetector.aClass22_316) {
			SocialPackets.loading();
			return true;
		} else if (type == MusicPatchInfo.aClass22_310) {
			SocialPackets.ignoreEntry(packet);
			return true;
		} else if (type == Class21.aClass22_33) {
			PlayerPackets.energy(packet);
			return true;
		} else if (type == Static167.aClass22_144) {
			PlayerPackets.rebootTimer(packet);
			return true;
		} else if (type == Class56.aClass22_80) {
			ComponentPackets.text(packet);
		} else if (type == Class16_Sub2.aClass22_204) {
			Class4_Sub1_Sub9.method2572(Class4_Sub5.aClass21_4);
		} else if (type == IDKTypeList.aClass22_146) {
			VariablePackets.shortString(packet);
		} else if (type == EntityNodeList.IF_BUTTON8) {
			ComponentPackets.colour(packet);
		} else if (type == Ground.aClass22_332) {
			Static211.method3203();
			IdkType.aClass22_246 = null;
			return false;
		} else if (type == ParticleNode.aClass22_185) {
			ComponentPackets.sprite(packet);
		} else if (type == FileOnDisk.aClass22_194) {
			ZonePackets.enclosed(packet);
		} else if (type == EnumTypeList.aClass22_219) {
			PlayerPackets.status(packet);
		} else if (type == GpuFaceNormal.aClass22_313) {
			Class4_Sub1_Sub9.method2572(Class28.aClass21_6);
		} else if (type == ByteArrayWrapper.aClass22_51) {
			CameraPackets.resetSmooth(packet);
		} else if (type == Mesh.aClass22_164) {
			ComponentPackets.position(packet);
		} else if (type == Class4_Sub6_Sub22.aClass22_199) {
			AudioPackets.synth(packet);
		} else if (type == GlRenderList.aClass22_63) {
			Class4_Sub1_Sub9.method2572(Static410.aClass21_15);
		} else if (type == Js5GroupLoader.aClass22_269) {
			Class4_Sub1_Sub9.method2572(Class25.aClass21_5);
		} else if (type == Static45.aClass22_49) {
			CameraPackets.moveTo(packet);
		} else if (type == GlBitBuffer.aClass22_129) {
			AudioPackets.vorbis(packet);
		} else if (type == CursorTypeList.aClass22_236) {
			Class4_Sub1_Sub9.method2572(Js5ResourceRequest.aClass21_11);
		} else if (type == Class9_Sub3.aClass22_71) {
			NpcUpdates.decode(packet, PointEntity.anInt4075, false);
		} else if (type == BillowNoiseGenerator.aClass22_263) {
			ComponentPackets.hidden(packet);
		} else if (type == MapSpriteTypeList.aClass22_331) {
			SocialPackets.clanMember(packet);
			return true;
		} else if (type == Static1.aClass22_1) {
			Class4_Sub1_Sub9.method2572(NPCTypeList.aClass21_14);
		} else if (type == EnvironmentContext.aClass22_273) {
			Class4_Sub1_Sub9.method2572(Static179.aClass21_10);
		} else if (type == Static214.aClass22_178) {
			InterfacePackets.targetParameter(packet);
		} else if (type == Class225.aClass22_293) {
			VariablePackets.longString(packet);
		} else if (type == Static277.aClass22_231) {
			SystemPackets.settings(packet);
		} else if (type == Class6.aClass22_253) {
			ZonePackets.clear(packet);
		} else if (type == StructTypeList.aClass22_95) {
			ComponentPackets.npcHead(packet);
		} else if (type == SimpleMouseLog.aClass22_46) {
			ChatPackets.gameMessage(packet);
			return true;
		} else if (type == ModeWhere.aClass22_287) {
			AudioPackets.stopVorbis();
		} else if (type == OggOtherStream.aClass22_266) {
			Class4_Sub1_Sub9.method2572(StructTypeList.aClass21_7);
		} else if (type == Class136.aClass22_192) {
			InterfacePackets.closeSub(packet);
		} else if (type == StructType.aClass22_278) {
			ZonePackets.animateLocation(packet);
		} else if (type == GlRectangleTexture.STELLAR_DAWN) {
			CameraPackets.shake(packet);
		} else if (type == JavaBillboardFace.aClass22_175) {
			Class4_Sub1_Sub9.method2572(MaterialType.aClass21_16);
		} else if (type == NamedFileReference.aClass22_301) {
			PlayerPackets.activity(packet);
			return true;
		} else if (type == CursorTypeList.aClass22_235) {
			SystemPackets.reverseDns(packet);
		} else if (type == Class4_Sub45.aClass22_335) {
			PlayerPackets.chatFilter(packet);
		} else if (type == MECTypeList.aClass22_249) {
			SystemPackets.reflectionCheck(packet);
		} else if (type == TextureOperation.CONTAINER_MAP) {
			VariablePackets.smallInteger(packet);
		} else if (type == ReflectiveRipplingWaterEffect.aClass22_16) {
			SystemPackets.randomData(packet);
		} else if (type == MemoryPool.aClass22_214) {
			ComponentPackets.packedValue(packet);
		} else if (type == CursorType.aClass22_101) {
			Class4_Sub1_Sub9.method2572(QuickChatValueType.aClass21_9);
		} else if (type == GameCanvas.aClass22_284) {
			InterfacePackets.moveSub(packet);
		} else if (type == Static433.aClass22_326) {
			ChatPackets.clanMessage(packet);
		} else {
			Class64_Sub1.method1654(null, "T1 - " + InboundPackets.opcode(type) + ","
					+ InboundPackets.opcode(Static380.aClass22_294) + ","
					+ InboundPackets.opcode(Class190.aClass22_257) + " - " + PointEntity.anInt4075);
			BasType.method3639();
			return true;
		}
		IdkType.aClass22_246 = null;
		return true;
	}
}
