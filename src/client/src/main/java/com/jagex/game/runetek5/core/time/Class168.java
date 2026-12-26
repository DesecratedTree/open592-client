package com.jagex.game.runetek5.core.time;

import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;

/** Wall time in milliseconds with backwards system clock adjustments compensated. */
@OriginalClass("client!of")
public final class Class168 {

	@OriginalMember(owner = "client!of", name = "<init>", descriptor = "()V")
	private Class168() {
	}

	@OriginalMember(owner = "client!of", name = "a", descriptor = "J")
	private static long aLong172;

	@OriginalMember(owner = "client!of", name = "b", descriptor = "J")
	private static long aLong173;

	@OriginalMember(owner = "client!of", name = "a", descriptor = "(I)J")
	public static synchronized long method3962() {
		long millis = System.currentTimeMillis();
		if (aLong173 > millis) {
			aLong172 += aLong173 - millis;
		}
		aLong173 = millis;
		return aLong172 + millis;
	}

	public static long now() {
		return method3962();
	}
}
