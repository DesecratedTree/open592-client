package net.runelite.client.plugins.npchighlight;

import com.GameClient;
import com.google.inject.Provides;
import java.awt.Color;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.NpcDespawned;
import net.runelite.api.events.NpcSpawned;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.Text;
import net.runelite.client.util.WildcardMatcher;

@PluginDescriptor(
	name = "NPC Indicators",
	description = "Hold Shift and right-click an NPC to tag it or highlight all NPCs with its name.",
	tags = {"highlight", "minimap", "npcs", "overlay", "respawn", "tags"},
	enabledByDefault = true,
	loadWhenOutdated = true
)
public class NpcIndicatorsPlugin extends Plugin
{
	private static final String LEGACY_GROUP = "npchighlight";
	private static final String TAG = "Tag";
	private static final String UNTAG = "Un-tag";
	private static final String TAG_ALL = "Tag-All";
	private static final String UNTAG_ALL = "Un-tag-All";
	private static final String TAG_COLOR = "Tag color";
	private static final String TAG_STYLE = "Tag style";
	private static final String HIGHLIGHT_COLOR_KEY_PREFIX = "highlightcolor_";
	private static final String TAG_STYLE_KEY_PREFIX = "tagstyle_";

	/** An NPC further than this from the player did not respawn where it died. */
	private static final int MAX_ACTOR_VIEW_RANGE = 15;
	/** The longest known respawn time, in ticks (held by Suspicious Water). */
	private static final int MAX_RESPAWN_TIME_TICKS = 500;

	private final Set<Integer> taggedNpcIndexes = new HashSet<>();

	/** Tagged NPCs whose respawn is being timed, by index. */
	private final Map<Integer, MemorizedNpc> memorizedNpcs = new HashMap<>();
	/** The memorized NPCs whose respawn countdown should be drawn, by index. */
	private final Map<Integer, MemorizedNpc> deadNpcsToDisplay = new HashMap<>();

	/** Tagged NPCs that spawned this tick: they still have to prove they respawned. */
	private final List<GameClient.NpcInfo> spawnedNpcsThisTick = new ArrayList<>();
	/** Tagged NPCs that despawned this tick, with where they were. */
	private final List<DespawnedNpc> despawnedNpcsThisTick = new ArrayList<>();

	private Instant lastTickUpdate = Instant.now();
	private int tickCount;
	private WorldPoint lastPlayerLocation;
	/** A world hop spawns every NPC again without any of them respawning. */
	private boolean skipNextSpawnCheck = true;

	private volatile boolean started;
	private volatile int lastNpcCount;
	private volatile int lastHighlightedCount;
	private volatile int lastRenderedCount;
	private volatile String lastTagClick = "none";
	private volatile String lastMenuEntry = "none";

	private static final class DespawnedNpc
	{
		private final WorldPoint coord;
		private final int index;

		private DespawnedNpc(WorldPoint coord, int index)
		{
			this.coord = coord;
			this.index = index;
		}
	}

	@Inject
	private GameClient client;

	@Inject
	private NpcIndicatorsOverlay overlay;

	@Inject
	private NpcRespawnOverlay npcRespawnOverlay;

