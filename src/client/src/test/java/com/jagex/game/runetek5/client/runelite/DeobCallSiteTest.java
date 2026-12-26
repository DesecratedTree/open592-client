package com.jagex.game.runetek5.client.runelite;

import com.jagex.game.runetek5.EnvironmentContext;
import com.jagex.game.runetek5.LegacyMouseManager;
import com.jagex.game.runetek5.LocEntity;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.entity.grounditem.ObjStackEntity;
import com.jagex.game.runetek5.entity.SpotAnimation;
import com.jagex.game.runetek5.deob.TileMessage;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.js5.Js5ResourceProvider;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.MenuAction;
import net.runelite.api.events.MenuOptionClicked;
import com.jagex.game.runetek5.deob.Static14;
import net.runelite.api.events.MenuShouldLeftClick;
import net.runelite.api.events.WidgetClosed;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Proves the new posts sit on the path the client actually takes, not merely on
 * an adapter: each test calls the real 592 method with a constructed menu entry
 * or minimal interface state and asserts a bus subscriber receives the event
 * with the payload the ported plugins read.
 *
 * <p>Only the statics each method needs are primed, and every one is restored,
 * so these tests never depend on a shell or on a cache being loaded.
 */
class DeobCallSiteTest {

	private final Recorder recorder = new Recorder();

	private boolean[] savedGroupLoaded;
	private Component[][] savedLocComponents;
	private Js5ResourceProvider savedProvider;
	private int savedMouseButton;
	private int savedMenuCount;
	private boolean savedMenuOpen;

	@BeforeEach
	void setUp() {
		EventBus eventBus = new EventBus();
		eventBus.register(recorder);
		RuneLiteEvents.install(eventBus::post);
		GameStateHook.resetForTest();
		MenuEventHook.resetForTest();

		savedGroupLoaded = TileMessage.aBooleanArray25;
		savedLocComponents = LocEntity.aClass247ArrayArray1;
		savedProvider = LegacyMouseManager.aClass76_81;
		savedMouseButton = SpotAnimation.anInt1361;
		savedMenuCount = Skybox.anInt6710;
		savedMenuOpen = Class4_Sub6_Sub22.aBoolean411;
	}

	@AfterEach
	void tearDown() {
		RuneLiteEvents.clear();
		TileMessage.aBooleanArray25 = savedGroupLoaded;
		LocEntity.aClass247ArrayArray1 = savedLocComponents;
		LegacyMouseManager.aClass76_81 = savedProvider;
		SpotAnimation.anInt1361 = savedMouseButton;
		Skybox.anInt6710 = savedMenuCount;
		Class4_Sub6_Sub22.aBoolean411 = savedMenuOpen;
		MenuEventHook.resetForTest();
	}

	@Test
	@DisplayName("the deob menu executor posts MenuOptionClicked")
	void menuExecutor_shouldPostMenuOptionClicked() {
		// Opcode 39 is a widget option and has no branch in the executor, so the
		// deob method does nothing but dispatch this post.
		GlFramebuffer.method3617(100, entry(39), 200);

		MenuOptionClicked event = recorder.only(MenuOptionClicked.class);
		assertEquals(MenuAction.WIDGET_FIRST_OPTION, event.getMenuAction());
		assertEquals("Attack", event.getMenuOption());
		assertEquals("Guard", event.getMenuTarget());
		assertEquals(50, event.getId());
		assertEquals(3200, event.getParam0());
		assertEquals(3201, event.getParam1());
	}

	@Test
	void consumedPlayerActionStopsBeforeCrosshairAndPacketWrites() {
		int previous = Static14.anInt191;
		try {
			Static14.anInt191 = -1;
			recorder.consumeClicks = true;
			GlFramebuffer.method3617(100, entry(2045), 200);
			assertTrue(recorder.only(MenuOptionClicked.class).isConsumed());
			assertEquals(-1, Static14.anInt191);
		} finally {
			Static14.anInt191 = previous;
		}
	}

	@Test
	void unconsumedUnknownAndInactiveClicksAllowVanillaDispatch() {
		assertFalse(MenuEventHook.postOptionClicked(45, "Attack", "", 1, 2, 3));
		assertFalse(MenuEventHook.postOptionClicked(9999, "", "", 1, 2, 3));
		RuneLiteEvents.clear();
		assertFalse(MenuEventHook.postOptionClicked(45, "Attack", "", 1, 2, 3));
		assertEquals(1, recorder.events.size());
	}

	@Test
	@DisplayName("the deob interface unload posts WidgetClosed")
	void interfaceUnload_shouldPostWidgetClosed() {
		TileMessage.aBooleanArray25 = new boolean[256];
		TileMessage.aBooleanArray25[149] = true;
		LocEntity.aClass247ArrayArray1 = new Component[256][];
		LegacyMouseManager.aClass76_81 = new Js5ResourceProvider(null, false, 0);

		boolean threw = false;
		try {
			EnvironmentContext.method4602(149);
		} catch (NullPointerException expected) {
			// Releasing the group asks the cache's file worker for its master
			// index, which a unit test has no reason to build. The post is the
			// first statement in the method, so the event has already been sent.
			threw = true;
		}

		assertEquals(149, recorder.only(WidgetClosed.class).getGroupId());
		assertTrue(threw, "the group release is expected to stop at the provider this test does not build");
	}

	@Test
	@DisplayName("the deob menu builder posts the left-click decision")
	void menuBuilder_shouldPostMenuShouldLeftClick() {
		Class4_Sub6_Sub22.aBoolean411 = false;
		SpotAnimation.anInt1361 = 1;
		Skybox.anInt6710 = 3;

		ObjStackEntity.method730();

		MenuShouldLeftClick event = recorder.only(MenuShouldLeftClick.class);
		assertFalse(event.isForceRightClick(), "with no open menu under the cursor the client does not force the menu");
	}

	/** Builds a menu entry with the given opcode and fixed option/target/id. */
	private static OggOtherStream entry(int opcode) {
		return new OggOtherStream("Attack", "Guard", 0, opcode, 0, 50L, 3200, 3201, false, false);
	}

	/** Records every event the bus delivers. */
	public static final class Recorder {

		final List<Object> events = new ArrayList<>();
		boolean consumeClicks;

		@Subscribe
		public void onMenuOptionClicked(MenuOptionClicked event) {
			if (consumeClicks) {
				event.consume();
			}
			events.add(event);
		}

		@Subscribe
		public void onWidgetClosed(WidgetClosed event) {
			events.add(event);
		}

		@Subscribe
		public void onMenuShouldLeftClick(MenuShouldLeftClick event) {
			events.add(event);
		}

		<T> T only(Class<T> type) {
			T found = null;
			int count = 0;
			for (Object event : events) {
				if (type.isInstance(event)) {
					found = type.cast(event);
					count++;
				}
			}
			assertEquals(1, count, "expected exactly one " + type.getSimpleName() + " in " + events);
			return found;
		}
	}
}
