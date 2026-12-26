package com.jagex.game.runetek5.network.packet;

import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.config.identitykit.IdkType;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteType;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub12;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub26;
import com.jagex.game.runetek5.config.param.ParamTypeList;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class15;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub17;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub6_Sub2;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub9;
import com.jagex.game.runetek5.deob.Class4_Sub43;
import com.jagex.game.runetek5.deob.Class4_Sub9;
import com.jagex.game.runetek5.deob.Class83;
import com.jagex.game.runetek5.deob.Class95_Sub2;
import com.jagex.game.runetek5.deob.FluType;
import com.jagex.game.runetek5.deob.Static102;
import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.deob.Static433;
import com.jagex.game.runetek5.deob.Static57;
import com.jagex.game.runetek5.graphics.NativeBillboardFace;
import com.jagex.game.runetek5.graphics.model.Mesh;
import com.jagex.game.runetek5.graphics.model.Model;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.graphics.shader.Class267;
import com.jagex.game.runetek5.graphics.texture.Class4_Sub10;
import com.jagex.game.runetek5.graphics.texture.Class79;
import com.jagex.game.runetek5.graphics.texture.water.GLBillowTextureData;
import com.jagex.game.runetek5.scene.Class103;
import com.jagex.game.runetek5.sound.jagtheora.MusicPatch;
import com.jagex.game.runetek5.toolkit.opengl.EffectManagerGL;
import com.jagex.game.runetek5.toolkit.opengl.effect.Class9;

final class SocialPackets {
	private SocialPackets() {
	}

	static void friends(Class4_Sub12_Sub1 packet) {
		String local212;
		boolean local206;
		String local210;
		int local224;
		int local228;
		String local251;
		int local335;
		int local1263;
		String local1747;
		String local2080;
		boolean local1858;
		boolean local2152;
		while (packet.currentPosition < PointEntity.anInt4075) {
			local206 = packet.method2490() == 1;
			local210 = packet.method2537();
			local212 = packet.method2537();
			local224 = packet.method2536();
			local228 = packet.method2490();
			local1747 = "";
			local1858 = false;
			if (local224 > 0) {
				local1747 = packet.method2537();
				local1858 = packet.method2490() == 1;
			}
			for (local1263 = 0; local1263 < Class4_Sub10.anInt2346; local1263++) {
				if (local206) {
					if (local212.equals(Mesh.aStringArray14[local1263])) {
						Mesh.aStringArray14[local1263] = local210;
						local210 = null;
						Static57.aStringArray6[local1263] = local212;
						break;
					}
				} else if (local210.equals(Mesh.aStringArray14[local1263])) {
					if (Class9.anIntArray536[local1263] != local224) {
						Class9.anIntArray536[local1263] = local224;
						if (local224 > 0) {
							Class83.method2268(0, 5, local210 + Class4_Sub6_Sub12.aClass83_54.method2267(NativeBillboardFace.anInt3423), "", "");
						}
						if (local224 == 0) {
							Class83.method2268(0, 5, local210 + FluType.aClass83_125.method2267(NativeBillboardFace.anInt3423), "", "");
						}
					}
					Static57.aStringArray6[local1263] = local212;
					Static433.aStringArray38[local1263] = local1747;
					Class4_Sub6_Sub26.anIntArray339[local1263] = local228;
					local210 = null;
					Class4_Sub43.aBooleanArray23[local1263] = local1858;
					break;
				}
			}
			if (local210 != null && Class4_Sub10.anInt2346 < 200) {
				Mesh.aStringArray14[Class4_Sub10.anInt2346] = local210;
				Static57.aStringArray6[Class4_Sub10.anInt2346] = local212;
				Class9.anIntArray536[Class4_Sub10.anInt2346] = local224;
				Static433.aStringArray38[Class4_Sub10.anInt2346] = local1747;
				Class4_Sub6_Sub26.anIntArray339[Class4_Sub10.anInt2346] = local228;
				Class4_Sub43.aBooleanArray23[Class4_Sub10.anInt2346] = local1858;
				Class4_Sub10.anInt2346++;
			}
		}
		Model.anInt6277 = 2;
		Class4_Sub1_Sub9.anInt3027 = MusicPatch.anInt5640;
		int local70 = Class4_Sub10.anInt2346;
		while (local70 > 0) {
			local70--;
			local206 = true;
			for (local335 = 0; local335 < local70; local335++) {
				if (Class9.anIntArray536[local335] != MapSpriteType.anInt1028 && MapSpriteType.anInt1028 == Class9.anIntArray536[local335 + 1] || Class9.anIntArray536[local335] == 0 && Class9.anIntArray536[local335 + 1] != 0) {
					local224 = Class9.anIntArray536[local335];
					Class9.anIntArray536[local335] = Class9.anIntArray536[local335 + 1];
					Class9.anIntArray536[local335 + 1] = local224;
					local2080 = Static433.aStringArray38[local335];
					Static433.aStringArray38[local335] = Static433.aStringArray38[local335 + 1];
					Static433.aStringArray38[local335 + 1] = local2080;
					local1747 = Mesh.aStringArray14[local335];
					Mesh.aStringArray14[local335] = Mesh.aStringArray14[local335 + 1];
					Mesh.aStringArray14[local335 + 1] = local1747;
					local251 = Static57.aStringArray6[local335];
					Static57.aStringArray6[local335] = Static57.aStringArray6[local335 + 1];
					Static57.aStringArray6[local335 + 1] = local251;
					local1263 = Class4_Sub6_Sub26.anIntArray339[local335];
					Class4_Sub6_Sub26.anIntArray339[local335] = Class4_Sub6_Sub26.anIntArray339[local335 + 1];
					Class4_Sub6_Sub26.anIntArray339[local335 + 1] = local1263;
					local2152 = Class4_Sub43.aBooleanArray23[local335];
					Class4_Sub43.aBooleanArray23[local335] = Class4_Sub43.aBooleanArray23[local335 + 1];
					Class4_Sub43.aBooleanArray23[local335 + 1] = local2152;
					local206 = false;
				}
			}
			if (local206) {
				break;
			}
		}
	}

