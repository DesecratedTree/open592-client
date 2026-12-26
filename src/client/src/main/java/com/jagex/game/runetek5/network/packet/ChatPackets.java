package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.cache.node.MemoryPool;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.mec.MECType;
import com.jagex.game.runetek5.config.quickchat.QuickChatCategoryType;
import com.jagex.game.runetek5.deob.Class145_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class83;
import com.jagex.game.runetek5.deob.Static308;
import com.jagex.game.runetek5.deob.Static441;
import com.jagex.game.runetek5.deob.Static45;
import com.jagex.game.runetek5.graphics.shader.Texture3DShaderGL;
import com.jagex.game.runetek5.js5.request.local.LocalRequester;
import com.jagex.game.runetek5.scene.tile.Class16;
import com.jagex.game.runetek5.scene.tile.Class16_Sub1_Sub1;

final class ChatPackets {
	private ChatPackets() {
	}

	static void quickChat(Class4_Sub12_Sub1 packet) {
		String local251;
		boolean local206 = packet.method2490() == 1;
		String local210 = packet.method2537();
		String local212 = local210;
		if (local206) {
			local212 = packet.method2537();
		}
		int local224 = packet.method2490();
		int local228 = packet.method2536();
		boolean local230 = false;
		if (local224 <= 1 && ParticleList.method3549(local212)) {
			local230 = true;
		}
		if (!local230 && Texture3DShaderGL.anInt1373 == 0) {
			local251 = Class145_Sub1.aClass81_2.method2258(local228).method234(packet);
			if (local224 == 2) {
				LocalRequester.method5438(local228, "<img=1>" + local212, local251, null, 0, "<img=1>" + local210, 25);
			} else if (local224 == 1) {
				LocalRequester.method5438(local228, "<img=0>" + local212, local251, null, 0, "<img=0>" + local210, 25);
			} else {
				LocalRequester.method5438(local228, local212, local251, null, 0, local210, 25);
			}
		}
	}

	static void privateQuickChatEcho(Class4_Sub12_Sub1 packet) {
		String local813 = packet.method2537();
		int local70 = packet.method2536();
		String local212 = Class145_Sub1.aClass81_2.method2258(local70).method234(packet);
		LocalRequester.method5438(local70, local813, local212, null, 0, local813, 19);
	}

	static void privateQuickChat(Class4_Sub12_Sub1 packet) {
		boolean local206 = packet.method2490() == 1;
		String local210 = packet.method2537();
		String local212 = local210;
		if (local206) {
			local212 = packet.method2537();
		}
		long local1252 = packet.method2536();
		long local1257 = packet.method2493();
		int local1263 = packet.method2490();
		int local1267 = packet.method2536();
		long local1273 = local1257 + (local1252 << 32);
		boolean local1275 = false;
		int local1277 = 0;
		while (true) {
			if (local1277 >= 100) {
				if (local1263 <= 1 && ParticleList.method3549(local212)) {
					local1275 = true;
				}
				break;
			}
			if (QuickChatCategoryType.aLongArray7[local1277] == local1273) {
				local1275 = true;
				break;
			}
			local1277++;
		}
		if (!local1275 && Texture3DShaderGL.anInt1373 == 0) {
			QuickChatCategoryType.aLongArray7[Skybox.anInt6719] = local1273;
			Skybox.anInt6719 = (Skybox.anInt6719 + 1) % 100;
			String local1324 = Class145_Sub1.aClass81_2.method2258(local1267).method234(packet);
			if (local1263 == 2) {
				LocalRequester.method5438(local1267, "<img=1>" + local212, local1324, null, 0, "<img=1>" + local210, 18);
			} else if (local1263 == 1) {
				LocalRequester.method5438(local1267, "<img=0>" + local212, local1324, null, 0, "<img=0>" + local210, 18);
			} else {
				LocalRequester.method5438(local1267, local212, local1324, null, 0, local210, 18);
			}
		}
	}

	static void publicChat(Class4_Sub12_Sub1 packet) {
		String local1747;
		boolean local206 = packet.method2490() == 1;
		String local210 = packet.method2537();
		String local212 = local210;
		if (local206) {
			local212 = packet.method2537();
		}
		int local224 = packet.method2490();
		boolean local1713 = false;
		if (local224 <= 1) {
			if (Class16.aBoolean628 && !MemoryPool.aBoolean443 || Static308.aBoolean486) {
				local1713 = true;
			} else if (local224 <= 1 && ParticleList.method3549(local212)) {
				local1713 = true;
			}
		}
		if (!local1713 && Texture3DShaderGL.anInt1373 == 0) {
			local1747 = Class16_Sub1_Sub1.method297(MECType.method3776(packet));
			if (local224 == 2) {
				LocalRequester.method5438(-1, "<img=1>" + local212, local1747, null, 0, "<img=1>" + local210, 24);
			} else if (local224 == 1) {
				LocalRequester.method5438(-1, "<img=0>" + local212, local1747, null, 0, "<img=0>" + local210, 24);
			} else {
				LocalRequester.method5438(-1, local212, local1747, null, 0, local210, 24);
			}
		}
	}

	static void privateEcho(Class4_Sub12_Sub1 packet) {
		String local813 = packet.method2537();
		String local210 = Class16_Sub1_Sub1.method297(MECType.method3776(packet));
		Class83.method2268(0, 6, local210, local813, local813);
	}