	@Inject
	private NpcIndicatorsConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Provides
	NpcIndicatorsConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(NpcIndicatorsConfig.class);
	}

	@Override
	protected void startUp()
	{
		migrateLegacyConfig();
		overlayManager.add(overlay);
		overlayManager.add(npcRespawnOverlay);
		client.setNpcHullCapture(true);
		skipNextSpawnCheck = true;
		started = true;
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		overlayManager.remove(npcRespawnOverlay);
		client.setNpcHullCapture(false);
		taggedNpcIndexes.clear();
		memorizedNpcs.clear();
		deadNpcsToDisplay.clear();
		spawnedNpcsThisTick.clear();
		despawnedNpcsThisTick.clear();
		lastPlayerLocation = null;
		skipNextSpawnCheck = true;
		started = false;
		lastNpcCount = 0;
		lastHighlightedCount = 0;
		lastRenderedCount = 0;
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (event.getType() == MenuAction.EXAMINE_NPC.getId())
		{
			GameClient.NpcInfo npc = client.getNpc(event.getIdentifier());
			boolean shift = client.isShiftPressed();
			lastMenuEntry = "examine id=" + event.getIdentifier() + " npc=" + npcName(npc) + " shift=" + shift;
			if (shift && npc != null && npc.getName() != null && !npc.getName().isEmpty())
			{
				addTagMenuEntries(event, npc);
			}
		}

		if (config.highlightMenuStyle() == NpcIndicatorsConfig.MenuHighlightStyle.NONE)
		{
			return;
		}

		String npcName = npcNameFromTarget(event.getTarget());
		if (npcName == null || !highlightMatchesNPCName(npcName))
		{
			return;
		}

		MenuEntry[] entries = client.getMenuEntries();
		if (entries.length == 0)
		{
			return;
		}

		MenuEntry entry = entries[entries.length - 1];
		GameClient.NpcInfo npc = client.getNpc(event.getIdentifier());
		Color color = npc == null ? config.highlightColor() : getBorderColor(npc, config.highlightColor());
		entry.setTarget(recolorMenuTarget(entry.getTarget(), config.highlightMenuStyle(), color));
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		// Item Highlights uses the same labels and item IDs can equal NPC indices.
		if (event.getMenuAction() != MenuAction.RUNELITE_NPC)
		{
			return;
		}
		String option = Text.removeTags(event.getMenuOption());
		if (!TAG.equals(option) && !UNTAG.equals(option) && !TAG_ALL.equals(option) && !UNTAG_ALL.equals(option)
			&& !option.startsWith(TAG_COLOR) && !option.startsWith(TAG_STYLE))
		{
			return;
		}

		event.consume();
		GameClient.NpcInfo npc = client.getNpc(event.getId());
		if (npc == null)
		{
			return;
		}
		lastTagClick = option + " id=" + event.getId() + " npc=" + npc.getName();
		if (TAG.equals(option))
		{
			taggedNpcIndexes.add(npc.getIndex());
		}
		else if (UNTAG.equals(option))
		{
			taggedNpcIndexes.remove(npc.getIndex());
			memorizedNpcs.remove(npc.getIndex());
		}
		else if (option.startsWith(TAG_COLOR))
		{
			setNpcHighlightColor(npc.getId(), NpcTagOptions.nextColor(getNpcHighlightColor(npc.getId())));
		}
		else if (option.startsWith(TAG_STYLE))
		{
			setNpcTagStyle(npc.getId(), NpcTagOptions.nextStyle(getNpcTagStyle(npc.getId())));
		}
		else
		{
			setNameTagged(npc.getName(), TAG_ALL.equals(option));
		}
	}

	@Subscribe
	public void onNpcSpawned(NpcSpawned event)
	{
		GameClient.NpcInfo npc = event.getNpc() instanceof GameClient.NpcInfo ? (GameClient.NpcInfo) event.getNpc() : null;
		if (npc == null || npc.getName() == null || npc.getName().isEmpty())
		{
			return;
		}

		if (taggedNpcIndexes.contains(npc.getIndex()) || isHighlightedByConfig(npc))
		{
			memorizeNpc(npc);
			spawnedNpcsThisTick.add(npc);
		}
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		GameClient.NpcInfo npc = event.getNpc() instanceof GameClient.NpcInfo ? (GameClient.NpcInfo) event.getNpc() : null;
		if (npc == null)
		{
			return;
		}

		if (memorizedNpcs.containsKey(npc.getIndex()))
		{
			despawnedNpcsThisTick.add(new DespawnedNpc(worldPoint(npc), npc.getIndex()));
		}
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		tickCount++;
		removeOldHighlightedRespawns();
		validateSpawnedNpcs();
		lastTickUpdate = Instant.now();
		lastPlayerLocation = playerWorldPoint();
	}

	void recordRenderStats(int npcCount, int highlightedCount, int renderedCount)
	{
		lastNpcCount = npcCount;
		lastHighlightedCount = highlightedCount;
		lastRenderedCount = renderedCount;
	}

	String getDebugLine()
	{
		return "NPC Indicators: started=" + started
			+ " npcs=" + lastNpcCount
			+ " highlighted=" + lastHighlightedCount
			+ " drawn=" + lastRenderedCount
			+ " dead=" + deadNpcsToDisplay.size()
			+ " taggedIndexes=" + taggedNpcIndexes.size()
			+ " menu=" + lastMenuEntry
			+ " click=" + lastTagClick;
	}

	Map<Integer, MemorizedNpc> getDeadNpcsToDisplay()
	{
		return deadNpcsToDisplay;
	}

	Instant getLastTickUpdate()
	{
		return lastTickUpdate;
	}

	int getTickCount()
	{
		return tickCount;
	}

	/** The style one NPC is drawn with, honouring its per-NPC tag style. */
	NpcTagOptions getTagOptions(GameClient.NpcInfo npc)
	{
		return NpcTagOptions.resolve(
			getNpcTagStyle(npc.getId()),
			config.highlightHull(),
			config.highlightTile(),
			config.highlightTrueTile(),
			config.highlightSouthWestTile(),
			config.highlightSouthWestTrueTile(),
			config.highlightOutline());
	}

	/** The configured border colour, replaced by the NPC's own tag colour when it has one. */
	Color getBorderColor(GameClient.NpcInfo npc, Color configured)
	{
		Color tagColor = getNpcHighlightColor(npc.getId());
		return tagColor == null ? configured : tagColor;
	}

	Color getNpcHighlightColor(int npcId)
	{
		return configManager.getConfiguration(NpcIndicatorsConfig.GROUP, HIGHLIGHT_COLOR_KEY_PREFIX + npcId, Color.class);
	}

	private void setNpcHighlightColor(int npcId, Color color)
	{
		if (color == null)
		{
			configManager.unsetConfiguration(NpcIndicatorsConfig.GROUP, HIGHLIGHT_COLOR_KEY_PREFIX + npcId);
			return;
		}

		configManager.setConfiguration(NpcIndicatorsConfig.GROUP, HIGHLIGHT_COLOR_KEY_PREFIX + npcId, color);
	}

	private String getNpcTagStyle(int npcId)
	{
		return configManager.getConfiguration(NpcIndicatorsConfig.GROUP, TAG_STYLE_KEY_PREFIX + npcId);
	}

	private void setNpcTagStyle(int npcId, String style)
	{
		if (style == null)
		{
			configManager.unsetConfiguration(NpcIndicatorsConfig.GROUP, TAG_STYLE_KEY_PREFIX + npcId);
			return;
		}

		configManager.setConfiguration(NpcIndicatorsConfig.GROUP, TAG_STYLE_KEY_PREFIX + npcId, style);
	}

	boolean isHighlighted(GameClient.NpcInfo npc)
	{
		if (!shouldRender(npc))
		{
			return false;
		}

		if (taggedNpcIndexes.contains(npc.getIndex()))
		{
			return true;
		}

		return isHighlightedByConfig(npc);
	}

	boolean shouldRender(GameClient.NpcInfo npc)
	{
		if (npc == null)
		{
			return false;
		}

		if (config.ignoreDeadNpcs() && npc.isDying())
		{
			return false;
		}

		return !config.ignorePets() || !npc.isFollower();
	}

	List<String> getHighlights()
	{
		String configNpcs = config.getNpcToHighlight();
		if (configNpcs == null || configNpcs.isEmpty())
		{
			return Collections.emptyList();
		}

		return Text.fromCSV(configNpcs);
	}

	private boolean isHighlightedByConfig(GameClient.NpcInfo npc)
	{
		return parseIds(config.npcIdsToHighlight()).contains(npc.getId())
			|| highlightMatchesNPCName(npc.getName());
	}

	private boolean highlightMatchesNPCName(String npcName)
	{
		if (npcName == null)
		{
			return false;
		}

		for (String highlight : getHighlights())
		{
			if (WildcardMatcher.matches(highlight, npcName))
			{
				return true;
			}
		}

		return false;
	}

	private void addTagMenuEntries(MenuEntryAdded event, GameClient.NpcInfo npc)
	{
		String target = event.getTarget();
		boolean indexTagged = taggedNpcIndexes.contains(npc.getIndex());
		boolean nameTagged = getHighlights().stream().anyMatch(npc.getName()::equalsIgnoreCase);
		boolean wildcardMatch = getHighlights().stream()
			.filter(highlight -> !highlight.equalsIgnoreCase(npc.getName()))
			.anyMatch(highlight -> WildcardMatcher.matches(highlight, npc.getName()));

		client.addMenuEntry(indexTagged ? UNTAG : TAG, target, MenuAction.RUNELITE_NPC.getId(), npc.getIndex(), event.getActionParam0(), event.getActionParam1());
		if (!wildcardMatch)
		{
			client.addMenuEntry(nameTagged ? UNTAG_ALL : TAG_ALL, target, MenuAction.RUNELITE_NPC.getId(), npc.getIndex(), event.getActionParam0(), event.getActionParam1());
		}

		// Tag color and tag style are submenus upstream; the ported menu cannot nest
		// entries, so each option is one entry that cycles through its values.
		if (indexTagged || nameTagged || wildcardMatch)
		{
			client.addMenuEntry(TAG_COLOR + ": " + NpcTagOptions.colorName(getNpcHighlightColor(npc.getId())),
				target, MenuAction.RUNELITE_NPC.getId(), npc.getIndex(), event.getActionParam0(), event.getActionParam1());
			client.addMenuEntry(TAG_STYLE + ": " + NpcTagOptions.styleName(getNpcTagStyle(npc.getId())),
				target, MenuAction.RUNELITE_NPC.getId(), npc.getIndex(), event.getActionParam0(), event.getActionParam1());
		}
	}

	private void memorizeNpc(GameClient.NpcInfo npc)
	{
		memorizedNpcs.putIfAbsent(npc.getIndex(), new MemorizedNpc(npc));
	}

	private void removeOldHighlightedRespawns()
	{
		deadNpcsToDisplay.values().removeIf(x ->
			x.getRespawnTime() < 0 || x.getDiedOnTick() + x.getRespawnTime() <= tickCount + 1);
	}

	/**
	 * Confirms the spawns and despawns seen this tick really happened in view:
	 * an NPC that merely walked into or out of the scene did not respawn, and
	 * must not start or finish a countdown.
	 */
	private void validateSpawnedNpcs()
	{
		if (skipNextSpawnCheck)
		{
			skipNextSpawnCheck = false;
		}
		else
		{
			for (DespawnedNpc npc : despawnedNpcsThisTick)
			{
				if (lastPlayerLocation == null || !isInViewRange(lastPlayerLocation, npc.coord))
				{
					continue;
				}

				MemorizedNpc memorized = memorizedNpcs.get(npc.index);
				if (memorized != null)
				{
					memorized.setDiedOnTick(tickCount);

					if (!memorized.getPossibleRespawnLocations().isEmpty())
					{
						deadNpcsToDisplay.put(memorized.getNpcIndex(), memorized);
					}
				}
			}

			for (GameClient.NpcInfo npc : spawnedNpcsThisTick)
			{
				WorldPoint npcLocation = worldPoint(npc);
				if (lastPlayerLocation == null || !isInViewRange(lastPlayerLocation, npcLocation))
				{
					continue;
				}

				MemorizedNpc memorized = memorizedNpcs.get(npc.getIndex());
				if (memorized == null)
				{
					continue;
				}

				if (memorized.getDiedOnTick() != -1)
				{
					int respawnTime = tickCount - memorized.getDiedOnTick();

					// A kill seen, then the area left, can record a respawn far longer
					// than the real one, so only a shorter observed time replaces it.
					if ((memorized.getRespawnTime() == -1 || respawnTime < memorized.getRespawnTime())
						&& respawnTime <= MAX_RESPAWN_TIME_TICKS)
					{
						memorized.setRespawnTime(respawnTime);
					}

					memorized.setDiedOnTick(-1);
				}

				List<WorldPoint> locations = memorized.getPossibleRespawnLocations();
				locations.removeIf(x -> !x.equals(npcLocation));

				if (locations.isEmpty())
				{
					locations.add(npcLocation);
				}
			}
		}

		spawnedNpcsThisTick.clear();
		despawnedNpcsThisTick.clear();
	}

	private static boolean isInViewRange(WorldPoint a, WorldPoint b)
	{
		return a.distanceTo(b) < MAX_ACTOR_VIEW_RANGE;
	}

	private WorldPoint worldPoint(GameClient.NpcInfo npc)
	{
		return WorldPoint.fromLocal(client, npc.getLocalX(), npc.getLocalY(), npc.getPlane());
	}

	private WorldPoint playerWorldPoint()
	{
		if (!client.hasLocalPlayer())
		{
			return null;
		}

		return WorldPoint.fromLocal(client, client.getLocalPlayerLocalX(), client.getLocalPlayerLocalY(), client.getPlane());
	}

	private void setNameTagged(String npcName, boolean tagged)
	{
		List<String> highlights = new ArrayList<>(getHighlights());
		highlights.removeIf(npcName::equalsIgnoreCase);
		if (tagged)
		{
			highlights.add(npcName);
		}

		config.setNpcToHighlight(Text.toCSV(highlights));
	}

	private static String recolorMenuTarget(String target, NpcIndicatorsConfig.MenuHighlightStyle style, Color color)
	{
		if (style == NpcIndicatorsConfig.MenuHighlightStyle.NONE)
		{
			return target;
		}

		if (style == NpcIndicatorsConfig.MenuHighlightStyle.BOTH)
		{
			return ColorUtil.prependColorTag(Text.removeTags(target), color);
		}

		String name;
		String level;
		if (target.contains(" (level-"))
		{
			int levelStart = target.lastIndexOf(" (level-");
			name = target.substring(0, levelStart);
			level = target.substring(levelStart);
		}
		else
		{
			name = target;
			level = null;
		}

		if (style == NpcIndicatorsConfig.MenuHighlightStyle.NAME)
		{
			String recolored = ColorUtil.prependColorTag(Text.removeTags(name), color);
			return level == null ? recolored : recolored + level;
		}

		if (style == NpcIndicatorsConfig.MenuHighlightStyle.LEVEL)
		{
			return level == null ? target : name + ColorUtil.prependColorTag(Text.removeTags(level), color);
		}

		throw new IllegalArgumentException("Unknown NPC menu highlight style " + style);
	}

	private static String npcNameFromTarget(String target)
	{
		if (target == null || target.isEmpty())
		{
			return null;
		}

		String cleaned = Text.removeTags(target).trim();
		if (cleaned.contains(" -> "))
		{
			cleaned = cleaned.substring(cleaned.lastIndexOf(" -> ") + 4).trim();
		}

		int levelStart = cleaned.lastIndexOf(" (level-");
		if (levelStart >= 0)
		{
			cleaned = cleaned.substring(0, levelStart).trim();
		}

		return cleaned.isEmpty() ? null : cleaned;
	}

	private static Set<Integer> parseIds(String value)
	{
		Set<Integer> ids = new HashSet<>();
		if (value == null)
		{
			return ids;
		}

		for (String token : value.split("[,\\n]"))
		{
			try
			{
				ids.add(Integer.parseInt(token.trim()));
			}
			catch (NumberFormatException ignored)
			{
			}
		}
		return ids;
	}

	private static String npcName(GameClient.NpcInfo npc)
	{
		return npc == null || npc.getName() == null ? "none" : npc.getName();
	}

	private void migrateLegacyConfig()
	{
		copyLegacy("npcToHighlight", "npcToHighlight");
		copyLegacy("npcIdsToHighlight", "npcIdsToHighlight");
		copyLegacy("highlightHull", "highlightHull");
		copyLegacy("highlightTile", "highlightTile");
		copyLegacy("drawNames", "drawNames");
		copyLegacy("highlightColor", "npcColor");
	}

	private void copyLegacy(String oldKey, String newKey)
	{
		if (configManager.getConfiguration(NpcIndicatorsConfig.GROUP, newKey) != null)
		{
			return;
		}

		String legacy = configManager.getConfiguration(LEGACY_GROUP, oldKey);
		if (legacy != null)
		{
			configManager.setConfiguration(NpcIndicatorsConfig.GROUP, newKey, legacy);
		}
	}
}
