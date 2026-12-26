package com.jagex.game.runetek5.client.network;

import com.jagex.game.runetek5.client.cycle.GameState;

final class Js5RetryPolicy {

	private Js5RetryPolicy() {
	}

	static int delayTicks(int errors) {
		return Math.max(0, Math.min(errors, 13) - 1) * 250;
	}

	static int nextPort(int current, int primary, int alternate) {
		return current == primary ? alternate : primary;
	}

	static String fatalError(int errors, int response, int state) {
		if (errors >= 2 && response == 6) {
			return "js5connect_outofdate";
		}
		if (errors >= 4 && response == -1) {
			return "js5crc";
		}
		if (errors < 4 || !GameState.loading(state)) {
			return null;
		}
		if (response == 7 || response == 9) {
			return "js5connect_full";
		}
		return response <= 0 ? "js5io" : "js5connect";
	}
}
