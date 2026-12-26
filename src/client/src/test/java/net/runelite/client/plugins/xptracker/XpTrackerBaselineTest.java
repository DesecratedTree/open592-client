package net.runelite.client.plugins.xptracker;

import com.GameClient;
import net.runelite.api.Skill;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class XpTrackerBaselineTest
{
	@Test
	void loginBurstIsIgnoredUntilTheSecondGameTick()
	{
		assertFalse(XpTrackerPlugin.tracksStat(false, 0));
		assertFalse(XpTrackerPlugin.tracksStat(true, 2));
		assertFalse(XpTrackerPlugin.tracksStat(true, 1));
		assertTrue(XpTrackerPlugin.tracksStat(true, 0));
	}

	@Test
	void loginSyncStartsAtCurrentExperience()
	{
		XpTrackerPlugin.XpState state = XpTrackerPlugin.baseline(null,
			new GameClient.SkillSnapshot(Skill.AGILITY, 5_000, 20, 20), 100);
		assertEquals(5_000, state.getStartXp());
		assertEquals(0, state.getGained());
		assertEquals(0, state.getActions());
	}

	@Test
	void offlineExperienceDoesNotCountAsSessionGain()
	{
		XpTrackerPlugin.XpState old = new XpTrackerPlugin.XpState(
			Skill.AGILITY, 4_000, 4_300, 300, 20, 20, 3, 100, 50);
		XpTrackerPlugin.XpState state = XpTrackerPlugin.baseline(old,
			new GameClient.SkillSnapshot(Skill.AGILITY, 4_800, 21, 21), 100);
		assertEquals(4_500, state.getStartXp());
		assertEquals(4_800, state.getCurrentXp());
		assertEquals(300, state.getGained());
		assertEquals(3, state.getActions());
	}

	@Test
	void lowerExperienceStartsANewBaseline()
	{
		XpTrackerPlugin.XpState old = new XpTrackerPlugin.XpState(
			Skill.AGILITY, 4_000, 4_300, 300, 20, 20, 3, 100, 50);
		XpTrackerPlugin.XpState state = XpTrackerPlugin.baseline(old,
			new GameClient.SkillSnapshot(Skill.AGILITY, 2_000, 15, 15), 100);
		assertEquals(2_000, state.getStartXp());
		assertEquals(0, state.getGained());
		assertEquals(0, state.getActions());
	}
}
