package com.jagex.game.runetek5.client.frame;

import com.jagex.game.runetek5.core.time.Class168;
import com.jagex.game.runetek5.cache.FileOnDisk;
import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.config.particle.ParticleProducerType;
import com.jagex.game.runetek5.deob.Class120_Sub1;
import com.jagex.game.runetek5.deob.Class126;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.deob.Class58;
import com.jagex.game.runetek5.client.window.GameCanvas;
import com.jagex.game.runetek5.graphics.model.normal.ModelNormalsGL;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.graphics.texture.water.BillowNoiseGenerator;
import com.jagex.game.runetek5.js5.request.Js5WorkerRequestMessage;
import com.jagex.game.runetek5.js5.request.RequestManager;
import java.awt.Canvas;
import java.awt.Container;
import java.awt.Insets;
import org.openrs2.deob.annotation.Pc;

/** AWT canvas attachment and periodic size/position updates, owned by one shell. */
public final class CanvasLayout {

	private long lastSyncMillis;

	public static void detach(GameShell shell) {
		Canvas canvas = Class164.aCanvas5;
		if (canvas == null) {
			return;
		}
		CanvasResizeRedraw.detach(canvas);
		canvas.removeFocusListener(shell);
		Container parent = canvas.getParent();
		if (parent != null) {
			parent.remove(canvas);
		}
	}

	public void attach(GameShell shell) {
		detach(shell);
		@Pc(18) Container parent;
		if (BillowNoiseGenerator.aFrame3 != null) {
			parent = BillowNoiseGenerator.aFrame3;
		} else if (ModelNormalsGL.aFrame1 == null) {
			parent = Class126.aClass66_4.anApplet1;
		} else {
			parent = ModelNormalsGL.aFrame1;
		}
		parent.setLayout(null);
		Class164.aCanvas5 = new GameCanvas(shell);
		CanvasResizeRedraw.attach(Class164.aCanvas5);
		parent.add(Class164.aCanvas5);
		layout(parent == ModelNormalsGL.aFrame1);
		Class164.aCanvas5.addFocusListener(shell);
		Class164.aCanvas5.requestFocus();
		ParticleProducerType.aBoolean359 = true;
		RequestManager.aBoolean457 = true;
		TextureOpIrregularBricks.aBoolean189 = true;
		Js5WorkerRequestMessage.aBoolean383 = false;
		Class58.aLong59 = Class168.now();
	}

	boolean syncDue(long nowMillis) {
		if (nowMillis - lastSyncMillis < 1000L) {
			return false;
		}
		lastSyncMillis = nowMillis;
		return true;
	}

	public void sync(long nowMillis) {
		if (syncDue(nowMillis)) {
			TextureOpIrregularBricks.aBoolean189 = true;
			layout(ModelNormalsGL.aFrame1 != null && BillowNoiseGenerator.aFrame3 == null);
		}
	}

	private static void layout(boolean decorated) {
		Class164.aCanvas5.setSize(GpuPointLight.anInt2881, EffectiveVertex.anInt5346);
		Class164.aCanvas5.setVisible(true);
		if (decorated) {
			@Pc(60) Insets insets = ModelNormalsGL.aFrame1.getInsets();
			Class164.aCanvas5.setLocation(FileOnDisk.anInt4424 + insets.left, insets.top + Class120_Sub1.anInt5363);
		} else {
			Class164.aCanvas5.setLocation(FileOnDisk.anInt4424, Class120_Sub1.anInt5363);
		}
	}
}
