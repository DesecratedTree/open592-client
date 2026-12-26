package com.jagex.game.runetek5.client.runelite;

import com.jagex.game.runetek5.deob.Static1;
import com.jagex.game.runetek5.entity.PlayerEntity;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.GameClient;
import com.jagex.game.runetek5.Skybox;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.scene.Class103;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.entity.grounditem.ObjStackEntity;
import com.jagex.game.runetek5.entity.NPCEntity;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.Skill;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * NPC Indicators and Item Highlights read the scene and append Tag / Un-tag
 * entries, so the facade has to answer from the same state the client draws
 * from: the NPC array, the per-tile ground item piles, and the client's own menu
 * builder.
 *
 * <p>These tests pin the mapping, not the rendering: they check the payload the
 * overlays receive and the entry the menu receives.
 */
class DeobSceneEntitiesTest {

	private static final int NPC_INDEX = 4021;

	private final Recorder recorder = new Recorder();
	private DeobGameClient client;
	private int previousEntryCount;

	@Test
	void readsLivePlayerCoordinatesAcrossLoginAndLogout() {
		PlayerEntity previous = Static1.aClass16_Sub1_Sub5_Sub1_1;
		try {
			PlayerEntity player = new PlayerEntity();
			player.anInt6892 = 42 * 128 + 63;
			player.anInt6893 = 17 * 128 + 64;
			player.aByte82 = 2;
			Static1.aClass16_Sub1_Sub5_Sub1_1 = player;
			assertEquals(player.anInt6892, client.getLocalPlayerLocalX());
			assertEquals(player.anInt6893, client.getLocalPlayerLocalY());
			assertEquals(42, client.getLocalPlayerSceneX());
			assertEquals(17, client.getLocalPlayerSceneY());
			assertEquals(2, client.getPlane());

			Static1.aClass16_Sub1_Sub5_Sub1_1 = null;
			assertEquals(-1, client.getLocalPlayerLocalX());
			assertEquals(-1, client.getLocalPlayerSceneY());
			assertEquals(0, client.getPlane());
			assertEquals(1, client.getLocalPlayerSize());
			assertEquals(0, client.getLocalPlayerCombatLevel());
		} finally {
			Static1.aClass16_Sub1_Sub5_Sub1_1 = previous;
		}
	}

	@BeforeEach
	void setUp() {
		Class126.aClass183_28.method4138();
		previousEntryCount = Skybox.anInt6710;
		Skybox.anInt6710 = 0;
		client = new DeobGameClient();
	}

	@AfterEach
	void tearDown() {
		Class126.aClass183_28.method4138();
		Skybox.anInt6710 = previousEntryCount;
		Class93.aClass16_Sub1_Sub5_Sub2Array1[NPC_INDEX] = null;
		MenuEventHook.endPluginEntry();
		RuneLiteEvents.clear();
	}

	@Test
	@DisplayName("getNpcs answers from the NPC array with the index the menu carries")
	void getNpcs_shouldReadTheNpcArray() {
		NPCEntity npc = new NPCEntity();
		npc.movementBaseX[0] = 32;
		npc.movementBaseY[0] = 39;
		npc.anInt6893 = 32 * 128 + 80;
		npc.anInt6892 = 39 * 128 + 48;
		npc.aByte82 = 2;
		Class93.aClass16_Sub1_Sub5_Sub2Array1[NPC_INDEX] = npc;

		List<GameClient.NpcInfo> npcs = client.getNpcs();

		GameClient.NpcInfo found = null;
		for (GameClient.NpcInfo candidate : npcs) {
			if (candidate.getIndex() == NPC_INDEX) {
				found = candidate;
			}
		}
		assertNotNull(found, "the NPC the update loop put in the array has to be visible to plugins");
		GameClient.NpcInfo info = found;
		assertAll(
			() -> assertEquals(32 * 128 + 80, info.getLocalX(), "names follow the moving model"),
			() -> assertEquals(39 * 128 + 48, info.getLocalY()),
			() -> assertEquals(32 * 128 + 64, info.getTrueLocalX(), "the path head is the true tile"),
			() -> assertEquals(39 * 128 + 64, info.getTrueLocalY()),
			() -> assertEquals(2, info.getPlane()),
			() -> assertEquals(1, info.getSize()),
			() -> assertEquals("", info.getName())
		);
	}

