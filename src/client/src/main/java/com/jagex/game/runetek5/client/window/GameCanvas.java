package com.jagex.game.runetek5.client.window;

import com.jagex.game.runetek5.deob.*;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.sound.jagtheora.PcmStreamMixer;
import com.jagex.game.runetek5.vardomain.PersistedVariables;
import java.awt.Canvas;
import java.awt.Component;
import java.awt.Graphics;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;

@OriginalClass("client!sg")
public final class GameCanvas extends Canvas {

	@OriginalMember(owner = "client!sg", name = "a", descriptor = "Ljava/awt/Component;")
	private final Component aComponent2;

	@OriginalMember(owner = "client!sg", name = "<init>", descriptor = "(Ljava/awt/Component;)V")
	public GameCanvas(@OriginalArg(0) Component arg0) {
		this.aComponent2 = arg0;
	}

	@OriginalMember(owner = "client!sg", name = "paint", descriptor = "(Ljava/awt/Graphics;)V")
	@Override
	public void paint(@OriginalArg(0) Graphics arg0) {
		this.aComponent2.paint(arg0);
	}

	@OriginalMember(owner = "client!sg", name = "update", descriptor = "(Ljava/awt/Graphics;)V")
	@Override
	public void update(@OriginalArg(0) Graphics arg0) {
		this.aComponent2.update(arg0);
	}

	@OriginalMember(owner = "client!sg", name = "b", descriptor = "Lclient!jl;")
	public static PcmStreamMixer aClass4_Sub15_Sub2_2;

	@OriginalMember(owner = "client!sg", name = "g", descriptor = "F")
	public static float aFloat189;

	@OriginalMember(owner = "client!sg", name = "h", descriptor = "F")
	public static float aFloat190;

	@OriginalMember(owner = "client!sg", name = "c", descriptor = "Lclient!bg;")
	public static final Class22 aClass22_284 = new Class22(106, 10);

	@OriginalMember(owner = "client!sg", name = "a", descriptor = "(ILclient!iv;)V")
	public static void method4864(@OriginalArg(1) Packet arg0) {
		PersistedVariables.read(arg0);
	}
}