	static void ignoreList(Class4_Sub12_Sub1 packet) {
		int local327;
		Component.anInt6823 = packet.method2490();
		for (local327 = 0; local327 < Component.anInt6823; local327++) {
			GLBillowTextureData.aStringArray27[local327] = packet.method2537();
			Static102.aStringArray7[local327] = packet.method2537();
			if (Static102.aStringArray7[local327].equals("")) {
				Static102.aStringArray7[local327] = GLBillowTextureData.aStringArray27[local327];
			}
			Class4_Sub1_Sub17.aStringArray26[local327] = packet.method2537();
			GpuPointLight.aStringArray11[local327] = packet.method2537();
			if (GpuPointLight.aStringArray11[local327].equals("")) {
				GpuPointLight.aStringArray11[local327] = Class4_Sub1_Sub17.aStringArray26[local327];
			}
			EffectManagerGL.aBooleanArray20[local327] = false;
		}
		IdkType.aClass22_246 = null;
		Class4_Sub1_Sub9.anInt3027 = MusicPatch.anInt5640;
	}

	static void clanChannel(Class4_Sub12_Sub1 packet) {
		int local1190;
		boolean local1858;
		int local2494;
		Class15 local4235;
		ParamTypeList.anInt6418 = MusicPatch.anInt5640;
		if (PointEntity.anInt4075 == 0) {
			Class4_Sub1_Sub6_Sub2.aString39 = null;
			IdkType.aClass22_246 = null;
			GameShell.aClass15Array2 = null;
			Class95_Sub2.anInt6410 = 0;
			Static395.aString63 = null;
			return;
		}
		Static395.aString63 = packet.method2537();
		boolean local206 = packet.method2490() == 1;
		if (local206) {
			packet.method2537();
		}
		long local4078 = packet.method2501();
		Class4_Sub1_Sub6_Sub2.aString39 = Class4_Sub9.method763(local4078);
		Class267.aByte103 = packet.method2542();
		int local224 = packet.method2490();
		if (local224 == 255) {
			IdkType.aClass22_246 = null;
			return;
		}
		Class95_Sub2.anInt6410 = local224;
		Class15[] local4104 = new Class15[100];
		for (local1190 = 0; local1190 < Class95_Sub2.anInt6410; local1190++) {
			local4104[local1190] = new Class15();
			local4104[local1190].aString8 = packet.method2537();
			local206 = packet.method2490() == 1;
			if (local206) {
				local4104[local1190].aString7 = packet.method2537();
			} else {
				local4104[local1190].aString7 = local4104[local1190].aString8;
			}
			local4104[local1190].aString6 = Class79.method4868(local4104[local1190].aString7);
			local4104[local1190].anInt272 = packet.method2536();
			local4104[local1190].aByte1 = packet.method2542();
			local4104[local1190].aString5 = packet.method2537();
			if (local4104[local1190].aString7.equals(Static1.aClass16_Sub1_Sub5_Sub1_1.aString44)) {
				Class103.aByte18 = local4104[local1190].aByte1;
			}
		}
		int local1267 = Class95_Sub2.anInt6410;
		while (local1267 > 0) {
			local1858 = true;
			local1267--;
			for (local2494 = 0; local2494 < local1267; local2494++) {
				if (local4104[local2494].aString6.compareTo(local4104[local2494 + 1].aString6) > 0) {
					local4235 = local4104[local2494];
					local4104[local2494] = local4104[local2494 + 1];
					local1858 = false;
					local4104[local2494 + 1] = local4235;
				}
			}
			if (local1858) {
				break;
			}
		}
		GameShell.aClass15Array2 = local4104;
		IdkType.aClass22_246 = null;
	}

	static void loading() {
		IdkType.aClass22_246 = null;
		Class4_Sub1_Sub9.anInt3027 = MusicPatch.anInt5640;
		Model.anInt6277 = 1;
	}

