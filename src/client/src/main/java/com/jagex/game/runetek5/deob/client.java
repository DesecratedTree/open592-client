package com.jagex.game.runetek5.deob;
import com.jagex.game.runetek5.graphics.shader.Class210;

import com.jagex.game.runetek5.client.bootstrap.ClientBootstrap;
import com.jagex.game.runetek5.client.diagnostics.ClientDiagnostics;
import com.jagex.game.runetek5.client.diagnostics.ClientErrorHandler;
import com.jagex.game.runetek5.client.loading.ClientDefaults;
import com.jagex.game.runetek5.client.scene.OverheadSprites;
import com.jagex.game.runetek5.client.scene.SceneUpdates;
import com.jagex.game.runetek5.client.cycle.ClientTick;
import com.jagex.game.runetek5.client.frame.FrameRenderer;
import com.jagex.game.runetek5.client.network.Js5Connection;
import com.jagex.game.runetek5.client.lifecycle.ClientResources;
import com.jagex.game.runetek5.client.login.LoginController;
import com.jagex.game.runetek5.client.ui.ComponentAccess;
import com.jagex.game.runetek5.client.ui.InterfaceProcessor;
import com.jagex.game.runetek5.client.scene.EntityPlacement;
import com.jagex.game.runetek5.client.bootstrap.StartupParameters;
import com.jagex.game.runetek5.client.loading.ClientLoading;
import org.openrs2.deob.annotation.OriginalArg;
import org.openrs2.deob.annotation.OriginalClass;
import org.openrs2.deob.annotation.OriginalMember;
import org.openrs2.deob.annotation.Pc;


import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.ModeWhere;
import com.jagex.game.runetek5.graphics.texture.sampler.GlRectangleTexture;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.entity.DynamicWall;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTexture;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.cache.node.HashTable;
import com.jagex.game.runetek5.toolkit.opengl.buffer.Class64_Sub1;
import com.jagex.game.runetek5.FixedFunctionSpecularPass;
import com.jagex.game.runetek5.client.frame.FramePresentation;
import com.jagex.game.runetek5.client.features.ClientFeatures;

import com.jagex.game.runetek5.client.input.mouse.MiddleMouseCamera;
import com.jagex.game.runetek5.config.rsinterface.Component;
@OriginalClass("client!client")
public final class client extends GameShell {

	@OriginalMember(owner = "client!client", name = "main", descriptor = "([Ljava/lang/String;)V")
	public static void main(@OriginalArg(0) String[] arg0) {
		try {
			StartupParameters.standalone(arg0);
			@Pc(130) client local130 = new client();
			ClientScript.aClient1 = local130;
			local130.method885(DynamicWall.aClass121_3.aString36, Class95.aClass117_9.method2865() + 32);
			ModelNormalsGL.aFrame1.setLocation(40, 40);
		} catch (@Pc(153) Exception local153) {
			Class64_Sub1.method1654(local153, null);
		}
	}

	@OriginalMember(owner = "client!client", name = "i", descriptor = "(I)V")
	private void method893() {
		Js5Connection.connect(this::raiseErrorScreen, this::method903);
	}

	@OriginalMember(owner = "client!client", name = "e", descriptor = "(I)V")
	@Override
	protected void method886() {
		ClientResources.release();
	}

	@OriginalMember(owner = "client!client", name = "j", descriptor = "(I)V")
	private void method894() {
		FrameRenderer.render(this.presentation);
	}

	@OriginalMember(owner = "client!client", name = "a", descriptor = "(B)V")
	@Override
	protected void cleanup() {
		try {
			this.method899();
		} catch (@Pc(14) OutOfMemoryError local14) {
			ClientErrorHandler.recover(local14, this::method887);
		}
	}

	@OriginalMember(owner = "client!client", name = "e", descriptor = "(B)Ljava/lang/String;")
	@Override
	protected String method887() {
		return ClientDiagnostics.snapshot();
	}

	@OriginalMember(owner = "client!client", name = "l", descriptor = "(I)V")
	private void method897() {
		LoginController.tick();
	}

	private final MiddleMouseCamera middleMouseCamera = new MiddleMouseCamera();

	/** Per-frame presentation boundary; see {@code client.frame.FramePresentation}. */
	private final FramePresentation presentation = new FramePresentation(this.middleMouseCamera);
	private final ClientTick clientTick = new ClientTick(this::method912, this::method910, this::method897);

	@OriginalMember(owner = "client!client", name = "m", descriptor = "(I)V")
	private void method899() {
		this.clientTick.run();
	}

	@OriginalMember(owner = "client!client", name = "init", descriptor = "()V")
	@Override
	public void init() {
		// Not part of the original client. Restore local settings before initialization.
		ClientFeatures.loadPreferences();
		StartupParameters.applet(this::getParameter);
		ClientScript.aClient1 = this;
		if (TextureOpTexture.aClass121_1 == DynamicWall.aClass121_3) {
			Class210.anInt6121 = 765;
			HashTable.anInt3148 = 503;
		} else if (FixedFunctionSpecularPass.WRITE_PING == DynamicWall.aClass121_3) {
			HashTable.anInt3148 = 480;
			Class210.anInt6121 = 640;
		}
		this.method881(Class95.aClass117_9.method2865() + 32, HashTable.anInt3148, Class210.anInt6121);
	}

