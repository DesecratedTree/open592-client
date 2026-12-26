package net.runelite.client.plugins.mousehighlight;

import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;

import com.GameClient;
import com.google.common.base.Strings;

import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/**
 * The mouse-over tooltip: the action the client would perform on a left click,
 * written where the cursor is.
 *
 * <p>Upstream this is an overlay rather than a tick handler because the tooltip
 * has to be produced in the same frame that draws it: it runs on
 * {@code ABOVE_WIDGETS}, the tooltip list is drained by {@code TooltipOverlay}
 * in that same pass, and {@code TooltipManager} clears the list once the frame
 * has drawn it. Enqueueing from a client tick instead would leave the text one
 * frame behind the cursor.
 *
 * <p>Only the top entry of the mini menu is shown, which is the entry the
 * client itself would use: 592 keeps the newest entry at the sentinel's
 * backward link and draws it at the top of the menu, so the array's last
 * element is the one under the cursor. Options the client shows for every tile
 * ("Walk here", "Cancel", ...) and the right-click-only entries are skipped, as
 * upstream skips them.
 */
class MouseHighlightOverlay extends Overlay
{
	private static final String WALK_HERE = "Walk here";
	private static final String CANCEL = "Cancel";
	private static final String CONTINUE = "Continue";
	private static final String SET_HEADING = "Set heading";
	private static final String MOVE = "Move";
	private static final String SLIDING_PIECE = "Sliding piece";

	private final GameClient client;
	private final TooltipManager tooltipManager;
	private final MouseHighlightConfig config;

	@Inject
	MouseHighlightOverlay(GameClient client, TooltipManager tooltipManager, MouseHighlightConfig config)
	{
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		this.client = client;
		this.tooltipManager = tooltipManager;
		this.config = config;
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final String text = tooltipText();
		if (text != null)
		{
			tooltipManager.addFront(new Tooltip(text));
		}
		return null;
	}

	/**
	 * The tooltip this frame should show, or null for none.
	 *
	 * <p>Separate from {@link #render} so the rule reads on its own: everything it
	 * decides comes from the client's menu.
	 */
	String tooltipText()
	{
		if (client.isMenuOpen() || client.isTooltipDisplayed())
		{
			return null;
		}

		final MenuEntry[] menuEntries = client.getMenuEntries();
		if (menuEntries == null || menuEntries.length == 0)
		{
			return null;
		}

		final MenuEntry menuEntry = menuEntries[menuEntries.length - 1];
		if (menuEntry == null)
		{
			return null;
		}

		final String option = trimToEmpty(menuEntry.getOption());
		final String target = trimToEmpty(menuEntry.getTarget());

		if (option.isEmpty())
		{
			return null;
		}

		if (menuEntry.getType() == MenuAction.RUNELITE_OVERLAY.getId()
			|| menuEntry.getType() == MenuAction.CC_OP_LOW_PRIORITY.getId())
		{
			// These only ever appear in the right-click menu, so a left click on
			// them would do nothing.
			return null;
		}

		if (isTrivial(option, target))
		{
			return null;
		}

		if (isInterfaceAction(menuEntry) && !config.uiTooltip())
		{
			return null;
		}

		return target.isEmpty() ? option : option + " " + target;
	}

	/**
	 * Options the client shows wherever the cursor is, or that carry no action
	 * worth naming.
	 */
	private static boolean isTrivial(String option, String target)
	{
		if (WALK_HERE.equals(option) || CANCEL.equals(option) || CONTINUE.equals(option) || SET_HEADING.equals(option))
		{
			return true;
		}

		// Hide the overlay on sliding puzzle boxes, where "Move" is the piece's
		// own drag and the tooltip would cover the board.
		return MOVE.equals(option) && target.contains(SLIDING_PIECE);
	}

	/**
	 * Whether the entry belongs to an interface rather than to the scene.
	 *
	 * <p>A 592 menu entry carries its widget in {@code param1} as the packed
	 * component id, whose high half is the interface; world actions carry a tile,
	 * an index or zero there instead. Upstream reads the same field.
	 */
	private static boolean isInterfaceAction(MenuEntry menuEntry)
	{
		final int widgetId = menuEntry.getParam1();
		return widgetId >= 0 && (widgetId >>> 16) != 0;
	}

	private static String trimToEmpty(String value)
	{
		return value == null ? "" : value.trim();
	}
}
