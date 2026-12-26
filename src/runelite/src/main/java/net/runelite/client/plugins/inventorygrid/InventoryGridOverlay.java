package net.runelite.client.plugins.inventorygrid;

import com.GameClient;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import javax.inject.Inject;
import net.runelite.api.Point;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;

/** Draw the live backpack slots after widgets, using the client's own drag threshold. */
class InventoryGridOverlay extends Overlay
{
	private static final BasicStroke BORDER = new BasicStroke(1.0f);
	private final InventoryGridConfig config;
	private final GameClient client;

	@Inject
	InventoryGridOverlay(InventoryGridPlugin plugin, InventoryGridConfig config, GameClient client)
	{
		super(plugin);
		this.config = config;
		this.client = client;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ALWAYS_ON_TOP);
		setPriority(OverlayPriority.HIGH);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		Rectangle[] slots = client.getInventoryDragSlots();
		if (slots == null)
		{
			return null;
		}

		Point mouse = client.getMouseCanvasPosition();
		Color highlight = config.showHighlight() ? config.highlightColor() : null;
		Color grid = config.showGrid() ? config.gridColor() : null;
		Graphics2D layer = (Graphics2D) graphics.create();
		try
		{
			layer.setStroke(BORDER);
			for (Rectangle slot : slots)
			{
				if (slot == null)
				{
					continue;
				}
				if (highlight != null && mouse != null && slot.contains(mouse.getX(), mouse.getY()))
				{
					layer.setColor(highlight);
					layer.fill(slot);
					layer.drawRect(slot.x, slot.y, slot.width - 1, slot.height - 1);
				}
				else if (grid != null)
				{
					layer.setColor(grid);
					layer.fill(slot);
				}
			}
		}
		finally
		{
			layer.dispose();
		}
		return null;
	}
}
