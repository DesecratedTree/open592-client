/*
 * Copyright (c) 2018, Adam <Adam@sigterm.info>
 * Copyright (c) 2018, Kamiel
 * Copyright (c) 2019, Rami <https://github.com/Rami-J>
 * All rights reserved.
 *
 * Redistribution and use in source and binary forms, with or without
 * modification, are permitted provided that the following conditions are met:
 *
 * 1. Redistributions of source code must retain the above copyright notice, this
 *    list of conditions and the following disclaimer.
 * 2. Redistributions in binary form must reproduce the above copyright notice,
 *    this list of conditions and the following disclaimer in the documentation
 *    and/or other materials provided with the distribution.
 *
 * THIS SOFTWARE IS PROVIDED BY THE COPYRIGHT HOLDERS AND CONTRIBUTORS "AS IS" AND
 * ANY EXPRESS OR IMPLIED WARRANTIES, INCLUDING, BUT NOT LIMITED TO, THE IMPLIED
 * WARRANTIES OF MERCHANTABILITY AND FITNESS FOR A PARTICULAR PURPOSE ARE
 * DISCLAIMED. IN NO EVENT SHALL THE COPYRIGHT OWNER OR CONTRIBUTORS BE LIABLE FOR
 * ANY DIRECT, INDIRECT, INCIDENTAL, SPECIAL, EXEMPLARY, OR CONSEQUENTIAL DAMAGES
 * (INCLUDING, BUT NOT LIMITED TO, PROCUREMENT OF SUBSTITUTE GOODS OR SERVICES;
 * LOSS OF USE, DATA, OR PROFITS; OR BUSINESS INTERRUPTION) HOWEVER CAUSED AND
 * ON ANY THEORY OF LIABILITY, WHETHER IN CONTRACT, STRICT LIABILITY, OR TORT
 * (INCLUDING NEGLIGENCE OR OTHERWISE) ARISING IN ANY WAY OUT OF THE USE OF THIS
 * SOFTWARE, EVEN IF ADVISED OF THE POSSIBILITY OF SUCH DAMAGE.
 */
package net.runelite.client.plugins.menuentryswapper;

import com.GameClient;
import com.google.common.collect.ImmutableSet;
import com.google.common.collect.LinkedHashMultimap;
import com.google.common.collect.Multimap;
import com.google.inject.Provides;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.inject.Inject;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.events.PostMenuSort;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.util.Text;

import static com.google.common.base.Predicates.alwaysTrue;
import static com.google.common.base.Predicates.equalTo;
import static net.runelite.client.plugins.menuentryswapper.MenuEntrySwapperConfig.*;

@PluginDescriptor(
	name = "Menu Entry Swapper",
	description = "Swap default actions. Shift-right-click a target to configure left-click and shift-click.",
	tags = {"npcs", "inventory", "items", "objects"},
	enabledByDefault = false,
	loadWhenOutdated = true
)
public class MenuEntrySwapperPlugin extends Plugin
{
	private static final Set<String> ESSENCE_MINE_NPCS = ImmutableSet.of(
		"aubury",
		"archmage sedridor",
		"wizard distentor",
		"wizard cromperty",
		"brimstail"
	);

	private static final Set<String> TEMPOROSS_NPCS = ImmutableSet.of(
		"captain dudi",
		"captain pudi",
		"first mate deri",
		"first mate peri"
	);

	@Inject
	private GameClient client;

	@Inject
	private MenuEntrySwapperConfig config;

	@Inject
	private ConfigManager configManager;

	private final Multimap<String, Swap> swaps = LinkedHashMultimap.create();
	private final List<Runnable> choices = new ArrayList<>();