	static void privateMessage(Class4_Sub12_Sub1 packet) {
		boolean local206 = packet.method2490() == 1;
		String local210 = packet.method2537();
		String local212 = local210;
		if (local206) {
			local212 = packet.method2537();
		}
		long local1252 = packet.method2536();
		long local1257 = packet.method2493();
		int local1263 = packet.method2490();
		long local3544 = (local1252 << 32) + local1257;
		boolean local3546 = false;
		int local3138 = 0;
		while (true) {
			if (local3138 >= 100) {
				if (local1263 <= 1) {
					if (Class16.aBoolean628 && !MemoryPool.aBoolean443 || Static308.aBoolean486) {
						local3546 = true;
					} else if (ParticleList.method3549(local212)) {
						local3546 = true;
					}
				}
				break;
			}
			if (local3544 == QuickChatCategoryType.aLongArray7[local3138]) {
				local3546 = true;
				break;
			}
			local3138++;
		}
		if (!local3546 && Texture3DShaderGL.anInt1373 == 0) {
			QuickChatCategoryType.aLongArray7[Skybox.anInt6719] = local3544;
			Skybox.anInt6719 = (Skybox.anInt6719 + 1) % 100;
			String local3605 = Class16_Sub1_Sub1.method297(MECType.method3776(packet));
			if (local1263 == 2) {
				LocalRequester.method5438(-1, "<img=1>" + local212, local3605, null, 0, "<img=1>" + local210, 7);
			} else if (local1263 == 1) {
				LocalRequester.method5438(-1, "<img=0>" + local212, local3605, null, 0, "<img=0>" + local210, 7);
			} else {
				LocalRequester.method5438(-1, local212, local3605, null, 0, local210, 3);
			}
		}
	}

	static void clanQuickChat(Class4_Sub12_Sub1 packet) {
		boolean local206 = packet.method2490() == 1;
		String local210 = packet.method2537();
		String local212 = local210;
		if (local206) {
			local212 = packet.method2537();
		}
		long local1252 = packet.method2501();
		long local1257 = packet.method2536();
		long local3817 = packet.method2493();
		int local2494 = packet.method2490();
		int local2648 = packet.method2536();
		long local3832 = (local1257 << 32) + local3817;
		boolean local3834 = false;
		int local3836 = 0;
		while (true) {
			if (local3836 >= 100) {
				if (local2494 <= 1 && ParticleList.method3549(local212)) {
					local3834 = true;
				}
				break;
			}
			if (QuickChatCategoryType.aLongArray7[local3836] == local3832) {
				local3834 = true;
				break;
			}
			local3836++;
		}
		if (!local3834 && Texture3DShaderGL.anInt1373 == 0) {
			QuickChatCategoryType.aLongArray7[Skybox.anInt6719] = local3832;
			Skybox.anInt6719 = (Skybox.anInt6719 + 1) % 100;
			String local3889 = Class145_Sub1.aClass81_2.method2258(local2648).method234(packet);
			if (local2494 == 2) {
				LocalRequester.method5438(local2648, "<img=1>" + local212, local3889, Static45.method766(local1252), 0, "<img=1>" + local210, 20);
			} else if (local2494 == 1) {
				LocalRequester.method5438(local2648, "<img=0>" + local212, local3889, Static45.method766(local1252), 0, "<img=0>" + local210, 20);
			} else {
				LocalRequester.method5438(local2648, local212, local3889, Static45.method766(local1252), 0, local210, 20);
			}
		}
	}

	static void gameMessage(Class4_Sub12_Sub1 packet) {
		int local327 = packet.method2506();
		int local70 = packet.method2529();
		int local335 = packet.method2490();
		String local535 = "";
		String local2080 = local535;
		if ((local335 & 0x1) != 0) {
			local535 = packet.method2537();
			if ((local335 & 0x2) == 0) {
				local2080 = local535;
			} else {
				local2080 = packet.method2537();
			}
		}
		String local1747 = packet.method2537();
		if (local327 == 99) {
			Static441.method5568(local1747);
		} else if (local2080.equals("") || !ParticleList.method3549(local2080)) {
			Class83.method2268(local70, local327, local1747, local535, local2080);
		} else {
			IdkType.aClass22_246 = null;
			return;
		}
		IdkType.aClass22_246 = null;
	}

	static void clanMessage(Class4_Sub12_Sub1 packet) {
		boolean local206 = packet.method2490() == 1;
		String local210 = packet.method2537();
		String local212 = local210;
		if (local206) {
			local212 = packet.method2537();
		}
		long local1252 = packet.method2501();
		long local1257 = packet.method2536();
		long local3817 = packet.method2493();
		int local2494 = packet.method2490();
		long local6247 = (local1257 << 32) + local3817;
		boolean local6249 = false;
		int local6251 = 0;
		while (true) {
			if (local6251 >= 100) {
				if (local2494 <= 1) {
					if (Class16.aBoolean628 && !MemoryPool.aBoolean443 || Static308.aBoolean486) {
						local6249 = true;
					} else if (ParticleList.method3549(local212)) {
						local6249 = true;
					}
				}
				break;
			}
			if (local6247 == QuickChatCategoryType.aLongArray7[local6251]) {
				local6249 = true;
				break;
			}
			local6251++;
		}
		if (!local6249 && Texture3DShaderGL.anInt1373 == 0) {
			QuickChatCategoryType.aLongArray7[Skybox.anInt6719] = local6247;
			Skybox.anInt6719 = (Skybox.anInt6719 + 1) % 100;
			String local6311 = Class16_Sub1_Sub1.method297(MECType.method3776(packet));
			if (local2494 == 2 || local2494 == 3) {
				LocalRequester.method5438(-1, "<img=1>" + local212, local6311, Static45.method766(local1252), 0, "<img=1>" + local210, 9);
			} else if (local2494 == 1) {
				LocalRequester.method5438(-1, "<img=0>" + local212, local6311, Static45.method766(local1252), 0, "<img=0>" + local210, 9);
			} else {
				LocalRequester.method5438(-1, local212, local6311, Static45.method766(local1252), 0, local210, 9);
			}
		}
	}
}