	@Test
	@DisplayName("skill snapshots read the same arrays the stat packet updates")
	void getSkillSnapshots_shouldReadSkillArrays() {
		int oldXp = Class103.anIntArray207[3];
		int oldLevel = Static395.anIntArray502[3];
		try {
			Class103.anIntArray207[3] = 99_000;
			Static395.anIntArray502[3] = 42;
			GameClient.SkillSnapshot hitpoints = client.getSkillSnapshots().stream()
				.filter(snapshot -> snapshot.getSkill() == Skill.HITPOINTS).findFirst()
				.orElseThrow(() -> new AssertionError("missing hitpoints snapshot"));
			assertEquals(99_000, hitpoints.getXp());
			assertEquals(42, hitpoints.getLevel());
		} finally {
			Class103.anIntArray207[3] = oldXp;
			Static395.anIntArray502[3] = oldLevel;
		}
	}

	@Test
	@DisplayName("a tile pile expands into the three stacks the client picks from")
	void getGroundItems_shouldExpandAPileIntoItsStacks() {
		ObjStackEntity pile = new ObjStackEntity();
		pile.anInt755 = 995;
		pile.anInt756 = 3;
		pile.anInt758 = 556;
		pile.anInt752 = 1;
		pile.anInt746 = -1;
		pile.anInt749 = 0;

		List<GameClient.GroundItemInfo> items = new ArrayList<>();
		DeobGameClient.addPile(items, pile, 12, 34, 1);

		assertEquals(2, items.size(), "an unused slot (-1) is not an item");
		GameClient.GroundItemInfo coin = items.get(0);
		GameClient.GroundItemInfo bones = items.get(1);
		assertAll(
			() -> assertEquals(995, coin.getId()),
			() -> assertEquals(3, coin.getQuantity()),
			() -> assertEquals("Item 995", coin.getName(), "no item table in a unit test, so the id stands in"),
			() -> assertEquals(12 * 128 + 64, coin.getLocalX(), "local positions are tile centres"),
			() -> assertEquals(34 * 128 + 64, coin.getLocalY()),
			() -> assertEquals(1, coin.getPlane()),
			() -> assertEquals(556, bones.getId()),
			() -> assertEquals(1, bones.getQuantity())
		);
	}

	@Test
	@DisplayName("addMenuEntry appends a working entry to the client menu")
	void addMenuEntry_shouldAppendToTheClientMenu() {
		client.addMenuEntry("Tag", "Guard", MenuAction.RUNELITE.getId(), 50, 3200, 3201);

		MenuEntry[] entries = client.getMenuEntries();

		assertEquals(1, entries.length);
		MenuEntry entry = entries[0];
		assertAll(
			() -> assertEquals("Tag", entry.getOption()),
			() -> assertEquals("Guard", entry.getTarget()),
			() -> assertEquals(MenuAction.RUNELITE.getId(), entry.getType()),
			() -> assertEquals(50, entry.getIdentifier()),
			() -> assertEquals(3200, entry.getParam0()),
			() -> assertEquals(3201, entry.getParam1()),
			() -> assertEquals(1, Skybox.anInt6710, "the entry counts as a menu row, as the client's own do")
		);
	}

	@Test
	@DisplayName("a plugin entry does not fire the added event back at the plugins")
	void addMenuEntry_shouldNotPostMenuEntryAdded() {
		EventBus eventBus = new EventBus();
		eventBus.register(recorder);
		RuneLiteEvents.install(eventBus::post);

		client.addMenuEntry("Tag", "Guard", MenuAction.RUNELITE.getId(), 50, 3200, 3201);

		assertEquals(0, recorder.entryAdded, "a plugin's own entry must not re-enter onMenuEntryAdded");

		// The client's own entries still post, so the guard is narrow.
		MenuEventHook.postEntryAdded("Examine", "Guard", 1003, 50, 3200, 3201);

		assertEquals(1, recorder.entryAdded);
		assertTrue(recorder.lastTarget.equals("Guard"));
	}

	/** Counts the menu added events a subscriber sees. */
	static final class Recorder {
		private int entryAdded;
		private String lastTarget = "";

		@Subscribe
		public void onMenuEntryAdded(MenuEntryAdded event) {
			entryAdded++;
			lastTarget = event.getTarget();
		}
	}
}
