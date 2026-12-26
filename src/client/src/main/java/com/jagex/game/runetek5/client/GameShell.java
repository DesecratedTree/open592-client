package com.jagex.game.runetek5.client;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.client.bootstrap.ConnectionSettings;
import com.jagex.game.runetek5.client.bootstrap.ShellBootstrap;
import com.jagex.game.runetek5.client.diagnostics.ClientErrorHandler;
import com.jagex.game.runetek5.client.frame.ViewportLayout;
import com.jagex.game.runetek5.client.network.ArchiveChecksum;
import com.jagex.game.runetek5.client.render.CylindricalMapping;
import com.jagex.game.runetek5.client.scene.SceneUpdates;
import com.jagex.game.runetek5.client.lifecycle.ShutdownCoordinator;
import com.jagex.game.runetek5.client.bootstrap.RuntimeCompatibility;
import com.jagex.game.runetek5.client.cycle.ClientLoop;
import com.jagex.game.runetek5.client.frame.CanvasLayout;
import com.jagex.game.runetek5.client.features.ClientFeatures;
import jagex3.jagmisc.jagmisc;
import java.applet.Applet;
import java.applet.AppletContext;
import java.awt.Graphics;
import java.awt.Rectangle;
import java.awt.event.FocusEvent;
import java.awt.event.FocusListener;
import java.awt.event.WindowEvent;
import java.awt.event.WindowListener;
import java.net.URL;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;


import com.jagex.game.runetek5.client.cycle.ClientFrameClock;
import com.jagex.game.runetek5.client.cycle.FramePacer;
import com.jagex.game.runetek5.deob.Static17;
import com.jagex.game.runetek5.deob.Static173;
import com.jagex.game.runetek5.sign.SignLink;
import com.jagex.game.runetek5.sign.SignedResource;

import com.jagex.game.runetek5.deob.Class15;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.entity.EntityNodeList;
import com.jagex.game.runetek5.client.*;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.graphics.FramebufferCompositor;
import com.jagex.game.runetek5.deob.Class193;
import com.jagex.game.runetek5.deob.Class174;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.deob.Class259;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub37;
import com.jagex.game.runetek5.deob.Class92;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub25;
import com.jagex.game.runetek5.js5.request.RequestManager;
import com.jagex.game.runetek5.deob.Class58;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub29;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.js5.request.Js5WorkerRequestMessage;
import com.jagex.game.runetek5.config.quickchat.QuickchatMessageType;
@OriginalClass("client!o")
public abstract class GameShell extends Applet implements Runnable, FocusListener, WindowListener {

	@OriginalMember(owner = "client!o", name = "a", descriptor = "Z")
	private boolean errorScreenRaised = false;

	@OriginalMember(owner = "client!o", name = "f", descriptor = "Z")
	private boolean jagmiscLoaded = false;

	/**
	 * Owns tick scheduling and the frame-rate ceiling for {@link #run()}:
	 * ticks keep their fixed interval while frames run as fast as the
	 * renderer and the ceiling allow.
	 */
	private final FramePacer pacer = new FramePacer();

	private final CanvasLayout canvasLayout = new CanvasLayout();


	@OriginalMember(owner = "client!o", name = "a", descriptor = "(I)Z")
	protected final boolean isHostnameValid() {
		if (ConnectionSettings.hostAllowed(this.getDocumentBase().getHost())) {
			return true;
		}
		this.raiseErrorScreen("invalidhost");
		return false;
	}

	@OriginalMember(owner = "client!o", name = "b", descriptor = "(I)V")
	private void method870() {
		@Pc(13) long local13 = Class168.now();
		Class92.aLongArray6[QuickchatMessageType.anInt290] = local13;
		QuickchatMessageType.anInt290 = QuickchatMessageType.anInt290 + 1 & 0x1F;
		synchronized (this) {
			RequestManager.aBoolean457 = ParticleProducerType.aBoolean359;
		}
		this.cleanup();
	}

	@OriginalMember(owner = "client!o", name = "focusGained", descriptor = "(Ljava/awt/event/FocusEvent;)V")
	@Override
	public final void focusGained(@OriginalArg(0) FocusEvent event) {
		ParticleProducerType.aBoolean359 = true;
		TextureOpIrregularBricks.aBoolean189 = true;
		ClientFeatures.onFocusGained(this.pacer);
	}

