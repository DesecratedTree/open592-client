package com.jagex.game.runetek5.client.script;

import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.scene.Class28;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ScriptSceneTest {

	private static Class28 element(int state, boolean visible) {
		byte[] data = new byte[24];
		data[0] = (byte) (state & 0x7 | (visible ? 0x8 : 0));
		return new Class28(new Packet(data));
	}

	@Test
	void packedCoordinateHelpersSplitPlaneAndPosition() {
		int packed = 3 << 28 | 1234 << 14 | 5678;
		assertEquals(3, ScriptScene.plane(packed));
		assertEquals(1234, ScriptScene.x(packed));
		assertEquals(5678, ScriptScene.y(packed));
		assertEquals(0, ScriptScene.plane(0x3FFF));
		assertEquals(0x3FFF, ScriptScene.y(-1));
		assertEquals(0x3FFF, ScriptScene.x(-1));
		assertEquals(-1, ScriptScene.plane(-1));
	}

	@Test
	void mapElementOpcodeReadsStateAndFlags() {
		Class28 element = element(3, true);
		assertEquals(1, ScriptScene.query(element, 3903));
		assertEquals(0, ScriptScene.query(element, 3904));
		assertEquals(0, ScriptScene.query(element, 3905));
		assertEquals(0, ScriptScene.query(element, 3906));
		assertEquals(0, ScriptScene.query(element, 3907));
		assertEquals(0, ScriptScene.query(element, 3908));
	}

	@Test
	void mapElementStateChecksMatchTheirOpcodes() {
		assertEquals(1, ScriptScene.query(element(0, false), 3910));
		assertEquals(0, ScriptScene.query(element(0, false), 3911));
		assertEquals(0, ScriptScene.query(element(0, false), 3912));
		assertEquals(0, ScriptScene.query(element(0, false), 3913));
		assertEquals(1, ScriptScene.query(element(2, false), 3911));
		assertEquals(1, ScriptScene.query(element(5, false), 3912));
		assertEquals(1, ScriptScene.query(element(1, false), 3913));
		assertEquals(0, ScriptScene.query(element(3, false), 3903));
	}

	@Test
	void unknownMapElementOpcodeIsRejected() {
		assertThrows(IllegalArgumentException.class, () -> ScriptScene.query(element(0, false), 3909));
	}
}
