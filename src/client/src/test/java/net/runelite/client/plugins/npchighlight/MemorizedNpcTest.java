package net.runelite.client.plugins.npchighlight;

import static org.junit.jupiter.api.Assertions.assertEquals;

import com.GameClient;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class MemorizedNpcTest
{
	private static MemorizedNpc npc()
	{
		return new MemorizedNpc(new GameClient.NpcInfo(3, 50, "Guard", 3200, 3200, 0, 0, 1, 21, false, false));
	}

	@Test
	@DisplayName("the countdown runs from the death tick to the respawn, never below zero")
	void countsDownFromTheDeathTick()
	{
		MemorizedNpc npc = npc();
		npc.setDiedOnTick(100);
		npc.setRespawnTime(10);

		assertEquals(10, npc.ticksUntilRespawn(100));
		assertEquals(5, npc.ticksUntilRespawn(105));
		assertEquals(0, npc.ticksUntilRespawn(110));
		assertEquals(0, npc.ticksUntilRespawn(120));
	}

	@Test
	@DisplayName("the seconds count down inside the tick with the wall clock")
	void secondsCountDownInsideTheTick()
	{
		MemorizedNpc npc = npc();
		npc.setDiedOnTick(100);
		npc.setRespawnTime(10);

		assertEquals(6.0, npc.secondsUntilRespawn(100, 0), 0.001);
		assertEquals(3.0, npc.secondsUntilRespawn(100, 3000), 0.001);
		assertEquals(0.0, npc.secondsUntilRespawn(100, 9000), 0.001);
	}

	@Test
	@DisplayName("an NPC whose respawn time has not been seen counts nothing down")
	void unknownRespawnTimeCountsNothing()
	{
		MemorizedNpc npc = npc();

		assertEquals(0, npc.ticksUntilRespawn(1000));
		assertEquals(0.0, npc.secondsUntilRespawn(1000, 0), 0.001);
	}

	@Test
	@DisplayName("a memorized NPC remembers its index, name and size")
	void remembersTheNpc()
	{
		MemorizedNpc npc = new MemorizedNpc(new GameClient.NpcInfo(9, 51, "Duke", 3200, 3200, 0, 0, 3, 200, false, false));

		assertEquals(9, npc.getNpcIndex());
		assertEquals("Duke", npc.getNpcName());
		assertEquals(3, npc.getNpcSize());
	}
}
