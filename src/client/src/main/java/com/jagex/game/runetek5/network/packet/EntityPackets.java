package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.EnvironmentSampler;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTiledSprite;
import com.jagex.game.runetek5.config.rsinterface.HookRequest;
import com.jagex.game.runetek5.config.sequence.SeqType;
import com.jagex.game.runetek5.config.sequence.spot.SpotAnimationType;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Class38;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub2;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.deob.Class50_Sub1;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Game;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.deob.Static283;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.entity.PositionedGfx;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.entity.gameobject.SceneLocEntity;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.graphics.texture.Class6;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.graphics.texture.water.Static267;
import com.jagex.game.runetek5.js5.Js5MasterIndex;
import com.jagex.game.runetek5.toolkit.opengl.OpenGLTextureCache;

final class EntityPackets {
	private EntityPackets() {
	}

	static void hintArrow(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2490();
		int local70 = local327 >> 5;
		int local335 = local327 & 0x1F;
		if (local335 == 0) {
			Class183.aClass38Array1[local70] = null;
			IdkType.aClass22_246 = null;
			return;
		}
		Class38 local610 = new Class38();
		local610.anInt891 = local335;
		local610.anInt886 = packet.method2490();
		if (local610.anInt886 >= 0 && local610.anInt886 < TextureOpTiledSprite.aClass57Array3.length) {
			if (local610.anInt891 == 1 || local610.anInt891 == 10) {
				local610.anInt885 = packet.method2536();
				packet.currentPosition += 6;
			} else if (local610.anInt891 >= 2 && local610.anInt891 <= 6) {
				if (local610.anInt891 == 2) {
					local610.anInt894 = 64;
					local610.anInt892 = 64;
				}
				if (local610.anInt891 == 3) {
					local610.anInt894 = 64;
					local610.anInt892 = 0;
				}
				if (local610.anInt891 == 4) {
					local610.anInt894 = 64;
					local610.anInt892 = 128;
				}
				if (local610.anInt891 == 5) {
					local610.anInt894 = 0;
					local610.anInt892 = 64;
				}
				if (local610.anInt891 == 6) {
					local610.anInt894 = 128;
					local610.anInt892 = 64;
				}
				local610.anInt891 = 2;
				local610.anInt887 = packet.method2490();
				local610.anInt892 += packet.method2536() - Class50_Sub1.anInt3453 << 7;
				local610.anInt894 += packet.method2536() - OpenGLTextureCache.anInt1771 << 7;
				local610.anInt895 = packet.method2490();
				local610.anInt889 = packet.method2536();
			}
			local610.anInt888 = packet.method2536();
			if (local610.anInt888 == 65535) {
				local610.anInt888 = -1;
			}
			Class183.aClass38Array1[local70] = local610;
		}
		IdkType.aClass22_246 = null;
	}

	static void players(Class4_Sub12_Sub1 packet) {
		Game.method2942(packet, PointEntity.anInt4075);
	}

