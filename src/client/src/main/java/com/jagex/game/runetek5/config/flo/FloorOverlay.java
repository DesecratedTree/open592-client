package com.jagex.game.runetek5.config.flo;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.graphics.font.AbstractFontRenderer;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

/** Overlay definition from configuration group 4. */
public abstract class FloorOverlay {

	@OriginalMember(owner = "client!is", name = "c", descriptor = "Lclient!kb;")
	public FloTypeList aClass124_4;

	@OriginalMember(owner = "client!is", name = "s", descriptor = "I")
	public int anInt3385;

	@OriginalMember(owner = "client!is", name = "e", descriptor = "I")
	public int anInt3373 = 8;

	@OriginalMember(owner = "client!is", name = "l", descriptor = "Z")
	public boolean aBoolean283 = false;

	@OriginalMember(owner = "client!is", name = "n", descriptor = "Z")
	public boolean aBoolean284 = true;

	@OriginalMember(owner = "client!is", name = "g", descriptor = "I")
	public int anInt3375 = -1;

	@OriginalMember(owner = "client!is", name = "j", descriptor = "I")
	public int anInt3378 = -1;

	@OriginalMember(owner = "client!is", name = "o", descriptor = "I")
	public int anInt3381 = 0;

	@OriginalMember(owner = "client!is", name = "f", descriptor = "I")
	public int anInt3374 = 128;

	@OriginalMember(owner = "client!is", name = "h", descriptor = "I")
	public int anInt3376 = 1190717;

	@OriginalMember(owner = "client!is", name = "u", descriptor = "Z")
	public boolean aBoolean285 = true;

	@OriginalMember(owner = "client!is", name = "r", descriptor = "I")
	public int anInt3384 = 127;

	@OriginalMember(owner = "client!is", name = "b", descriptor = "I")
	public int anInt3372 = -1;

	@OriginalMember(owner = "client!is", name = "q", descriptor = "I")
	public int anInt3383 = 16;

	public final void decode(Packet packet) {
		for (int tag = packet.method2490(); tag != 0; tag = packet.method2490()) {
			method2819(packet, tag);
		}
	}

	public final void finish() {
		this.anInt3373 = this.anInt3373 << 8 | this.anInt3385;
		if (this.anInt3375 == -1) {
			this.anInt3375 = this.anInt3378;
		}
	}

	@OriginalMember(owner = "client!is", name = "a", descriptor = "(ILclient!iv;I)V")
	private void method2819(@OriginalArg(1) Packet packet, @OriginalArg(2) int tag) {
		switch (tag) {
			case 1: anInt3381 = AbstractFontRenderer.method5061(packet.method2493()); break;
			case 2: anInt3378 = packet.method2490(); break;
			case 3: anInt3378 = textureId(packet); break;
			case 5: aBoolean285 = false; break;
			case 7: anInt3372 = AbstractFontRenderer.method5061(packet.method2493()); break;
			case 8: aClass124_4.lastLoadedOverlayId = anInt3385; break;
			case 9: anInt3374 = packet.method2536(); break;
			case 10: aBoolean284 = false; break;
			case 11: anInt3373 = packet.method2490(); break;
			case 12: aBoolean283 = true; break;
			case 13: anInt3376 = packet.method2493(); break;
			case 14: anInt3383 = packet.method2490(); break;
			case 15: anInt3375 = textureId(packet); break;
			case 16: anInt3384 = packet.method2490(); break;
		}
	}

	private static int textureId(Packet packet) {
		int id = packet.method2536();
		return id == 65535 ? -1 : id;
	}
}
