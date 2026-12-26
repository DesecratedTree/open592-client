package com.jagex.game.runetek5.client.runelite;

import net.runelite.api.Skill;

/**
 * Maps a 592 skill index onto RuneLite's {@link Skill}.
 *
 * <p>The ported enum is not a mirror of the deob order: it carries the fork's
 * extra entries and puts {@code OVERALL} last, so indexing
 * {@code Skill.values()} with a deob index would silently shift every skill.
 * The deob's own arrays are size 25, indices 0..23 are the trainable skills and
 * 24 is unused by the client's script op, so 24 maps to nothing.
 *
 * <p>Pure on purpose: table-tested, no deob statics.
 */
public final class SkillMapping {

	private static final Skill[] SKILLS = {
		Skill.ATTACK,
		Skill.DEFENCE,
		Skill.STRENGTH,
		Skill.HITPOINTS,
		Skill.RANGED,
		Skill.PRAYER,
		Skill.MAGIC,
		Skill.COOKING,
		Skill.WOODCUTTING,
		Skill.FLETCHING,
		Skill.FISHING,
		Skill.FIREMAKING,
		Skill.CRAFTING,
		Skill.SMITHING,
		Skill.MINING,
		Skill.HERBLORE,
		Skill.AGILITY,
		Skill.THIEVING,
		Skill.SLAYER,
		Skill.FARMING,
		Skill.RUNECRAFT,
		Skill.HUNTER,
		Skill.CONSTRUCTION,
		Skill.SUMMONING,
		null
	};

	private SkillMapping() {
	}

	/**
	 * @param index the 592 skill index
	 * @return the matching skill, or null when the index names no skill
	 */
	public static Skill fromDeobIndex(int index) {
		if (index < 0 || index >= SKILLS.length) {
			return null;
		}
		return SKILLS[index];
	}

	/** Number of indices the table covers, for callers that validate a range. */
	public static int size() {
		return SKILLS.length;
	}
}
