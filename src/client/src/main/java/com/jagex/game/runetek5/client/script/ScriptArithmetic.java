package com.jagex.game.runetek5.client.script;

/** Pure arithmetic opcodes 4000-4018. The interpreter keeps stack and pointers. */
public final class ScriptArithmetic {

	private ScriptArithmetic() {
	}

	public static int binary(int opcode, int left, int right) {
		switch (opcode) {
		case 4000:
			return left + right;
		case 4001:
			return left - right;
		case 4002:
			return left * right;
		case 4003:
			return left / right;
		case 4007:
			return (int) (left + (long) left * right / 100L);
		case 4008:
			return left | 1 << right;
		case 4009:
			return left & -(1 << right) - 1;
		case 4010:
			return (left & 1 << right) == 0 ? 0 : 1;
		case 4011:
			return left % right;
		case 4012:
			return left == 0 ? 0 : (int) Math.pow(left, right);
		case 4013:
			if (left == 0) {
				return 0;
			}
			if (right == 0) {
				return Integer.MAX_VALUE;
			}
			return (int) Math.pow(left, 1.0D / right);
		case 4014:
			return left & right;
		case 4015:
			return left | right;
		case 4016:
			return left < right ? left : right;
		case 4017:
			return left > right ? left : right;
		default:
			throw new IllegalArgumentException("Unknown arithmetic opcode: " + opcode);
		}
	}

	public static int scale(int value, int divisor, int scale) {
		return (int) ((long) value * scale / divisor);
	}

	public static int interpolate(int start, int end, int value, int endBound, int startBound) {
		return start + (end - start) * (startBound - value) / (endBound - value);
	}

	public static int random(int bound) {
		return (int) (Math.random() * (double) bound);
	}

	public static int randomInclusive(int bound) {
		return (int) (Math.random() * (double) (bound + 1));
	}
}