	@OriginalMember(owner = "client!client", name = "g", descriptor = "(I)V")
	@Override
	protected void method891() {
		try {
			this.method894();
		} catch (@Pc(13) OutOfMemoryError local13) {
			ClientErrorHandler.recover(local13, this::method887);
		}
	}

	@OriginalMember(owner = "client!client", name = "a", descriptor = "(Z)V")
	@Override
	protected void method880() {
	}

	@OriginalMember(owner = "client!client", name = "a", descriptor = "(II)V")
	private void method903(@OriginalArg(1) int arg0) {
		Js5Connection.failed(arg0);
	}

	@OriginalMember(owner = "client!client", name = "d", descriptor = "(I)V")
	@Override
	protected void maininit() {
		ClientBootstrap.initialize(this);
	}

	@OriginalMember(owner = "client!client", name = "a", descriptor = "([BB)V")
	private void method908(@OriginalArg(0) byte[] arg0) {
		ClientDefaults.decode(arg0);
	}

	@OriginalMember(owner = "client!client", name = "p", descriptor = "(I)V")
	private void method910() {
		ClientLoading.step(this::method908, this::raiseErrorScreen);
	}

	@OriginalMember(owner = "client!client", name = "f", descriptor = "(B)V")
	private void method912() {
		Js5Connection.poll(this::method893);
	}

@OriginalMember(owner = "client!client", name = "fb", descriptor = "Lclient!sp;")
	public static final ModeWhere aClass219_1 = new ModeWhere("WTRC", 1);
@OriginalMember(owner = "client!client", name = "mb", descriptor = "Lclient!pn;")
	public static final Class186 aClass186_4 = new Class186("", 11);
@OriginalMember(owner = "client!client", name = "a", descriptor = "(Lclient!uu;)Z")
	public static boolean isComponentHidden(@OriginalArg(0) com.jagex.game.runetek5.config.rsinterface.Component component) {
		return ComponentAccess.hidden(component);
	}
@OriginalMember(owner = "client!client", name = "k", descriptor = "(I)V")
	public static void positionEntitiesOnPlane(@OriginalArg(0) int level) {
		EntityPlacement.positionEntitiesOnPlane(level);
	}
@OriginalMember(owner = "client!client", name = "b", descriptor = "(IB)I")
	public static int method898(@OriginalArg(0) int arg0) {
		return SceneUpdates.maxBuildArea(arg0);
	}
@OriginalMember(owner = "client!client", name = "b", descriptor = "(Lclient!uu;)Lclient!ns;")
	public static GlRectangleTexture method900(@OriginalArg(0) com.jagex.game.runetek5.config.rsinterface.Component arg0) {
		return ComponentAccess.properties(arg0);
	}
@OriginalMember(owner = "client!client", name = "a", descriptor = "([Lclient!uu;IIIIIIIII)V")
	public static void method901(@OriginalArg(0) com.jagex.game.runetek5.config.rsinterface.Component[] arg0, @OriginalArg(1) int arg1, @OriginalArg(2) int arg2, @OriginalArg(3) int arg3, @OriginalArg(4) int arg4, @OriginalArg(5) int arg5, @OriginalArg(6) int arg6, @OriginalArg(7) int arg7, @OriginalArg(8) int arg8, @OriginalArg(9) int arg9) {
		InterfaceProcessor.process(arg0, arg1, arg2, arg3, arg4, arg5, arg6, arg7, arg8, arg9);
	}
@OriginalMember(owner = "client!client", name = "n", descriptor = "(I)V")
	public static void updateDrawPriority(@OriginalArg(0) int level) {
		EntityPlacement.updateDrawPriority(level);
	}
@OriginalMember(owner = "client!client", name = "b", descriptor = "()V")
	public static void method904() {
		EntityPlacement.positionUnaligned();
	}
@OriginalMember(owner = "client!client", name = "c", descriptor = "(Lclient!uu;)Lclient!uu;")
	public static com.jagex.game.runetek5.config.rsinterface.Component method906(@OriginalArg(0) com.jagex.game.runetek5.config.rsinterface.Component arg0) {
		return ComponentAccess.ancestor(arg0);
	}
@OriginalMember(owner = "client!client", name = "c", descriptor = "()V")
	public static void method907() {
		OverheadSprites.rebuild();
	}
@OriginalMember(owner = "client!client", name = "d", descriptor = "()V")
	public static void resetDrawPriorities() {
		EntityPlacement.resetDrawPriorities();
	}
@OriginalMember(owner = "client!client", name = "e", descriptor = "()V")
	public static void calculateEntityPriorities() {
		EntityPlacement.calculateEntityPriorities();
	}
}
