package com.jagex.game.runetek5.client.runelite;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import net.runelite.api.Skill;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** The deob skill order is not the enum order, so the table is pinned here. */
class SkillMappingTest {

	@Test
	@DisplayName("every 592 skill index maps to its skill")
	void table_shouldMatchDeobOrder() {
		assertAll(
			() -> assertEquals(Skill.ATTACK, SkillMapping.fromDeobIndex(0)),
			() -> assertEquals(Skill.DEFENCE, SkillMapping.fromDeobIndex(1)),
			() -> assertEquals(Skill.STRENGTH, SkillMapping.fromDeobIndex(2)),
			() -> assertEquals(Skill.HITPOINTS, SkillMapping.fromDeobIndex(3)),
			() -> assertEquals(Skill.RANGED, SkillMapping.fromDeobIndex(4)),
			() -> assertEquals(Skill.PRAYER, SkillMapping.fromDeobIndex(5)),
			() -> assertEquals(Skill.MAGIC, SkillMapping.fromDeobIndex(6)),
			() -> assertEquals(Skill.COOKING, SkillMapping.fromDeobIndex(7)),
			() -> assertEquals(Skill.WOODCUTTING, SkillMapping.fromDeobIndex(8)),
			() -> assertEquals(Skill.FLETCHING, SkillMapping.fromDeobIndex(9)),
			() -> assertEquals(Skill.FISHING, SkillMapping.fromDeobIndex(10)),
			() -> assertEquals(Skill.FIREMAKING, SkillMapping.fromDeobIndex(11)),
			() -> assertEquals(Skill.CRAFTING, SkillMapping.fromDeobIndex(12)),
			() -> assertEquals(Skill.SMITHING, SkillMapping.fromDeobIndex(13)),
			() -> assertEquals(Skill.MINING, SkillMapping.fromDeobIndex(14)),
			() -> assertEquals(Skill.HERBLORE, SkillMapping.fromDeobIndex(15)),
			() -> assertEquals(Skill.AGILITY, SkillMapping.fromDeobIndex(16)),
			() -> assertEquals(Skill.THIEVING, SkillMapping.fromDeobIndex(17)),
			() -> assertEquals(Skill.SLAYER, SkillMapping.fromDeobIndex(18)),
			() -> assertEquals(Skill.FARMING, SkillMapping.fromDeobIndex(19)),
			() -> assertEquals(Skill.RUNECRAFT, SkillMapping.fromDeobIndex(20)),
			() -> assertEquals(Skill.HUNTER, SkillMapping.fromDeobIndex(21)),
			() -> assertEquals(Skill.CONSTRUCTION, SkillMapping.fromDeobIndex(22)),
			() -> assertEquals(Skill.SUMMONING, SkillMapping.fromDeobIndex(23))
		);
	}

	@Test
	@DisplayName("the unused slot and out-of-range indices map to nothing")
	void unmappedIndices_shouldReturnNull() {
		assertAll(
			() -> assertNull(SkillMapping.fromDeobIndex(24)),
			() -> assertNull(SkillMapping.fromDeobIndex(-1)),
			() -> assertNull(SkillMapping.fromDeobIndex(99))
		);
	}

	@Test
	@DisplayName("the table covers the client's 25-element skill arrays")
	void size_shouldCoverClientArrays() {
		assertEquals(25, SkillMapping.size());
	}
}
