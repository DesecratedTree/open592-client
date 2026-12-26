package com.jagex.game.runetek5.deob;

import com.jagex.game.runetek5.LegacyMouseManager;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.config.flo.FloorOverlay;
import com.jagex.game.runetek5.network.packet.InboundPackets;
import java.io.IOException;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;

@OriginalClass("client!is")
public final class FloType extends FloorOverlay {

	@OriginalMember(owner = "client!is", name = "a", descriptor = "(Z)V")
	public void method2818() {
		finish();
	}

	@OriginalMember(owner = "client!is", name = "a", descriptor = "(ILclient!iv;)V")
	public void method2822(@OriginalArg(1) Packet arg0) {
		decode(arg0);
	}

	@OriginalMember(owner = "client!is", name = "d", descriptor = "J")
	public static long aLong119 = -1L;

	@OriginalMember(owner = "client!is", name = "a", descriptor = "(I)Z")
	public static boolean method2816() throws IOException {
		return InboundPackets.processNext();
	}

	@OriginalMember(owner = "client!is", name = "b", descriptor = "(I)V")
	public static void method2817() {
		LegacyMouseManager.aClass68_43.method1777();
	}

	@OriginalMember(owner = "client!is", name = "a", descriptor = "(BI)I")
	public static int method2820(@OriginalArg(1) int arg0) {
		return arg0 & 0x7F;
	}
}
