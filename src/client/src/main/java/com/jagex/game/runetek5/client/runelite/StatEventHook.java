package com.jagex.game.runetek5.client.runelite;

import net.runelite.api.Skill;
import net.runelite.api.events.StatChanged;

/**
 * Stat events from the client's skill update call site.
 *
 * <p>592 has no per-skill packet hook of its own: the server's skill update
 * lands in the script op that writes the client's level and experience arrays,
 * which is where this is called from.
 */
public final class StatEventHook {

	private StatEventHook() {
	}

	/**
	 * Posts one {@link StatChanged}.
	 *
	 * <p>The arguments are in the order the skill op reads them off the packet -
	 * the experience (a four-byte value) and then the level (a byte) - because
	 * that is also the order it stores them in, and {@code StatChanged} takes them
	 * the same way round. Both are {@code int}s, so a swap is silent: this signature
	 * is deliberately the call site's, not the reverse.
	 *
	 * @param skillIndex the 592 skill index
	 * @param xp         the experience the client just stored
	 * @param level      the level the client just stored
	 */
	public static void post(int skillIndex, int xp, int level) {
		if (!RuneLiteEvents.isActive()) {
			return;
		}
		Skill skill = SkillMapping.fromDeobIndex(skillIndex);
		if (skill == null) {
			return;
		}
		net.runelite.client.game.GameEventBridgeHooks.markDirectStatHooks();
		// 592 carries one level per skill, so it stands in for both the base and the
		// boosted level.
		RuneLiteEvents.post(new StatChanged(skill, xp, level, level));
	}
}
