package com.jagex.game.runetek5.client.runelite;

import com.GameClient;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.MenuAction;
import net.runelite.api.Skill;
import net.runelite.api.events.BeforeMenuRender;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.MenuShouldLeftClick;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.events.ItemDespawned;
import net.runelite.api.events.ItemQuantityChanged;
import net.runelite.api.events.ItemSpawned;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.api.events.StatChanged;
import net.runelite.api.events.VarClientIntChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.events.WidgetLoaded;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Drives each new hook entry point and asserts the matching event reaches a
 * subscriber through the real bus, which is the contract the deob call sites
 * rely on: the hook posts, the plugin sees it, and the payload is unchanged.
 */
class HookDispatchTest {

	private final Recorder recorder = new Recorder();
	private EventBus eventBus;

	@BeforeEach
	void setUp() {
		eventBus = new EventBus();
		eventBus.register(recorder);
		RuneLiteEvents.install(eventBus::post);
	}

	@AfterEach
	void tearDown() {
		RuneLiteEvents.clear();
		GameStateHook.resetForTest();
		MenuEventHook.resetForTest();
	}

	@Test
	@DisplayName("the state setter hook posts GameStateChanged once per transition")
	void gameStateHook_shouldPostGameStateChanged() {
		GameStateHook.resetForTest();

		GameStateHook.post(28);
		GameStateHook.post(28);

		GameStateChanged event = recorder.only(GameStateChanged.class);
		assertEquals(net.runelite.api.GameState.LOGIN_SCREEN, event.getGameState());
	}

	@Test
	@DisplayName("a closed interface group posts WidgetClosed")
	void widgetHook_shouldPostWidgetClosed() {
		WidgetEventHook.postClosed(149, true);

		WidgetClosed event = recorder.only(WidgetClosed.class);
		assertAll(
			() -> assertEquals(149, event.getGroupId()),
			() -> assertTrue(event.isUnload())
		);
	}

	@Test
	@DisplayName("an executed menu entry posts MenuOptionClicked with its mapped action")
	void menuHook_shouldPostMenuOptionClicked() {
		MenuEventHook.postOptionClicked(3, "Attack", "Guard", 50, 3200, 3201);

		MenuOptionClicked event = recorder.only(MenuOptionClicked.class);
		assertAll(
			() -> assertEquals(MenuAction.GAME_OBJECT_FIRST_OPTION, event.getMenuAction()),
			() -> assertEquals("Attack", event.getMenuOption()),
			() -> assertEquals("Guard", event.getMenuTarget()),
			() -> assertEquals(50, event.getId()),
			() -> assertEquals(3200, event.getParam0()),
			() -> assertEquals(3201, event.getParam1())
		);
	}

	@Test
	@DisplayName("an opcode this revision names no action for posts nothing")
	void menuHook_shouldIgnoreUnmappedOpcode() {
		MenuEventHook.postOptionClicked(9999, "Attack", "Guard", 50, 3200, 3201);

		assertTrue(recorder.events.isEmpty());
	}

	@Test
	@DisplayName("the left-click decision posts only when it changes")
	void menuHook_shouldPostMenuShouldLeftClickOnChange() {
		MenuEventHook.resetForTest();

		MenuEventHook.postShouldLeftClick(true);
		MenuEventHook.postShouldLeftClick(true);
		assertEquals(1, recorder.count(MenuShouldLeftClick.class), "a repeat must not post again");
		assertTrue(((MenuShouldLeftClick) recorder.events.get(0)).isForceRightClick());

		MenuEventHook.postShouldLeftClick(false);
		assertEquals(2, recorder.count(MenuShouldLeftClick.class), "a change must post");
		assertFalse(((MenuShouldLeftClick) recorder.events.get(1)).isForceRightClick());
	}

