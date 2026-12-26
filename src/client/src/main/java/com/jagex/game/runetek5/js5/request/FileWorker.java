package com.jagex.game.runetek5.js5.request;
import com.jagex.game.runetek5.client.scene.SceneTileEntities;

import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;


import com.jagex.game.runetek5.js5.Js5MasterIndex;

import java.io.IOException;
import java.net.Socket;
import org.openrs2.deob.annotation.Pc;


import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.deob.Class65;
import com.jagex.game.runetek5.deob.Static133;
import com.jagex.game.runetek5.entity.PathingEntity;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.deob.Class145_Sub1;
import com.jagex.game.runetek5.deob.Class196;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.config.mapsprite.MapSpriteType;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageTypeList;
import com.jagex.game.runetek5.cache.node.StringNode;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.deob.Class26;
import com.jagex.game.runetek5.toolkit.opengl.effect.ReflectiveRipplingWaterEffect;
import com.jagex.game.runetek5.graphics.model.particle.ParticleNode;
import com.jagex.game.runetek5.config.npctype.NPCTypeList;
import com.jagex.game.runetek5.deob.Class105;
@OriginalClass("client!oi")
public abstract class FileWorker {

	@OriginalMember(owner = "client!oi", name = "<init>", descriptor = "()V")
	protected FileWorker() {
	}

	@OriginalMember(owner = "client!oi", name = "a", descriptor = "(II)V")
	public abstract void requestGroup(@OriginalArg(0) int arg0);

	@OriginalMember(owner = "client!oi", name = "a", descriptor = "(B)Lclient!rt;")
	public abstract Js5MasterIndex index();

	@OriginalMember(owner = "client!oi", name = "a", descriptor = "(IB)I")
	public abstract int completePercentage(@OriginalArg(0) int groupId);

	@OriginalMember(owner = "client!oi", name = "b", descriptor = "(II)[B")
	public abstract byte[] fetchgroup(@OriginalArg(1) int arg0);

@OriginalMember(owner = "client!oi", name = "c", descriptor = "[Lclient!ta;")
	public static Class65[] aClass65Array3;
@OriginalMember(owner = "client!oi", name = "a", descriptor = "(I)V")
	public static void method3510() {
		if (NPCTypeList.anInt6682 == 0) {
			return;
		}
		try {
			if (++GameShell.anInt970 > 1500) {
				if (QuickchatMessageTypeList.aClass11_5 != null) {
					QuickchatMessageTypeList.aClass11_5.method138();
					QuickchatMessageTypeList.aClass11_5 = null;
				}
				if (ParticleList.anInt4518 >= 1) {
					StringNode.anInt5302 = -5;
					NPCTypeList.anInt6682 = 0;
					return;
				}
				if (Class189.anInt5435 == Static133.anInt2755) {
					Class189.anInt5435 = ReflectiveRipplingWaterEffect.anInt154;
				} else {
					Class189.anInt5435 = Static133.anInt2755;
				}
				ParticleList.anInt4518++;
				GameShell.anInt970 = 0;
				NPCTypeList.anInt6682 = 1;
			}
			if (NPCTypeList.anInt6682 == 1) {
				Class26.aClass199_3 = Class126.aClass66_4.method1728(BufferedSocket.aString4, Class189.anInt5435);
				NPCTypeList.anInt6682 = 2;
			}
			@Pc(118) int local118;
			if (NPCTypeList.anInt6682 == 2) {
				if (Class26.aClass199_3.anInt5760 == 2) {
					throw new IOException();
				}
				if (Class26.aClass199_3.anInt5760 != 1) {
					return;
				}
				QuickchatMessageTypeList.aClass11_5 = new BufferedSocket((Socket) Class26.aClass199_3.anObject29, Class126.aClass66_4);
				Class26.aClass199_3 = null;
				QuickchatMessageTypeList.aClass11_5.method142(ParticleNode.aClass4_Sub12_Sub1_5.currentPosition, ParticleNode.aClass4_Sub12_Sub1_5.buffer);
				Class196.method4427();
				local118 = QuickchatMessageTypeList.aClass11_5.method139();
				Class196.method4427();
				if (local118 != 101) {
					StringNode.anInt5302 = local118;
					NPCTypeList.anInt6682 = 0;
					QuickchatMessageTypeList.aClass11_5.method138();
					QuickchatMessageTypeList.aClass11_5 = null;
					return;
				}
				NPCTypeList.anInt6682 = 3;
			}
			if (NPCTypeList.anInt6682 == 3 && QuickchatMessageTypeList.aClass11_5.method133() >= 2) {
				local118 = QuickchatMessageTypeList.aClass11_5.method139() << 8 | QuickchatMessageTypeList.aClass11_5.method139();
				Class105.method5279(local118);
				if (MapSpriteType.anInt1028 == -1) {
					NPCTypeList.anInt6682 = 0;
					StringNode.anInt5302 = 6;
					QuickchatMessageTypeList.aClass11_5.method138();
					QuickchatMessageTypeList.aClass11_5 = null;
				} else {
					NPCTypeList.anInt6682 = 0;
					QuickchatMessageTypeList.aClass11_5.method138();
					QuickchatMessageTypeList.aClass11_5 = null;
					Class145_Sub1.method5617();
				}
			}
		} catch (@Pc(188) IOException local188) {
			if (QuickchatMessageTypeList.aClass11_5 != null) {
				QuickchatMessageTypeList.aClass11_5.method138();
				QuickchatMessageTypeList.aClass11_5 = null;
			}
			if (ParticleList.anInt4518 >= 1) {
				NPCTypeList.anInt6682 = 0;
				StringNode.anInt5302 = -4;
			} else {
				NPCTypeList.anInt6682 = 1;
				GameShell.anInt970 = 0;
				ParticleList.anInt4518++;
				if (Static133.anInt2755 == Class189.anInt5435) {
					Class189.anInt5435 = ReflectiveRipplingWaterEffect.anInt154;
				} else {
					Class189.anInt5435 = Static133.anInt2755;
				}
			}
		}
	}
@OriginalMember(owner = "client!oi", name = "a", descriptor = "(IIBI)Lclient!r;")
	public static PathingEntity method3513(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(3) int arg2) {
		return SceneTileEntities.overheadOwner(arg1, arg0, arg2);
	}
}