	@OriginalMember(owner = "client!o", name = "a", descriptor = "(ILjava/lang/String;)V")
	protected final void raiseErrorScreen(@OriginalArg(1) String arg0) {
		if (this.errorScreenRaised) {
			return;
		}
		this.errorScreenRaised = true;
		ClientErrorHandler.show(this, arg0);
	}

	@OriginalMember(owner = "client!o", name = "a", descriptor = "(B)V")
	protected abstract void cleanup();

	@OriginalMember(owner = "client!o", name = "start", descriptor = "()V")
	@Override
	public final void start() {
		if (Class174.anApplet_Sub1_2 == this && !FramebufferCompositor.aBoolean675) {
			Static173.aLong118 = 0L;
			ClientFeatures.onStart(this.pacer);
		}
	}

	@OriginalMember(owner = "client!o", name = "getAppletContext", descriptor = "()Ljava/applet/AppletContext;")
	@Override
	public final AppletContext getAppletContext() {
		if (ModelNormalsGL.aFrame1 == null) {
			return Class126.aClass66_4 == null || Class126.aClass66_4.anApplet1 == this ? super.getAppletContext() : Class126.aClass66_4.anApplet1.getAppletContext();
		} else {
			return null;
		}
	}

	@OriginalMember(owner = "client!o", name = "init", descriptor = "()V")
	public abstract void init();

	@OriginalMember(owner = "client!o", name = "b", descriptor = "(B)V")
	public final synchronized void method874() {
		this.canvasLayout.attach(this);
	}

	@OriginalMember(owner = "client!o", name = "paint", descriptor = "(Ljava/awt/Graphics;)V")
	@Override
	public final synchronized void paint(@OriginalArg(0) Graphics graphics) {
		if (Class174.anApplet_Sub1_2 != this || FramebufferCompositor.aBoolean675) {
			return;
		}
		TextureOpIrregularBricks.aBoolean189 = true;
		if (Class4_Sub6_Sub25.aBoolean455 && Class168.now() - Class58.aLong59 > 1000L) {
			@Pc(24) Rectangle local24 = graphics.getClipBounds();
			if (local24 == null || Class4_Sub6_Sub37.anInt7000 <= local24.width && Static17.anInt222 <= local24.height) {
				Js5WorkerRequestMessage.aBoolean383 = true;
			}
		}
	}

	@OriginalMember(owner = "client!o", name = "getParameter", descriptor = "(Ljava/lang/String;)Ljava/lang/String;")
	@Override
	public final String getParameter(@OriginalArg(0) String name) {
		if (ModelNormalsGL.aFrame1 == null) {
			return Class126.aClass66_4 == null || Class126.aClass66_4.anApplet1 == this ? super.getParameter(name) : Class126.aClass66_4.anApplet1.getParameter(name);
		} else {
			return null;
		}
	}

	@OriginalMember(owner = "client!o", name = "stop", descriptor = "()V")
	@Override
	public final void stop() {
		ShutdownCoordinator.stop(this);
	}

	@OriginalMember(owner = "client!o", name = "update", descriptor = "(Ljava/awt/Graphics;)V")
	@Override
	public final void update(@OriginalArg(0) Graphics graphics) {
		this.paint(graphics);
	}

	@OriginalMember(owner = "client!o", name = "windowActivated", descriptor = "(Ljava/awt/event/WindowEvent;)V")
	@Override
	public final void windowActivated(@OriginalArg(0) WindowEvent event) {
	}

	@OriginalMember(owner = "client!o", name = "windowDeactivated", descriptor = "(Ljava/awt/event/WindowEvent;)V")
	@Override
	public final void windowDeactivated(@OriginalArg(0) WindowEvent event) {
	}

	@OriginalMember(owner = "client!o", name = "a", descriptor = "(ZZ)V")
	private void method876(@OriginalArg(1) boolean arg0) {
		ShutdownCoordinator.shutdown(this, arg0, this::method886, this::quitJagmisc, this::method880);
	}

	private void quitJagmisc() {
		if (this.jagmiscLoaded) {
			try {
				jagmisc.quit();
			} catch (@Pc(39) Throwable local39) {
			}
			this.jagmiscLoaded = false;
		}
	}

