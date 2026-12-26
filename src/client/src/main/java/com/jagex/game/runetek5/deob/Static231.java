package com.jagex.game.runetek5.deob;

import com.jagex.game.runetek5.client.menu.MenuSelection;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

import com.jagex.game.runetek5.sound.jagtheora.MidiPcmStream;
import com.jagex.game.runetek5.deob.Class4_Sub7;
import com.jagex.game.runetek5.cache.node.MonochromeImageCacheSlot;
import com.jagex.game.runetek5.deob.Class120_Sub1;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;
import com.jagex.game.runetek5.buffer.Packet;
public final class Static231 {

	@OriginalMember(owner = "client!lr", name = "d", descriptor = "I")
	public static int anInt4434;

	@OriginalMember(owner = "client!lr", name = "e", descriptor = "F")
	public static float aFloat138;

	@OriginalMember(owner = "client!lr", name = "b", descriptor = "[I")
	public static int[] anIntArray298 = new int[1];

	@OriginalMember(owner = "client!lr", name = "a", descriptor = "(IIIIZ)V")
	public static void method3474(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(3) int arg2, @OriginalArg(4) boolean arg3) {
		if (Packet.anInt2973 == 0) {
			Class4_Sub7.method633(false);
		} else {
			BillowNoiseGenerator.anInt5660 = Packet.anInt2973;
			ParticleList.method3551(0);
		}
		MidiPcmStream.anInt1620 = arg1;
		Class120_Sub1.anInt5361 = arg0;
		MonochromeImageCacheSlot.aBoolean98 = arg3;
		Static148.method4492(arg2);
	}

	@OriginalMember(owner = "client!lr", name = "a", descriptor = "(B)V")
	public static void method3475() {
		MenuSelection.selectDefault();
	}
}
