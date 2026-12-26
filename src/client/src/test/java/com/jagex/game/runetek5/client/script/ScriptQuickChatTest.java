package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.config.quickchat.QuickChatCategoryType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptQuickChatTest {

	private static QuickChatCategoryType category() {
		QuickChatCategoryType category = new QuickChatCategoryType();
		category.anIntArray326 = new int[] { 101, 102 };
		category.aCharArray3 = new char[] { 'a', 'b' };
		category.anIntArray325 = new int[] { 201, 202 };
		category.aCharArray4 = new char[] { 'x', 'y' };
		return category;
	}

	@Test
	void lengthIsZeroForMissingTables() {
		assertEquals(0, ScriptQuickChat.length(null));
		assertEquals(0, ScriptQuickChat.length(new int[0]));
		assertEquals(3, ScriptQuickChat.length(new int[3]));
	}

	@Test
	void characterLookupsMapKnownCharactersAndRejectMissingOnes() {
		QuickChatCategoryType category = category();
		assertEquals(101, ScriptQuickChat.valueForChar(category, 'a'));
		assertEquals(102, ScriptQuickChat.valueForChar(category, 'b'));
		assertEquals(-1, ScriptQuickChat.valueForChar(category, 'z'));
		assertEquals(-1, ScriptQuickChat.valueForChar(category, -1));
		assertEquals(201, ScriptQuickChat.alternateForChar(category, 'x'));
		assertEquals(202, ScriptQuickChat.alternateForChar(category, 'y'));
		assertEquals(-1, ScriptQuickChat.alternateForChar(category, 'z'));
		assertEquals(-1, ScriptQuickChat.alternateForChar(category, -1));
	}
}
