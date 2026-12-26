package com.jagex.game.runetek5.client.input.mouse;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.deob.Class183;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import org.openrs2.deob.annotation.OriginalMember;

/** The mouse manager serializes AWT writes and tick publication under its own lock. */
public final class MouseEventBuffer {
	@OriginalMember(owner = "client!gf", name = "v", descriptor = "Lclient!pk;")
	private Class183 aClass183_16 = new Class183();

	@OriginalMember(owner = "client!gf", name = "L", descriptor = "Lclient!pk;")
	private Class183 aClass183_17 = new Class183();

	public void record(int x, int y, int code) {
		KeyRecordEntry event = new KeyRecordEntry();
		event.anInt449 = x;
		event.anInt455 = y;
		event.anInt451 = code;
		event.aLong23 = Class168.now();
		aClass183_17.method4137(event);
	}

	public void publish() {
		Class183 previous = aClass183_16;
		aClass183_16 = aClass183_17;
		aClass183_17 = previous;
		previous.method4138();
	}

	public Class4_Sub5 poll() {
		return (Class4_Sub5) aClass183_16.method4136();
	}

	public void clear() {
		aClass183_16.method4138();
		aClass183_17.method4138();
	}
}
