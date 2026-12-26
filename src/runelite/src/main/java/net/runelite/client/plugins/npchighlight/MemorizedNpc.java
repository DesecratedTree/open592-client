package net.runelite.client.plugins.npchighlight;

import com.GameClient;
import java.util.ArrayList;
import java.util.List;
import net.runelite.api.Constants;
import net.runelite.api.coords.WorldPoint;

/**
 * A tagged NPC whose respawn is being timed.
 *
 * <p>Ported from upstream: the NPC's death tick and observed respawn time are
 * counted in game ticks, and the tiles it could respawn on are narrowed down as
 * it is seen spawning again.
 */
class MemorizedNpc
{
	private final int npcIndex;
	private final String npcName;
	private final int npcSize;

	/** The tick the NPC died on, or -1 while it is alive. */
	private int diedOnTick = -1;

	/** The ticks it takes the NPC to respawn, or -1 until one has been seen. */
	private int respawnTime = -1;

	private final List<WorldPoint> possibleRespawnLocations = new ArrayList<>(2);

	MemorizedNpc(GameClient.NpcInfo npc)
	{
		this.npcName = npc.getName();
		this.npcIndex = npc.getIndex();
		this.npcSize = Math.max(1, npc.getSize());
	}

	/**
	 * The ticks left before the respawn, never negative. A -1 respawn time (one
	 * that has not been observed yet) counts as nothing left.
	 */
	int ticksUntilRespawn(int tickCount)
	{
		return Math.max(0, diedOnTick + respawnTime - tickCount);
	}

	/**
	 * The seconds left before the respawn, counting down inside the current
	 * tick, exactly as the upstream respawn overlay shows it.
	 */
	double secondsUntilRespawn(int tickCount, long millisSinceTickUpdate)
	{
		final double base = ticksUntilRespawn(tickCount) * (Constants.GAME_TICK_LENGTH / 1000.0);
		return Math.max(0.0, base - millisSinceTickUpdate / 1000.0);
	}

	int getNpcIndex()
	{
		return npcIndex;
	}

	String getNpcName()
	{
		return npcName;
	}

	int getNpcSize()
	{
		return npcSize;
	}

	int getDiedOnTick()
	{
		return diedOnTick;
	}

	void setDiedOnTick(int diedOnTick)
	{
		this.diedOnTick = diedOnTick;
	}

	int getRespawnTime()
	{
		return respawnTime;
	}

	void setRespawnTime(int respawnTime)
	{
		this.respawnTime = respawnTime;
	}

	List<WorldPoint> getPossibleRespawnLocations()
	{
		return possibleRespawnLocations;
	}
}