	@OriginalMember(owner = "client!o", name = "c", descriptor = "(B)V")
	public final void method877() {
		if (this.jagmiscLoaded) {
			return;
		}
		try {
			@Pc(22) SignedResource local22 = Class126.aClass66_4.method1736(Class174.anApplet_Sub1_2.getClass());
			while (local22.anInt5760 == 0) {
				Class259.method5503(100L);
			}
			if (local22.anObject29 != null) {
				throw (Throwable) local22.anObject29;
			}
			jagmisc.init();
			this.jagmiscLoaded = true;
			ClientFrameClock.installDuringStartup(Class4_Sub6_Sub29.method4580());
		} catch (@Pc(50) Throwable local50) {
		}
	}

	@OriginalMember(owner = "client!o", name = "destroy", descriptor = "()V")
	@Override
	public final void destroy() {
		ShutdownCoordinator.destroy(this, () -> this.method876(false));
	}

	@OriginalMember(owner = "client!o", name = "focusLost", descriptor = "(Ljava/awt/event/FocusEvent;)V")
	@Override
	public final void focusLost(@OriginalArg(0) FocusEvent event) {
		ParticleProducerType.aBoolean359 = false;
	}

	@OriginalMember(owner = "client!o", name = "a", descriptor = "(Z)V")
	protected abstract void method880();

	@OriginalMember(owner = "client!o", name = "a", descriptor = "(IIIIB)V")
	protected final void method881(@OriginalArg(1) int arg0, @OriginalArg(2) int arg1, @OriginalArg(3) int arg2) {
		ShellBootstrap.applet(this, arg0, arg1, arg2, this::raiseErrorScreen);
	}

	@OriginalMember(owner = "client!o", name = "windowClosed", descriptor = "(Ljava/awt/event/WindowEvent;)V")
	@Override
	public final void windowClosed(@OriginalArg(0) WindowEvent event) {
	}

	@OriginalMember(owner = "client!o", name = "d", descriptor = "(I)V")
	protected abstract void maininit();

	@OriginalMember(owner = "client!o", name = "run", descriptor = "()V")
	@Override
	public final void run() {
		try {
			if (!RuntimeCompatibility.supported(SignLink.aString23, SignLink.aString24)) {
				this.raiseErrorScreen("wrongjava");
			} else {
				RuntimeCompatibility.configureApplet();
				Class193.method4384();
				Class4_Sub18.method2036();
				this.method874();
				this.maininit();
				this.method877();
				ClientLoop.run(this.pacer, this::method870, this.canvasLayout::sync, this::method892);
			}
		} catch (@Pc(190) Throwable local190) {
			ClientErrorHandler.crash(local190, this.method887(), this::raiseErrorScreen);
		}
		this.method876(true);
	}

	@OriginalMember(owner = "client!o", name = "a", descriptor = "(IZIIILjava/lang/String;II)V")
	protected final void method885(@OriginalArg(5) String arg0, @OriginalArg(7) int arg1) {
		ShellBootstrap.standalone(this, arg0, arg1);
	}

	@OriginalMember(owner = "client!o", name = "e", descriptor = "(I)V")
	protected abstract void method886();

	@OriginalMember(owner = "client!o", name = "windowIconified", descriptor = "(Ljava/awt/event/WindowEvent;)V")
	@Override
	public final void windowIconified(@OriginalArg(0) WindowEvent event) {
	}

	@OriginalMember(owner = "client!o", name = "e", descriptor = "(B)Ljava/lang/String;")
	protected String method887() {
		return null;
	}

	@OriginalMember(owner = "client!o", name = "getDocumentBase", descriptor = "()Ljava/net/URL;")
	@Override
	public final URL getDocumentBase() {
		if (ModelNormalsGL.aFrame1 == null) {
			return Class126.aClass66_4 == null || Class126.aClass66_4.anApplet1 == this ? super.getDocumentBase() : Class126.aClass66_4.anApplet1.getDocumentBase();
		} else {
			return null;
		}
	}

	@OriginalMember(owner = "client!o", name = "windowOpened", descriptor = "(Ljava/awt/event/WindowEvent;)V")
	@Override
	public final void windowOpened(@OriginalArg(0) WindowEvent event) {
	}

	@OriginalMember(owner = "client!o", name = "windowClosing", descriptor = "(Ljava/awt/event/WindowEvent;)V")
	@Override
	public final void windowClosing(@OriginalArg(0) WindowEvent event) {
		this.destroy();
	}

