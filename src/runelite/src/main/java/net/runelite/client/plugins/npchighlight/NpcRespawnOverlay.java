package net.runelite.client.plugins.npchighlight;

import com.GameClient;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.text.DecimalFormat;
import java.text.NumberFormat;
import java.util.Locale;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.coords.WorldPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;

/**
 * Draws the respawn countdown of tagged NPCs on the tile they died on.
 *
 * <p>Ported from upstream's {@code NpcRespawnOverlay}: the remaining time is
 * counted in game ticks and interpolated with the wall clock since the last
 * tick, so the number moves smoothly between ticks.
 */
class NpcRespawnOverlay extends Overlay
{
	// Anything but white text is quite hard to see since it is drawn on
	// a dark background
	private static final Color TEXT_COLOR = Color.WHITE;

	private static final NumberFormat TIME_LEFT_FORMATTER = DecimalFormat.getInstance(Locale.US);

	static
	{
		((DecimalFormat) TIME_LEFT_FORMATTER).applyPattern("#0.0");
	}

	private final GameClient client;
	private final NpcIndicatorsConfig config;
	private final NpcIndicatorsPlugin plugin;

	@Inject
	NpcRespawnOverlay(GameClient client, NpcIndicatorsConfig config, NpcIndicatorsPlugin plugin)
	{
		this.client = client;
		this.config = config;
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_SCENE);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final Map<Integer, MemorizedNpc> deadNpcsToDisplay = plugin.getDeadNpcsToDisplay();
		if (deadNpcsToDisplay.isEmpty() || !config.showRespawnTimer())
		{
			return null;
		}

		for (MemorizedNpc npc : deadNpcsToDisplay.values())
		{
			renderNpcRespawn(npc, graphics);
		}

		return null;
	}

	private void renderNpcRespawn(MemorizedNpc npc, Graphics2D graphics)
	{
		if (npc.getPossibleRespawnLocations().isEmpty())
		{
			return;
		}

		final WorldPoint respawnLocation = npc.getPossibleRespawnLocations().get(0);
		final LocalPoint lp = LocalPoint.fromWorld(client, respawnLocation.getX(), respawnLocation.getY());

		if (lp == null)
		{
			return;
		}

		final int size = Math.max(1, npc.getNpcSize());
		final int offset = Perspective.LOCAL_TILE_SIZE * (size - 1) / 2;
		final LocalPoint centerLp = new LocalPoint(lp.getX() + offset, lp.getY() + offset);
		final Polygon poly = Perspective.getCanvasTileAreaPoly(client, centerLp, size);
		renderPoly(graphics, config.highlightColor(), config.fillColor(), poly);

		final long millisSinceTickUpdate = System.currentTimeMillis() - plugin.getLastTickUpdate().toEpochMilli();
		final String timeLeftStr = TIME_LEFT_FORMATTER.format(
			npc.secondsUntilRespawn(plugin.getTickCount(), millisSinceTickUpdate));
		final int textWidth = graphics.getFontMetrics().stringWidth(timeLeftStr);
		final int textHeight = graphics.getFontMetrics().getAscent();
		final Point canvasPoint = Perspective.localToCanvas(client, centerLp, respawnLocation.getPlane());

		if (canvasPoint != null)
		{
			final Point canvasCenterPoint = new Point(
				canvasPoint.getX() - textWidth / 2,
				canvasPoint.getY() + textHeight / 2);
			OverlayUtil.renderTextLocation(graphics, canvasCenterPoint, timeLeftStr, TEXT_COLOR);
		}
	}

	private void renderPoly(Graphics2D graphics, Color borderColor, Color fillColor, Shape polygon)
	{
		if (polygon == null)
		{
			return;
		}

		graphics.setColor(borderColor);
		graphics.setStroke(new BasicStroke((float) config.borderWidth()));
		graphics.draw(polygon);
		graphics.setColor(fillColor);
		graphics.fill(polygon);
	}
}
