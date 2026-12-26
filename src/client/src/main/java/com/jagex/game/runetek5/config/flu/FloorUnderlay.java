package com.jagex.game.runetek5.config.flu;

import com.jagex.game.runetek5.buffer.Packet;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalMember;

/** Underlay definition from group 1, including the weighted hue used for terrain blending. */
public abstract class FloorUnderlay {

	@OriginalMember(owner = "client!sr", name = "a", descriptor = "I")
	public int anInt6341;

	@OriginalMember(owner = "client!sr", name = "b", descriptor = "I")
	public int anInt6342;

	@OriginalMember(owner = "client!sr", name = "c", descriptor = "I")
	public int anInt6343;

	@OriginalMember(owner = "client!sr", name = "i", descriptor = "I")
	public int anInt6348;

	@OriginalMember(owner = "client!sr", name = "e", descriptor = "Z")
	public boolean aBoolean579 = true;

	@OriginalMember(owner = "client!sr", name = "f", descriptor = "I")
	public int anInt6345 = -1;

	@OriginalMember(owner = "client!sr", name = "h", descriptor = "I")
	private int rgb = 0;

	@OriginalMember(owner = "client!sr", name = "p", descriptor = "I")
	public int anInt6353 = 128;

	public final void decode(Packet packet) {
		for (int tag = packet.method2490(); tag != 0; tag = packet.method2490()) {
			method4961(packet, tag);
		}
	}

	@OriginalMember(owner = "client!sr", name = "a", descriptor = "(Lclient!iv;II)V")
	private void method4961(@OriginalArg(0) Packet packet, @OriginalArg(1) int tag) {
		if (tag == 1) {
			this.rgb = packet.method2493();
			this.method4956(this.rgb);
		} else if (tag == 2) {
			this.anInt6345 = packet.method2536();
			if (this.anInt6345 == 65535) {
				this.anInt6345 = -1;
			}
		} else if (tag == 3) {
			this.anInt6353 = packet.method2536();
		} else if (tag == 4) {
			this.aBoolean579 = false;
		}
	}

	@OriginalMember(owner = "client!sr", name = "a", descriptor = "(BI)V")
	private void method4956(@OriginalArg(1) int colour) {
		double red = (double) (colour >> 16 & 0xFF) / 256.0D;
		double green = (double) (colour >> 8 & 0xFF) / 256.0D;
		double blue = (double) (colour & 0xFF) / 256.0D;
		double min = red;
		if (red > green) {
			min = green;
		}
		if (blue < min) {
			min = blue;
		}
		double max = red;
		if (red < green) {
			max = green;
		}
		if (blue > max) {
			max = blue;
		}
		double hue = 0.0D;
		double saturation = 0.0D;
		double lightness = (min + max) / 2.0D;
		if (min != max) {
			if (lightness < 0.5D) {
				saturation = (max - min) / (min + max);
			}
			if (red == max) {
				hue = (green - blue) / (-min + max);
			} else if (max == green) {
				hue = (blue - red) / (max - min) + 2.0D;
			} else if (blue == max) {
				hue = (red - green) / (-min + max) + 4.0D;
			}
			if (lightness >= 0.5D) {
				saturation = (max - min) / (2.0D - max - min);
			}
		}
		this.anInt6341 = (int) (saturation * 256.0D);
		this.anInt6343 = (int) (lightness * 256.0D);
		hue /= 6.0D;
		if (this.anInt6343 < 0) {
			this.anInt6343 = 0;
		} else if (this.anInt6343 > 255) {
			this.anInt6343 = 255;
		}
		if (lightness > 0.5D) {
			this.anInt6342 = (int) (saturation * 512.0D * (1.0D - lightness));
		} else {
			this.anInt6342 = (int) (lightness * saturation * 512.0D);
		}
		if (this.anInt6341 < 0) {
			this.anInt6341 = 0;
		} else if (this.anInt6341 > 255) {
			this.anInt6341 = 255;
		}
		if (this.anInt6342 < 1) {
			this.anInt6342 = 1;
		}
		this.anInt6348 = (int) (hue * (double) this.anInt6342);
	}
}
