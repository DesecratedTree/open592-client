package com.jagex.game.runetek5.encoding;

import org.openrs2.deob.annotation.OriginalMember;

/** The cache supplies one code length per symbol. Array end positions are exclusive. */
public final class HuffmanCodec {
	@OriginalMember(owner = "client!ji", name = "l", descriptor = "[B")
	private final byte[] aByteArray40;

	@OriginalMember(owner = "client!ji", name = "b", descriptor = "[I")
	private final int[] anIntArray231;

	@OriginalMember(owner = "client!ji", name = "d", descriptor = "[I")
	private int[] anIntArray232;

	public HuffmanCodec(byte[] lengths) {
		int symbols = lengths.length;
		this.aByteArray40 = lengths;
		this.anIntArray231 = new int[symbols];
		this.anIntArray232 = new int[8];
		int[] nextCode = new int[33];
		int nextNode = 0;
		for (int symbol = 0; symbol < symbols; symbol++) {
			byte length = lengths[symbol];
			if (length != 0) {
				int bit = 0x1 << 32 - length;
				int code = nextCode[length];
				this.anIntArray231[symbol] = code;
				int successor;
				int i;
				int node;
				int mask;
				if ((bit & code) == 0) {
					successor = bit | code;
					for (i = length - 1; i >= 1; i--) {
						node = nextCode[i];
						if (node != code) {
							break;
						}
						mask = 0x1 << 32 - i;
						if ((mask & node) != 0) {
							nextCode[i] = nextCode[i - 1];
							break;
						}
						nextCode[i] = mask | node;
					}
				} else {
					successor = nextCode[length - 1];
				}
				nextCode[length] = successor;
				for (i = length + 1; i <= 32; i++) {
					if (code == nextCode[i]) {
						nextCode[i] = successor;
					}
				}
				node = 0;
				for (mask = 0; mask < length; mask++) {
					int branch = Integer.MIN_VALUE >>> mask;
					if ((code & branch) == 0) {
						node++;
					} else {
						if (this.anIntArray232[node] == 0) {
							this.anIntArray232[node] = nextNode;
						}
						node = this.anIntArray232[node];
					}
					if (this.anIntArray232.length <= node) {
						int[] expanded = new int[this.anIntArray232.length * 2];
						for (int j = 0; j < this.anIntArray232.length; j++) {
							expanded[j] = this.anIntArray232[j];
						}
						this.anIntArray232 = expanded;
					}
				}
				this.anIntArray232[node] = ~symbol;
				if (nextNode <= node) {
					nextNode = node + 1;
				}
			}
		}
	}

	/** Returns the number of encoded bytes consumed, including any partial last byte. */
	public int decode(byte[] input, int offset, byte[] output, int start, int end) {
		if (end == 0) {
			return 0;
		}
		int node = 0;
		for (int pos = offset; ; pos++) {
			int bits = input[pos];
			for (int mask = 128; mask != 0; mask >>>= 1) {
				node = (bits & mask) == 0 ? node + 1 : anIntArray232[node];
				int symbol = anIntArray232[node];
				if (symbol < 0) {
					output[start++] = (byte) ~symbol;
					if (start >= end) {
						return pos + 1 - offset;
					}
					node = 0;
				}
			}
		}
	}

	/** Returns the number of bytes written starting at offset. */
	public int encode(byte[] input, int start, int end, byte[] output, int offset) {
		int bits = 0;
		int limit = end;
		int position = offset << 3;
		while (start < limit) {
			int symbol = input[start] & 0xFF;
			int code = this.anIntArray231[symbol];
			byte length = this.aByteArray40[symbol];
			if (length == 0) {
				throw new RuntimeException("No codeword for data value " + symbol);
			}
			int index = position >> 3;
			int shift = position & 0x7;
			bits &= -shift >> 31;
			int last = (length + shift - 1 >> 3) + index;
			int rightShift = shift + 24;
			output[index] = (byte) (bits |= code >>> rightShift);
			if (index < last) {
				shift = rightShift - 8;
				index++;
				output[index] = (byte) (bits = code >>> shift);
				if (last > index) {
					index++;
					shift -= 8;
					output[index] = (byte) (bits = code >>> shift);
					if (index < last) {
						shift -= 8;
						index++;
						output[index] = (byte) (bits = code >>> shift);
						if (last > index) {
							shift -= 8;
							index++;
							output[index] = (byte) (bits = code << -shift);
						}
					}
				}
			}
			position += length;
			start++;
		}
		return (position + 7 >> 3) - offset;
	}
}
