package com.jagex.game.runetek5.deob;

import com.jagex.game.runetek5.client.cursor.CursorController;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

public final class Static368 {

	@OriginalMember(owner = "client!so", name = "a", descriptor = "Lclient!gk;")
	public static final Class83 aClass83_124 = new Class83("Please remove ", "Bitte entferne ", "Veuillez commencer par supprimer ", "Remova ");

	@OriginalMember(owner = "client!so", name = "c", descriptor = "F")
	public static float aFloat192 = 0.0F;

	@OriginalMember(owner = "client!so", name = "a", descriptor = "(IB)V")
	public static void method4938(@OriginalArg(0) int arg0) {
		CursorController.apply(arg0);
	}
}
