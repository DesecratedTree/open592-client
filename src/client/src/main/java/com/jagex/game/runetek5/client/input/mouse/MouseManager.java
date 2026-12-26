package com.jagex.game.runetek5.client.input.mouse;

import com.jagex.game.runetek5.client.menu.MenuBuilder;
import com.jagex.game.runetek5.client.scene.WallOcclusion;
import com.jagex.game.runetek5.deob.Class14;
import com.jagex.game.runetek5.deob.Class4_Sub5;
import com.jagex.game.runetek5.graphics.model.GlModel;
import com.jagex.game.runetek5.graphics.model.particle.PointEntity;
import com.jagex.game.runetek5.network.packet.NpcUpdates;
import com.jagex.game.runetek5.preference.Preference;
import java.awt.Component;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;

@OriginalClass("client!gf")
public final class MouseManager extends Preference implements MouseListener, MouseMotionListener {

	@OriginalMember(owner = "client!gf", name = "q", descriptor = "I")
	private int anInt2631;

	@OriginalMember(owner = "client!gf", name = "A", descriptor = "I")
	private int anInt2640;

	@OriginalMember(owner = "client!gf", name = "J", descriptor = "I")
	private int anInt2649;

	@OriginalMember(owner = "client!gf", name = "M", descriptor = "I")
	private int anInt2651;

	@OriginalMember(owner = "client!gf", name = "N", descriptor = "I")
	private int anInt2652;

	@OriginalMember(owner = "client!gf", name = "O", descriptor = "I")
	private int anInt2653;

	@OriginalMember(owner = "client!gf", name = "R", descriptor = "Ljava/awt/Component;")
	private Component aComponent1;

	private final MouseEventBuffer events = new MouseEventBuffer();

	@OriginalMember(owner = "client!gf", name = "Q", descriptor = "Z")
	private final boolean aBoolean242;

	@OriginalMember(owner = "client!gf", name = "<init>", descriptor = "(Ljava/awt/Component;Z)V")
	public MouseManager(@OriginalArg(0) Component arg0, @OriginalArg(1) boolean arg1) {
		this.method2245(arg0);
		this.aBoolean242 = arg1;
	}

	@OriginalMember(owner = "client!gf", name = "b", descriptor = "(B)I")
	@Override
	public int method2234() {
		return this.anInt2631;
	}

	@OriginalMember(owner = "client!gf", name = "e", descriptor = "(I)Z")
	@Override
	public boolean method2235() {
		return (this.anInt2649 & 0x1) != 0;
	}

	@OriginalMember(owner = "client!gf", name = "mouseExited", descriptor = "(Ljava/awt/event/MouseEvent;)V")
	@Override
	public synchronized void mouseExited(@OriginalArg(0) MouseEvent arg0) {
		this.anInt2653 = -1;
		this.anInt2652 = -1;
	}

	@OriginalMember(owner = "client!gf", name = "b", descriptor = "(I)Z")
	@Override
	protected boolean method2229() {
		return (this.anInt2649 & 0x4) != 0;
	}

