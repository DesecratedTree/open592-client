package net.runelite.client.plugins.inventorygrid;

import static org.junit.jupiter.api.Assertions.*;

import com.jagex.game.runetek5.client.input.mouse.MouseManager;
import com.jagex.game.runetek5.client.runelite.DeobGameClient;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class4_Sub1_Sub2;
import com.jagex.game.runetek5.deob.Class4_Sub36;
import com.jagex.game.runetek5.deob.Class95_Sub3;
import com.jagex.game.runetek5.deob.Class95_Sub3_Sub1;
import com.jagex.game.runetek5.deob.Static281;
import com.jagex.game.runetek5.graphics.gl.GlFramebuffer;
import com.jagex.game.runetek5.graphics.texture.Class79_Sub1;
import com.jagex.game.runetek5.preference.Preference;
import java.awt.Canvas;
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

class InventoryGridLayoutTest
{
	private final DeobGameClient client = new DeobGameClient();
	private final Component[][] oldGroups = Class4_Sub36.aClass247ArrayArray2;
	private final Component oldDrag = Static281.aClass247_12;
	private final boolean oldActive = Class4_Sub1_Sub2.aBoolean22;
	private final boolean oldSourceVisible = Class79_Sub1.aBoolean570;
	private final boolean oldParentVisible = Class95_Sub3.aBoolean584;
	private final int oldX = GlFramebuffer.totalTransitionDuration;
	private final int oldY = Class95_Sub3_Sub1.anInt6394;
	private final Preference oldMouse = MaterialType.aClass80_1;
	private final Canvas canvas = new Canvas();
	private final MouseManager mouse = new MouseManager(canvas, false);
	private final Component inventory = new Component();

	@BeforeEach
	void startDrag()
	{
		// Script 1613 creates two overlapping sets of 28 children in interface 149.
		inventory.anInt6809 = 149 << 16;
		inventory.slotChildren = new Component[56];
		for (int i = 0; i < 56; i++)
		{
			Component slot = new Component();
			slot.anInt6809 = inventory.anInt6809;
			slot.anInt6865 = i;
			slot.anInt6836 = i % 4 * 42;
			slot.anInt6859 = i % 28 / 4 * 36;
			slot.anInt6833 = 36;
			slot.anInt6805 = 32;
			slot.hidden = i < 28;
			inventory.slotChildren[i] = slot;
		}
		Class4_Sub36.aClass247ArrayArray2 = new Component[150][];
		Class4_Sub36.aClass247ArrayArray2[149] = new Component[] {inventory};
		Static281.aClass247_12 = inventory.slotChildren[33];
		Static281.aClass247_12.anInt6779 = 4151;
		Class4_Sub1_Sub2.aBoolean22 = true;
		Class79_Sub1.aBoolean570 = true;
		Class95_Sub3.aBoolean584 = true;
		GlFramebuffer.totalTransitionDuration = 100 + 42;
		Class95_Sub3_Sub1.anInt6394 = 50 + 36;
		MaterialType.aClass80_1 = mouse;
	}

	@AfterEach
	void restore()
	{
		mouse.validate();
		MaterialType.aClass80_1 = oldMouse;
		Class4_Sub36.aClass247ArrayArray2 = oldGroups;
		Static281.aClass247_12 = oldDrag;
		Class4_Sub1_Sub2.aBoolean22 = oldActive;
		Class79_Sub1.aBoolean570 = oldSourceVisible;
		Class95_Sub3.aBoolean584 = oldParentVisible;
		GlFramebuffer.totalTransitionDuration = oldX;
		Class95_Sub3_Sub1.anInt6394 = oldY;
	}

	@Test
	void slotsFollowTheActualInterfaceOriginAndDimensions()
	{
		Rectangle[] slots = client.getInventoryDragSlots();
		assertEquals(28, slots.length);
		assertEquals(new Rectangle(100, 50, 36, 32), slots[0]);
		assertEquals(new Rectangle(142, 86, 36, 32), slots[5]);
		assertEquals(new Rectangle(226, 266, 36, 32), slots[27]);
		GlFramebuffer.totalTransitionDuration += 300;
		Class95_Sub3_Sub1.anInt6394 += 20;
		inventory.slotChildren[28].anInt6833 = 34;
		assertEquals(new Rectangle(400, 70, 34, 32), client.getInventoryDragSlots()[0]);
	}

