package com.jagex.game.runetek5.client.script.opcode;

import com.GameClient;
import com.jagex.game.runetek5.ByteArrayWrapper;
import com.jagex.game.runetek5.ClientLoader;
import com.jagex.game.runetek5.ParticleList;
import com.jagex.game.runetek5.config.flo.FloTypeList;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpTexture;
import com.jagex.game.runetek5.cache.node.lru.Shadow;
import com.jagex.game.runetek5.MapRegion;
import com.jagex.game.runetek5.deob.Class189;
import com.jagex.game.runetek5.deob.FloType;
import com.jagex.game.runetek5.graphics.Toolkit;
import com.jagex.game.runetek5.unpack_Sub1;
import com.jagex.game.runetek5.buffer.Packet;
import com.jagex.game.runetek5.cache.node.lru.ClientScript;
import com.jagex.game.runetek5.cache.node.lru.MonoStereoData;
import com.jagex.game.runetek5.client.cycle.FrameRateStats;
import com.jagex.game.runetek5.client.cycle.GameState;
import com.jagex.game.runetek5.client.render.hd.HdController;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub22;
import com.jagex.game.runetek5.tools.Isaac;
import com.jagex.game.runetek5.client.render.hd.HdSettings;
import com.jagex.game.runetek5.client.render.hd.HdFixture;
import com.jagex.game.runetek5.client.runelite.ClientThreadBridge;
import com.jagex.game.runetek5.client.runelite.RuneLiteBootstrap;
import com.jagex.game.runetek5.config.rsinterface.Component;
import com.jagex.game.runetek5.deob.Class149;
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
import com.jagex.game.runetek5.deob.Class4_Sub23;
import com.jagex.game.runetek5.deob.Static145;
import com.jagex.game.runetek5.Js5TextureSource;
import com.jagex.game.runetek5.graphics.texture.Class79_Sub1;
import com.jagex.game.runetek5.graphics.gl.GlCubeTexture;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub16;
import com.jagex.game.runetek5.scene.Class3_Sub3;
import com.jagex.game.runetek5.scene.ground.GlGround;
import com.jagex.game.runetek5.scene.tile.Class164;

import com.jagex.game.runetek5.client.input.keyboard.KeyRecordEntry;
import com.jagex.game.runetek5.client.menu.MenuBuilder;
import com.jagex.game.runetek5.client.menu.MenuSelection;
import com.jagex.game.runetek5.client.menu.MenuState;
import com.jagex.game.runetek5.deob.Static380;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.plugins.hd.HdPlugin;
import net.runelite.client.plugins.menuentryswapper.MenuEntrySwapperPlugin;
import jaggl.OpenGL;
import org.lwjgl.opengl.GL11;

import java.awt.Canvas;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Graphics2D;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.plugins.gpu.GpuPlugin;
import com.jagex.game.runetek5.client.render.gpu.GpuController;
import com.jagex.game.runetek5.client.render.gpu.GpuTerrain;
import java.awt.EventQueue;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.Robot;
import java.awt.event.FocusEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.FileWriter;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import javax.imageio.ImageIO;

