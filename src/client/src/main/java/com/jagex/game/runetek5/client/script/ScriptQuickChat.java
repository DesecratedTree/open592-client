package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.config.quickchat.QuickChatCategoryType;

/** Pure quick-chat length and character helpers for opcodes 5051–5057 and 5062–5065. */
public final class ScriptQuickChat {

	private ScriptQuickChat() {
	}

	public static int length(int[] values) {
		return values == null ? 0 : values.length;
	}

	public static int valueForChar(QuickChatCategoryType category, int character) {
		if (character == -1) {
			return -1;
		}
		return category.method3869((char) character);
	}

	public static int alternateForChar(QuickChatCategoryType category, int character) {
		if (character == -1) {
			return -1;
		}
		return category.method3867((char) character);
	}
}
