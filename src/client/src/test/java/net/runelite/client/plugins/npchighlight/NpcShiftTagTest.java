package net.runelite.client.plugins.npchighlight;

import com.GameClient;
import com.jagex.game.runetek5.client.input.keyboard.CanvasKeyRecorder;
import com.jagex.game.runetek5.client.menu.MenuBuilder;
import com.jagex.game.runetek5.client.runelite.DeobGameClient;
import com.jagex.game.runetek5.client.runelite.MenuEventHook;
import com.jagex.game.runetek5.client.runelite.RuneLiteEvents;
import com.jagex.game.runetek5.config.npc.NPCType;
import com.jagex.game.runetek5.deob.Class93;
import com.jagex.game.runetek5.deob.Class244;
import com.jagex.game.runetek5.deob.Static384;
import com.jagex.game.runetek5.entity.NPCEntity;
import com.jagex.game.runetek5.sign.SignLink;
import java.awt.Canvas;
import java.awt.event.KeyEvent;
import java.io.File;
import java.lang.reflect.Field;
import java.util.Arrays;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.plugins.itemhighlights.ItemHighlightsPlugin;
import net.runelite.client.eventbus.EventBus;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import static org.junit.jupiter.api.Assertions.*;

class NpcShiftTagTest
{
	private static final int INDEX = 4021;
	private static final String TARGET = "<col=ffff00>Guard (level-21)";
	private final DeobGameClient client = new DeobGameClient();
	private final NpcIndicatorsPlugin plugin = new NpcIndicatorsPlugin();
	private final Canvas canvas = new Canvas();
	private final Class244 previousKeys = Static384.aClass244_1;
	private final NPCEntity previousNpc = Class93.aClass16_Sub1_Sub5_Sub2Array1[INDEX];
	private final String vendor = SignLink.aString23;
	private final ScheduledExecutorService executor = Executors.newSingleThreadScheduledExecutor();
	private CanvasKeyRecorder keys;

	@BeforeEach
	void setup(@TempDir File home) throws Exception
	{
		SignLink.aString23 = "Unknown";
		keys = new CanvasKeyRecorder(canvas);
		Static384.aClass244_1 = keys;
		NPCEntity guard = new NPCEntity();
		guard.npcType = new NPCType();
		guard.npcType.aString70 = "Guard";
		guard.npcType.id = 9;
		Class93.aClass16_Sub1_Sub5_Sub2Array1[INDEX] = guard;

		EventBus bus = new EventBus();
		inject("client", client);
		ConfigManager manager = new ConfigManager(new File(home, "settings.properties"), executor, bus, client);
		inject("configManager", manager);
		inject("config", plugin.provideConfig(manager));
		bus.register(plugin);
		RuneLiteEvents.install(bus::post);
	}

	private void inject(String name, Object value) throws Exception
	{
		Field field = NpcIndicatorsPlugin.class.getDeclaredField(name);
		field.setAccessible(true);
		field.set(plugin, value);
	}

	@AfterEach
	void cleanup()
	{
		RuneLiteEvents.clear();
		MenuBuilder.reset();
		executor.shutdownNow();
		keys.method5486();
		Static384.aClass244_1 = previousKeys;
		SignLink.aString23 = vendor;
		Class93.aClass16_Sub1_Sub5_Sub2Array1[INDEX] = previousNpc;
	}

	private void shift(boolean down)
	{
		KeyEvent event = new KeyEvent(canvas, down ? KeyEvent.KEY_PRESSED : KeyEvent.KEY_RELEASED,
			0L, 0, KeyEvent.VK_SHIFT, KeyEvent.CHAR_UNDEFINED);
		if (down)
		{
			keys.keyPressed(event);
		}
		else
		{
			keys.keyReleased(event);
		}
		keys.method5487();
		assertEquals(down, client.isShiftPressed());
	}

	private MenuEntry[] menu(int opcode)
	{
		MenuBuilder.reset();
		MenuBuilder.append(opcode, false, INDEX, 0, TARGET, true, "Examine", 0, -1, -1);
		return client.getMenuEntries();
	}

	private void choose(String option)
	{
		MenuEntry entry = Arrays.stream(menu(1003)).filter(e -> option.equals(e.getOption())).findFirst()
			.orElseThrow(() -> new AssertionError("Missing " + option));
		assertEquals(INDEX, entry.getIdentifier());
		assertEquals(TARGET, entry.getTarget());
		shift(false);
		assertTrue(MenuEventHook.postOptionClicked(entry.getType(), option, TARGET, INDEX, 0, 0));
		shift(true);
	}

	@Test
	void shiftOnlyAddsTagsToNpcExamineAndKeepsItemActionsSeparate()
	{
		assertEquals(1, menu(1003).length);
		shift(true);
		assertEquals(1, menu(1008).length);
		assertEquals(1, menu(1009).length);
		assertEquals(3, menu(1003).length);
		assertFalse(MenuEventHook.postOptionClicked(MenuAction.RUNELITE.getId(), "Tag", TARGET, INDEX, 0, 0));
		assertFalse(plugin.isHighlighted(client.getNpc(INDEX)));
		assertFalse(MenuEventHook.postOptionClicked(1003, "Examine", TARGET, INDEX, 0, 0));
		Class93.aClass16_Sub1_Sub5_Sub2Array1[INDEX] = null;
		assertEquals(1, menu(1003).length);
	}

	@Test
	void itemPluginIgnoresNpcTagsEvenWithMatchingLabels()
	{
		MenuOptionClicked click = new MenuOptionClicked();
		click.setMenuAction(MenuAction.RUNELITE_NPC);
		click.setMenuOption("Tag");
		click.setId(INDEX);
		new ItemHighlightsPlugin().onMenuOptionClicked(click);
		assertFalse(click.isConsumed());
	}

	@Test
	void singleAndNameTagsToggleIndependently()
	{
		shift(true);
		GameClient.NpcInfo other = new GameClient.NpcInfo(INDEX + 1, 9, "Guard", 0, 0, 0, 0, 1, 21, false, false);
		choose("Tag");
		assertTrue(plugin.isHighlighted(client.getNpc(INDEX)));
		assertFalse(plugin.isHighlighted(other));
		choose("Un-tag");
		assertFalse(plugin.isHighlighted(client.getNpc(INDEX)));
		choose("Tag-All");
		assertTrue(plugin.isHighlighted(other));
		choose("Un-tag-All");
		assertFalse(plugin.isHighlighted(other));
	}
}
