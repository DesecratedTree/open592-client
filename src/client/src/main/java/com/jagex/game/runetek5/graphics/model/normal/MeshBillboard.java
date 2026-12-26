package com.jagex.game.runetek5.graphics.model.normal;

import com.jagex.game.runetek5.network.packet.NpcUpdates;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;


import com.jagex.game.runetek5.deob.Class83;
import com.jagex.game.runetek5.entity.EntityNodeList;


import com.jagex.game.runetek5.graphics.model.normal.*;
import com.jagex.game.runetek5.config.sequence.SeqTypeList;
import com.jagex.game.runetek5.deob.Class14;
@OriginalClass("client!me")
public final class MeshBillboard {

	@OriginalMember(owner = "client!me", name = "a", descriptor = "[Lclient!gn;")
	public static final EntityNodeList[] aClass84Array1 = new EntityNodeList[5];

	@OriginalMember(owner = "client!me", name = "b", descriptor = "I")
	public final int anInt4521;

	@OriginalMember(owner = "client!me", name = "i", descriptor = "I")
	public final int anInt4528;

	@OriginalMember(owner = "client!me", name = "g", descriptor = "I")
	public final int anInt4526;

	@OriginalMember(owner = "client!me", name = "h", descriptor = "I")
	public final int anInt4527;

	static {
		for (@Pc(4) int local4 = 0; local4 < aClass84Array1.length; local4++) {
			aClass84Array1[local4] = new EntityNodeList();
		}
		new Class83("Unable to send message - system busy.", "Deine Nachricht konnte nicht verschickt werden, das System ist derzeit ausgelastet.", "Impossible d'envoyer un message - système occupé.", "Não foi possível enviar a mensagem. O sistema está ocupado.");
	}

	@OriginalMember(owner = "client!me", name = "<init>", descriptor = "(IIII)V")
	public MeshBillboard(@OriginalArg(0) int billboardId, @OriginalArg(1) int appliesOnFace, @OriginalArg(2) int depth, @OriginalArg(3) int distance) {
		this.anInt4521 = appliesOnFace;
		this.anInt4528 = distance;
		this.anInt4526 = billboardId;
		this.anInt4527 = depth;
	}

	@OriginalMember(owner = "client!me", name = "a", descriptor = "(ZI)Lclient!me;")
	public MeshBillboard method3554(@OriginalArg(1) int arg0) {
		return new MeshBillboard(this.anInt4526, arg0, this.anInt4527, this.anInt4528);
	}

@OriginalMember(owner = "client!me", name = "a", descriptor = "(B)V")
	public static void method3552() {
		NpcUpdates.readBlocks(Class14.aClass4_Sub12_Sub1_3);
	}
@OriginalMember(owner = "client!me", name = "b", descriptor = "(B)V")
	public static void method3555() {
		for (@Pc(3) int local3 = 0; local3 < SeqTypeList.aByteArrayArrayArray2.length; local3++) {
			for (@Pc(7) int local7 = 0; local7 < SeqTypeList.aByteArrayArrayArray2[0].length; local7++) {
				for (@Pc(11) int local11 = 0; local11 < SeqTypeList.aByteArrayArrayArray2[0][0].length; local11++) {
					SeqTypeList.aByteArrayArrayArray2[local3][local7][local11] = 0;
				}
			}
		}
	}
}