	@OriginalMember(owner = "client!gf", name = "b", descriptor = "(Z)V")
	private void method2239() {
		if (this.aComponent1 == null) {
			return;
		}
		this.aComponent1.removeMouseListener(this);
		this.aComponent1.removeMouseMotionListener(this);
		this.aComponent1 = null;
		events.clear();
		this.anInt2652 = this.anInt2653 = this.anInt2651 = 0;
		this.anInt2631 = this.anInt2640 = this.anInt2649 = 0;
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(Ljava/awt/event/MouseEvent;I)I")
	private int method2240(@OriginalArg(0) MouseEvent arg0) {
		return MouseInput.buttonMask(arg0.getModifiers());
	}

	@OriginalMember(owner = "client!gf", name = "mouseReleased", descriptor = "(Ljava/awt/event/MouseEvent;)V")
	@Override
	public synchronized void mouseReleased(@OriginalArg(0) MouseEvent arg0) {
		@Pc(8) int local8 = MouseInput.releaseMask(this.method2240(arg0), this.anInt2651);
		if ((local8 & MouseInput.BUTTON_LEFT) != 0) {
			this.method2243(arg0.getX(), arg0.getY(), MouseInput.releaseCode(MouseInput.BUTTON_LEFT));
		}
		if ((local8 & MouseInput.BUTTON_RIGHT) != 0) {
			this.method2243(arg0.getX(), arg0.getY(), MouseInput.releaseCode(MouseInput.BUTTON_RIGHT));
		}
		if ((local8 & MouseInput.BUTTON_MIDDLE) != 0) {
			this.method2243(arg0.getX(), arg0.getY(), MouseInput.releaseCode(MouseInput.BUTTON_MIDDLE));
		}
		this.anInt2651 &= ~local8;
		if (arg0.isPopupTrigger()) {
			arg0.consume();
		}
	}

	@OriginalMember(owner = "client!gf", name = "f", descriptor = "(I)V")
	@Override
	public synchronized void method2236() {
		this.anInt2631 = this.anInt2652;
		this.anInt2640 = this.anInt2653;
		this.anInt2649 = this.anInt2651;
		events.publish();
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(IIBI)V")
	private void method2243(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(3) int arg2) {
		events.record(arg0, arg1, arg2);
	}

	@OriginalMember(owner = "client!gf", name = "mouseDragged", descriptor = "(Ljava/awt/event/MouseEvent;)V")
	@Override
	public synchronized void mouseDragged(@OriginalArg(0) MouseEvent arg0) {
		this.method2244(arg0);
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(Ljava/awt/event/MouseEvent;Z)V")
	private void method2244(@OriginalArg(0) MouseEvent arg0) {
		this.anInt2652 = arg0.getX();
		this.anInt2653 = arg0.getY();
		if (this.aBoolean242) {
			this.method2243(arg0.getX(), arg0.getY(), -1);
		}
	}

	@OriginalMember(owner = "client!gf", name = "mouseClicked", descriptor = "(Ljava/awt/event/MouseEvent;)V")
	@Override
	public synchronized void mouseClicked(@OriginalArg(0) MouseEvent arg0) {
		if (arg0.isPopupTrigger()) {
			arg0.consume();
		}
	}

	@OriginalMember(owner = "client!gf", name = "mousePressed", descriptor = "(Ljava/awt/event/MouseEvent;)V")
	@Override
	public synchronized void mousePressed(@OriginalArg(0) MouseEvent arg0) {
		@Pc(10) int local10 = this.method2240(arg0);
		@Pc(11) int pressCode = MouseInput.pressCode(local10);
		if (pressCode != -1) {
			this.method2243(arg0.getX(), arg0.getY(), pressCode);
		}
		this.anInt2651 |= local10;
		if (arg0.isPopupTrigger()) {
			arg0.consume();
		}
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(Ljava/awt/Component;I)V")
	private void method2245(@OriginalArg(0) Component arg0) {
		this.method2239();
		this.aComponent1 = arg0;
		this.aComponent1.addMouseListener(this);
		this.aComponent1.addMouseMotionListener(this);
	}

	@OriginalMember(owner = "client!gf", name = "c", descriptor = "(I)I")
	@Override
	public int getDefaultValue() {
		return this.anInt2640;
	}

	/**
	 * Freshest pointer x written by the AWT callbacks, without waiting for the
	 * per-tick latch in {@link #method2236()}. Read-only: the click queue and
	 * the latched state keep their tick cadence.
	 */
	@Override
	public synchronized int getLatestX() {
		return this.anInt2652;
	}

	/** Freshest pointer y; see {@link #getLatestX()}. */
	@Override
	public synchronized int getLatestY() {
		return this.anInt2653;
	}

	@OriginalMember(owner = "client!gf", name = "mouseEntered", descriptor = "(Ljava/awt/event/MouseEvent;)V")
	@Override
	public synchronized void mouseEntered(@OriginalArg(0) MouseEvent arg0) {
		this.method2244(arg0);
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(Z)V")
	@Override
	public synchronized void validate() {
		this.method2239();
	}

	@OriginalMember(owner = "client!gf", name = "c", descriptor = "(B)Z")
	@Override
	public boolean method2237() {
		return (this.anInt2649 & 0x2) != 0;
	}

	@OriginalMember(owner = "client!gf", name = "mouseMoved", descriptor = "(Ljava/awt/event/MouseEvent;)V")
	@Override
	public synchronized void mouseMoved(@OriginalArg(0) MouseEvent arg0) {
		this.method2244(arg0);
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(B)Lclient!os;")
	@Override
	public Class4_Sub5 method2232() {
		return events.poll();
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(BZ)V")
	public static void method2241(@OriginalArg(1) boolean arg0) {
		NpcUpdates.decode(Class14.aClass4_Sub12_Sub1_3, PointEntity.anInt4075, arg0);
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(IIII)Z")
	public static boolean method2242(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(2) int arg2, @OriginalArg(3) int arg3) {
		return WallOcclusion.isOccluded(arg0, arg1, arg2, arg3);
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(III)Z")
	public static boolean method2246(@OriginalArg(1) int arg0, @OriginalArg(2) int arg1) {
		return GlModel.retainFaceAlpha(arg0, arg1);
	}

	@OriginalMember(owner = "client!gf", name = "a", descriptor = "(I[Ljava/lang/String;)[Ljava/lang/String;")
	public static String[] method2247(@OriginalArg(1) String[] arg0) {
		return MenuBuilder.numberedActions(arg0);
	}
}
