package com.jagex.game.runetek5.cache.node;

import com.jagex.game.runetek5.core.datastruct.ParallelSort;
import com.jagex.game.runetek5.Country;
import com.jagex.game.runetek5.deob.Class83;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;

@OriginalClass("client!ni")
public final class Class4_Sub31 extends Country {

	@OriginalMember(owner = "client!ni", name = "n", descriptor = "S")
	public short aShort62;

	static {
		new Class83("You do not have a high enough rank to join this clan channel.", "Dein Rang reicht nicht aus, um diesen Chatraum zu betreten.", "Votre rang n'est pas assez élevé pour rejoindre ce canal de clan.", "Sua posição não é alta o suficiente para você entrar nesse canal de clã.");
	}

	@OriginalMember(owner = "client!ni", name = "<init>", descriptor = "()V")
	private Class4_Sub31() {
	}

	@OriginalMember(owner = "client!ni", name = "<init>", descriptor = "(S)V")
	public Class4_Sub31(@OriginalArg(0) short arg0) {
		this.aShort62 = arg0;
	}

	@OriginalMember(owner = "client!ni", name = "a", descriptor = "([III[Ljava/lang/Object;I)V")
	public static void method3813(@OriginalArg(0) int[] arg0, @OriginalArg(1) int arg1, @OriginalArg(2) int arg2, @OriginalArg(3) Object[] arg3) {
		ParallelSort.sort(arg0, arg3, arg2, arg1);
	}
}
