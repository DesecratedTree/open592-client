package com.jagex.game.runetek5.deob;
import com.jagex.game.runetek5.client.window.Static458;
import com.jagex.game.runetek5.client.script.ScriptStrings;

import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;


import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;


import com.jagex.game.runetek5.deob.*;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.config.flo.FloTypeList;
import com.jagex.game.runetek5.config.midi.SoundBankCache;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.shader.Texture3DShaderGL;
import com.jagex.game.runetek5.config.npctype.NPCTypeList;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub7;
@OriginalClass("client!ri")
public abstract class Class30 {

	static {
		new Class83("Select", "Auswählen", "Sélectionner", "Selecionar");
	}

	@OriginalMember(owner = "client!ri", name = "a", descriptor = "(Z)Z")
	public abstract boolean method741();

	@OriginalMember(owner = "client!ri", name = "a", descriptor = "(I)J")
	public abstract long method742();

	@OriginalMember(owner = "client!ri", name = "b", descriptor = "(I)I")
	public abstract int method745();

	@OriginalMember(owner = "client!ri", name = "c", descriptor = "(B)I")
	public abstract int method746();

	@OriginalMember(owner = "client!ri", name = "c", descriptor = "(I)C")
	public abstract char method749();

@OriginalMember(owner = "client!ri", name = "h", descriptor = "I")
	public static int anInt775;
@OriginalMember(owner = "client!ri", name = "c", descriptor = "I")
	public static int anInt770 = -1;
@OriginalMember(owner = "client!ri", name = "d", descriptor = "I")
	public static int anInt771 = -1;
@OriginalMember(owner = "client!ri", name = "a", descriptor = "(B)V")
	public static void method743() {
		if (FloTypeList.aBoolean362) {
			return;
		}
		Texture3DShaderGL.method1246(Static214.aClass164ArrayArrayArray4);
		if (Static2.aClass164ArrayArrayArray1 != null) {
			Texture3DShaderGL.method1246(Static2.aClass164ArrayArrayArray1);
		}
		FloTypeList.aBoolean362 = true;
	}
@OriginalMember(owner = "client!ri", name = "b", descriptor = "(B)V")
	public static void method744() {
		if (GlToolkit.aClass219_2 != SoundBankCache.MODE_WHERE_WTQA) {
			try {
				Static458.method2593(ClientScript.aClient1, "tbrefresh");
			} catch (@Pc(19) Throwable local19) {
			}
		}
	}
@OriginalMember(owner = "client!ri", name = "a", descriptor = "([[IB)V")
	public static void method747(@OriginalArg(0) int[][] arg0) {
		Class4_Sub6_Sub7.anIntArrayArray21 = arg0;
	}
@OriginalMember(owner = "client!ri", name = "a", descriptor = "(ZJIII)Ljava/lang/String;")
	public static String method748(@OriginalArg(0) boolean arg0, @OriginalArg(1) long arg1, @OriginalArg(2) int arg2, @OriginalArg(4) int arg3) {
		return ScriptStrings.formatLong(arg0, arg1, arg2, arg3);
	}
@OriginalMember(owner = "client!ri", name = "a", descriptor = "(II)V")
	public static void method750(@OriginalArg(1) int arg0) {
		@Pc(13) Class4_Sub1_Sub11 local13 = NPCTypeList.method5222(arg0, 9);
		local13.method2608();
	}
}