	static void ignoreEntry(Class4_Sub12_Sub1 packet) {
		int local2473;
		int local327 = packet.method2490();
		boolean local4427 = (local327 & 0x1) == 1;
		String local212 = packet.method2537();
		String local535 = packet.method2537();
		if (local535.equals("")) {
			local535 = local212;
		}
		String local2080 = packet.method2537();
		String local1747 = packet.method2537();
		if (local1747.equals("")) {
			local1747 = local2080;
		}
		if (local4427) {
			for (local2473 = 0; local2473 < Component.anInt6823; local2473++) {
				if (Static102.aStringArray7[local2473].equals(local1747)) {
					GLBillowTextureData.aStringArray27[local2473] = local212;
					Static102.aStringArray7[local2473] = local535;
					Class4_Sub1_Sub17.aStringArray26[local2473] = local2080;
					GpuPointLight.aStringArray11[local2473] = local1747;
					break;
				}
			}
		} else {
			GLBillowTextureData.aStringArray27[Component.anInt6823] = local212;
			Static102.aStringArray7[Component.anInt6823] = local535;
			Class4_Sub1_Sub17.aStringArray26[Component.anInt6823] = local2080;
			GpuPointLight.aStringArray11[Component.anInt6823] = local1747;
			EffectManagerGL.aBooleanArray20[Component.anInt6823] = (local327 & 0x2) == 2;
			Component.anInt6823++;
		}
		IdkType.aClass22_246 = null;
		Class4_Sub1_Sub9.anInt3027 = MusicPatch.anInt5640;
	}

	static void clanMember(Class4_Sub12_Sub1 packet) {
		String local210;
		String local251;
		int local1267;
		int local2473;
		int local2494;
		Class15 local4235;
		String local813 = packet.method2537();
		boolean local1411 = packet.method2490() == 1;
		if (local1411) {
			local210 = packet.method2537();
		} else {
			local210 = local813;
		}
		int local224 = packet.method2536();
		byte local5040 = packet.method2542();
		boolean local230 = false;
		if (local5040 == -128) {
			local230 = true;
		}
		if (local230) {
			if (Class95_Sub2.anInt6410 == 0) {
				IdkType.aClass22_246 = null;
				return;
			}
			for (local2473 = 0; Class95_Sub2.anInt6410 > local2473 && (!GameShell.aClass15Array2[local2473].aString7.equals(local210) || GameShell.aClass15Array2[local2473].anInt272 != local224); local2473++) {
			}
			if (local2473 < Class95_Sub2.anInt6410) {
				while (local2473 < Class95_Sub2.anInt6410 - 1) {
					GameShell.aClass15Array2[local2473] = GameShell.aClass15Array2[local2473 + 1];
					local2473++;
				}
				Class95_Sub2.anInt6410--;
				GameShell.aClass15Array2[Class95_Sub2.anInt6410] = null;
			}
		} else {
			local251 = packet.method2537();
			local4235 = new Class15();
			local4235.aString8 = local813;
			local4235.aString7 = local210;
			local4235.aString6 = Class79.method4868(local4235.aString7);
			local4235.aByte1 = local5040;
			local4235.anInt272 = local224;
			local4235.aString5 = local251;
			for (local1267 = Class95_Sub2.anInt6410 - 1; local1267 >= 0; local1267--) {
				local2494 = GameShell.aClass15Array2[local1267].aString6.compareTo(local4235.aString6);
				if (local2494 == 0) {
					GameShell.aClass15Array2[local1267].anInt272 = local224;
					GameShell.aClass15Array2[local1267].aByte1 = local5040;
					GameShell.aClass15Array2[local1267].aString5 = local251;
					if (local210.equals(Static1.aClass16_Sub1_Sub5_Sub1_1.aString44)) {
						Class103.aByte18 = local5040;
					}
					ParamTypeList.anInt6418 = MusicPatch.anInt5640;
					IdkType.aClass22_246 = null;
					return;
				}
				if (local2494 < 0) {
					break;
				}
			}
			if (Class95_Sub2.anInt6410 >= GameShell.aClass15Array2.length) {
				IdkType.aClass22_246 = null;
				return;
			}
			for (local2494 = Class95_Sub2.anInt6410 - 1; local2494 > local1267; local2494--) {
				GameShell.aClass15Array2[local2494 + 1] = GameShell.aClass15Array2[local2494];
			}
			if (Class95_Sub2.anInt6410 == 0) {
				GameShell.aClass15Array2 = new Class15[100];
			}
			GameShell.aClass15Array2[local1267 + 1] = local4235;
			Class95_Sub2.anInt6410++;
			if (local210.equals(Static1.aClass16_Sub1_Sub5_Sub1_1.aString44)) {
				Class103.aByte18 = local5040;
			}
		}
		IdkType.aClass22_246 = null;
		ParamTypeList.anInt6418 = MusicPatch.anInt5640;
	}
}
