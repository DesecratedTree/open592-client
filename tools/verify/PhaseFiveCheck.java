package com.jagex.game.runetek5.client.script.opcode;

import com.jagex.game.runetek5.ClientLoader;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.client.cycle.FrameRateStats;
import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.client.runelite.ClientThreadBridge;
import com.jagex.game.runetek5.client.runelite.RuneLiteBootstrap;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class174;
import com.jagex.game.runetek5.deob.Class4_Sub18;
import com.jagex.game.runetek5.deob.Class4_Sub36;

import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.client.GameShell;
import com.jagex.game.runetek5.client.cursor.CursorController;
import com.jagex.game.runetek5.client.cursor.CursorSettings;
import com.jagex.game.runetek5.client.features.ClientFeatures;
import com.jagex.game.runetek5.deob.Class30;
import com.jagex.game.runetek5.js5.Js5ResourceProvider;
import com.jagex.game.runetek5.client.cycle.FramePacer;
import com.jagex.game.runetek5.client.frame.CanvasResizeRedraw;
import com.jagex.game.runetek5.client.input.keyboard.CanvasKeyRecorder;
import com.jagex.game.runetek5.client.input.mouse.Class14_Sub1;
import com.jagex.game.runetek5.client.input.mouse.MouseManager;
import com.jagex.game.runetek5.deob.Class4_Sub12_Sub1;
import com.jagex.game.runetek5.scene.tile.Class164;

import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.client.menu.MenuBuilder;
import com.jagex.game.runetek5.client.menu.MenuSelection;
import com.jagex.game.runetek5.client.menu.MenuState;
import com.jagex.game.runetek5.deob.Static380;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.menuentryswapper.MenuEntrySwapperPlugin;

import java.awt.Canvas;
import java.awt.Cursor;
import java.awt.EventQueue;
import java.awt.event.FocusEvent;
import java.util.Arrays;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;

/** Opt-in check against local JS5. No credentials, login attempt or game packets. */
public final class PhaseFiveCheck {
	private static final int INVENTORY = 149;

	private static void onClient(Callable<Boolean> action) throws Exception {
		for (int attempt = 0; attempt < 100; attempt++) {
			FutureTask<Boolean> work = new FutureTask<>(action);
			ClientThreadBridge.invokeLater(work);
			if (work.get(15, TimeUnit.SECONDS)) {
				return;
			}
			// Loading an uncached interface can span multiple frames.
			Thread.sleep(100);
		}
		throw new AssertionError("Client check did not become ready");
	}

	private static void setAndReadHidden(Component component, boolean hidden) {
		int value = hidden ? 1 : 0;
		ClientScript script = new ClientScript();
		script.anIntArray5 = new int[]{0, 0, 2003, 0, 2504, 21};
		script.anIntArray6 = new int[]{value, component.anInt6809, 0, component.anInt6809, 0, 0};
		try {
			ScriptInterpreter.run(script, 6, id -> null, (current, error) -> { throw new AssertionError(error); });
			if (component.hidden != hidden || ScriptState.intStackPtr != 1 || ScriptState.intStack[0] != value) {
				throw new AssertionError("Visibility did not round-trip");
			}
		} finally {
			ScriptState.resetStacks();
		}
	}

	private static void count(Object[] listeners, Class<?> type, int expected) {
		long actual = Arrays.stream(listeners).filter(type::isInstance).count();
		if (actual != expected) {
			throw new AssertionError(type.getSimpleName() + " listeners expected " + expected + ", found " + actual);
		}
	}

	private static void checkCanvas(Canvas canvas, int expected) {
		count(canvas.getFocusListeners(), GameShell.class, expected);
		count(canvas.getFocusListeners(), CanvasKeyRecorder.class, expected);
		count(canvas.getKeyListeners(), CanvasKeyRecorder.class, expected);
		count(canvas.getMouseListeners(), MouseManager.class, expected);
		count(canvas.getMouseMotionListeners(), MouseManager.class, expected);
		count(canvas.getMouseWheelListeners(), Class14_Sub1.class, expected);
		count(canvas.getComponentListeners(), CanvasResizeRedraw.class, expected);
	}

	private static void checkFocus() throws Exception {
		GameShell shell = Class174.anApplet_Sub1_2;
		Canvas canvas = Class164.aCanvas5;
		checkCanvas(canvas, 1);
		Object clock = Class4_Sub12_Sub1.aClass36_1;
		EventQueue.invokeAndWait(() -> {
			shell.focusLost(new FocusEvent(canvas, FocusEvent.FOCUS_LOST));
			shell.focusGained(new FocusEvent(canvas, FocusEvent.FOCUS_GAINED));
		});
		int tick = Shadow.anInt5323;
		for (int attempt = 0; attempt < 100 && Shadow.anInt5323 == tick; attempt++) {
			Thread.sleep(20L);
		}
		if (!(clock instanceof FramePacer) || clock != Class4_Sub12_Sub1.aClass36_1 || Shadow.anInt5323 == tick) {
			throw new AssertionError("Focus reset lost the pacer or stalled ticks");
		}
		System.out.println("Focus reset retained pacer and ticks resumed");
	}