	@Provides
	MenuEntrySwapperConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(MenuEntrySwapperConfig.class);
	}

	@Override
	public void startUp()
	{
		setupSwaps();
	}

	@Override
	public void shutDown()
	{
		swaps.clear();
		choices.clear();
	}

	void setupSwaps()
	{
		swap("talk-to", "mage of zamorak", "teleport", config::swapAbyssTeleport);
		swap("talk-to", "bank", config::swapBank);
		swap("talk-to", "exchange", config::swapExchange);
		swap("talk-to", "help", config::swapHelp);
		// make sure assignment swap is higher priority than trade swap for slayer masters
		swap("talk-to", "assignment", config::swapAssignment);
		// make sure pay swaps are higher priority than trade swap for farmers
		swap("talk-to", "pay", config::swapPay);
		swapContains("talk-to", alwaysTrue(), "pay (", config::swapPay);
		swap("talk-to", "trade", config::swapTrade);
		swap("talk-to", "trade-with", config::swapTrade);
		swap("talk-to", "shop", config::swapTrade);
		swap("talk-to", "travel", config::swapTravel);
		swap("talk-to", "pay-fare", config::swapTravel);
		swap("talk-to", "charter", config::swapTravel);
		swap("talk-to", "take-boat", config::swapTravel);
		swap("talk-to", "fly", config::swapTravel);
		swap("talk-to", "jatizso", config::swapTravel);
		swap("talk-to", "neitiznot", config::swapTravel);
		swap("talk-to", "rellekka", config::swapTravel);
		swap("talk-to", "ungael", config::swapTravel);
		swap("talk-to", "pirate's cove", config::swapTravel);
		swap("talk-to", "waterbirth island", config::swapTravel);
		swap("talk-to", "island of stone", config::swapTravel);
		swap("talk-to", "miscellania", config::swapTravel);
		swap("talk-to", "follow", config::swapTravel);
		swap("talk-to", "transport", config::swapTravel);
		swap("talk-to", "quick-travel", config::swapQuick);
		swap("talk-to", ESSENCE_MINE_NPCS::contains, "teleport", config::swapEssenceMineTeleport);
		swap("talk-to", "deposit-items", config::swapDepositItems);
		swap("talk-to", TEMPOROSS_NPCS::contains, "leave", config::swapTemporossLeave);

		swap("pass", "energy barrier", "pay-toll(2-ecto)", config::swapTravel);
		swap("open", "gate", "pay-toll(10gp)", config::swapTravel);

		swap("inspect", "trapdoor", "travel", config::swapTravel);
		swap("board", "travel cart", "pay-fare", config::swapTravel);

		swap("board", "sacrificial boat", "quick-board", config::swapQuick);

		swap("cage", "harpoon", config::swapHarpoon);
		swap("big net", "harpoon", config::swapHarpoon);
		swap("net", "harpoon", config::swapHarpoon);

		swap("lure", "bait", config::swapBait);
		swap("net", "bait", config::swapBait);
		swap("small net", "bait", config::swapBait);

		swap("enter", "portal", "home", () -> config.swapHomePortal() == HouseMode.HOME);
		swap("enter", "portal", "build mode", () -> config.swapHomePortal() == HouseMode.BUILD_MODE);
		swap("enter", "portal", "friend's house", () -> config.swapHomePortal() == HouseMode.FRIENDS_HOUSE);

		for (String option : new String[]{"zanaris", "tree"})
		{
			swapContains(option, alwaysTrue(), "last-destination", () -> config.swapFairyRing() == FairyRingMode.LAST_DESTINATION);
			swapContains(option, alwaysTrue(), "configure", () -> config.swapFairyRing() == FairyRingMode.CONFIGURE);
		}

		swapContains("configure", alwaysTrue(), "last-destination", () ->
			config.swapFairyRing() == FairyRingMode.LAST_DESTINATION || config.swapFairyRing() == FairyRingMode.ZANARIS);
		swapContains("tree", alwaysTrue(), "zanaris", () -> config.swapFairyRing() == FairyRingMode.ZANARIS);

		swap("check", "reset", config::swapBoxTrap);
		swap("dismantle", "reset", config::swapBoxTrap);
		swap("take", "lay", config::swapBoxTrap);

		swap("pick-up", "chase", config::swapChase);

		swap("interact", target -> target.endsWith("birdhouse"), "empty", config::swapBirdhouseEmpty);

		swap("enter", "quick-enter", config::swapQuick);
		swap("enter-crypt", "quick-enter", config::swapQuick);
		swap("ring", "quick-start", config::swapQuick);
		swap("pass", "quick-pass", config::swapQuick);
		swap("pass", "quick pass", config::swapQuick);
		swap("open", "quick-open", config::swapQuick);
		swap("climb-down", "quick-start", config::swapQuick);
		swap("climb-down", "pay", config::swapQuick);

		swap("admire", "teleport", config::swapAdmire);
		swap("admire", "spellbook", config::swapAdmire);
		swap("admire", "perks", config::swapAdmire);

		swap("teleport menu", "emir's arena", config::swapJewelleryBox);
		swap("teleport menu", "castle wars", config::swapJewelleryBox);
		swap("teleport menu", "ferox enclave", config::swapJewelleryBox);
		swap("teleport menu", "fortis colosseum", config::swapJewelleryBox);
		swap("teleport menu", "burthorpe", config::swapJewelleryBox);
		swap("teleport menu", "barbarian outpost", config::swapJewelleryBox);
		swap("teleport menu", "corporeal beast", config::swapJewelleryBox);
		swap("teleport menu", "tears of guthix", config::swapJewelleryBox);
		swap("teleport menu", "wintertodt camp", config::swapJewelleryBox);
		swap("teleport menu", "warriors' guild", config::swapJewelleryBox);
		swap("teleport menu", "champions' guild", config::swapJewelleryBox);
		swap("teleport menu", "monastery", config::swapJewelleryBox);
		swap("teleport menu", "ranging guild", config::swapJewelleryBox);
		swap("teleport menu", "fishing guild", config::swapJewelleryBox);
		swap("teleport menu", "mining guild", config::swapJewelleryBox);
		swap("teleport menu", "crafting guild", config::swapJewelleryBox);
		swap("teleport menu", "cooking guild", config::swapJewelleryBox);
		swap("teleport menu", "woodcutting guild", config::swapJewelleryBox);
		swap("teleport menu", "farming guild", config::swapJewelleryBox);
		swap("teleport menu", "miscellania", config::swapJewelleryBox);
		swap("teleport menu", "grand exchange", config::swapJewelleryBox);
		swap("teleport menu", "falador park", config::swapJewelleryBox);
		swap("teleport menu", "dondakan's rock", config::swapJewelleryBox);
		swap("teleport menu", "edgeville", config::swapJewelleryBox);
		swap("teleport menu", "karamja", config::swapJewelleryBox);
		swap("teleport menu", "draynor village", config::swapJewelleryBox);
		swap("teleport menu", "al kharid", config::swapJewelleryBox);

		Arrays.asList(
			"annakarl", "ape atoll dungeon", "ardougne", "barrows", "battlefront", "camelot", "carrallanger",
			"catherby", "cemetery", "draynor manor", "falador", "fenkenstrain's castle", "fishing guild", "ghorrock",
			"grand exchange", "great kourend", "harmony island", "kharyrll", "lumbridge", "arceuus library",
			"lunar isle", "marim", "mind altar", "salve graveyard", "seers' village", "senntisten", "troll stronghold",
			"varrock", "watchtower", "waterbirth island", "weiss", "west ardougne", "yanille"
		).forEach(location -> swap(location, "portal nexus", "teleport menu", config::swapPortalNexus));

		swap("shared", "private", config::swapPrivate);

		swap("pick", "pick-lots", config::swapPick);

		swap("view offer", "abort offer", () -> shiftModifier() && config.swapGEAbort());

		swap("value", "buy 1", () -> shiftModifier() && config.shopBuy() == BuyMode.BUY_1);
		swap("value", "buy 5", () -> shiftModifier() && config.shopBuy() == BuyMode.BUY_5);
		swap("value", "buy 10", () -> shiftModifier() && config.shopBuy() == BuyMode.BUY_10);
		swap("value", "buy 50", () -> shiftModifier() && config.shopBuy() == BuyMode.BUY_50);

		swap("value", "sell 1", () -> shiftModifier() && config.shopSell() == SellMode.SELL_1);
		swap("value", "sell 5", () -> shiftModifier() && config.shopSell() == SellMode.SELL_5);
		swap("value", "sell 10", () -> shiftModifier() && config.shopSell() == SellMode.SELL_10);
		swap("value", "sell 50", () -> shiftModifier() && config.shopSell() == SellMode.SELL_50);

		swap("wear", "tele to poh", config::swapTeleToPoh);

		swap("wear", "rub", config::swapTeleportItem);
		swap("wear", "teleport", config::swapTeleportItem);
		swap("wield", "teleport", config::swapTeleportItem);
		swap("wield", "invoke", config::swapTeleportItem);
		swap("wear", "teleports", config::swapTeleportItem);

		swap("wear", "farm teleport", () -> config.swapArdougneCloakMode() == ArdougneCloakMode.FARM);
		swap("wear", "monastery teleport", () -> config.swapArdougneCloakMode() == ArdougneCloakMode.MONASTERY);

		swap("wear", "gem mine", () -> config.swapKaramjaGlovesMode() == KaramjaGlovesMode.GEM_MINE);
		swap("wear", "slayer master", () -> config.swapKaramjaGlovesMode() == KaramjaGlovesMode.SLAYER_MASTER);

		swap("equip", "kourend woodland", () -> config.swapRadasBlessingMode() == RadasBlessingMode.KOUREND_WOODLAND);
		swap("equip", "mount karuulm", () -> config.swapRadasBlessingMode() == RadasBlessingMode.MOUNT_KARUULM);

		swap("wear", "ecto teleport", () -> config.swapMorytaniaLegsMode() == MorytaniaLegsMode.ECTOFUNTUS);
		swap("wear", "burgh teleport", () -> config.swapMorytaniaLegsMode() == MorytaniaLegsMode.BURGH_DE_ROTT);

		swap("wear", "nardah", () -> config.swapDesertAmuletMode() == DesertAmuletMode.NARDAH);
		swap("wear", "kalphite cave", () -> config.swapDesertAmuletMode() == DesertAmuletMode.KALPHITE_CAVE);

		swap("bury", "use", config::swapBones);

		swap("clean", "use", config::swapHerbs);

		swap("collect-note", "collect-item", () -> config.swapGEItemCollect() == GEItemCollectMode.ITEMS);
		swap("collect-notes", "collect-items", () -> config.swapGEItemCollect() == GEItemCollectMode.ITEMS);

		swap("collect-item", "collect-note", () -> config.swapGEItemCollect() == GEItemCollectMode.NOTES);
		swap("collect-items", "collect-notes", () -> config.swapGEItemCollect() == GEItemCollectMode.NOTES);

		swap("collect to inventory", "collect to bank", () -> config.swapGEItemCollect() == GEItemCollectMode.BANK);
		swap("collect", "bank", () -> config.swapGEItemCollect() == GEItemCollectMode.BANK);
		swap("collect-note", "bank", () -> config.swapGEItemCollect() == GEItemCollectMode.BANK);
		swap("collect-notes", "bank", () -> config.swapGEItemCollect() == GEItemCollectMode.BANK);
		swap("collect-item", "bank", () -> config.swapGEItemCollect() == GEItemCollectMode.BANK);
		swap("collect-items", "bank", () -> config.swapGEItemCollect() == GEItemCollectMode.BANK);

		swap("tan 1", "tan all", config::swapTan);

		swap("climb", "climb-up", () -> (shiftModifier() ? config.swapStairsShiftClick() : config.swapStairsLeftClick()) == MenuEntrySwapperConfig.StairsMode.CLIMB_UP);
		swap("climb", "climb-down", () -> (shiftModifier() ? config.swapStairsShiftClick() : config.swapStairsLeftClick()) == MenuEntrySwapperConfig.StairsMode.CLIMB_DOWN);
	}

	private void swap(String option, String swappedOption, Supplier<Boolean> enabled)
	{
		swap(option, alwaysTrue(), swappedOption, enabled);
	}

	private void swap(String option, String target, String swappedOption, Supplier<Boolean> enabled)
	{
		swap(option, equalTo(target), swappedOption, enabled);
	}

	private void swap(String option, Predicate<String> targetPredicate, String swappedOption, Supplier<Boolean> enabled)
	{
		swaps.put(option, new Swap(alwaysTrue(), targetPredicate, swappedOption, enabled, true));
	}

	private void swapContains(String option, Predicate<String> targetPredicate, String swappedOption, Supplier<Boolean> enabled)
	{
		swaps.put(option, new Swap(alwaysTrue(), targetPredicate, swappedOption, enabled, false));
	}

	private boolean shiftModifier()
	{
		return client.isShiftPressed();
	}

	@Subscribe
	public void onPostMenuSort(PostMenuSort event)
	{
		client.sortMenuEntries(this::sort);
	}

	void sort(MenuEntry[] entries)
	{
		if (entries.length < 2)
		{
			return;
		}
		boolean shift = shiftModifier();
		boolean[] visited = new boolean[entries.length];
		boolean[] belowWalk = new boolean[entries.length];
		int walk = -1;
		for (int i = entries.length - 1; i >= 0; i--)
		{
			if (entries[i].getType() == 44)
			{
				walk = i;
			}
			MenuTarget target = MenuTarget.of(entries[i]);
			if (visited[i] || target == null)
			{
				continue;
			}
			for (int j = i - 1; j >= 0; j--)
			{
				if (target.matches(entries[i], entries[j]))
				{
					visited[j] = true;
				}
			}

			String key = target.key(client, entries[i], shift);
			String custom = key == null ? null : configManager.getConfiguration(GROUP, key);
			if ("walk here".equals(custom) || (custom == null && shift && preferWalk(target)))
			{
				for (int j = i; j >= 0; j--)
				{
					if (target.matches(entries[i], entries[j]))
					{
						belowWalk[j] = true;
					}
				}
				continue;
			}

			int preferred = custom == null ? -1 : find(entries, i, target, custom, true);
			if (preferred < 0 && shift && target == MenuTarget.COMPONENT)
			{
				preferred = bankSwap(entries, i);
			}
			if (preferred < 0)
			{
				String option = Text.standardize(entries[i].getOption());
				String name = Text.standardize(entries[i].getTarget());
				for (Swap rule : swaps.get(option))
				{
					if (rule.getTargetPredicate().test(name) && rule.getEnabled().get())
					{
						preferred = find(entries, i, target, rule.getSwappedOption(), rule.isStrict());
						if (preferred >= 0)
						{
							break;
						}
					}
				}
			}
			if (preferred >= 0)
			{
				MenuEntry primary = entries[i];
				entries[i] = entries[preferred];
				entries[preferred] = primary;
				entries[i].setForceLeftClick(true);
			}
		}

		// Move only opted-in targets below Walk here. Other overlapping targets keep priority.
		if (walk >= 0)
		{
			for (int i = walk + 1; i < entries.length; i++)
			{
				if (belowWalk[i])
				{
					MenuEntry moved = entries[i];
					System.arraycopy(entries, walk, entries, walk + 1, i - walk);
					entries[walk++] = moved;
				}
			}
		}
	}

	private boolean preferWalk(MenuTarget target)
	{
		switch (target)
		{
			case NPC: return config.npcShiftClickWalkHere();
			case OBJECT: return config.objectShiftClickWalkHere();
			case GROUND_ITEM: return config.groundItemShiftClickWalkHere();
			default: return false;
		}
	}

	// Component operation numbers vary across bank, deposit box and storage interfaces.
	private int bankSwap(MenuEntry[] entries, int index)
	{
		String option = Text.standardize(entries[index].getOption());
		if (option.startsWith("withdraw") && config.bankWithdrawShiftClick() != ShiftWithdrawMode.OFF)
		{
			return find(entries, index, MenuTarget.COMPONENT, Text.standardize(config.bankWithdrawShiftClick().toString()), true);
		}
		if (option.startsWith("deposit") && config.bankDepositShiftClick() != ShiftDepositMode.OFF)
		{
			if (config.bankDepositShiftClick() == ShiftDepositMode.EXTRA_OP)
			{
				for (int i = index - 1; i >= 0; i--)
				{
					if (MenuTarget.COMPONENT.matches(entries[index], entries[i]) && entries[i].getIdentifier() == 9
						&& !Text.standardize(entries[i].getOption()).startsWith("deposit")
						&& !Text.standardize(entries[i].getOption()).equals("examine"))
					{
						return i;
					}
				}
				return -1;
			}
			return find(entries, index, MenuTarget.COMPONENT, Text.standardize(config.bankDepositShiftClick().toString()), true);
		}
		return -1;
	}

	private static int find(MenuEntry[] entries, int index, MenuTarget target, String wanted, boolean strict)
	{
		for (int i = index; i >= 0; i--)
		{
			if (!target.matches(entries[index], entries[i]))
			{
				continue;
			}
			String candidate = Text.standardize(entries[i].getOption());
			if (strict ? candidate.equals(wanted) : candidate.contains(wanted))
			{
				return i;
			}
		}
		return -1;
	}

	/** 592 has a flat menu. Offer explicit choices below the original actions on Shift-right-click. */
	@Subscribe
	public void onMenuOpened(MenuOpened event)
	{
		choices.clear();
		if (!shiftModifier())
		{
			return;
		}
		MenuEntry[] entries = event.getMenuEntries();
		int room = Math.min(500, (client.getCanvasHeight() - 26) / 16) - entries.length;
		for (int i = entries.length - 1; i >= 0; i--)
		{
			MenuTarget target = MenuTarget.of(entries[i]);
			if (target == null || target == MenuTarget.GROUND_ITEM)
			{
				continue;
			}
			if (target == MenuTarget.NPC && !config.npcCustomization()
				|| target == MenuTarget.OBJECT && !config.objectCustomization())
			{
				return;
			}

			for (boolean shift : new boolean[]{false, true})
			{
				if (target == MenuTarget.COMPONENT && !(shift ? config.shiftClickCustomization() : config.leftClickCustomization()))
				{
					continue;
				}
				String key = target.key(client, entries[i], shift);
				if (key == null)
				{
					return;
				}
				String prefix = shift ? "Shift-click" : "Left-click";
				String current = configManager.getConfiguration(GROUP, key);
				if (current != null && choices.size() < room)
				{
					choice("Reset " + prefix, entries[i].getTarget(), () -> configManager.unsetConfiguration(GROUP, key));
				}
				for (int j = i; j >= 0 && choices.size() < room; j--)
				{
					MenuEntry entry = entries[j];
					boolean walk = entry.getType() == 44 && target != MenuTarget.COMPONENT;
					if (!walk && !target.matches(entries[i], entry))
					{
						continue;
					}
					String option = walk ? "walk here" : Text.standardize(entry.getOption());
					if (option.isEmpty() || option.equals("attack") || option.equals("examine") || option.equals(current))
					{
						continue;
					}
					choice(prefix + ": " + Text.removeTags(entry.getOption()), entries[i].getTarget(),
						() -> configManager.setConfiguration(GROUP, key, option));
				}
			}
			return;
		}
	}

	private void choice(String label, String target, Runnable action)
	{
		choices.add(action);
		client.addMenuEntry(label, target, MenuAction.RUNELITE_SWAP.getId(), choices.size(), 0, 0);
	}

	@Subscribe
	public void onMenuOptionClicked(MenuOptionClicked event)
	{
		if (event.getMenuAction() == MenuAction.RUNELITE_SWAP)
		{
			event.consume();
			int index = event.getId() - 1;
			if (index >= 0 && index < choices.size())
			{
				choices.get(index).run();
				choices.clear();
			}
		}
	}
}