	@Test
	void firstLayerDragAndEmptyDropLayerShareTheSameBounds()
	{
		inventory.slotChildren[5].hidden = false;
		inventory.slotChildren[33].hidden = true;
		Static281.aClass247_12 = inventory.slotChildren[5];
		Rectangle[] slots = client.getInventoryDragSlots();
		assertEquals(new Rectangle(142, 86, 36, 32), slots[5]);
		assertEquals(new Rectangle(184, 86, 36, 32), slots[6]);
	}

	@Test
	void requiresBothTheDragSourceAndParentToBeOnScreen()
	{
		Class79_Sub1.aBoolean570 = false;
		assertNull(client.getInventoryDragSlots());
		Class79_Sub1.aBoolean570 = true;
		Class95_Sub3.aBoolean584 = false;
		assertNull(client.getInventoryDragSlots());
	}

	@Test
	void unloadingTheInventoryDuringADragClearsTheGrid()
	{
		assertNotNull(client.getInventoryDragSlots());
		Class4_Sub36.aClass247ArrayArray2[149] = null;
		assertNull(client.getInventoryDragSlots());
	}

	@Test
	void rejectsUnrelatedDragsHiddenInventoryAndStaleChildren()
	{
		Static281.aClass247_12.anInt6809 = 12 << 16;
		assertNull(client.getInventoryDragSlots());
		Static281.aClass247_12.anInt6809 = inventory.anInt6809;
		inventory.hidden = true;
		assertNull(client.getInventoryDragSlots());
		inventory.hidden = false;
		inventory.slotChildren[33] = new Component();
		assertNull(client.getInventoryDragSlots());
	}

	@Test
	void paintsEmptyTargetsAndHoverOnlyDuringAnActiveDrag()
	{
		InventoryGridConfig config = new InventoryGridConfig() {};
		mouse.mouseDragged(new MouseEvent(canvas, MouseEvent.MOUSE_DRAGGED, 0L, 0, 102, 51, 0, false));
		Class4_Sub1_Sub2.aBoolean22 = false;
		assertEquals(0, render(config).getRGB(102, 51));
		Class4_Sub1_Sub2.aBoolean22 = true;
		BufferedImage image = render(config);
		assertEquals(config.highlightColor().getRGB(), image.getRGB(102, 51));
		assertEquals(config.gridColor().getRGB(), image.getRGB(230, 270));
		assertEquals(0, image.getRGB(137, 51));
		assertEquals(0, image.getRGB(100, 49));
		Static281.aClass247_12 = null;
		assertEquals(0, render(config).getRGB(102, 51));
	}

	@Test
	void gridAndHighlightCanBeDisabledIndependently()
	{
		mouse.mouseDragged(new MouseEvent(canvas, MouseEvent.MOUSE_DRAGGED, 0L, 0, 110, 60, 0, false));
		InventoryGridConfig highlightOnly = new InventoryGridConfig()
		{
			public boolean showGrid() { return false; }
		};
		InventoryGridConfig gridOnly = new InventoryGridConfig()
		{
			public boolean showHighlight() { return false; }
		};
		assertEquals(0, render(highlightOnly).getRGB(230, 270));
		assertEquals(gridOnly.gridColor().getRGB(), render(gridOnly).getRGB(110, 60));
	}

	private BufferedImage render(InventoryGridConfig config)
	{
		BufferedImage image = new BufferedImage(320, 320, BufferedImage.TYPE_INT_ARGB);
		Graphics2D graphics = image.createGraphics();
		try
		{
			graphics.setColor(Color.RED);
			new InventoryGridOverlay(new InventoryGridPlugin(), config, client).render(graphics);
			assertEquals(Color.RED, graphics.getColor());
			return image;
		}
		finally
		{
			graphics.dispose();
		}
	}
}
