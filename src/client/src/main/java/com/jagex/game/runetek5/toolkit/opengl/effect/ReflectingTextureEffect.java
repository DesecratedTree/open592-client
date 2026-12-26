package com.jagex.game.runetek5.toolkit.opengl.effect;
import com.jagex.game.runetek5.network.packet.NpcUpdates;
import com.jagex.game.runetek5.graphics.texture.Class6;

import jaggl.OpenGL;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;


import com.jagex.game.runetek5.graphics.gl.GlCubeTexture;
import com.jagex.game.runetek5.graphics.gl.GlToolkit;
import com.jagex.game.runetek5.toolkit.opengl.GlRenderList;

import com.jagex.game.runetek5.graphics.sprite.NativeSprite;

import com.jagex.game.runetek5.deob.*;
import com.jagex.game.runetek5.deob.Class14;
@OriginalClass("client!qr")
public final class ReflectingTextureEffect extends Class9 {

	@OriginalMember(owner = "client!qr", name = "n", descriptor = "Z")
	private boolean aBoolean517 = false;

	@OriginalMember(owner = "client!qr", name = "r", descriptor = "Lclient!ct;")
	private GlRenderList aClass43_6;

	@OriginalMember(owner = "client!qr", name = "<init>", descriptor = "(Lclient!fd;)V")
	public ReflectingTextureEffect(@OriginalArg(0) GlToolkit arg0) {
		super(arg0);
		if (arg0.arbTextureCubeMap) {
			this.aClass43_6 = new GlRenderList(arg0, 2);
			this.aClass43_6.method990(0);
			super.aClass19_Sub2_41.method1936(1);
			super.aClass19_Sub2_41.method1912(34165, 7681);
			super.aClass19_Sub2_41.method1945(2, 770, 34168);
			super.aClass19_Sub2_41.method1954(34167, 0);
			OpenGL.glTexGeni(8192, 9472, 34066);
			OpenGL.glTexGeni(8193, 9472, 34066);
			OpenGL.glTexGeni(8194, 9472, 34066);
			OpenGL.glEnable(3168);
			OpenGL.glEnable(3169);
			OpenGL.glEnable(3170);
			super.aClass19_Sub2_41.method1936(0);
			this.aClass43_6.method991();
			this.aClass43_6.method990(1);
			super.aClass19_Sub2_41.method1936(1);
			super.aClass19_Sub2_41.method1912(8448, 8448);
			super.aClass19_Sub2_41.method1945(2, 770, 34166);
			super.aClass19_Sub2_41.method1954(5890, 0);
			OpenGL.glDisable(3168);
			OpenGL.glDisable(3169);
			OpenGL.glDisable(3170);
			OpenGL.glMatrixMode(5890);
			OpenGL.glLoadIdentity();
			OpenGL.glMatrixMode(5888);
			super.aClass19_Sub2_41.method1936(0);
			this.aClass43_6.method991();
		}
	}

	@OriginalMember(owner = "client!qr", name = "a", descriptor = "(IZ)V")
	@Override
	public void enable(@OriginalArg(1) boolean arg0) {
		@Pc(12) GlCubeTexture local12 = super.aClass19_Sub2_41.method1946();
		if (this.aClass43_6 == null || local12 == null || !arg0) {
			super.aClass19_Sub2_41.method1954(34168, 0);
			return;
		}
		this.aClass43_6.method989('\u0000');
		super.aClass19_Sub2_41.method1936(1);
		super.aClass19_Sub2_41.setActiveTexture(local12);
		OpenGL.glMatrixMode(5890);
		OpenGL.glLoadMatrixf(super.aClass19_Sub2_41.aClass31_Sub1_3.method5155(), 0);
		OpenGL.glRotatef(-180.0F, 1.0F, 0.0F, 0.0F);
		OpenGL.glMatrixMode(5888);
		super.aClass19_Sub2_41.method1936(0);
		this.aBoolean517 = true;
	}

	@OriginalMember(owner = "client!qr", name = "a", descriptor = "(III)V")
	@Override
	public void setEffectParams(@OriginalArg(0) int arg0, @OriginalArg(2) int arg1) {
	}

	@OriginalMember(owner = "client!qr", name = "a", descriptor = "(ZB)V")
	@Override
	public void applyTextureCombine(@OriginalArg(0) boolean arg0) {
		super.aClass19_Sub2_41.method1912(8448, 7681);
	}

	@OriginalMember(owner = "client!qr", name = "a", descriptor = "(I)V")
	@Override
	public void disable() {
		if (this.aBoolean517) {
			this.aClass43_6.method989('\u0001');
			super.aClass19_Sub2_41.method1936(1);
			super.aClass19_Sub2_41.setActiveTexture(null);
			super.aClass19_Sub2_41.method1936(0);
		} else {
			super.aClass19_Sub2_41.method1954(5890, 0);
		}
		super.aClass19_Sub2_41.method1912(8448, 8448);
		this.aBoolean517 = false;
	}

	@OriginalMember(owner = "client!qr", name = "a", descriptor = "(ILclient!kj;Z)V")
	@Override
	public void method5376(@OriginalArg(0) int arg0, @OriginalArg(1) Class6 arg1) {
		super.aClass19_Sub2_41.setActiveTexture(arg1);
		super.aClass19_Sub2_41.method1900(arg0);
	}

	@OriginalMember(owner = "client!qr", name = "a", descriptor = "(Z)Z")
	@Override
	public boolean isSupported() {
		return true;
	}

@OriginalMember(owner = "client!qr", name = "o", descriptor = "I")
	public static int anInt5747;
@OriginalMember(owner = "client!qr", name = "p", descriptor = "Ljava/lang/String;")
	public static String aString57;
@OriginalMember(owner = "client!qr", name = "t", descriptor = "[Lclient!l;")
	public static NativeSprite[] aClass57Array12;
@OriginalMember(owner = "client!qr", name = "k", descriptor = "I")
	public static int anInt5744 = -1;
@OriginalMember(owner = "client!qr", name = "b", descriptor = "(B)V")
	public static void method4529() {
		NpcUpdates.readExisting(Class14.aClass4_Sub12_Sub1_3);
	}
}
