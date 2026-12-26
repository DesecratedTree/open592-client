package com.jagex.game.runetek5.config.quickchat;

import com.jagex.game.runetek5.JavaThreadResource;
import com.jagex.game.runetek5.graphics.loginscreen.Class10;
import com.jagex.game.runetek5.deob.QuickChatValueType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class QuickChatValuesTest {

	@Test
	void looksUpRegisteredInstancesById() {
		for (QuickChatValueType type : JavaThreadResource.method995()) {
			assertSame(type, QuickChatValues.find(type.anInt3060));
			assertSame(type, Class10.method128(type.anInt3060));
		}
		assertNull(QuickChatValues.find(-1));
	}
}