/** Only explicit gameplay checks sign in to the local server. */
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
				setPluginEnabled(manager, swapper, true);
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
				setPluginEnabled(manager, swapper, false);
			}
		}
	}

	private static void setPluginEnabled(PluginManager manager, Plugin plugin, boolean enabled) throws Exception {
		EventQueue.invokeAndWait(() -> {
			try {
				manager.setPluginEnabled(plugin, enabled);
				if (enabled) {
					manager.startPlugin(plugin);
				} else {
					manager.stopPlugin(plugin);
				}
			} catch (Exception failure) {
				throw new IllegalStateException(failure);
			}
		});
	}

	/**
	 * Records native 592 material IDs from the material provider and floor
	 * overlay definitions so HD-3 mappings use observed cache data, not guesses.
	 */
	private static void recordHdMaterials() throws Exception {
		Map<Integer, List<Integer>> overlaysByMaterial = new LinkedHashMap<>();
		List<String> overlayLines = new ArrayList<>();
		Map<Integer, List<Integer>> underlays = new LinkedHashMap<>();
		onClient(() -> {
			for (int id = 0; id < Isaac.aClass76_20.method2108(1); id++) {
				int material = Class4_Sub6_Sub22.aClass192_2.method4340(id).anInt6345;
				underlays.computeIfAbsent(material, ignored -> new ArrayList<>()).add(id);
				if (material >= 0) overlaysByMaterial.computeIfAbsent(material, ignored -> new ArrayList<>());
			}
			FloTypeList flo = ByteArrayWrapper.aClass124_2;
			if (flo == null) {
				throw new AssertionError("Floor overlay list is unavailable");
			}
			for (int id = 0; id < flo.totalFileCount; id++) {
				FloType overlay = flo.method3150(id);
				String line = "overlay=" + id
					+ " primaryMaterial=" + overlay.anInt3378
					+ " secondaryMaterial=" + overlay.anInt3375
					+ " color=" + overlay.anInt3381
					+ " mapColor=" + overlay.anInt3372
					+ " textureScale=" + overlay.anInt3374
					+ " minimapColor=" + overlay.anInt3376
					+ " flags18=" + overlay.anInt3383
					+ " flags16=" + overlay.anInt3384
					+ " defaultOverlay=" + overlay.aBoolean285
					+ " occlude=" + overlay.aBoolean284;
				overlayLines.add(line);
				if (overlay.anInt3378 >= 0) {
					overlaysByMaterial.computeIfAbsent(overlay.anInt3378, key -> new ArrayList<>()).add(id);
				}
				if (overlay.anInt3375 >= 0 && overlay.anInt3375 != overlay.anInt3378) {
					overlaysByMaterial.computeIfAbsent(overlay.anInt3375, key -> new ArrayList<>()).add(id);
				}
			}
			return true;
		});
		Toolkit toolkit = MonoStereoData.aClass19_16;
		if (toolkit == null || toolkit.materialProvider == null) {
			throw new AssertionError("Material provider is unavailable");
		}
		unpack_Sub1 provider = toolkit.materialProvider;
		hdLog("117 HD archive state: sprites=" + GlGround.aClass76_60.method2100() + " files/"
			+ GlGround.aClass76_60.method2112() + "% textureDefs="
			+ TextureOpTexture.aClass76_44.method2100() + " files/"
			+ TextureOpTexture.aClass76_44.method2112() + "% metrics="
			+ Shadow.aClass76_61.method2100() + " files/"
			+ Shadow.aClass76_61.method2112() + "%");
		File directory = new File("build/hd-verify/materials");
		directory.mkdirs();
		try (FileWriter writer = new FileWriter(new File(directory, "underlays.txt"))) {
			for (Map.Entry<Integer, List<Integer>> row : underlays.entrySet()) {
				writer.write("material=" + row.getKey() + " underlays=" + row.getValue() + "\n");
			}
		}
		try (FileWriter writer = new FileWriter(new File(directory, "overlays.txt"))) {
			for (String line : overlayLines) {
				writer.write(line + "\n");
			}
		}
		// JS5 fetches groups asynchronously. Queue each texture config and its
		// sprite files, then retry until every referenced material resolves.
		final Set<Integer> done = new HashSet<>();
		final Map<Integer, String> avgByMaterial = new HashMap<>();
		final Map<Integer, String> tileByMaterial = new HashMap<>();
		final Map<Integer, String> errorByMaterial = new HashMap<>();
		final List<Integer> materialIds = new ArrayList<>(overlaysByMaterial.keySet());
		for (int attempt = 0; attempt < 100 && done.size() < materialIds.size(); attempt++) {
			final int pass = attempt;
			onClient(() -> {
				for (Integer id : materialIds) {
					if (done.contains(id)) {
						continue;
					}
					try {
						if (!provider.textureAvailable(id)) {
							errorByMaterial.put(id, "waiting for JS5 (pass " + pass + ")");
							continue;
						}
						int[] pixels = provider.getPixelsArgb(id, 0.7F, 64, 64);
						if (pixels == null || pixels.length == 0) {
							errorByMaterial.put(id, "empty pixels");
							continue;
						}
						long r = 0, g = 0, b = 0;
						int n = 0;
						BufferedImage tile = new BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB);
						for (int y = 0; y < 64; y++) {
							for (int x = 0; x < 64; x++) {
								int argb = pixels[y * 64 + x];
								tile.setRGB(x, y, argb);
								if ((argb >>> 24) != 0) {
									r += (argb >> 16) & 0xFF;
									g += (argb >> 8) & 0xFF;
									b += argb & 0xFF;
									n++;
								}
							}
						}
						avgByMaterial.put(id, n > 0 ? (r / n) + "," + (g / n) + "," + (b / n) : "transparent");
						File tileFile = new File(directory, "material-" + id + ".png");
						ImageIO.write(tile, "png", tileFile);
						tileByMaterial.put(id, tileFile.getName());
						done.add(id);
					} catch (Throwable error) {
						StackTraceElement frame = error.getStackTrace().length == 0 ? null : error.getStackTrace()[0];
						errorByMaterial.put(id, error.getClass().getSimpleName() + ":" + error.getMessage()
							+ " at " + frame);
					}
				}
				return true;
			});
			if (done.size() >= materialIds.size()) {
				break;
			}
			Thread.sleep(150L);
		}
		hdLog("117 HD archive state after load: sprites=" + GlGround.aClass76_60.method2100() + " files/"
			+ GlGround.aClass76_60.method2112() + "% textureDefs="
			+ TextureOpTexture.aClass76_44.method2100() + " files/"
			+ TextureOpTexture.aClass76_44.method2112() + "% metrics="
			+ Shadow.aClass76_61.method2100() + " files/"
			+ Shadow.aClass76_61.method2112() + "%");
		List<String> materialLines = new ArrayList<>();
		for (Map.Entry<Integer, List<Integer>> entry : overlaysByMaterial.entrySet()) {
			int id = entry.getKey();
			MaterialType metrics;
			try {
				metrics = provider.getMetrics(id);
			} catch (RuntimeException error) {
				metrics = null;
			}
			String metricsText = metrics == null ? "none"
				: "colorHsl=" + metrics.colorHsl
					+ " small=" + metrics.isSmall
					+ " opaque=" + metrics.aBoolean639
					+ " alpha=" + metrics.aBoolean640
					+ " hdr=" + metrics.aBoolean638
					+ " bytes=[" + metrics.aByte87 + "," + metrics.aByte90 + ","
					+ metrics.aByte89 + "," + metrics.aByte88 + "," + metrics.aByte91 + ","
					+ metrics.aByte93 + "," + metrics.aByte92 + "]";
			boolean textureAvailable = done.contains(id);
			String avgText = textureAvailable ? avgByMaterial.get(id)
				: "error:" + errorByMaterial.get(id);
			String tileText = textureAvailable ? tileByMaterial.get(id) : "none";
			String line = "material=" + id + " overlays=" + entry.getValue() + " " + metricsText
					+ " available=" + textureAvailable + " avgRgb=" + avgText + " tile=" + tileText;
			materialLines.add(line);
		}
		try (FileWriter writer = new FileWriter(new File(directory, "materials.txt"))) {
			for (String line : materialLines) {
				writer.write(line + "\n");
			}
		}
		hdLog("117 HD materials: overlays=" + overlayLines.size() + " referenced="
			+ overlaysByMaterial.size() + " available=" + done.size()
			+ " (see build/hd-verify/materials)");
	}

	// Use the ordinary title-scene loader with a recorded shoreline. This
	// isolated verifier exits after the checks, without logging in.
	private static void loadShore(GameClient client) throws Exception {
		loadScene(client, 3736, 2768, "Shore");
	}

	private static void loadScene(GameClient client, int baseX, int baseY, String label) throws Exception {
		loadScene(client, baseX, baseY, label, -1);
	}

	private static void loadScene(GameClient client, int baseX, int baseY, String label, int template) throws Exception {
		onClient(() -> {
			// Stop the previous location's camera spline before changing the base.
			Js5TextureSource.anInt2836 = -1;
			Class3_Sub3.anInt2386 = 3;
			Class4_Sub23.anInt3197 = (baseX + 48 - client.getBaseX()) * 128;
			Static145.anInt2906 = (baseY + 48 - client.getBaseY()) * 128;
			Class4_Sub12_Sub1.method1134();
			if (template >= 0) {
				// Send the actual rebuild path a repeated dungeon chunk with all
				// four rotations and an empty perimeter, using cached 592 data.
				MapRegion.anInt7307 = 1;
				int[][][] templates = Class189.anIntArrayArrayArray12;
				for (int[][] plane : templates) for (int[] column : plane) Arrays.fill(column, -1);
				for (int x = 3; x <= 9; x++) for (int z = 3; z <= 9; z++) {
					int turn = (x + z) & 3;
					templates[0][x][z] = template | turn << 1;
					if (x == 3 && z == 3) templates[1][x][z] = template | turn << 1;
				}
			}
			hdLog(label + " loading state=" + GameState.current() + " base=" + client.getBaseX() + "," + client.getBaseY());
			return true;
		});
		for (int i = 0; i < 450; i++) {
			if (GameState.current() == 10 && client.getBaseX() == baseX && client.getBaseY() == baseY) {
				hdLog(label + " loaded");
				return;
			}
			Thread.sleep(100);
		}
		throw new AssertionError(label + " failed to load " + GameState.current() + " "
				+ client.getBaseX() + "," + client.getBaseY());
	}

	private static void checkHdInstance() throws Exception {
		GameClient client = RuneLiteBootstrap.getInjector().getInstance(GameClient.class);
		loadScene(client, 3560, 9728, "Source dungeon");
		int template = onClientValue(() -> {
			java.util.Map<Integer, Integer> counts = new java.util.TreeMap<>();
			for (int i = 0; i < com.jagex.game.runetek5.scene.ground.Ground.anInt7322; i++) {
				com.jagex.game.runetek5.scene.light.Class191 entry = com.jagex.game.runetek5.config.struct.StructTypeList.aClass191Array1[i];
				if (entry.anInt5570 != 0) continue;
				int x = (client.getBaseX() + (entry.aClass4_Sub21_2.method3160() >> 7)) >> 3;
				int z = (client.getBaseY() + (entry.aClass4_Sub21_2.method3164() >> 7)) >> 3;
				counts.merge(x << 14 | z << 3, 1, Integer::sum);
			}
			hdLog("Dungeon light counts " + counts);
			return java.util.Collections.max(counts.entrySet(), java.util.Map.Entry.comparingByValue()).getKey();
		});
		loadScene(client, 3568, 9728, "Rotated dungeon", template);
		boolean raised = onClientValue(() -> {
			for (int i = 0; i < com.jagex.game.runetek5.scene.ground.Ground.anInt7322; i++) {
				com.jagex.game.runetek5.scene.light.Class191 light = com.jagex.game.runetek5.config.struct.StructTypeList.aClass191Array1[i];
				if (light.anInt5570 == 1 && (light.aClass4_Sub21_2.method3160() >> 10) == 3
						&& (light.aClass4_Sub21_2.method3164() >> 10) == 3) return true;
			}
			return false;
		});
		if (!raised) throw new AssertionError("Copied light missing on destination plane");
		client.requestHdSettings(new HdSettings(true, true, true, true, false, 100, 100,
				true, false, false, false, HdSettings.Quality.BALANCED, HdSettings.PointLights.ON, 100));
		waitForHd(client, true, "active (terrain,models,water,lights)");
		long last = summaryValue(onClientValue(HdController::drawSummary), "instanceZones");
		for (int tile : new int[]{54, 55, 56, 57, 55}) {
			onClient(() -> {
				Class149.anInt4535 = 60000;
				Class3_Sub3.anInt2386 = 3;
				Class4_Sub6_Sub16.setCameraPosition(tile * 128, 960, 53 * 128, 0,
						client.getTileHeight(tile * 128, 53 * 128, 0) - 50, 334, 3300);
				return true;
			});
			for (int i = 0; i < 8; i++) awaitGameFrame();
			String summary = onClientValue(HdController::drawSummary);
			long current = summaryValue(summary, "instanceZones");
			hdLog("Instance tile=" + tile + " zones=" + (current - last) + " crowded=" + summaryValue(summary, "crowdedZones")
					+ " blocked=" + summaryValue(summary, "blockedLights") + " overlaps=" + summaryValue(summary, "nativeOverlaps"));
			if (current <= last || summaryValue(summary, "crowdedZones") == 0 || summaryValue(summary, "lightUploads") == 0 || summaryValue(summary, "blockedLights") == 0)
				throw new AssertionError("Instance light path " + summary);
			last = current;
			captureCanvas("hd-instance-" + tile);
		}
		hdLog("HD instance lighting passed");
	}

	private static void checkHdShadows() throws Exception {
		GameClient client = RuneLiteBootstrap.getInjector().getInstance(GameClient.class);
		loadScene(client, 3560, 9728, "Dungeon crowd");
		onClient(() -> {
			Class149.anInt4535 = 60000;
			Class3_Sub3.anInt2386 = 3;
			int focus = 52 * 128;
			Class4_Sub6_Sub16.setCameraPosition(48 * 128, 1200, focus, 0,
					client.getTileHeight(48 * 128, focus, 0) - 50, 334, 2850);
			return true;
		});
		onClient(() -> GlCubeTexture.anInt3253 < 0);
		client.requestHdSettings(new HdSettings(false, true, true, true, true, 100, 100));
		waitForHd(client, false, "off");
		BufferedImage baseline = captureCanvas("hd-shadows-off");
		// The left torch's floor footprint is mostly behind a cage and the
		// login panel in the crowd view. Frame the opposite wall separately.
		onClient(() -> {
			Class4_Sub6_Sub16.setCameraPosition(51 * 128, 960, 53 * 128, 0,
					client.getTileHeight(51 * 128, 53 * 128, 0) - 50, 334, 3300);
			return true;
		});
		BufferedImage illuminated = null;
		for (int strength : new int[]{100, 0}) {
			client.requestHdSettings(new HdSettings(true, true, true, true, false, 100, 100,
					true, false, false, false, HdSettings.Quality.BALANCED, HdSettings.PointLights.ON, strength));
			waitForHd(client, true, strength == 0 ? "active (terrain,models,water)" : "active (terrain,models,water,lights)");
			long before = summaryValue(onClientValue(HdController::drawSummary), "litDraws");
			for (int frame = 0; frame < 5; frame++) awaitGameFrame();
			String summary = onClientValue(HdController::drawSummary);
			long added = summaryValue(summary, "litDraws") - before;
			if ((strength == 0 ? added != 0 : added <= 0) || summaryValue(summary, "shadowPasses") != 0)
				throw new AssertionError("Independent lighting " + summary);
			hdLog("Independent lights strength=" + strength + " litDraws=" + added);
			BufferedImage frame = captureCanvas("hd-independent-" + strength);
			if (strength > 0) {
				illuminated = frame;
			} else {
				// Sample the right wall and floor outside the login controls.
				int brighter = 0;
				for (int y = 0; y < frame.getHeight(); y++) for (int x = 600; x < frame.getWidth(); x++) {
					int a = illuminated.getRGB(x, y), b = frame.getRGB(x, y);
					if ((a >> 16 & 255) > (b >> 16 & 255) + 1) brighter++;
				}
				hdLog("Independent lighting brighter pixels=" + brighter);
				if (brighter < 20) throw new AssertionError("Missing visible dungeon lighting");
			}
		}
		onClient(() -> {
			Class4_Sub6_Sub16.setCameraPosition(48 * 128, 1200, 52 * 128, 0,
					client.getTileHeight(48 * 128, 52 * 128, 0) - 50, 334, 2850);
			return true;
		});
		for (HdSettings.Quality quality : new HdSettings.Quality[] {
				HdSettings.Quality.PERFORMANCE, HdSettings.Quality.BALANCED, HdSettings.Quality.HIGH}) {
			client.requestHdSettings(new HdSettings(false, true, true, true, true, 100, 100));
			waitForHd(client, false, "off");
			client.requestHdSettings(new HdSettings(true, true, true, true, true, 100, 100,
					true, true, true, true, quality));
			waitForHd(client, true, "active (terrain,models,water,shadows,lights,post)");
			for (int frame = 0; frame < 4; frame++) awaitGameFrame();
			String summary = onClientValue(HdController::drawSummary);
			String shadow = onClientValue(HdController::shadowSummary);
			hdLog("HD-11 shadows " + quality + " base=" + onClientValue(client::getBaseX) + ","
					+ onClientValue(client::getBaseY) + " " + summary);
			hdLog("HD-11 shadow view " + quality + ": " + shadow);
			captureCanvas("hd-shadows-" + quality.name().toLowerCase());
			long passes = summaryValue(summary, "shadowPasses");
			long casters = summaryValue(summary, "shadowCasters");
			long drops = summaryValue(summary, "budgetDrops");
			long stale = summaryValue(summary, "stale");
			long lights = summaryValue(summary, "lights");
			long terrain = summaryValue(summary, "terrainDraws");
			long scaled = summaryValue(summary, "scaled");
			long roleLayers = summaryValue(summary, "roleLayers");
			if (passes <= 0 || casters <= 0 || lights <= 0) {
				throw new AssertionError("HD-11 " + quality + " missing shadow or light draws: " + summary);
			}
			if (terrain <= 0 || scaled <= 0) {
				throw new AssertionError("HD-11 " + quality + " did not use native UV scales: " + summary);
			}
			if (roleLayers <= 0) {
				throw new AssertionError("HD-11 " + quality + " did not use ground corner roles: " + summary);
			}
			if (casters > quality.casterBudget) {
				throw new AssertionError("HD-11 " + quality + " exceeded caster budget "
						+ quality.casterBudget + ": " + summary);
			}
			hdLog("HD-11 budget " + quality + " budget=" + quality.casterBudget + " casters=" + casters
					+ " drops=" + drops + " stale=" + stale);
			if (stale != 0) {
				throw new AssertionError("HD-11 " + quality + " had stale casters: " + summary);
			}
		}
		client.requestHdSettings(new HdSettings(false, true, true, true, true, 100, 100));
		waitForHd(client, false, "off");
		BufferedImage restored = captureCanvas("hd-shadows-restored");
		int drift = Math.max(diffPixels(baseline, restored), 0);
		hdLog("HD-11 restored drift=" + drift);
		if (drift != 0) throw new AssertionError("HD-11 off frame drifted by " + drift + " pixels");
		hdLog("HD shadows crowd check passed");
	}

	private static void checkHd(boolean fixture) throws Exception {
		PluginManager manager = RuneLiteBootstrap.getInjector().getInstance(PluginManager.class);
		Plugin hd = manager.getPlugins().stream().filter(HdPlugin.class::isInstance)
			.findFirst().orElseThrow(() -> new AssertionError("117 HD plugin was not discovered"));
		PluginDescriptor descriptor = HdPlugin.class.getAnnotation(PluginDescriptor.class);
		if (descriptor == null || descriptor.enabledByDefault()) {
			throw new AssertionError("117 HD must be opt-in");
		}
		hdLog("117 HD plugin discovered: " + hd.getName() + " (disabled by default)");
		GameClient client = RuneLiteBootstrap.getInjector().getInstance(GameClient.class);
		boolean previous = manager.isPluginEnabled(hd);
		int previousTickMs = onClientValue(() -> Class149.anInt4535);
		boolean ticksPaused = true;
		try {
			if (fixture) loadShore(client);
			// Freeze ticks so the title scene does not animate between captures.
			onClient(() -> {
				Class149.anInt4535 = 60000;
				if (fixture) {
					Class3_Sub3.anInt2386 = 3;
					int focus = 52 * 128;
					Class4_Sub6_Sub16.setCameraPosition(48 * 128, 1200, focus, 0,
							client.getTileHeight(48 * 128, focus, 0) - 50, 334, 2850);
				}
				return true;
			});
			// Finish the region transition before establishing the off baseline.
			if (fixture) onClient(() -> GlCubeTexture.anInt3253 < 0);
			setPluginEnabled(manager, hd, false);
			waitForHd(client, false, "off");
			int[] offState = snapshotGlState();
			float[] offMatrices = snapshotMatrices();
			BufferedImage off = captureCanvas("hd-off");
			hdLog("117 HD baseline status=" + client.getHdStatus() + " " + onClientValue(HdController::drawSummary));
			measureFrameTimes("off", 30, 120);
			if (client.isHdActive() || HdController.requested().isEnabled()) {
				throw new AssertionError("HD became active during the stock capture");
			}

			setPluginEnabled(manager, hd, true);
			waitForHd(client, true, "active (terrain)");
			int[] onState = snapshotGlState();
			float[] onMatrices = snapshotMatrices();
			BufferedImage on = captureCanvas("hd-on");
			int changed = diffPixels(off, on);
			hdLog("117 HD terrain active: status=" + client.getHdStatus()
				+ " changedPixels=" + changed + " of " + off.getWidth() * off.getHeight());
			hdLog("117 HD terrain materials: " + HdController.drawSummary());
			hdLog("117 HD environment: " + HdController.environmentSummary());
			if (!Arrays.equals(offMatrices, onMatrices)) {
				throw new AssertionError("Modelview or texture matrix changed across HD draw");
			}
			hdLog("117 HD modelview and texture matrices restored");
			// The snowy title uses only native specular passes. Require an
			// identical frame there instead of expecting a terrain replacement.
			String terrainStats = onClientValue(HdController::drawSummary);
			boolean nativeSnow = !fixture && client.getBaseX() == 2848 && client.getBaseY() == 3672
					&& terrainStats.startsWith("terrainDraws=0 ") && terrainStats.contains("lastNative=502/1 ");
			if (nativeSnow) {
				if (changed != 0) throw new AssertionError("Native snow changed " + changed + " pixels");
				hdLog("117 HD native snow kept the stock frame");
			} else if (changed < 1000) {
				throw new AssertionError("117 HD on/off frames differ in only " + changed + " pixels");
			}
			if (!Arrays.equals(offState, onState)) {
				throw new AssertionError("GL state changed across HD draw: off="
					+ Arrays.toString(offState) + " on=" + Arrays.toString(onState));
			}
			hdLog("117 HD GL state restored: " + Arrays.toString(onState));

			onClient(() -> {
				client.requestHdSettings(true, true, true, false, false, 100, 100);
				return true;
			});
			waitForHd(client, true, "active (terrain,models)");
			BufferedImage models = captureCanvas("hd-on-models");
			float[] modelMatrices = snapshotMatrices();
			int modelChanged = diffPixels(on, models);
			hdLog("117 HD models active: status=" + client.getHdStatus()
				+ " changedFromTerrain=" + modelChanged + " of " + on.getWidth() * on.getHeight());
			hdLog("117 HD model materials: " + HdController.drawSummary());
			hdLog("117 HD model environment: " + HdController.environmentSummary());
			if (!Arrays.equals(offMatrices, modelMatrices)) {
				throw new AssertionError("Modelview or texture matrix changed across HD model draws");
			}
			hdLog("117 HD modelview and texture matrices restored after models");

			onClient(() -> {
				client.requestHdSettings(true, true, true, true, true, 100, 100);
				return true;
			});
			waitForHd(client, true, "active (terrain,models,water,shadows,lights)");
			BufferedImage lights = captureCanvas("hd-on-lights");
			float[] lightMatrices = snapshotMatrices();
			int lightChanged = diffPixels(models, lights);
			hdLog("117 HD shadows and point lights active: status=" + client.getHdStatus()
				+ " changedFromModels=" + lightChanged + " of " + models.getWidth() * models.getHeight());
			hdLog("117 HD shadows and point light materials: " + HdController.drawSummary());
			hdLog("117 HD shadow pass: " + HdController.shadowSummary());
			if (!Arrays.equals(offMatrices, lightMatrices)) {
				throw new AssertionError("Modelview or texture matrix changed across HD point-light draws");
			}
			hdLog("117 HD modelview and texture matrices restored after point lights");

			if (fixture) {
				if (onClientValue(HdController::drawSummary).contains("waterDraws=0 ")) {
					throw new AssertionError("No HD water drawn at the shoreline");
				}
				checkHdFixture();
			}
			onClient(() -> {
				client.requestHdSettings(new HdSettings(true, true, true, true, true, 100, 100,
						true, true, true, true, HdSettings.Quality.BALANCED));
				return true;
			});
			waitForHd(client, true, "active (terrain,models,water,shadows,lights,post)");
			BufferedImage processed = captureCanvas(fixture ? "hd8-shore" : "hd7-post");
			int processedPixels = diffPixels(lights, processed);
			String summary = onClientValue(HdController::drawSummary);
			hdLog("117 HD processed pixels=" + processedPixels + " " + summary);
			if (processedPixels == 0 || !summary.contains("postFrames=") || summary.contains("postFrames=0 ")
					|| !summary.contains("groundDraws=") || !Arrays.equals(offMatrices, snapshotMatrices())
					|| !Arrays.equals(offState, snapshotGlState())) {
				throw new AssertionError("Post-processing output or state mismatch " + summary);
			}
			measureFrameTimes("on", 30, 120);


			setPluginEnabled(manager, hd, false);
			waitForHd(client, false, "off");
			int[] offAgainState = snapshotGlState();
			BufferedImage offAgain = captureCanvas("hd-off-after");
			int drift = diffPixels(off, offAgain);
			hdLog("117 HD off restored: status=" + client.getHdStatus()
				+ " changedFromBaseline=" + drift);
			if (!Arrays.equals(offState, offAgainState)) {
				throw new AssertionError("GL state changed after HD was disabled: baseline="
					+ Arrays.toString(offState) + " after=" + Arrays.toString(offAgainState));
			}
			if (drift >= Math.max(1000, changed / 10)) {
				throw new AssertionError("117 HD off frame differs too much from baseline: "
					+ drift + " of " + (off.getWidth() * off.getHeight()) + " pixels");
			}

			onClient(() -> {
				Class149.anInt4535 = previousTickMs;
				return true;
			});
			ticksPaused = false;

			setPluginEnabled(manager, hd, true);
			waitForHd(client, true, "active (terrain)");
			onClient(() -> {
				ParticleList.method3551(0);
				return true;
			});
			waitForRendererAndHd(client, 0, false);
			hdLog("117 HD software fallback: status=" + client.getHdStatus()
				+ " active=" + client.isHdActive());

			onClient(() -> {
				ParticleList.method3551(1);
				return true;
			});
			waitForRendererAndHd(client, 1, true);
			captureCanvas("hd-on-after-gl");
			hdLog("117 HD GL fallback: status=" + client.getHdStatus()
				+ " active=" + client.isHdActive());
		} finally {
			setPluginEnabled(manager, hd, previous);
			boolean rendererIsGl = onClientValue(() -> Packet.anInt2973 == 1);
			if (!rendererIsGl) {
				onClient(() -> {
					ParticleList.method3551(1);
					return true;
				});
				Thread.sleep(1500L);
			}
			if (ticksPaused) {
				onClient(() -> {
					Class149.anInt4535 = previousTickMs;
					return true;
				});
			}
		}
	}

	/** Opt-in fixed terrain/model/light fixture; needs active terrain and model programs. */
	private static void checkHdFixture() throws Exception {
		float[] matricesBefore = snapshotMatrices();
		int[] stateBefore = snapshotGlState();
		HdFixture.Result first = onClientValue(() -> {
			HdFixture.Result result = HdController.renderFixture();
			if (result == null) {
				throw new AssertionError("117 HD fixture needs active terrain and model programs");
			}
			return result;
		});
		float[] matricesAfter = snapshotMatrices();
		int[] stateAfter = snapshotGlState();
		if (!Arrays.equals(matricesBefore, matricesAfter)) {
			throw new AssertionError("Modelview or texture matrix changed across the HD fixture draw");
		}
		if (!Arrays.equals(stateBefore, stateAfter)) {
			throw new AssertionError("GL state changed across the HD fixture draw: before="
					+ Arrays.toString(stateBefore) + " after=" + Arrays.toString(stateAfter));
		}
		if (!first.shadows) {
			throw new AssertionError("117 HD fixture shadow pass was not active");
		}
		HdFixture.Metrics terrain = HdFixture.verifyPointLight("terrain", first.terrainUnlit, first.terrainLit);
		HdFixture.Metrics model = HdFixture.verifyPointLight("model", first.modelUnlit, first.modelLit);
		HdFixture.ShadowMetrics terrainShadow = HdFixture.verifyShadowEffect("terrain",
				first.terrainUnlit, first.terrainShadowed);
		HdFixture.ShadowMetrics modelShadow = HdFixture.verifyShadowEffect("model",
				first.modelUnlit, first.modelShadowed);
		HdFixture.Result second = onClientValue(() -> {
			HdFixture.Result result = HdController.renderFixture();
			if (result == null) {
				throw new AssertionError("117 HD fixture was not rendered twice");
			}
			return result;
		});
		HdFixture.verifyDeterministic(first, second);
		writeFixtureCapture("hd-fixture-terrain-unlit", first.terrainUnlit);
		writeFixtureCapture("hd-fixture-terrain-lit", first.terrainLit);
		writeFixtureCapture("hd-fixture-model-unlit", first.modelUnlit);
		writeFixtureCapture("hd-fixture-model-lit", first.modelLit);
		writeFixtureCapture("hd-fixture-terrain-shadowed", first.terrainShadowed);
		writeFixtureCapture("hd-fixture-model-shadowed", first.modelShadowed);
		hdLog("117 HD fixture: terrain=" + terrain + " model=" + model
				+ " terrainShadow=" + terrainShadow + " modelShadow=" + modelShadow
				+ " deterministic=true matricesRestored=true stateRestored=true");
	}

	private static void writeFixtureCapture(String name, byte[] pixels) throws Exception {
		int width = HdFixture.WIDTH;
		int height = HdFixture.HEIGHT;
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		for (int y = 0; y < height; y++) {
			for (int x = 0; x < width; x++) {
				int offset = (y * width + x) * 4;
				int r = pixels[offset] & 0xFF;
				int g = pixels[offset + 1] & 0xFF;
				int b = pixels[offset + 2] & 0xFF;
				image.setRGB(x, height - 1 - y, (r << 16) | (g << 8) | b);
			}
		}
		File directory = new File("build/hd-verify");
		directory.mkdirs();
		File file = new File(directory, name + ".png");
		ImageIO.write(image, "png", file);
		hdLog("117 HD fixture capture: " + file.getPath());
	}

	private static void waitForHd(GameClient client, boolean active, String statusPrefix) throws Exception {
		for (int attempt = 0; attempt < 150; attempt++) {
			FutureTask<Boolean> work = new FutureTask<>(() ->
				client.isHdActive() == active && client.getHdStatus().startsWith(statusPrefix));
			ClientThreadBridge.invokeLater(work);
			if (work.get(15, TimeUnit.SECONDS)) {
				return;
			}
			Thread.sleep(20L);
		}
		throw new AssertionError("117 HD did not reach active=" + active + " status prefix '"
			+ statusPrefix + "'; actual status=" + client.getHdStatus() + " active=" + client.isHdActive());
	}

	private static void waitForRendererAndHd(GameClient client, int renderer, boolean active) throws Exception {
		String last = "";
		for (int attempt = 0; attempt < 150; attempt++) {
			FutureTask<String> work = new FutureTask<>(() -> {
				String state = "renderer=" + Packet.anInt2973 + " state=" + GameState.current()
					+ " toolkit=" + (MonoStereoData.aClass19_16 == null ? "null"
						: MonoStereoData.aClass19_16.getClass().getSimpleName());
				if (Packet.anInt2973 != renderer || GameState.current() != 10) {
					return state;
				}
				boolean ready = active
					? client.isHdActive() && client.getHdStatus().startsWith("active (terrain)")
					: !client.isHdActive() && (client.getHdStatus().equals("off")
						|| client.getHdStatus().equals("off (software renderer)"));
				return ready ? null : state;
			});
			ClientThreadBridge.invokeLater(work);
			last = work.get(15, TimeUnit.SECONDS);
			if (last == null) {
				return;
			}
			Thread.sleep(20L);
		}
		throw new AssertionError("Renderer " + renderer + " or 117 HD fallback did not settle; status="
			+ client.getHdStatus() + " active=" + client.isHdActive() + " " + last);
	}

	private static String measureFrameTimes(String label, int warmupFrames, int sampleFrames) throws Exception {
		onClientValue(() -> {
			com.jagex.game.runetek5.client.runelite.FrameTiming.start(warmupFrames, sampleFrames);
			return true;
		});
		long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(60);
		while (!com.jagex.game.runetek5.client.runelite.FrameTiming.isDone()
				&& System.nanoTime() < deadline) {
			Thread.sleep(25L);
		}
		String summary = com.jagex.game.runetek5.client.runelite.FrameTiming.summary();
		if (summary == null) {
			com.jagex.game.runetek5.client.runelite.FrameTiming.cancel();
			throw new AssertionError("117 HD frame timing did not complete: " + label);
		}
		hdLog("117 HD frame times " + label + ": " + summary);
		return summary;
	}

	private static <T> T onClientValue(Callable<T> action) throws Exception {
		FutureTask<T> work = new FutureTask<>(action);
		ClientThreadBridge.invokeLater(work);
		return work.get(15, TimeUnit.SECONDS);
	}

	private static int[] snapshotGlState() throws Exception {
		FutureTask<int[]> work = new FutureTask<>(() -> new int[] {
			GL11.glGetInteger(0x8B8D), // GL_CURRENT_PROGRAM
			GL11.glGetInteger(0x84E0), // GL_ACTIVE_TEXTURE
			GL11.glGetInteger(0x0BA0), // GL_MATRIX_MODE
			GL11.glGetInteger(0x8069), // GL_TEXTURE_BINDING_2D
			GL11.glGetInteger(0x8CA6), // GL_FRAMEBUFFER_BINDING
			GL11.glIsEnabled(GL11.GL_DEPTH_TEST) ? 1 : 0,
			GL11.glIsEnabled(GL11.GL_BLEND) ? 1 : 0,
			GL11.glIsEnabled(GL11.GL_CULL_FACE) ? 1 : 0,
			GL11.glIsEnabled(GL11.GL_SCISSOR_TEST) ? 1 : 0
		});
		ClientThreadBridge.invokeLater(work);
		return work.get(15, TimeUnit.SECONDS);
	}

	private static float[] snapshotMatrices() throws Exception {
		FutureTask<float[]> work = new FutureTask<>(() -> {
			float[] result = new float[32];
			OpenGL.glGetFloatv(0x0BA6, result, 0); // GL_MODELVIEW_MATRIX
			OpenGL.glGetFloatv(0x0BA8, result, 16); // GL_TEXTURE_MATRIX
			return result;
		});
		ClientThreadBridge.invokeLater(work);
		return work.get(15, TimeUnit.SECONDS);
	}

	private static void hdLog(String message) {
		System.out.println(message);
		System.err.println(message);
	}

	private static BufferedImage captureCanvas(String name) throws Exception {
		Canvas canvas = Class164.aCanvas5;
		if (canvas == null) {
			throw new AssertionError("117 HD capture canvas is missing");
		}
		int width = canvas.getWidth();
		int height = canvas.getHeight();
		if (width <= 0 || height <= 0) {
			throw new AssertionError("117 HD capture canvas is empty");
		}
		// ClientThreadBridge drains newly queued requests in the same frame.
		// Wait for a fresh scene and swap before reading the front buffer.
		if (GameState.current() == 30) {
			awaitGameFrame();
		} else {
			int frame = onClientValue(() -> Class79_Sub1.anInt6264);
			onClient(() -> Class79_Sub1.anInt6264 != frame);
		}
		BufferedImage image = onClientValue(() -> readFrontBuffer(width, height));
		File directory = new File("build/hd-verify");
		directory.mkdirs();
		File file = new File(directory, name + ".png");
		ImageIO.write(image, "png", file);
		hdLog("117 HD capture: " + file.getPath() + " (" + width + "x" + height + ")");
		return image;
	}

	private static BufferedImage readFrontBuffer(int width, int height) {
		int previous = GL11.glGetInteger(0x0C02); // GL_READ_BUFFER
		int alignment = GL11.glGetInteger(GL11.GL_PACK_ALIGNMENT);
		ByteBuffer pixels = ByteBuffer.allocateDirect(width * height * 4);
		try {
			GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
			GL11.glReadBuffer(GL11.GL_FRONT);
			GL11.glReadPixels(0, 0, width, height, GL11.GL_RGBA, GL11.GL_UNSIGNED_BYTE, pixels);
		} finally {
			GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, alignment);
			GL11.glReadBuffer(previous);
		}
		BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
		byte[] row = new byte[width * 4];
		for (int y = 0; y < height; y++) {
			pixels.position((height - 1 - y) * width * 4);
			pixels.get(row);
			for (int x = 0; x < width; x++) {
				int r = row[x * 4] & 0xFF;
				int g = row[x * 4 + 1] & 0xFF;
				int b = row[x * 4 + 2] & 0xFF;
				image.setRGB(x, y, (r << 16) | (g << 8) | b);
			}
		}
		return image;
	}

	private static int diffPixels(BufferedImage first, BufferedImage second) {
		if (first == null || second == null || first.getWidth() != second.getWidth()
				|| first.getHeight() != second.getHeight()) {
			throw new AssertionError("117 HD capture was unavailable or changed size");
		}
		int changed = 0;
		for (int y = 0; y < first.getHeight(); y++) {
			for (int x = 0; x < first.getWidth(); x++) {
				if (first.getRGB(x, y) != second.getRGB(x, y)) {
					changed++;
				}
			}
		}
		return changed;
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

	private static void awaitGameFrame() throws Exception {
		com.jagex.game.runetek5.client.runelite.FrameTiming.start(0, 1);
		for (int i = 0; i < 1000; i++) {
			if (com.jagex.game.runetek5.client.runelite.FrameTiming.isDone()) return;
			Thread.sleep(2);
		}
		throw new AssertionError("No gameplay frame");
	}

	private static void canvasMouse(int id, int x, int y) throws Exception {
		EventQueue.invokeAndWait(() -> {
			Canvas canvas = Class164.aCanvas5;
			canvas.dispatchEvent(new java.awt.event.MouseEvent(canvas, id, System.currentTimeMillis(),
					0, x, y, 1, false, id == java.awt.event.MouseEvent.MOUSE_MOVED ? 0 : 1));
		});
	}

	private static void clickCanvas(int x, int y) throws Exception {
		canvasMouse(java.awt.event.MouseEvent.MOUSE_MOVED, x, y);
		Thread.sleep(200);
		canvasMouse(java.awt.event.MouseEvent.MOUSE_PRESSED, x, y);
		Thread.sleep(80);
		canvasMouse(java.awt.event.MouseEvent.MOUSE_RELEASED, x, y);
	}

	private static final class OverlayProbe extends Overlay {
		private final boolean front;

		OverlayProbe(boolean front) {
			this.front = front;
			setPosition(OverlayPosition.DYNAMIC);
			setLayer(front ? OverlayLayer.ALWAYS_ON_TOP : OverlayLayer.ABOVE_SCENE);
		}

		@Override
		public String getName() {
			return "HD verification " + (front ? "front" : "back");
		}

		@Override
		public Dimension render(Graphics2D graphics) {
			graphics.setColor(front ? java.awt.Color.CYAN : java.awt.Color.MAGENTA);
			graphics.fillRect(180, 140, front ? 12 : 48, 16);
			if (front) graphics.fillRect(216, 140, 12, 16);
			return null;
		}
	}

	private static void checkLiveOverlays(String label) throws Exception {
		OverlayManager manager = RuneLiteBootstrap.getInjector().getInstance(OverlayManager.class);
		OverlayProbe back = new OverlayProbe(false);
		OverlayProbe front = new OverlayProbe(true);
		try {
			onClient(() -> {
				manager.add(back);
				manager.add(front);
				return true;
			});
			awaitGameFrame();
			BufferedImage frame = captureCanvas("game-overlays-" + label);
			for (int x = 180; x < 228; x++) {
				int expected = x < 192 || x >= 216 ? 0x00ffff : 0xff00ff;
				for (int y = 140; y < 156; y++) {
					if ((frame.getRGB(x, y) & 0xffffff) != expected) {
						throw new AssertionError("Overlay leak " + label + " at " + x + "," + y);
					}
				}
			}
			hdLog("Gameplay overlay pixels passed " + label);
		} finally {
			onClient(() -> {
				manager.remove(front);
				manager.remove(back);
				return true;
			});
		}
	}

	private static void switchGpu(boolean enabled) throws Exception {
		PluginManager manager = RuneLiteBootstrap.getInjector().getInstance(PluginManager.class);
		Plugin plugin = manager.getPlugins().stream().filter(GpuPlugin.class::isInstance)
				.findFirst().orElseThrow(() -> new AssertionError("GPU plugin missing"));
		setPluginEnabled(manager, plugin, enabled);
		for (int i = 0; i < 300; i++) {
			Thread.sleep(100);
			if (onClientValue(() -> GameState.current() == 30 && GpuController.active() == enabled)) {
				hdLog(onClientValue(GpuController::summary));
				return;
			}
		}
		throw new AssertionError("GPU switch failed " + enabled);
	}

	private static long summaryValue(String summary, String key) {
		int start = summary.indexOf(key + "=");
		if (start < 0) return -1L;
		start += key.length() + 1;
		int end = start;
		while (end < summary.length() && Character.isDigit(summary.charAt(end))) end++;
		return end == start ? -1L : Long.parseLong(summary.substring(start, end));
	}

	private static String gpuBefore;

	// The Lumbridge courtyard has more than 128 model casters. Exercise the
	// Performance cap while moving none of the scene, then confirm High keeps
	// the full crowd without a budget drop.
	private static void checkGameplayCrowdBudgets(GameClient client) throws Exception {
		String base = onClientValue(HdController::drawSummary);
		hdLog("Gameplay crowd BALANCED " + base);
		int baseCasters = (int) summaryValue(base, "shadowCasters");
		long baseDrops = summaryValue(base, "budgetDrops");
		long basePasses = summaryValue(base, "shadowPasses");
		if (baseCasters <= HdSettings.Quality.PERFORMANCE.casterBudget) {
			throw new AssertionError("Gameplay crowd is too small for the Performance budget: " + base);
		}
		if (baseDrops != 0 || summaryValue(base, "stale") != 0) {
			throw new AssertionError("Balanced gameplay shadows dropped or went stale: " + base);
		}
		client.requestHdSettings(new HdSettings(true, true, true, true, true, 100, 100,
				true, true, true, true, HdSettings.Quality.PERFORMANCE));
		for (int frame = 0; frame < 6; frame++) awaitGameFrame();
		String performance = onClientValue(HdController::drawSummary);
		int performanceCasters = (int) summaryValue(performance, "shadowCasters");
		long performanceDrops = summaryValue(performance, "budgetDrops");
		long performancePasses = summaryValue(performance, "shadowPasses");
		hdLog("Gameplay crowd PERFORMANCE " + performance);
		if (performancePasses <= basePasses
				|| summaryValue(performance, "shadowBudget") != HdSettings.Quality.PERFORMANCE.casterBudget
				|| performanceCasters <= 0
				|| performanceCasters > HdSettings.Quality.PERFORMANCE.casterBudget
				|| performanceDrops <= baseDrops
				|| summaryValue(performance, "stale") != 0) {
			throw new AssertionError("Performance shadow budget did not cap the crowd: " + performance);
		}
		client.requestHdSettings(new HdSettings(true, true, true, true, true, 100, 100,
				true, true, true, true, HdSettings.Quality.HIGH));
		// The request applies at the next frame boundary. Let that frame finish
		// its shadow pass first, then check that High keeps the crowd with no
		// further budget drops.
		awaitGameFrame();
		String highStart = onClientValue(HdController::drawSummary);
		long highStartDrops = summaryValue(highStart, "budgetDrops");
		long highStartPasses = summaryValue(highStart, "shadowPasses");
		for (int frame = 0; frame < 5; frame++) awaitGameFrame();
		String high = onClientValue(HdController::drawSummary);
		int highCasters = (int) summaryValue(high, "shadowCasters");
		hdLog("Gameplay crowd HIGH " + high);
		if (summaryValue(high, "shadowBudget") != HdSettings.Quality.HIGH.casterBudget
				|| summaryValue(high, "shadowPasses") <= highStartPasses
				|| highCasters <= HdSettings.Quality.PERFORMANCE.casterBudget
				|| highCasters > HdSettings.Quality.HIGH.casterBudget
				|| highStartDrops < performanceDrops
				|| summaryValue(high, "budgetDrops") != highStartDrops
				|| summaryValue(high, "shadowSkipped") != summaryValue(highStart, "shadowSkipped")
				|| summaryValue(high, "stale") != 0) {
			throw new AssertionError("High shadow budget did not keep the crowd: " + high);
		}
		client.requestHdSettings(new HdSettings(true, true, true, true, true, 100, 100,
				true, true, true, true, HdSettings.Quality.BALANCED));
		for (int frame = 0; frame < 6; frame++) awaitGameFrame();
	}

	private static BufferedImage walkToTile(GameClient client, int targetX, int targetY, String label) throws Exception {
		onClient(() -> {
			int x = targetX - client.getBaseX(), y = targetY - client.getBaseY();
			if (x < 0 || x >= 104 || y < 0 || y >= 104) throw new AssertionError("Destination outside scene");
			com.jagex.game.runetek5.client.menu.MenuActionDispatcher.execute(200, 200,
					new com.jagex.game.runetek5.sound.jagtheora.OggOtherStream("Walk here", "", -1, 44,
							-1, 0L, x, y, false, true));
			return true;
		});
		for (int i = 0; i < 170; i++) {
			Thread.sleep(200);
			if (GameState.current() != 30) continue;
			// The local getters expose anInt6892 / anInt6893 in Z / X order.
			int[] pos = onClientValue(() -> new int[]{client.getBaseX() + (client.getLocalPlayerLocalY() >> 7),
					client.getBaseY() + (client.getLocalPlayerLocalX() >> 7), client.getBaseX()});
			if (i % 15 == 0) hdLog("HD route " + label + " position=" + pos[0] + "," + pos[1] + " base=" + pos[2]);
			if (pos[0] == targetX && pos[1] == targetY) {
				onClient(() -> {
					com.jagex.game.runetek5.deob.Static368.aFloat192 = 0;
					return true;
				});
				Thread.sleep(1100);
				awaitGameFrame();
				BufferedImage capture = captureCanvas("hd-bridge-" + label);
				String summary = onClientValue(HdController::drawSummary);
				hdLog("HD route arrived " + label + " base=" + pos[2] + " " + summary);
				if (!client.isHdActive() || summaryValue(summary, "stale") != 0
						|| summaryValue(summary, "waterCaptures") <= 0) throw new AssertionError(summary);
				return capture;
			}
		}
		throw new AssertionError("Could not reach " + label);
	}

	private static String bridgeInventory(GameClient client) {
		Class164[][][] planes = com.jagex.game.runetek5.scene.render.Class70.aClass164ArrayArrayArray5;
		int links = 0, stacked = 0, maxDepth = 0;
		StringBuilder examples = new StringBuilder();
		for (int x = 0; x < planes[0].length; x++) {
			for (int z = 0; z < planes[0][x].length; z++) {
				Class164 tile = planes[0][x][z];
				if (tile == null || tile.aClass164_1 == null) continue;
				links++;
				int depth = 0;
				for (Class164 t = tile; t != null; t = t.aClass164_1) depth++;
				maxDepth = Math.max(maxDepth, depth);
				if (planes.length > 1 && planes[1][x][z] != null) {
					if (stacked++ < 8) examples.append(" ").append(x + client.getBaseX()).append(",").append(z + client.getBaseY());
				}
			}
		}
		return "Bridge inventory linked=" + links + " maxDepth=" + maxDepth + " upper=" + stacked + examples;
	}

	private static int warmer(BufferedImage lit, BufferedImage reference, int left, int top, int right, int bottom) {
		int changed = 0;
		for (int x = left; x < right; x++) for (int y = top; y < bottom; y++) {
			int a = lit.getRGB(x, y), b = reference.getRGB(x, y);
			int red = (a >> 16 & 255) - (b >> 16 & 255);
			int blue = (a & 255) - (b & 255);
			if (red > 4 && red > blue + 3) changed++;
		}
		return changed;
	}

	private static void checkCombat(GameClient client) throws Exception {
		captureCanvas("hd-combat-start");
		int target = onClientValue(() -> {
			int best = -1, nearest = 16 * 128;
			int x = client.getLocalPlayerLocalY(), z = client.getLocalPlayerLocalX();
			hdLog("Combat position " + (client.getBaseX() + (x >> 7)) + "," + (client.getBaseY() + (z >> 7)));
			for (GameClient.NpcInfo npc : client.getNpcs()) {
				if (npc.getCombatLevel() < 1 || npc.getCombatLevel() > 3 || npc.getPlane() != 0) continue;
				if (!"Rat".equals(npc.getName()) && !"Man".equals(npc.getName()) && !"Chicken".equals(npc.getName())) continue;
				int distance = Math.max(Math.abs(npc.getLocalX() - x), Math.abs(npc.getLocalY() - z));
				if (distance < nearest) {
					nearest = distance;
					best = npc.getIndex();
				}
			}
			return best;
		});
		if (target < 0) throw new AssertionError("No low-level combat target nearby");
		boolean nearby = false;
		for (int i = 0; i < 70; i++) {
			final boolean walk = i % 12 == 0;
			nearby = onClientValue(() -> {
				GameClient.NpcInfo npc = client.getNpc(target);
				if (npc == null) throw new AssertionError("Target left the scene");
				int x = npc.getLocalX() >> 7, z = npc.getLocalY() >> 7;
				int dx = (client.getLocalPlayerLocalY() >> 7) - x;
				int dz = (client.getLocalPlayerLocalX() >> 7) - z;
				int range = Math.max(Math.abs(dx), Math.abs(dz));
				if (walk || range <= 1) hdLog("Combat NPC " + npc.getName() + " range=" + range);
				if (range <= 1) return true;
				if (walk) {
					com.jagex.game.runetek5.client.menu.MenuActionDispatcher.execute(200, 200,
							new com.jagex.game.runetek5.sound.jagtheora.OggOtherStream("Walk here", "", -1, 44,
									-1, 0L, x, z, false, true));
				}
				return false;
			});
			if (nearby) break;
			Thread.sleep(220);
		}
		if (!nearby) throw new AssertionError("Could not approach the NPC");
		onClient(() -> {
			com.jagex.game.runetek5.client.menu.MenuActionDispatcher.execute(200, 200,
					new com.jagex.game.runetek5.sound.jagtheora.OggOtherStream("Cast", "Fire Blast", -1, 9,
							-1, 0L, -1, (192 << 16) | 63, false, true));
			if (com.jagex.game.runetek5.scene.Class243.anInt6726 != ((192 << 16) | 63))
				throw new AssertionError("Fire Blast widget unavailable");
			com.jagex.game.runetek5.client.menu.MenuActionDispatcher.execute(200, 200,
					new com.jagex.game.runetek5.sound.jagtheora.OggOtherStream("Cast", "Fire Blast", -1, 22,
							-1, target, 0, 0, false, true));
			return true;
		});
		String previous = "";
		boolean impact = false, damage = false, cast = false;
		for (int i = 0; i < 120; i++) {
			Thread.sleep(80);
			int[] state = onClientValue(() -> {
				com.jagex.game.runetek5.entity.NPCEntity npc = com.jagex.game.runetek5.client.scene.SceneEntities.npc(target);
				com.jagex.game.runetek5.entity.PlayerEntity me = com.jagex.game.runetek5.client.scene.SceneEntities.localPlayer();
				int hit = -1;
				if (npc != null) for (int j = 0; j < 4; j++) {
					if (npc.anIntArray424[j] > Shadow.anInt5323) hit = Math.max(hit, npc.anIntArray422[j]);
				}
				return new int[]{me.anInt6029, me.anInt6045, npc == null ? -1 : npc.anInt6029,
						npc == null ? -1 : npc.anInt6045, hit};
			});
			String sample = java.util.Arrays.toString(state);
			if (!sample.equals(previous)) {
				hdLog("Combat graphics (caster, target, hit) " + sample);
				previous = sample;
			}
			if (!cast && (state[0] == 129 || state[1] == 129)) {
				cast = true;
				captureCanvas("hd-combat-cast");
			}
			impact |= state[2] == 131 || state[3] == 131;
			damage |= state[4] >= 0;
			if (impact && damage) {
				captureCanvas("hd-combat-impact");
				break;
			}
		}
		captureCanvas("hd-combat-end");
		String stats = onClientValue(HdController::drawSummary);
		hdLog("Combat summary " + stats);
		if (!cast || !impact || !damage || summaryValue(stats, "effectLights") <= 0 || summaryValue(stats, "lightUploads") <= 0)
			throw new AssertionError("Fire Blast cast=" + cast + " impact=" + impact + " hitsplat=" + damage);
		hdLog("HD combat passed");
	}

	private static void checkEmitters(GameClient client) throws Exception {
		// Client-local visual only. No spell packet, combat or item use.
		onClient(() -> {
			int x = client.getLocalPlayerLocalY(), z = client.getLocalPlayerLocalX() + 128;
			int y = client.getTileHeight(x, z, 0) - 90;
			int tick = Shadow.anInt5323;
			com.jagex.game.runetek5.entity.ProjectileAnimation shot =
					new com.jagex.game.runetek5.entity.ProjectileAnimation(100, 0, x - 256, z,
							90, tick, tick + 80, -1, 0, 0, 90, false);
			shot.method2197(tick, x + 256, y, z);
			com.jagex.game.runetek5.deob.Class21.aClass183_2.method4137(
					new com.jagex.game.runetek5.cache.node.lru.ProjectileAnimationNode(shot));
			return true;
		});
		Thread.sleep(350);
		BufferedImage left = captureCanvas("hd-fire-strike-left");
		String active = onClientValue(HdController::drawSummary);
		hdLog("Emitter check " + active);
		if (summaryValue(active, "effectLights") == 0) throw new AssertionError("No projectile light");
		for (String counter : new String[]{"lightZones", "lightUploads", "blockedLights"}) {
			if (summaryValue(active, counter) == 0) throw new AssertionError("No " + counter);
		}
		Thread.sleep(760);
		BufferedImage right = captureCanvas("hd-fire-strike-right");
		int west = warmer(left, right, 305, 237, 395, 286);
		int east = warmer(right, left, 460, 237, 550, 286);
		hdLog("Fire Strike warm pixels left=" + west + " right=" + east);
		if (Math.min(west, east) < 100) throw new AssertionError("Light did not follow the projectile");
		Thread.sleep(1000);
		long ended = summaryValue(onClientValue(HdController::drawSummary), "effectLights");
		Thread.sleep(240);
		if (summaryValue(onClientValue(HdController::drawSummary), "effectLights") != ended)
			throw new AssertionError("Expired projectile light");
	}

	private static void checkBridge(GameClient client) throws Exception {
		checkEmitters(client);
		hdLog(onClientValue(() -> bridgeInventory(client)));
		walkToTile(client, 3240, 3226, "west");
		BufferedImage before = walkToTile(client, 3247, 3226, "before");
		hdLog("Mirror start " + onClientValue(HdController::drawSummary));
		measureFrameTimes("bridge-fixed", 30, 180);
		hdLog("Mirror end " + onClientValue(HdController::drawSummary));
		int base = onClientValue(client::getBaseX);
		walkToTile(client, 3262, 3226, "east");
		if (base == onClientValue(client::getBaseX)) throw new AssertionError("No region transition");
		BufferedImage after = walkToTile(client, 3247, 3226, "after");
		hdLog(onClientValue(() -> bridgeInventory(client)));
		if (before.getWidth() != 856 || before.getHeight() != 529
				|| after.getWidth() != 856 || after.getHeight() != 529) throw new AssertionError("Bridge camera size");
		// Fixed-camera strips of both banks and the parapet. Exclude water,
		// player, minimap and chat. Allow passing NPCs to cover a small area.
		for (int[] patch : new int[][]{{55, 182, 65, 45}, {615, 380, 160, 65}, {110, 285, 160, 26}}) {
			int changed = 0;
			for (int y = patch[1]; y < patch[1] + patch[3]; y++) {
				for (int x = patch[0]; x < patch[0] + patch[2]; x++) {
					int a = before.getRGB(x, y), b = after.getRGB(x, y);
					for (int shift = 0; shift <= 16; shift += 8) {
						if (Math.abs((a >> shift & 255) - (b >> shift & 255)) > 2) {
							changed++;
							break;
						}
					}
				}
			}
			int area = patch[2] * patch[3];
			hdLog("HD bridge patch at " + patch[0] + "," + patch[1] + " changed=" + changed + "/" + area);
			if (changed > area / 5) throw new AssertionError("Terrain changed after rebase");
		}
		String summary = onClientValue(HdController::drawSummary);
		for (String counter : new String[]{"earlyShadows", "linkedTiles", "underwaterTransitions", "hiddenMirrors", "mirrorCulled", "animatedMirrors", "objectLights", "fadingLights", "crowdedLights"}) {
			if (summaryValue(summary, counter) <= 0) throw new AssertionError("Missing " + counter + " " + summary);
		}
		// The 592 loader links the lower tile once, then shifts the higher
		// planes down. Walk the northern covered crossing and inspect all three.
		walkToTile(client, 3248, 3255, "north-east");
		walkToTile(client, 3235, 3261, "stacked");
		hdLog(onClientValue(() -> {
			Class164[][][] planes = com.jagex.game.runetek5.scene.render.Class70.aClass164ArrayArrayArray5;
			int x = 3235 - client.getBaseX(), z = 3261 - client.getBaseY();
			Class164 deck = planes[0][x][z], upper = planes[1][x][z];
			if (deck == null || deck.aClass164_1 == null || upper == null)
				throw new AssertionError("No stacked bridge at 3235,3261");
			int lowerPlane = deck.aClass164_1.aByte53, deckPlane = deck.aByte53, upperPlane = upper.aByte53;
			if (lowerPlane >= deckPlane || deckPlane >= upperPlane) throw new AssertionError("Bridge source planes");
			return "Live stack 3235,3261 planes=" + lowerPlane + "/" + deckPlane + "/" + upperPlane;
		}));
		BufferedImage furnace = walkToTile(client, 3229, 3261, "north-west");
		client.requestHdSettings(new HdSettings(true, true, true, true, true, 100, 100,
				true, true, true, true, HdSettings.Quality.BALANCED, HdSettings.PointLights.OFF, 100));
		waitForHd(client, true, "active (terrain,models,water,shadows,post)");
		for (int frame = 0; frame < 5; frame++) awaitGameFrame();
		BufferedImage off = captureCanvas("hd-furnace-off");
		// Exposed floor between the furnace and barrels. Exclude the moving
		// smith, the animated grate and the chat panel.
		int warm = warmer(furnace, off, 380, 413, 397, 443);
		hdLog("Furnace warm pixels=" + warm);
		if (warm < 100) throw new AssertionError("No furnace lighting");
		hdLog("HD bridge route passed");
	}

	private static void gpuWheel(int notches) throws Exception {
		java.awt.EventQueue.invokeAndWait(() -> {
			Canvas canvas = Class164.aCanvas5;
			for (java.awt.event.KeyListener listener : canvas.getKeyListeners()) {
				if (listener instanceof com.jagex.game.runetek5.client.input.keyboard.CanvasKeyRecorder) {
					listener.keyPressed(new java.awt.event.KeyEvent(canvas, java.awt.event.KeyEvent.KEY_PRESSED,
							System.currentTimeMillis(), java.awt.event.InputEvent.ALT_DOWN_MASK,
							java.awt.event.KeyEvent.VK_ALT, java.awt.event.KeyEvent.CHAR_UNDEFINED));
				}
			}
		});
		try {
			onClient(() -> com.jagex.game.runetek5.client.input.keyboard.KeyState.isHeld(86));
			java.awt.EventQueue.invokeAndWait(() -> Class164.aCanvas5.dispatchEvent(new java.awt.event.MouseWheelEvent(
					Class164.aCanvas5, java.awt.event.MouseEvent.MOUSE_WHEEL, System.currentTimeMillis(),
					java.awt.event.InputEvent.ALT_DOWN_MASK, 200, 160, 0, false,
					java.awt.event.MouseWheelEvent.WHEEL_UNIT_SCROLL, 1, notches)));
			Thread.sleep(550);
		} finally {
			java.awt.EventQueue.invokeAndWait(() -> {
				Canvas canvas = Class164.aCanvas5;
				for (java.awt.event.KeyListener listener : canvas.getKeyListeners()) {
					if (listener instanceof com.jagex.game.runetek5.client.input.keyboard.CanvasKeyRecorder) {
						listener.keyReleased(new java.awt.event.KeyEvent(canvas, java.awt.event.KeyEvent.KEY_RELEASED,
								System.currentTimeMillis(), 0, java.awt.event.KeyEvent.VK_ALT, java.awt.event.KeyEvent.CHAR_UNDEFINED));
					}
				}
			});
		}
	}

	private static void checkGpuWheel() throws Exception {
		net.runelite.client.config.ConfigManager config = RuneLiteBootstrap.getInjector()
				.getInstance(net.runelite.client.config.ConfigManager.class);
		String old = config.getConfiguration("gpu", "drawDistance");
		int vanilla = onClientValue(com.jagex.game.runetek5.client.camera.FogDistance::getTargetFog);
		try {
			config.setConfiguration("gpu", "drawDistance", 30);
			onClient(() -> summaryValue(GpuController.summary(), "radius") == 30);
			gpuWheel(-2);
			int near = Integer.parseInt(config.getConfiguration("gpu", "drawDistance"));
			if (near >= 30) throw new AssertionError("GPU wheel did not shorten distance " + near);
			onClient(() -> summaryValue(GpuController.summary(), "radius") == near && GpuController.far(5000) == near * 128);
			gpuWheel(2);
			onClient(() -> summaryValue(GpuController.summary(), "radius") == 30);
			if (onClientValue(com.jagex.game.runetek5.client.camera.FogDistance::getTargetFog) != vanilla)
				throw new AssertionError("GPU wheel changed vanilla fog");
			hdLog("GPU Alt-scroll passed 30 -> " + near + " -> 30 vanilla=" + vanilla);
		} finally {
			if (old == null) config.unsetConfiguration("gpu", "drawDistance");
			else config.setConfiguration("gpu", "drawDistance", old);
		}
	}

	private static void checkServerInstance(GameClient client) throws Exception {
		for (int i = 0; i < 300; i++) {
			Thread.sleep(150);
			if (GameState.current() != 30 || client.getBaseX() < 6300) continue;
			if (!onClientValue(() -> MapRegion.anInt7307 != 0)) continue;
			hdLog("Server instance base=" + client.getBaseX() + "," + client.getBaseY());
			walkToTile(client, 6447, 6426, "instance-west");
			walkToTile(client, 6454, 6426, "instance-east");
			onClient(com.jagex.game.runetek5.client.render.hd.HdLiveLightCheck::check);
			measureFrameTimes("instance", 30, 180);
			String summary = onClientValue(HdController::drawSummary);
			hdLog("Instance lighting " + summary);
			if (summaryValue(summary, "instanceZones") <= 0 || summaryValue(summary, "lightUploads") <= 0
					|| summaryValue(summary, "blockedLights") <= 0 || summaryValue(summary, "modelShaded") <= 0
					|| summaryValue(summary, "measuredWalls") <= 0 || summaryValue(summary, "blendedModels") <= 0)
				throw new AssertionError("Server instance missing light draws");
			hdLog("HD server instance passed");
			return;
		}
		throw new AssertionError("No dynamic rebuild on the disposable world");
	}

	private static void checkGameplay(boolean gpu, boolean bridge, boolean combat, boolean instance) throws Exception {
		if (!"127.0.0.1".equals(System.getProperty("open592.server.host"))) {
			throw new AssertionError("Disposable login requires loopback");
		}
		GameClient client = RuneLiteBootstrap.getInjector().getInstance(GameClient.class);
		String name = combat ? System.getenv("HD_TEST_PLAYER") : "hd" + java.util.UUID.randomUUID().toString().substring(0, 8);
		String password = combat ? System.getenv("HD_TEST_LOGIN") : java.util.UUID.randomUUID().toString().substring(0, 16);
		if (name == null || password == null) throw new AssertionError("Local combat check requires HD_TEST_PLAYER and HD_TEST_LOGIN");
		onClient(() -> {
			if (instance) {
				// The legacy login endpoint defaults to 43594 even with a custom
				// launcher port. Keep retries on the isolated test world.
				int port = com.jagex.game.runetek5.client.config.LaunchConfig.gamePort();
				if (port != 43621) throw new AssertionError("Unexpected instance server");
				Class189.anInt5435 = Class189.anInt5436 = port;
				com.jagex.game.runetek5.Skybox.anInt6723 = port;
				com.jagex.game.runetek5.deob.Static133.anInt2755 = port;
				com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub8.anInt1949 = port;
				com.jagex.game.runetek5.toolkit.opengl.effect.ReflectiveRipplingWaterEffect.anInt154 = port;
			}
			com.jagex.game.runetek5.deob.Class145_Sub1.method5618(name, 0, password);
			return true;
		});
		for (int i = 0; i < 300 && GameState.current() != 30; i++) {
			Thread.sleep(100);
			if (i % 50 == 0) hdLog("Gameplay state=" + GameState.current() + " response="
					+ com.jagex.game.runetek5.cache.node.StringNode.anInt5302);
		}
		if (GameState.current() != 30) throw new AssertionError("Gameplay login failed");
		Thread.sleep(2000);
		// New local characters start at the centred Character Setup panel.
		int x = Class164.aCanvas5.getWidth() / 2;
		int y = Class164.aCanvas5.getHeight() / 2 + 157;
		if (!combat) clickCanvas(x, y);
		Thread.sleep(3000);
		captureCanvas("game-stock");
		measureFrameTimes("game-off", 30, 120);
		if (gpu) {
			switchGpu(true);
			checkGpuWheel();
			measureFrameTimes("gpu-only", 30, 120);
			captureCanvas("game-gpu");
			checkLiveOverlays("gpu");
			String stats = onClientValue(GpuController::summary);
			hdLog(stats);
			gpuBefore = stats;
			if (stats.contains("reused=0 ") || stats.contains("uploaded=0 ") || stats.contains("vboUploads=0 ")) {
				throw new AssertionError("No GPU terrain reuse");
			}
			for (boolean nativePath : new boolean[] {true, false}) {
				onClient(() -> {
					GpuTerrain.startMeasurement(nativePath);
					return true;
				});
				try {
					measureFrameTimes(nativePath ? "native-indices" : "gpu-indices", 10, 120);
				} finally {
					hdLog("Terrain native=" + nativePath + " " + onClientValue(GpuTerrain::endMeasurement));
				}
			}
			net.runelite.client.config.ConfigManager config = RuneLiteBootstrap.getInjector()
					.getInstance(net.runelite.client.config.ConfigManager.class);
			config.setConfiguration("gpu", "anisotropicFilteringLevel", 4);
			config.setConfiguration("gpu", "colorBlindMode", "DEUTERANOPE");
			onClient(() -> GpuController.colorMode() == 2);
			awaitGameFrame();
			hdLog(onClientValue(GpuController::summary));
			captureCanvas("game-gpu-color");
			checkLiveOverlays("gpu-color");
			config.unsetConfiguration("gpu", "colorBlindMode");
			config.unsetConfiguration("gpu", "anisotropicFilteringLevel");
			onClient(() -> GpuController.colorMode() == 0);
		}
		onClient(() -> {
			client.requestHdSettings(new HdSettings(true, true, true, true, true, 100, 100,
					true, true, true, true, HdSettings.Quality.BALANCED));
			return true;
		});
		waitForHd(client, true, "active (terrain,models,water,shadows,lights,post)");
		if (instance) {
			checkServerInstance(client);
			return;
		}
		if (combat) {
			checkCombat(client);
			return;
		}
		if (bridge) {
			checkBridge(client);
			return;
		}
		measureFrameTimes("game-on", 30, 120);
		checkLiveOverlays("hd");
		checkGameplayCrowdBudgets(client);
		int startY = onClientValue(client::getLocalPlayerLocalY);
		clickCanvas(x - 40, y - 92);
		Thread.sleep(2200);
		int endY = onClientValue(client::getLocalPlayerLocalY);
		hdLog("Gameplay walk Y=" + startY + " to " + endY);
		if (startY == endY) throw new AssertionError("Player did not move");
		for (int i = 0; i <= 128; i++) {
			final int yaw = i * 128 & 16383;
			onClient(() -> {
				if (GameState.current() != 30) throw new AssertionError("Left gameplay");
				com.jagex.game.runetek5.deob.Static368.aFloat192 = yaw;
				return true;
			});
			awaitGameFrame();
			if (i % 16 == 0) {
				captureCanvas("game-" + i);
				onClientValue(() -> {
					int delta = (client.getCameraYaw() - yaw + 8192 & 16383) - 8192;
					String summary = HdController.drawSummary();
					if (Math.abs(delta) > 256 || !client.isHdActive() || summary.contains("shadowCasters=0 ")
							|| summary.contains("groundDraws=0 ") || summary.contains("solids=0 ")
							|| summaryValue(summary, "roleLayers") <= 0
							|| summaryValue(summary, "overlayLayers") <= 0
							|| !summary.contains("stale=0 ") || !summary.contains("stalePositions=0 ")) {
						throw new AssertionError("Incomplete gameplay render at " + yaw + " " + summary);
					}
					return true;
				});
				hdLog(onClientValue(() -> "Gameplay base=" + client.getBaseX() + "," + client.getBaseY()
						+ " pitch=" + client.getCameraPitch() + " yaw=" + client.getCameraYaw()
						+ " " + HdController.drawSummary()));
			}
		}
		String sweep = onClientValue(HdController::drawSummary);
		if (summaryValue(sweep, "offscreenDraws") <= 0 || summaryValue(sweep, "waterCaptures") <= 0) {
			throw new AssertionError("No offscreen shadow or depth water during rotation " + sweep);
		}
		onClient(() -> {
			client.requestHdSettings(false, false, false, false, false, 100, 100);
			return true;
		});
		waitForHd(client, false, "off");
		captureCanvas("game-restored");
		checkLiveOverlays("restored");
		if (gpu) {
			String after = onClientValue(GpuController::summary);
			hdLog("GPU partial rebuilds before=" + gpuBefore + " after=" + after);
			long rebuiltBefore = summaryValue(gpuBefore, "zonesRebuilt");
			long rebuiltAfter = summaryValue(after, "zonesRebuilt");
			long reusedAfter = summaryValue(after, "zonesReused");
			long uploadsAfter = summaryValue(after, "zoneUploads");
			if (rebuiltBefore < 0 || rebuiltAfter <= rebuiltBefore || reusedAfter <= 0 || uploadsAfter <= 0
					|| summaryValue(after, "layerReuses") <= 0) {
				throw new AssertionError("GPU movement did not use partial zone rebuilds before="
						+ gpuBefore + " after=" + after);
			}
			switchGpu(false);
			checkLiveOverlays("gpu-off");
			hdLog("GPU gameplay passed");
		}
		hdLog("HD gameplay sweep passed");
	}

	public static void main(String[] args) throws Exception {
		boolean shell = args[0].equals("--runelite");
		boolean fixture = args.length > 1 && "--hd-fixture".equals(args[1]);
		boolean shadows = args.length > 1 && "--hd-shadows".equals(args[1]);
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
				// Keep accidental keyboard input out of automated login captures.
				EventQueue.invokeAndWait(() -> {
					java.awt.Window window = javax.swing.SwingUtilities.getWindowAncestor(Class164.aCanvas5);
					if (window instanceof java.awt.Frame) {
						((java.awt.Frame) window).setTitle("open592 automated graphics check");
						window.setFocusableWindowState(false);
					}
				});
				if (args.length > 1 && ("--hd-gameplay".equals(args[1]) || "--gpu-gameplay".equals(args[1]) || "--hd-bridge".equals(args[1]) || "--hd-combat".equals(args[1]) || "--hd-server-instance".equals(args[1]))) {
					checkGameplay("--gpu-gameplay".equals(args[1]), "--hd-bridge".equals(args[1]), "--hd-combat".equals(args[1]), "--hd-server-instance".equals(args[1]));
				} else if (args.length > 1 && "--hd-instance".equals(args[1])) {
					checkHdInstance();
				} else if (shadows) {
					checkHdShadows();
				} else {
					recordHdMaterials();
					checkHd(fixture);
				}
			}
			System.out.println("Phase 5 checks passed");
			status = 0;
		} catch (Throwable failure) {
			// Gradle buffers stdout until successful completion. Surface failures immediately.
			failure.printStackTrace(System.err);
			System.err.flush();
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
