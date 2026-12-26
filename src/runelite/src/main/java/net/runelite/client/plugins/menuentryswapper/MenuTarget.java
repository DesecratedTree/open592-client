package net.runelite.client.plugins.menuentryswapper;

import com.GameClient;
import net.runelite.api.MenuEntry;

/** Raw 592 operation numbers from the scene and component menu builders. */
enum MenuTarget
{
	NPC, OBJECT, GROUND_ITEM, COMPONENT;

	static MenuTarget of(MenuEntry entry)
	{
		// Never promote a +2000 deprioritized action or an injected plugin row.
		switch (entry.getType())
		{
			case 11: case 15: case 21: case 3: case 50:
				return NPC;
			case 18: case 45: case 23: case 25: case 1007:
				return OBJECT;
			case 49: case 51: case 16: case 4: case 2:
				return GROUND_ITEM;
			case 9: case 48: case 1002:
				return COMPONENT;
			default:
				return null;
		}
	}

	boolean matches(MenuEntry a, MenuEntry b)
	{
		if (of(b) != this || a.getParam0() != b.getParam0() || a.getParam1() != b.getParam1())
		{
			return false;
		}
		if (this == COMPONENT)
		{
			return a.getItemId() == b.getItemId();
		}
		return a.getSceneKey() == b.getSceneKey() && a.getIdentifier() == b.getIdentifier();
	}

	/** Persist by definition, never by NPC spawn index, coordinates or backpack slot. */
	String key(GameClient client, MenuEntry entry, boolean shift)
	{
		String prefix = shift ? "shift_" : "left_";
		switch (this)
		{
			case NPC:
				GameClient.NpcInfo npc = client.getNpc(entry.getIdentifier());
				return npc == null || npc.getId() < 0 ? null : prefix + "npc_" + npc.getId();
			case OBJECT:
				return prefix + "object_" + ((entry.getSceneKey() >>> 32) & 0x7fffffffL);
			case COMPONENT:
				if (entry.getItemId() >= 0 && (entry.getParam1() >>> 16) == 149)
				{
					return prefix + "item_" + entry.getItemId();
				}
				return prefix + "ui_" + entry.getParam1() + "_" + entry.getItemId();
			default:
				return null;
		}
	}
}
