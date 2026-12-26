package com.jagex.game.runetek5.graphics.texture.water;
import com.jagex.game.runetek5.client.menu.MenuSelection;
import com.jagex.game.runetek5.core.datastruct.Static459;

import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;


import com.jagex.game.runetek5.graphics.texture.Class48;

import java.awt.Frame;
import com.jagex.game.runetek5.deob.Class22;
import com.jagex.game.runetek5.deob.Class83;

@OriginalClass("client!qb")
public class BillowNoiseGenerator extends Class48 {

	@OriginalMember(owner = "client!qb", name = "s", descriptor = "I")
	private int writePosition;

	@OriginalMember(owner = "client!qb", name = "w", descriptor = "I")
	private int accumulator;

	@OriginalMember(owner = "client!qb", name = "x", descriptor = "[B")
	private byte[] outputBuffer;

	@OriginalMember(owner = "client!qb", name = "C", descriptor = "[I")
	private final int[] amplitudeWeights = new int[this.anInt5645];

	@OriginalMember(owner = "client!qb", name = "<init>", descriptor = "(IIIIIF)V")
	protected BillowNoiseGenerator(@OriginalArg(0) int seed, @OriginalArg(1) int factorsOfTwo, @OriginalArg(2) int xFactor, @OriginalArg(3) int yFactor, @OriginalArg(4) int zFactor, @OriginalArg(5) float frequency) {
		super(seed, factorsOfTwo, xFactor, yFactor, zFactor);
		for (@Pc(15) int local15 = 0; super.anInt5645 > local15; local15++) {
			this.amplitudeWeights[local15] = (short) (Math.pow((double) frequency, (double) local15) * 4096.0D);
		}
	}

	@OriginalMember(owner = "client!qb", name = "a", descriptor = "(B)V")
	@Override
	protected final void emitTexel() {
		this.accumulator = Math.abs(this.accumulator);
		if (this.accumulator >= 4096) {
			this.accumulator = 4095;
		}
		this.method4408((byte) (this.accumulator >> 4), this.writePosition++);
		this.accumulator = 0;
	}

	@OriginalMember(owner = "client!qb", name = "a", descriptor = "(BBI)V")
	protected void method4408(@OriginalArg(1) byte arg0, @OriginalArg(2) int arg1) {
		this.outputBuffer[this.writePosition++] = (byte) ((arg0 >> 1 & 0x7F) + 127);
	}

	@OriginalMember(owner = "client!qb", name = "a", descriptor = "(IIZ)V")
	@Override
	protected final void accumulateOctave(@OriginalArg(0) int noise, @OriginalArg(1) int octave) {
		this.accumulator += octave * this.amplitudeWeights[noise] >> 12;
	}

	@OriginalMember(owner = "client!qb", name = "d", descriptor = "(I)V")
	@Override
	protected final void reset() {
		this.accumulator = 0;
		this.writePosition = 0;
	}

@OriginalMember(owner = "client!qb", name = "z", descriptor = "Ljava/awt/Frame;")
	public static Frame aFrame3;
@OriginalMember(owner = "client!qb", name = "q", descriptor = "Lclient!gk;")
	public static final Class83 aClass83_118 = new Class83("level: ", "Stufe: ", "niveau ", "nível: ");
@OriginalMember(owner = "client!qb", name = "A", descriptor = "Lclient!bg;")
	public static final Class22 aClass22_263 = new Class22(41, 7);
@OriginalMember(owner = "client!qb", name = "B", descriptor = "I")
	public static int anInt5660 = -1;
@OriginalMember(owner = "client!qb", name = "e", descriptor = "(I)I")
	public static int method4409() {
		return MenuSelection.cursorId();
	}
@OriginalMember(owner = "client!qb", name = "a", descriptor = "(I[FI)[F")
	public static float[] method4410(@OriginalArg(0) int arg0, @OriginalArg(1) float[] arg1) {
		@Pc(6) float[] local6 = new float[arg0];
		Static459.copy(arg1, 0, local6, 0, arg0);
		return local6;
	}
}
