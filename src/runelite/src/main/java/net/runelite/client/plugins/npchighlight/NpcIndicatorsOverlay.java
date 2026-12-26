package net.runelite.client.plugins.npchighlight;

import com.GameClient;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Perspective;
import net.runelite.api.Point;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;
import net.runelite.client.ui.overlay.OverlayUtil;

@Singleton
class NpcIndicatorsOverlay extends Overlay
{
	/** How far above the top of the NPC's model its name sits, in local units. */
	static final int NAME_HEIGHT_MARGIN = 15;

	private final GameClient client;
	private final NpcIndicatorsPlugin plugin;
	private final NpcIndicatorsConfig config;

	@Inject
	private NpcIndicatorsOverlay(GameClient client, NpcIndicatorsPlugin plugin, NpcIndicatorsConfig config)
	{
		this.client = client;
		this.plugin = plugin;
		this.config = config;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(OverlayPriority.HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		graphics.setFont(FontManager.getRunescapeSmallFont());
		int npcCount = 0;
		int highlightedCount = 0;
		int renderedCount = 0;

		for (GameClient.NpcInfo npc : client.getNpcs())
		{
			npcCount++;
			if (!plugin.isHighlighted(npc))
			{
				continue;
			}

			highlightedCount++;
			if (renderNpc(graphics, npc))
			{
				renderedCount++;
			}
		}

		plugin.recordRenderStats(npcCount, highlightedCount, renderedCount);
		if (config.debugOverlay())
		{
			renderDebug(graphics);
		}

		return null;
	}

	private boolean renderNpc(Graphics2D graphics, GameClient.NpcInfo npc)
	{
		// A per-NPC tag style replaces the global render style for that NPC, and a
		// per-NPC tag colour replaces every border colour it would otherwise use.
		NpcTagOptions style = plugin.getTagOptions(npc);
		Color border = plugin.getBorderColor(npc, config.highlightColor());
		Color fill = config.fillColor();
		Color hullBorder = plugin.getBorderColor(npc, config.hullColor());
		Color hullFill = config.hullFillColor();
		Color trueTileBorder = plugin.getBorderColor(npc, config.trueTileColor());
		Color trueTileFill = config.trueTileFillColor();
		BasicStroke stroke = new BasicStroke(Math.max(1.0f, (float) config.borderWidth()));
		LocalPoint localPoint = new LocalPoint(npc.getLocalX(), npc.getLocalY());
		LocalPoint trueLocalPoint = new LocalPoint(npc.getTrueLocalX(), npc.getTrueLocalY());
		boolean drew = false;
		int plane = client.getPlane();

		if (style.isHull())
		{
			drew |= renderNpcHull(graphics, npc, hullBorder, hullFill, stroke, config.hullOutline());
		}

		if (style.isOutline())
		{
			drew |= renderModelOutline(graphics, npc, border, stroke);
		}

		if (style.isTile())
		{
			drew |= renderTileArea(graphics, localPoint, plane, npc.getSize(), border, fill, stroke, config.tileOutline());
		}

		if (style.isTrueTile())
		{
			drew |= renderTileArea(graphics, trueLocalPoint, plane, npc.getSize(), trueTileBorder, trueTileFill, stroke, config.trueTileOutline());
		}

		if (style.isSouthWestTile())
		{
			drew |= renderTileArea(graphics, southWestTile(localPoint, npc.getSize()), plane, 1, border, fill, stroke, config.southWestTileOutline());
		}

		if (style.isSouthWestTrueTile())
		{
			drew |= renderTileArea(graphics, southWestTile(trueLocalPoint, npc.getSize()), plane, 1, trueTileBorder, trueTileFill, stroke, config.southWestTrueTileOutline());
		}

		if (config.drawNames())
		{
			String name = formatNpcName(npc);
			// An NPC whose type the client has not resolved yet has no name to draw.
			if (name != null && !name.isEmpty())
			{
				Point textLocation = Perspective.getCanvasTextLocation(client, graphics, localPoint, name, nameHeight(npc));
				if (textLocation != null)
				{
					OverlayUtil.renderTextLocation(graphics, textLocation, name, getNameColor(npc, border));
					drew = true;
				}
			}
		}

		return drew;
	}

	/**
	 * The hull of the model the client drew, exactly as upstream fills it: the
	 * convex outline of all the model's visible faces, filled with the hull's
	 * own colour and outlined with the same colour at the configured width.
	 */
	private boolean renderNpcHull(Graphics2D graphics, GameClient.NpcInfo npc, Color border, Color fill, BasicStroke stroke, boolean outline)
	{
		Polygon polygon = hullPolygon(npc);
		if (polygon == null)
		{
			return false;
		}

		renderShape(graphics, polygon, border, fill, stroke, outline);
		return true;
	}

	/**
	 * The outline render style: the model hull's border with no fill. Upstream
	 * outlines the model itself with a feather in 3D; the overlay only has the
	 * projected hull, so the feather is drawn as fading halo strokes around the
	 * border instead.
	 */
	private boolean renderModelOutline(Graphics2D graphics, GameClient.NpcInfo npc, Color color, BasicStroke stroke)
	{
		Polygon polygon = hullPolygon(npc);
		if (polygon == null)
		{
			return false;
		}

		Color originalColor = graphics.getColor();
		java.awt.Stroke originalStroke = graphics.getStroke();
		int feather = Math.max(0, Math.min(4, config.outlineFeather()));

		for (int i = feather; i >= 1; i--)
		{
			graphics.setColor(new Color(color.getRed(), color.getGreen(), color.getBlue(),
				Math.max(1, color.getAlpha() / (i + 1))));
			graphics.setStroke(new BasicStroke(stroke.getLineWidth() + i * 2.0f));
			graphics.draw(polygon);
		}

		graphics.setColor(color);
		graphics.setStroke(stroke);
		graphics.draw(polygon);
		graphics.setStroke(originalStroke);
		graphics.setColor(originalColor);
		return true;
	}

	/**
	 * The canvas hull of the model the client drew for this NPC, or null when the
	 * client has not drawn it this frame.
	 */
	private Polygon hullPolygon(GameClient.NpcInfo npc)
	{
		GameClient.NpcHullInfo hull = client.getNpcHull(npc.getIndex());
		if (hull == null)
		{
			return null;
		}

		int[] points = hull.getPoints();
		if (points == null || points.length < 6)
		{
			return null;
		}

		// A vertex just inside the near plane can project thousands of pixels away.
		// Kept inside a box the rasterizer can still represent, those points shape
		// the hull the same way without overflowing into garbage.
		int width = Math.max(1, client.getCanvasWidth());
		int height = Math.max(1, client.getCanvasHeight());
		int limitX = width * 8;
		int limitY = height * 8;

		Polygon polygon = new Polygon();
		for (int i = 0; i + 1 < points.length; i += 2)
		{
			polygon.addPoint(clamp(points[i], -limitX, width + limitX),
				clamp(points[i + 1], -limitY, height + limitY));
		}

		return polygon;
	}

	private static int clamp(int value, int min, int max)
	{
		return Math.max(min, Math.min(max, value));
	}

	private boolean renderTileArea(Graphics2D graphics, LocalPoint localPoint, int plane, int size, Color border, Color fill, BasicStroke stroke, boolean outline)
	{
		Polygon tile = Perspective.getCanvasTileAreaPoly(client, localPoint, Math.max(1, size), Math.max(1, size), plane, 0);
		if (tile != null)
		{
			renderShape(graphics, tile, border, fill, stroke, outline);
			return true;
		}

		return false;
	}

	private static void renderShape(Graphics2D graphics, Shape shape, Color border, Color fill, BasicStroke stroke, boolean outline)
	{
		Color originalColor = graphics.getColor();
		java.awt.Stroke originalStroke = graphics.getStroke();

		graphics.setColor(fill);
		graphics.fill(shape);
		if (outline)
		{
			graphics.setColor(border);
			graphics.setStroke(stroke);
			graphics.draw(shape);
		}

		graphics.setStroke(originalStroke);
		graphics.setColor(originalColor);
	}

	private void renderDebug(Graphics2D graphics)
	{
		String line = plugin.getDebugLine();
		String configLine = "NPC Indicators config: names=" + plugin.getHighlights().size()
			+ " hull=" + config.highlightHull()
			+ " tile=" + config.highlightTile()
			+ " namesOnNpc=" + config.drawNames();
		int x = 8;
		int y = 22;
		int width = Math.max(graphics.getFontMetrics().stringWidth(line), graphics.getFontMetrics().stringWidth(configLine)) + 12;
		int height = graphics.getFontMetrics().getHeight() * 2 + 10;

		graphics.setColor(new Color(0, 0, 0, 180));
		graphics.fillRect(x - 4, y - graphics.getFontMetrics().getAscent() - 4, width, height);
		graphics.setColor(Color.YELLOW);
		graphics.drawString(line, x, y);
		graphics.drawString(configLine, x, y + graphics.getFontMetrics().getHeight());
	}

	private static LocalPoint southWestTile(LocalPoint localPoint, int size)
	{
		int offset = Math.max(0, size - 1) * Perspective.LOCAL_TILE_SIZE / 2;
		return new LocalPoint(localPoint.getX() - offset, localPoint.getY() - offset);
	}

	/**
	 * The height the name is projected at: the NPC's own model height, which is
	 * what the client places the NPC's overhead text and health bar at, plus a
	 * small margin so the name clears the top of the head. A payload with no
	 * height at all (the six argument {@code NpcInfo}, which carries none) draws
	 * directly over the tile.
	 */
	static int nameHeight(GameClient.NpcInfo npc)
	{
		return Math.max(0, npc.getHeight()) + NAME_HEIGHT_MARGIN;
	}

	private String formatNpcName(GameClient.NpcInfo npc)
	{
		if (!config.drawCombatLevel() || npc.getCombatLevel() < 0)
		{
			return npc.getName();
		}

		return npc.getName() + " (level-" + npc.getCombatLevel() + ")";
	}

	private Color getNameColor(GameClient.NpcInfo npc, Color defaultColor)
	{
		if (!config.highlightColorRelativeToCombatLevel() || npc.getCombatLevel() < 0)
		{
			return defaultColor;
		}

		return combatLevelColor(client.getLocalPlayerCombatLevel(), npc.getCombatLevel());
	}

	private static Color combatLevelColor(int playerCombatLevel, int npcCombatLevel)
	{
		int difference = playerCombatLevel - npcCombatLevel;
		if (difference < -9)
		{
			return new Color(0xff0000);
		}
		if (difference < -6)
		{
			return new Color(0xff3000);
		}
		if (difference < -3)
		{
			return new Color(0xff7000);
		}
		if (difference < 0)
		{
			return new Color(0xffb000);
		}
		if (difference > 9)
		{
			return new Color(0x00ff00);
		}
		if (difference > 6)
		{
			return new Color(0x40ff00);
		}
		if (difference > 3)
		{
			return new Color(0x80ff00);
		}
		if (difference > 0)
		{
			return new Color(0xc0ff00);
		}
		return new Color(0xffff00);
	}
}