	/** Simulate a banker at login. Consume the click before any game action can run. */
	private static void checkMenuSwapper() throws Exception {
		PluginManager manager = RuneLiteBootstrap.getInjector().getInstance(PluginManager.class);
		Plugin swapper = manager.getPlugins().stream().filter(MenuEntrySwapperPlugin.class::isInstance)
			.findFirst().orElseThrow(() -> new AssertionError("Menu Entry Swapper was not discovered"));
		boolean enabled = manager.isPluginEnabled(swapper);
		try {
			if (!enabled) {
				setSwapperEnabled(manager, swapper, true);
			}
			onClient(() -> {
				EventBus bus = RuneLiteBootstrap.getInjector().getInstance(EventBus.class);
				MenuOptionClicked[] click = new MenuOptionClicked[1];
				EventBus.Subscriber listener = bus.register(MenuOptionClicked.class, event -> {
					click[0] = event;
					event.consume();
				}, 100.0f);
				KeyRecordEntry press = new KeyRecordEntry();
				try {
					MenuBuilder.reset();
					Static380.method5017(15, false, 31000L, 0, "Banker", true, "Bank", 0, -1, -1);
					Static380.method5017(11, false, 31000L, 0, "Banker", true, "Talk-to", 0, -1, -1);
					Component.aClass183_47.method4133(press);
					MenuSelection.process();
					if (!MenuState.hasForcedDefault() || click[0] == null || !"Bank".equals(click[0].getMenuOption())
							|| click[0].getId() != 31000 || !click[0].isConsumed()) {
						throw new AssertionError("Bank did not reach the default click handler");
					}
					System.out.println("Menu Entry Swapper dispatched Bank on simulated banker 31000");
				} finally {
					press.method5684();
					MenuBuilder.reset();
					bus.unregister(listener);
				}
				return true;
			});
		} finally {
			if (!enabled) {
				setSwapperEnabled(manager, swapper, false);
			}
		}
	}

	private static void setSwapperEnabled(PluginManager manager, Plugin swapper, boolean enabled) throws Exception {
		EventQueue.invokeAndWait(() -> {
			try {
				manager.setPluginEnabled(swapper, enabled);
				if (enabled) {
					manager.startPlugin(swapper);
				} else {
					manager.stopPlugin(swapper);
				}
			} catch (Exception failure) {
				throw new IllegalStateException(failure);
			}
		});
	}

	private static void checkCursor() throws Exception {
		onClient(() -> {
			int previous = Class30.anInt770;
			boolean enabled = CursorSettings.isEnabled();
			int id = 0;
			while (id < 8 && Js5ResourceProvider.aClass172_2.method3977(id).method2061() == null) {
				id++;
			}
			if (id == 8) {
				return false;
			}
			try {
				ClientFeatures.executeCommand("cursoron");
				CursorController.apply(id);
				awaitCursor(true);
				ClientFeatures.executeCommand("cursoroff");
				CursorController.apply(id);
				awaitCursor(false);
				System.out.println("Custom cursor installed and reset");
				return true;
			} finally {
				CursorSettings.setEnabled(enabled);
				CursorSettings.save();
				CursorController.apply(previous);
			}
		});
	}

	// Hold the draw site steady while the separate SignLink worker applies the request.
	private static void awaitCursor(boolean custom) throws InterruptedException {
		for (int attempt = 0; attempt < 100; attempt++) {
			if ((Class164.aCanvas5.getCursor().getType() == Cursor.CUSTOM_CURSOR) == custom) {
				return;
			}
			Thread.sleep(10L);
		}
		throw new AssertionError("Canvas did not apply custom cursor state " + custom);
	}

	private static void checkInterfaceAndRenderers() throws Exception {
		onClient(() -> {
			if (!Class4_Sub18.method2034(INVENTORY)) {
				return false;
			}
			Component component = Class4_Sub36.aClass247ArrayArray2[INVENTORY][0];
			boolean original = component.hidden;
			try {
				setAndReadHidden(component, !original);
			} finally {
				setAndReadHidden(component, original);
			}
			System.out.println("Inventory component visibility restored");
			return true;
		});
		for (int renderer : new int[]{0, 1}) {
			onClient(() -> {
				Canvas old = Class164.aCanvas5;
				ParticleList.method3551(renderer);
				checkCanvas(old, 0);
				checkCanvas(Class164.aCanvas5, 1);
				return true;
			});
			Thread.sleep(3000);
			onClient(() -> {
				if (Packet.anInt2973 != renderer || GameState.current() != 10) {
					throw new AssertionError("Renderer " + renderer + " unavailable or login screen lost");
				}
				System.out.println(FrameRateStats.getOverlayText());
				return true;
			});
		}
	}

	public static void main(String[] args) throws Exception {
		boolean shell = args[0].equals("--runelite");
		int status = 1;
		try {
			ClientLoader.main(args);
			for (int attempt = 0; attempt < 600 && GameState.current() != 10; attempt++) {
				Thread.sleep(100);
			}
			if (GameState.current() != 10 || RuneLiteBootstrap.isRunning() != shell) {
				throw new AssertionError("Expected login screen in " + args[0] + ", state=" + GameState.current());
			}
			System.out.println("Login screen reached in " + args[0]);
			checkFocus();
			// FrameHook drains the game-thread queue only in the RuneLite shell.
			if (shell) {
				checkMenuSwapper();
				checkCursor();
				checkInterfaceAndRenderers();
			}
			System.out.println("Phase 5 checks passed");
			status = 0;
		} catch (Throwable failure) {
			failure.printStackTrace();
		} finally {
			if (Class174.anApplet_Sub1_2 != null) {
				Canvas last = Class164.aCanvas5;
				Class174.anApplet_Sub1_2.stop();
				Thread.sleep(6500);
				if (status == 0) {
					try {
						checkCanvas(last, 0);
						System.out.println("Canvas listeners released");
					} catch (AssertionError error) {
						error.printStackTrace();
						status = 1;
					}
				}
			}
			System.exit(status);
		}
	}
}