	static void spotAnimation(Class4_Sub12_Sub1 packet) {
		int local1267;
		int local1263;
		int local1277;
		boolean local2152;
		int local2473;
		int local2494;
		int local2648;
		int local3138;
		int local327 = packet.method2538();
		int local70 = packet.method2548();
		int local335 = packet.method2510();
		int local224 = packet.method2548();
		int local228 = packet.method2520();
		boolean local230 = (local228 & 0x80) != 0;
		if (local335 >> 30 == 0) {
			SpotAnimationType local2515;
			SeqType local2573;
			SpotAnimationType local2520;
			SeqType local2535;
			SeqType local2541;
			if (local335 >> 29 != 0) {
				local2473 = local335 & 0xFFFF;
				NPCEntity local2477 = Class93.aClass16_Sub1_Sub5_Sub2Array1[local2473];
				if (local2477 != null) {
					if (local70 == 65535) {
						local70 = -1;
					}
					local2152 = true;
					local2494 = local230 ? local2477.anInt6045 : local2477.anInt6029;
					if (local70 != -1 && local2494 != -1) {
						if (local70 == local2494) {
							local2515 = Js5MasterIndex.aClass194_2.method4421(local70);
							if (local2515.replay && local2515.sequenceId != -1) {
								local2573 = SceneLocEntity.aClass55_1.method1397(local2515.sequenceId);
								local1277 = local2573.loopType;
								if (local1277 == 0 || local1277 == 2) {
									local2152 = false;
								} else if (local1277 == 1) {
									local2152 = true;
								}
							}
						} else {
							local2515 = Js5MasterIndex.aClass194_2.method4421(local70);
							local2520 = Js5MasterIndex.aClass194_2.method4421(local2494);
							if (local2515.sequenceId != -1 && local2520.sequenceId != -1) {
								local2535 = SceneLocEntity.aClass55_1.method1397(local2515.sequenceId);
								local2541 = SceneLocEntity.aClass55_1.method1397(local2520.sequenceId);
								if (local2541.priority > local2535.priority) {
									local2152 = false;
								}
							}
						}
					}
					if (local2152) {
						if (local230) {
							local2477.anInt6022 = 0;
							local2477.anInt6066 = local327 + Shadow.anInt5323;
							local2477.anInt6053 = local224;
							local2477.anInt6069 = 1;
							local2477.anInt6062 = 0;
							local2477.anInt6056 = local228 & 0x7;
							local2477.anInt6045 = local70;
							if (local2477.anInt6066 > Shadow.anInt5323) {
								local2477.anInt6022 = -1;
							}
							if (local2477.anInt6045 != -1 && Shadow.anInt5323 == local2477.anInt6066) {
								local2648 = Js5MasterIndex.aClass194_2.method4421(local2477.anInt6045).sequenceId;
								if (local2648 != -1) {
									local2573 = SceneLocEntity.aClass55_1.method1397(local2648);
									if (local2573 != null && local2573.durations != null) {
										Class4_Sub1_Sub2.method156(local2477.anInt6893, 0, local2477.aByte82, local2477.anInt6892, local2573, false);
									}
								}
							}
						} else {
							local2477.anInt6014 = local224;
							local2477.anInt6027 = 0;
							local2477.anInt6083 = 1;
							local2477.anInt6029 = local70;
							local2477.anInt6017 = local228 & 0x7;
							local2477.anInt6057 = local327 + Shadow.anInt5323;
							local2477.anInt6033 = 0;
							if (local2477.anInt6057 > Shadow.anInt5323) {
								local2477.anInt6027 = -1;
							}
							if (local2477.anInt6029 != -1 && Shadow.anInt5323 == local2477.anInt6057) {
								local2648 = Js5MasterIndex.aClass194_2.method4421(local2477.anInt6029).sequenceId;
								if (local2648 != -1) {
									local2573 = SceneLocEntity.aClass55_1.method1397(local2648);
									if (local2573 != null && local2573.durations != null) {
										Class4_Sub1_Sub2.method156(local2477.anInt6893, 0, local2477.aByte82, local2477.anInt6892, local2573, false);
									}
								}
							}
						}
					}
				}
			} else if (local335 >> 28 != 0) {
				local2473 = local335 & 0xFFFF;
				PlayerEntity local2773;
				if (Class6.anInt5452 == local2473) {
					local2773 = Static1.aClass16_Sub1_Sub5_Sub1_1;
				} else {
					local2773 = Static267.aClass16_Sub1_Sub5_Sub1Array1[local2473];
				}
				if (local2773 != null) {
					if (local70 == 65535) {
						local70 = -1;
					}
					local2152 = true;
					local2494 = local230 ? local2773.anInt6045 : local2773.anInt6029;
					if (local70 != -1 && local2494 != -1) {
						if (local70 == local2494) {
							local2515 = Js5MasterIndex.aClass194_2.method4421(local70);
							if (local2515.replay && local2515.sequenceId != -1) {
								local2573 = SceneLocEntity.aClass55_1.method1397(local2515.sequenceId);
								local1277 = local2573.loopType;
								if (local1277 == 0 || local1277 == 2) {
									local2152 = false;
								} else if (local1277 == 1) {
									local2152 = true;
								}
							}
						} else {
							local2515 = Js5MasterIndex.aClass194_2.method4421(local70);
							local2520 = Js5MasterIndex.aClass194_2.method4421(local2494);
							if (local2515.sequenceId != -1 && local2520.sequenceId != -1) {
								local2535 = SceneLocEntity.aClass55_1.method1397(local2515.sequenceId);
								local2541 = SceneLocEntity.aClass55_1.method1397(local2520.sequenceId);
								if (local2541.priority > local2535.priority) {
									local2152 = false;
								}
							}
						}
					}
					if (local2152) {
						if (local230) {
							local2773.anInt6056 = local228 & 0x7;
							local2773.anInt6045 = local70;
							local2773.anInt6053 = local224;
							local2773.anInt6069 = 1;
							local2773.anInt6066 = local327 + Shadow.anInt5323;
							local2773.anInt6022 = 0;
							local2773.anInt6062 = 0;
							if (local2773.anInt6045 == 65535) {
								local2773.anInt6045 = -1;
							}
							if (local2773.anInt6066 > Shadow.anInt5323) {
								local2773.anInt6022 = -1;
							}
							if (local2773.anInt6045 != -1 && local2773.anInt6066 == Shadow.anInt5323) {
								local2648 = Js5MasterIndex.aClass194_2.method4421(local2773.anInt6045).sequenceId;
								if (local2648 != -1) {
									local2573 = SceneLocEntity.aClass55_1.method1397(local2648);
									if (local2573 != null && local2573.durations != null) {
										Class4_Sub1_Sub2.method156(local2773.anInt6893, 0, local2773.aByte82, local2773.anInt6892, local2573, local2773 == Static1.aClass16_Sub1_Sub5_Sub1_1);
									}
								}
							}
						} else {
							local2773.anInt6017 = local228 & 0x7;
							local2773.anInt6033 = 0;
							local2773.anInt6014 = local224;
							local2773.anInt6083 = 1;
							local2773.anInt6029 = local70;
							local2773.anInt6057 = Shadow.anInt5323 + local327;
							local2773.anInt6027 = 0;
							if (local2773.anInt6029 == 65535) {
								local2773.anInt6029 = -1;
							}
							if (local2773.anInt6057 > Shadow.anInt5323) {
								local2773.anInt6027 = -1;
							}
							if (local2773.anInt6029 != -1 && local2773.anInt6057 == Shadow.anInt5323) {
								local2648 = Js5MasterIndex.aClass194_2.method4421(local2773.anInt6029).sequenceId;
								if (local2648 != -1) {
									local2573 = SceneLocEntity.aClass55_1.method1397(local2648);
									if (local2573 != null && local2573.durations != null) {
										Class4_Sub1_Sub2.method156(local2773.anInt6893, 0, local2773.aByte82, local2773.anInt6892, local2573, Static1.aClass16_Sub1_Sub5_Sub1_1 == local2773);
									}
								}
							}
						}
					}
				}
			}
		} else {
			local2473 = local335 >> 28 & 0x3;
			local1263 = (local335 >> 14 & 0x3FFF) - Class50_Sub1.anInt3453;
			local1267 = (local335 & 0x3FFF) - OpenGLTextureCache.anInt1771;
			if (local1263 >= 0 && local1267 >= 0 && GLBillowTextureData.anInt5666 > local1263 && Static283.anInt5187 > local1267) {
				local2494 = local1263 * 128 + 64;
				local2648 = local1267 * 128 + 64;
				local3138 = local2473;
				if (local2473 < 3 && EnvironmentSampler.method3229(local1263, local1267)) {
					local3138 = local2473 + 1;
				}
				SpotAnimation local3173 = new SpotAnimation(local70, 0, Shadow.anInt5323, local2473, local3138, local2494, BufferedSocket.method135(local2494, local2473, local2648) - local224, local2648, local1263, local1263, local1267, local1267, local228);
				HookRequest.aClass183_36.method4137(new PositionedGfx(local3173));
			}
		}
	}

	static void npcSequence(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2538();
		int local70 = packet.method2520();
		int local335 = packet.method2538();
		NPCEntity local3691 = Class93.aClass16_Sub1_Sub5_Sub2Array1[local327];
		if (local3691 != null) {
			Class4_Sub7.method632(local335, local70, local3691);
		}
	}

	static void resetSequences() {
		int local70;
		int local327;
		for (local327 = 0; local327 < Static267.aClass16_Sub1_Sub5_Sub1Array1.length; local327++) {
			if (Static267.aClass16_Sub1_Sub5_Sub1Array1[local327] != null) {
				Static267.aClass16_Sub1_Sub5_Sub1Array1[local327].anInt6021 = -1;
			}
		}
		for (local70 = 0; local70 < Class93.aClass16_Sub1_Sub5_Sub2Array1.length; local70++) {
			if (Class93.aClass16_Sub1_Sub5_Sub2Array1[local70] != null) {
				Class93.aClass16_Sub1_Sub5_Sub2Array1[local70].anInt6021 = -1;
			}
		}
	}
}
