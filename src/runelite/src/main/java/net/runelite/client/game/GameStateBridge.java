package net.runelite.client.game;

import com.GameClient;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Iterator;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Value;
import net.runelite.api.events.ClientTick;
import net.runelite.api.events.NpcDespawned;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;

/**
 * Keeps the short-lived memory the shell needs across events.
 *
 * <p>This used to diff the facade every client tick to invent NPC, ground item
 * and stat events. Those diffs read a facade that returns nothing, so they
 * never produced an event, and the real events now come from the client's own
 * call sites: {@code Class154} posts NPC spawns, {@code GzipDecompressor} posts
 * the despawns a scene rebuild clears, and the skill, varp, widget and menu
 * hooks post from their deob sites. What is left here is only what has to be
 * remembered: where NPCs were when they despawned, so loot can be attributed.
 */
@Singleton
public class GameStateBridge
{
	private static final long RECENT_NPC_TTL_MILLIS = 10000L;

	private final ArrayDeque<RecentNpc> recentNpcDespawns = new ArrayDeque<>();

	@Inject
	private GameStateBridge(GameClient client, EventBus eventBus)
	{
		// Both are part of the shell's wiring contract; the bridge itself only
		// remembers, so neither is stored.
	}

	@Subscribe
	public void onClientTick(ClientTick tick)
	{
		expireRecentNpcs();
	}

	@Subscribe
	public void onNpcDespawned(NpcDespawned event)
	{
		if (!(event.getNpc() instanceof GameClient.NpcInfo))
		{
			return;
		}

		GameClient.NpcInfo npc = (GameClient.NpcInfo) event.getNpc();
		recentNpcDespawns.addLast(new RecentNpc(npc.getId(), npc.getName(), npc.getLocalX(), npc.getLocalY(), npc.getPlane(), System.currentTimeMillis()));
	}

	public Collection<RecentNpc> getRecentNpcDespawns()
	{
		return new ArrayList<>(recentNpcDespawns);
	}

	public RecentNpc findRecentNpcSource(GameClient.GroundItemInfo item)
	{
		RecentNpc nearest = null;
		int nearestDistance = Integer.MAX_VALUE;
		long now = System.currentTimeMillis();
		for (RecentNpc npc : recentNpcDespawns)
		{
			if (npc.getPlane() != item.getPlane() || now - npc.getTime() > RECENT_NPC_TTL_MILLIS)
			{
				continue;
			}

			int distance = Math.abs(npc.getLocalX() - item.getLocalX()) + Math.abs(npc.getLocalY() - item.getLocalY());
			if (distance < nearestDistance)
			{
				nearest = npc;
				nearestDistance = distance;
			}
		}

		return nearest != null && nearestDistance <= 1536 ? nearest : null;
	}

	private void expireRecentNpcs()
	{
		long now = System.currentTimeMillis();
		for (Iterator<RecentNpc> it = recentNpcDespawns.iterator(); it.hasNext(); )
		{
			if (now - it.next().getTime() > RECENT_NPC_TTL_MILLIS)
			{
				it.remove();
			}
		}
	}

	@Value
	public static class RecentNpc
	{
		int id;
		String name;
		int localX;
		int localY;
		int plane;
		long time;
	}
}
