package net.runelite.client.plugins.npchighlight;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.GameClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * The height an NPC's name is projected at.
 *
 * <p>NpcInfo's height is the NPC's own model height in local units, which the
 * client also places the NPC's overhead text and health bar at, so the name
 * follows the model instead of sitting at one fixed height above every NPC.
 */
class NpcNameHeightTest
{
	private static GameClient.NpcInfo npc(int height)
	{
		return new GameClient.NpcInfo(1234, "Goblin", 3200, 3200, 0, height);
	}

	@Test
	@DisplayName("a normal NPC's name sits just above its model, not at a fixed height")
	void namesFollowTheModelHeight()
	{
		assertEquals(128 + NpcIndicatorsOverlay.NAME_HEIGHT_MARGIN, NpcIndicatorsOverlay.nameHeight(npc(128)));
	}

	@Test
	@DisplayName("a large NPC's name sits above its own, taller model")
	void largeNpcsGetHigherNames()
	{
		int small = NpcIndicatorsOverlay.nameHeight(npc(128));
		int large = NpcIndicatorsOverlay.nameHeight(npc(480));

		assertEquals(480 + NpcIndicatorsOverlay.NAME_HEIGHT_MARGIN, large);
		assertTrue(large > small, "the larger model's name must be projected higher");
	}

	@Test
	@DisplayName("a payload with no height draws just above the tile")
	void missingHeightIsJustTheMargin()
	{
		assertEquals(NpcIndicatorsOverlay.NAME_HEIGHT_MARGIN, NpcIndicatorsOverlay.nameHeight(npc(0)));
		assertEquals(NpcIndicatorsOverlay.NAME_HEIGHT_MARGIN, NpcIndicatorsOverlay.nameHeight(npc(-32768)));
	}
}