	@OriginalMember(owner = "client!o", name = "getCodeBase", descriptor = "()Ljava/net/URL;")
	@Override
	public final URL getCodeBase() {
		if (ModelNormalsGL.aFrame1 == null) {
			return Class126.aClass66_4 == null || Class126.aClass66_4.anApplet1 == this ? super.getCodeBase() : Class126.aClass66_4.anApplet1.getCodeBase();
		} else {
			return null;
		}
	}

	@OriginalMember(owner = "client!o", name = "g", descriptor = "(I)V")
	protected abstract void method891();

	@OriginalMember(owner = "client!o", name = "windowDeiconified", descriptor = "(Ljava/awt/event/WindowEvent;)V")
	@Override
	public final void windowDeiconified(@OriginalArg(0) WindowEvent event) {
	}

	@OriginalMember(owner = "client!o", name = "h", descriptor = "(I)V")
	private void method892() {
		this.method891();
	}

@OriginalMember(owner = "client!o", name = "O", descriptor = "[Lclient!at;")
	public static Class15[] aClass15Array2;
@OriginalMember(owner = "client!o", name = "Q", descriptor = "F")
	public static float aFloat30;
@OriginalMember(owner = "client!o", name = "S", descriptor = "I")
	private static int anInt972;
@OriginalMember(owner = "client!o", name = "T", descriptor = "I")
	private static int anInt973;
@OriginalMember(owner = "client!o", name = "U", descriptor = "Z")
	private static boolean aBoolean90;
@OriginalMember(owner = "client!o", name = "V", descriptor = "Z")
	private static boolean aBoolean91;
@OriginalMember(owner = "client!o", name = "x", descriptor = "Lclient!gn;")
	public static final EntityNodeList aClass84_4 = new EntityNodeList();
@OriginalMember(owner = "client!o", name = "N", descriptor = "Lclient!pn;")
	public static final Class186 aClass186_3 = new Class186("", 14);
@OriginalMember(owner = "client!o", name = "P", descriptor = "I")
	public static int anInt970 = 0;
@OriginalMember(owner = "client!o", name = "a", descriptor = "()V")
	public static void method873() {
		SceneUpdates.clearTemporaryEntities();
	}
@OriginalMember(owner = "client!o", name = "a", descriptor = "(IFIII[FIIFII)V")
	public static void method875(@OriginalArg(0) int arg0, @OriginalArg(1) float arg1, @OriginalArg(2) int arg2, @OriginalArg(4) int arg3, @OriginalArg(5) float[] arg4, @OriginalArg(6) int arg5, @OriginalArg(7) int arg6, @OriginalArg(8) float arg7, @OriginalArg(9) int arg8, @OriginalArg(10) int arg9) {
		CylindricalMapping.project(arg5, arg3, arg0, arg6, arg2, arg9, arg4, arg1, arg7, arg8);
	}
@OriginalMember(owner = "client!o", name = "a", descriptor = "(IIBIZI)V")
	public static void method878(@OriginalArg(0) int arg0, @OriginalArg(1) int arg1, @OriginalArg(3) int arg2, @OriginalArg(4) boolean arg3, @OriginalArg(5) int arg4) {
		ViewportLayout.apply(arg2, arg0, arg1, arg4, arg3);
	}
@OriginalMember(owner = "client!o", name = "a", descriptor = "(BI[B)I")
	public static int method879(@OriginalArg(1) int arg0, @OriginalArg(2) byte[] arg1) {
		return ArchiveChecksum.crc32(arg1, arg0);
	}
@OriginalMember(owner = "client!o", name = "c", descriptor = "(I)V")
	public static void method882(@OriginalArg(0) int arg0) {
		SceneUpdates.initializePlane(arg0);
	}
@OriginalMember(owner = "client!o", name = "d", descriptor = "(B)V")
	public static void method884() {
		SceneUpdates.updateNpcs();
	}
@OriginalMember(owner = "client!o", name = "providesignlink", descriptor = "(Lclient!et;)V")
	private static void method888(@OriginalArg(0) SignLink arg0) {
		ShellBootstrap.install(arg0);
	}
@OriginalMember(owner = "client!o", name = "a", descriptor = "(IB)V")
	public static void method889(@OriginalArg(0) int arg0) {
		SceneUpdates.resetModelCache(arg0);
	}
}
