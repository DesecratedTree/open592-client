package com.jagex.game.runetek5.toolkit.opengl.buffer;
import com.jagex.game.runetek5.client.window.Static458;
import com.jagex.game.runetek5.scene.render.Class70_Sub2;

import com.jagex.game.runetek5.deob.*;

import com.jagex.game.runetek5.buffer.ElementsBufferGL;
import com.jagex.game.runetek5.client.console.ConsoleCommands;
import com.jagex.game.runetek5.config.npctype.NPCTypeList;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.graphics.sprite.NativeSprite;
import jaclib.memory.NativeBuffer;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;

@OriginalClass("client!ue")
public final class GlVboElementsArrayBuffer extends AbstractArbBufferGL implements ElementsBufferGL {

	@OriginalMember(owner = "client!ue", name = "z", descriptor = "[I")
	public static final int[] anIntArray505 = new int[256];

	@OriginalMember(owner = "client!ue", name = "x", descriptor = "I")
	private int anInt6626;

	static {
		for (@Pc(4) int local4 = 0; local4 < 256; local4++) {
			@Pc(7) int local7 = local4;
			for (@Pc(9) int local9 = 0; local9 < 8; local9++) {
				if ((local7 & 0x1) == 1) {
					local7 = local7 >>> 1 ^ 0xEDB88320;
				} else {
					local7 >>>= 0x1;
				}
			}
			anIntArray505[local4] = local7;
		}
	}

	@OriginalMember(owner = "client!ue", name = "<init>", descriptor = "(Lclient!fd;I[BIZ)V")
	public GlVboElementsArrayBuffer(@OriginalArg(0) GlToolkit arg0, @OriginalArg(1) int arg1, @OriginalArg(2) byte[] arg2, @OriginalArg(3) int arg3, @OriginalArg(4) boolean arg4) {
		super(arg0, 34962, arg2, arg3, arg4);
		this.anInt6626 = arg1;
	}

	@OriginalMember(owner = "client!ue", name = "<init>", descriptor = "(Lclient!fd;ILclient!jaggl/memory/NativeBuffer;IZ)V")
	public GlVboElementsArrayBuffer(@OriginalArg(0) GlToolkit arg0, @OriginalArg(1) int arg1, @OriginalArg(2) NativeBuffer arg2, @OriginalArg(3) int arg3, @OriginalArg(4) boolean arg4) {
		super(arg0, 34962, arg2, arg3, arg4);
		this.anInt6626 = arg1;
	}

	@OriginalMember(owner = "client!ue", name = "a", descriptor = "(BII[B)V")
	@Override
	public void method5184(@OriginalArg(1) int arg0, @OriginalArg(2) int arg1, @OriginalArg(3) byte[] arg2) {
		this.method5177(arg0, arg2);
		this.anInt6626 = arg1;
	}

	@OriginalMember(owner = "client!ue", name = "d", descriptor = "(B)V")
	@Override
	protected void setAsActiveBuffer() {
		super.toolkit.method1944(this);
	}

	@OriginalMember(owner = "client!ue", name = "b", descriptor = "(I)J")
	@Override
	public long getAddress() {
		return 0L;
	}

	@OriginalMember(owner = "client!ue", name = "a", descriptor = "(Z)I")
	@Override
	public int method5182() {
		return this.anInt6626;
	}

	@OriginalMember(owner = "client!ue", name = "a", descriptor = "(I)I")
	@Override
	public int method5181() {
		return super.id;
	}

@OriginalMember(owner = "client!ue", name = "E", descriptor = "Lclient!l;")
	public static NativeSprite aClass57_23;
@OriginalMember(owner = "client!ue", name = "B", descriptor = "Lclient!sl;")
	public static final Class215 aClass215_88 = new Class215(23, 3);
@OriginalMember(owner = "client!ue", name = "C", descriptor = "I")
	public static int anInt6628 = 2;
@OriginalMember(owner = "client!ue", name = "a", descriptor = "(Ljava/lang/String;ZI)V")
	public static void method5186(@OriginalArg(0) String arg0, @OriginalArg(1) boolean arg1) {
		ConsoleCommands.execute(arg0, arg1);
	}
@OriginalMember(owner = "client!ue", name = "d", descriptor = "(I)Z")
	public static boolean method5187() {
		if (Class70_Sub2.aBoolean591) {
			try {
				Static458.method2593(Class126.aClass66_4.anApplet1, "showVideoAd");
				return true;
			} catch (@Pc(19) Throwable local19) {
			}
		}
		return false;
	}
@OriginalMember(owner = "client!ue", name = "a", descriptor = "(IIII)I")
	public static int method5188(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(3) int arg2) {
		@Pc(7) int local7 = arg0 & 0x3;
		if (local7 == 0) {
			return arg2;
		} else if (local7 == 1) {
			return arg1;
		} else if (local7 == 2) {
			return 1023 - arg2;
		} else {
			return 1023 - arg1;
		}
	}
@OriginalMember(owner = "client!ue", name = "b", descriptor = "(IIII)V")
	public static void method5189(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(2) int arg2) {
		@Pc(13) Class4_Sub1_Sub11 local13 = NPCTypeList.method5222(arg0, 11);
		local13.method2604();
		local13.anInt3082 = arg2;
		local13.anInt3083 = arg1;
	}
}
