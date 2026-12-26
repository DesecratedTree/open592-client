package net.runelite.client.plugins.menuentryswapper;

import static org.junit.jupiter.api.Assertions.*;

import com.jagex.game.runetek5.client.input.keyboard.CanvasKeyRecorder;
import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.client.menu.MenuBuilder;
import com.jagex.game.runetek5.client.menu.MenuSelection;
import com.jagex.game.runetek5.client.menu.MenuState;
import com.jagex.game.runetek5.client.runelite.DeobGameClient;
import com.jagex.game.runetek5.client.runelite.MenuEventHook;
import com.jagex.game.runetek5.client.runelite.RuneLiteEvents;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class101;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Static384;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.sign.SignLink;
import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.io.File;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MenuEntrySwapperPluginTest
{
	private final DeobGameClient client = new DeobGameClient();
	private final MenuEntrySwapperPlugin plugin = new MenuEntrySwapperPlugin();
	private final EventBus bus = new EventBus();
	private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
	private final Class244 oldKeys = Static384.aClass244_1;
	private final String vendor = SignLink.aString23;
	private final int height = EffectiveVertex.anInt5346;
	private final boolean oldShift = MenuState.isShiftClickEnabled();
	private final Canvas canvas = new Canvas();
	private CanvasKeyRecorder keyboard;
	private ConfigManager settings;
	private MenuOptionClicked clicked;

	@BeforeEach
	void start(@TempDir File home) throws Exception
	{
		SignLink.aString23 = "Unknown";
		keyboard = new CanvasKeyRecorder(canvas);
		Static384.aClass244_1 = keyboard;
		EffectiveVertex.anInt5346 = 503;
		settings = new ConfigManager(new File(home, "settings.properties"), executor, bus, client);
		inject("configManager", settings);
		inject("config", plugin.provideConfig(settings));
		inject("client", client);
		plugin.startUp();
		bus.register(plugin);
		RuneLiteEvents.install(event -> {
			bus.post(event);
			if (event instanceof MenuOptionClicked)
			{
				clicked = (MenuOptionClicked) event;
				clicked.consume();
			}
		});
		MenuBuilder.reset();
	}

	private void inject(String name, Object value) throws Exception
	{
		Field field = MenuEntrySwapperPlugin.class.getDeclaredField(name);
		field.setAccessible(true);
		field.set(plugin, value);
	}

	@AfterEach
	void stop()
	{
		RuneLiteEvents.clear();
		plugin.shutDown();
		executor.shutdownNow();
		Component.aClass183_47.method4138();
		MenuBuilder.reset();
		MenuState.setShiftClickEnabled(oldShift);
		EffectiveVertex.anInt5346 = height;
		keyboard.method5486();
		Static384.aClass244_1 = oldKeys;
		SignLink.aString23 = vendor;
	}

	private void shift(boolean down)
	{
		KeyEvent key = new KeyEvent(canvas, down ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED, 0L, 0,
			KeyEvent.VK_SHIFT, KeyEvent.CHAR_UNDEFINED);
		if (down)
		{
			keyboard.keyPressed(key);
		}
		else
		{
			keyboard.keyReleased(key);
		}
		keyboard.method5487();
	}

	private void npc(String option, int type, int index)
	{
		MenuBuilder.append(type, false, index, 0, "<col=ffff00>Banker", true, option, 0, -1, 12);
	}

	private void widget(String option, int opcode, int operation, int slot, int group)
	{
		MenuBuilder.append(opcode, false, operation, slot, "Shark", true, option, group << 16, 385, -1);
	}

	private MenuEntry top()
	{
		MenuEntry[] entries = client.getMenuEntries();
		return entries[entries.length - 1];
	}

	@Test
	void nativeDefaultClickUsesTheSwappedNodeAndOriginalIdentifier()
	{
		npc("Bank", 15, 4201);
		npc("Talk-to", 11, 4201);
		Component.aClass183_47.method4137(new KeyRecordEntry());
		MenuSelection.process();
		assertEquals("Bank", top().getOption());
		assertNotNull(clicked);
		assertEquals("Bank", clicked.getMenuOption());
		assertEquals(4201, clicked.getId());
		assertTrue(clicked.isConsumed());
	}

	@Test
	void disabledSettingAndUnregisteredPluginLeaveTheNativeOrderAlone()
	{
		settings.setConfiguration(MenuEntrySwapperConfig.GROUP, "swapBanker", false);
		npc("Bank", 15, 7);
		npc("Talk-to", 11, 7);
		MenuSelection.process();
		assertEquals("Talk-to", top().getOption());
		bus.unregister(plugin);
		settings.setConfiguration(MenuEntrySwapperConfig.GROUP, "swapBanker", true);
		MenuSelection.process();
		assertEquals("Talk-to", top().getOption());
	}

	@Test
	void prioritizesAssignmentOverTradeAndNeverCrossesSpawnIndices()
	{
		npc("Bank", 15, 42);
		npc("Assignment", 21, 43);
		npc("Trade", 15, 43);
		npc("Talk-to", 11, 43);
		MenuSelection.process();
		assertEquals("Assignment", top().getOption());
		assertEquals(43, top().getIdentifier());
	}

	@Test
	void preservesPackedObjectKeysAndIgnoresForgedPermutations()
	{
		long key = (12345L << 32) | 0x81001234L;
		MenuBuilder.append(45, false, key, 52, "Gate", true, "Quick-open", 63, -1, 17);
		MenuBuilder.append(18, false, key, 52, "Gate", true, "Open", 63, -1, 18);
		MenuSelection.process();
		assertEquals("Quick-open", top().getOption());
		assertEquals(key, top().getSceneKey());
		assertEquals(52, top().getParam0());
		assertEquals(63, top().getParam1());
		assertEquals(17, MenuSelection.cursorId());
		client.sortMenuEntries(entries -> entries[1] = entries[0]);
		assertEquals("Quick-open", top().getOption());
	}

	@Test
	void shiftWithdrawPromotesTheRealLowPriorityOperationOnlyInItsSlot()
	{
		settings.setConfiguration(MenuEntrySwapperConfig.GROUP, "bankWithdrawShiftClick", ShiftWithdrawMode.WITHDRAW_ALL);
		widget("Withdraw-All", 1002, 7, 8, 762);
		widget("Withdraw-All", 1002, 7, 9, 762);
		widget("Withdraw-1", 48, 1, 8, 762);
		MenuSelection.process();
		assertEquals("Withdraw-1", top().getOption());
		shift(true);
		MenuSelection.process();
		assertEquals("Withdraw-All", top().getOption());
		assertEquals(8, top().getParam0());
		assertEquals(7, top().getIdentifier());
		assertFalse(Class101.method2677());
		assertFalse(client.isShiftClickEnabled());
	}

	@Test
	void walkHereMovesOnlyTheConfiguredTargetBelowOtherSceneActions()
	{
		shift(true);
		settings.setConfiguration(MenuEntrySwapperConfig.GROUP, "npcShiftClickWalkHere", true);
		MenuBuilder.append(44, false, 0, 2, "", true, "Walk here", 5, -1, -1);
		MenuBuilder.append(16, false, 1, 2, "Coins", true, "Take", 5, -1, -1);
		npc("Talk-to", 11, 123);
		MenuSelection.process();
		assertEquals("Take", top().getOption());
		assertEquals("Walk here", client.getMenuEntries()[1].getOption());
	}

	@Test
	void shiftMenuCanSetAndResetAnItemPreferenceAcrossSlots()
	{
		shift(true);
		widget("Drop", 1002, 7, 3, 149);
		widget("Eat", 48, 1, 3, 149);
		MenuSelection.process();
		choose("Left-click: Drop");
		MenuBuilder.reset();
		shift(false);
		widget("Drop", 1002, 7, 11, 149);
		widget("Eat", 48, 1, 11, 149);
		MenuSelection.process();
		assertEquals("Drop", top().getOption());
		assertEquals(11, top().getParam0());
		shift(true);
		choose("Reset Left-click");
		shift(false);
		MenuBuilder.reset();
		widget("Drop", 1002, 7, 11, 149);
		widget("Eat", 48, 1, 11, 149);
		MenuSelection.process();
		assertEquals("Eat", top().getOption());
	}

	private void choose(String label)
	{
		MenuEventHook.postMenuOpened();
		MenuEntry entry = Arrays.stream(client.getMenuEntries()).filter(row -> row.getOption().equals(label))
			.findFirst().orElseThrow(() -> new AssertionError("Missing " + label));
		MenuEventHook.postOptionClicked(entry.getType(), label, entry.getTarget(), entry.getIdentifier(), 0, 0);
	}
}