	@Test
	@DisplayName("a stat hook posts StatChanged with the mapped skill and the experience it was given")
	void statHook_shouldPostStatChanged() {
		// The client reads the experience then the level, so the call site passes them
		// in that order. A swap here is silent - both are int - so the two values are
		// deliberately different: an experience-sized xp and a level-sized level.
		StatEventHook.post(3, 99_000, 42);

		StatChanged event = recorder.only(StatChanged.class);
		assertAll(
			() -> assertEquals(Skill.HITPOINTS, event.getSkill()),
			() -> assertEquals(99_000, event.getXp()),
			() -> assertEquals(42, event.getLevel()),
			() -> assertEquals(42, event.getBoostedLevel(), "592 sends one level, which stands in for both")
		);
	}

	@Test
	@DisplayName("a skill index with no skill is dropped")
	void statHook_shouldIgnoreUnmappedIndex() {
		StatEventHook.post(24, 1, 1);
		StatEventHook.post(-1, 1, 1);

		assertTrue(recorder.events.isEmpty());
	}

	@Test
	@DisplayName("a varp write posts VarbitChanged with no varbit id")
	void varpHook_shouldPostVarbitChanged() {
		VarpEventHook.postVarp(1075, 3);

		VarbitChanged event = recorder.only(VarbitChanged.class);
		assertAll(
			() -> assertEquals(1075, event.getVarpId()),
			() -> assertEquals(-1, event.getVarbitId()),
			() -> assertEquals(3, event.getValue())
		);
	}

	@Test
	@DisplayName("a client var write posts VarClientIntChanged")
	void varpHook_shouldPostVarClientIntChanged() {
		VarpEventHook.postVarClientInt(28);

		VarClientIntChanged event = recorder.only(VarClientIntChanged.class);
		assertEquals(28, event.getIndex());
	}

	@Test
	@DisplayName("an interface group load posts WidgetLoaded")
	void widgetHook_shouldPostWidgetLoaded() {
		WidgetEventHook.postLoaded(149);

		assertEquals(149, recorder.only(WidgetLoaded.class).getGroupId());
	}

	@Test
	@DisplayName("an NPC spawn posts NpcSpawned carrying the facade payload")
	void npcHook_shouldPostNpcSpawned() {
		GameClient.NpcInfo npc = new GameClient.NpcInfo(7, 50, "Guard", 3200, 3200, 0, 0, 1, 21, false, false);
		NpcEventHook.postSpawned(npc);

		NpcSpawned event = recorder.only(NpcSpawned.class);
		assertInstanceOf(GameClient.NpcInfo.class, event.getNpc());
		assertEquals(7, ((GameClient.NpcInfo) event.getNpc()).getIndex());
	}

	@Test
	@DisplayName("an NPC despawn posts NpcDespawned carrying the facade payload")
	void npcHook_shouldPostNpcDespawned() {
		GameClient.NpcInfo npc = new GameClient.NpcInfo(8, 51, "Guard", 3200, 3200, 0, 0, 1, 21, false, false);
		NpcEventHook.postDespawned(npc);

		NpcDespawned event = recorder.only(NpcDespawned.class);
		assertEquals(8, ((GameClient.NpcInfo) event.getNpc()).getIndex());
	}

	@Test
	@DisplayName("a spawning NPC with no composition is still safe to post")
	void npcHook_shouldTolerateMissingType() {
		NpcEventHook.postSpawned((com.jagex.game.runetek5.entity.NPCEntity) null, 3);

		assertTrue(recorder.events.isEmpty());
	}

	@Test
	@DisplayName("ground item hooks post the three item events with the tile key the plugins use")
	void groundItemHook_shouldPostItemEvents() {
		GameClient.GroundItemInfo item = new GameClient.GroundItemInfo(995, 250, "Coins", 1, 3200, 3200, 0);
		GroundItemEventHook.postSpawned(item);
		GroundItemEventHook.postQuantityChanged(item, 100);
		GroundItemEventHook.postDespawned(item);

		ItemSpawned spawned = recorder.only(ItemSpawned.class);
		ItemQuantityChanged changed = recorder.only(ItemQuantityChanged.class);
		ItemDespawned despawned = recorder.only(ItemDespawned.class);
		assertAll(
			() -> assertEquals("0:3200:3200", spawned.getTile()),
			() -> assertEquals(100, changed.getOldQuantity()),
			() -> assertEquals(250, changed.getNewQuantity()),
			() -> assertEquals("0:3200:3200", despawned.getTile())
		);
	}

