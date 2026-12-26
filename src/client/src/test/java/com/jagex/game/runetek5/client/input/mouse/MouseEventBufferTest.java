package com.jagex.game.runetek5.client.input.mouse;

import com.jagex.game.runetek5.config.staticelements.StaticElements;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import java.awt.Canvas;
import java.awt.event.MouseWheelEvent;
import java.awt.event.MouseEvent;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class MouseEventBufferTest {
	@Test
	void reflectiveWheelFactoryAttachesAccumulatesAndDetaches() {
		Class14_Sub1 wheel = (Class14_Sub1) StaticElements.method4424();
		assertNotNull(wheel);
		Canvas canvas = new Canvas();
		wheel.attachTo(canvas);
		assertSame(wheel, canvas.getMouseWheelListeners()[0]);
		for (int notches : new int[]{3, -1}) {
			wheel.mouseWheelMoved(new MouseWheelEvent(canvas, MouseWheelEvent.MOUSE_WHEEL, 0, 0,
					0, 0, 0, false, MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, notches));
		}
		assertEquals(2, wheel.consumeWheelRotation());
		assertEquals(0, wheel.consumeWheelRotation());
		wheel.detachFrom(canvas);
		assertEquals(0, canvas.getMouseWheelListeners().length);
	}

	@Test
	void tickPublishesOrderedEventsAndDropsUnpolledEventsAtNextTick() {
		MouseEventBuffer buffer = new MouseEventBuffer();
		buffer.record(3, 4, 0);
		buffer.record(5, 6, 3);
		assertNull(buffer.poll());
		buffer.publish();
		buffer.record(7, 8, 2);
		Class4_Sub5 press = buffer.poll();
		assertEquals(0, press.method515());
		assertEquals(3, press.method518());
		assertEquals(4, press.method519());
		buffer.publish();
		assertEquals(2, buffer.poll().method515());
		assertNull(buffer.poll());
	}

	@Test
	void latestPositionPrecedesTickAndPopupReleaseIsConsumed() {
		Canvas canvas = new Canvas();
		MouseManager mouse = new MouseManager(canvas, true);
		try {
			mouse.mouseMoved(new MouseEvent(canvas, MouseEvent.MOUSE_MOVED, 0, 0, 12, 34, 0, false));
			assertEquals(12, mouse.getLatestX());
			assertEquals(0, mouse.method2234());
			mouse.mousePressed(new MouseEvent(canvas, MouseEvent.MOUSE_PRESSED, 0, 0, 12, 34, 1, false, MouseEvent.BUTTON1));
			mouse.method2236();
			assertEquals(12, mouse.method2234());
			assertTrue(mouse.method2235());
			assertEquals(-1, mouse.method2232().method515());
			assertEquals(0, mouse.method2232().method515());
			MouseEvent up = new MouseEvent(canvas, MouseEvent.MOUSE_RELEASED, 0, 0, 12, 34, 1, true, MouseEvent.BUTTON1);
			mouse.mouseReleased(up);
			assertTrue(up.isConsumed());
			mouse.mouseExited(up);
			assertEquals(-1, mouse.getLatestY());
			assertTrue(mouse.method2235());
			mouse.method2236();
			assertFalse(mouse.method2235());
			assertEquals(3, mouse.method2232().method515());
		} finally {
			mouse.validate();
		}
		assertEquals(0, canvas.getMouseListeners().length);
		assertEquals(0, canvas.getMouseMotionListeners().length);
	}
}