	@Test
	@DisplayName("menu hooks post BeforeMenuRender and MenuEntryAdded")
	void menuHook_shouldPostMenuEvents() {
		MenuEventHook.postBeforeRender();
		MenuEventHook.postEntryAdded("Attack", "Guard", 44, 50, 3200, 3200);

		MenuEntryAdded added = recorder.only(MenuEntryAdded.class);
		assertAll(
			() -> assertInstanceOf(BeforeMenuRender.class, recorder.events.get(0)),
			() -> assertEquals("Attack", added.getOption()),
			() -> assertEquals("Guard", added.getTarget()),
			() -> assertEquals(44, added.getType()),
			() -> assertEquals(50, added.getIdentifier())
		);
	}

	@Test
	@DisplayName("with no sink installed every hook is inert")
	void hooks_shouldBeInertWithoutSink() {
		RuneLiteEvents.clear();

		StatEventHook.post(0, 99, 1);
		VarpEventHook.postVarp(1, 1);
		WidgetEventHook.postLoaded(1);
		MenuEventHook.postBeforeRender();

		assertFalse(RuneLiteEvents.isActive());
		assertTrue(recorder.events.isEmpty());
	}

	@Test
	@DisplayName("a throwing subscriber cannot escape a hook")
	void hooks_shouldContainSubscriberFailures() {
		RuneLiteEvents.install(event -> {
			throw new IllegalStateException("boom");
		});

		StatEventHook.post(0, 1, 1);
	}

	/** Records every event the bus delivers. */
	public static final class Recorder {

		final List<Object> events = new ArrayList<>();

		@Subscribe
		public void onStatChanged(StatChanged event) {
			events.add(event);
		}

		@Subscribe
		public void onVarbitChanged(VarbitChanged event) {
			events.add(event);
		}

		@Subscribe
		public void onVarClientIntChanged(VarClientIntChanged event) {
			events.add(event);
		}

		@Subscribe
		public void onWidgetLoaded(WidgetLoaded event) {
			events.add(event);
		}

		@Subscribe
		public void onNpcSpawned(NpcSpawned event) {
			events.add(event);
		}

		@Subscribe
		public void onNpcDespawned(NpcDespawned event) {
			events.add(event);
		}

		@Subscribe
		public void onItemSpawned(ItemSpawned event) {
			events.add(event);
		}

		@Subscribe
		public void onItemDespawned(ItemDespawned event) {
			events.add(event);
		}

		@Subscribe
		public void onItemQuantityChanged(ItemQuantityChanged event) {
			events.add(event);
		}

		@Subscribe
		public void onBeforeMenuRender(BeforeMenuRender event) {
			events.add(event);
		}

		@Subscribe
		public void onMenuEntryAdded(MenuEntryAdded event) {
			events.add(event);
		}

		@Subscribe
		public void onGameStateChanged(GameStateChanged event) {
			events.add(event);
		}

		@Subscribe
		public void onWidgetClosed(WidgetClosed event) {
			events.add(event);
		}

		@Subscribe
		public void onMenuOptionClicked(MenuOptionClicked event) {
			events.add(event);
		}

		@Subscribe
		public void onMenuShouldLeftClick(MenuShouldLeftClick event) {
			events.add(event);
		}

		<T> int count(Class<T> type) {
			int found = 0;
			for (Object event : events) {
				if (type.isInstance(event)) {
					found++;
				}
			}
			return found;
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
