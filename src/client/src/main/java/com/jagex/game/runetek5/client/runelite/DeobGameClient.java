package com.jagex.game.runetek5.client.runelite;

import com.jagex.game.runetek5.client.ui.InventoryGridLayout;
import com.jagex.game.runetek5.client.scene.SceneAccess;
import com.jagex.game.runetek5.client.scene.SceneEntities;
import com.jagex.game.runetek5.client.menu.MenuState;
import com.jagex.game.runetek5.client.input.keyboard.KeyState;
import com.jagex.game.runetek5.config.material.texture.operation.Class4_Sub6_Sub16;

import java.applet.Applet;
import java.awt.Canvas;
import java.awt.Dimension;
import java.awt.Rectangle;
import java.awt.event.KeyEvent;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntPredicate;

import com.GameClient;
import com.jagex.game.runetek5.cache.node.GpuPointLight;
import com.jagex.game.runetek5.Terrain;
import com.jagex.game.runetek5.client.animation.AnimationSmoothing;
import com.jagex.game.runetek5.client.animation.Tweening;
import com.jagex.game.runetek5.client.projection.CameraProjection;
import com.jagex.game.runetek5.config.item.ItemType;
import com.jagex.game.runetek5.config.material.MaterialType;
import com.jagex.game.runetek5.core.io.BufferedSocket;
import com.jagex.game.runetek5.scene.tile.Class164;
import com.jagex.game.runetek5.deob.Class186;
import com.jagex.game.runetek5.deob.Class4_Sub23;
import com.jagex.game.runetek5.scene.Class103;
import com.jagex.game.runetek5.deob.Static395;
import com.jagex.game.runetek5.entity.grounditem.ObjStackEntity;
import com.jagex.game.runetek5.deob.Static145;
import com.jagex.game.runetek5.QuickChatPhrase;
import com.jagex.game.runetek5.config.material.texture.operation.TextureOpIrregularBricks;
import com.jagex.game.runetek5.graphics.font.FontMetrics;
import com.jagex.game.runetek5.deob.Static281;
import com.jagex.game.runetek5.deob.Static380;
import com.jagex.game.runetek5.toolkit.opengl.buffer.AbstractArbBufferGL;
import com.jagex.game.runetek5.deob.client;
import com.jagex.game.runetek5.entity.PlayerEntity;
import com.jagex.game.runetek5.graphics.model.particle.EffectiveVertex;
import com.jagex.game.runetek5.preference.Preference;
import com.jagex.game.runetek5.sound.jagtheora.OggOtherStream;
import net.runelite.api.MenuEntry;
import net.runelite.api.Point;
import net.runelite.api.Skill;

/**
 * The 592 side of {@link GameClient}.
 *
 * <p>The RuneLite shell in {@code src/plugin-api} and {@code src/runelite} asks
 * the game for state through one abstract facade, so none of the ~400 ported
 * files import a deobfuscated class. That facade was written against the 634
 * deob; this adapter answers it from the 592 statics instead, and is the only
 * class in the port allowed to touch deob names.
 *
 * <p>Only what the ported shell can use today is wired: the canvas, the camera
 * frame and the projection built from it, the local player, the animation-smoothing
 * toggle, the client thread, the mini menu the mouse-over tooltips are built from,
 * the scene's ground heights, and the NPC and ground item reads the NPC Indicators
 * and Item Highlights overlays draw from. Other scene reads (tile settings, collision,
 * collision maps) are the next milestone's work; until then they keep the same neutral
 * answers the 634 adapter gives when the client is not logged in, so a plugin that
 * asks early sees "nothing" rather than a crash.
 */
public final class DeobGameClient extends GameClient {

	/** The skill arrays populated by the server's skill update packet. */
	@Override
	public List<GameClient.SkillSnapshot> getSkillSnapshots() {
		List<GameClient.SkillSnapshot> snapshots = new ArrayList<>();
		for (int index = 0; index < SkillMapping.size(); index++) {
			Skill skill = SkillMapping.fromDeobIndex(index);
			if (skill != null) {
				snapshots.add(new GameClient.SkillSnapshot(skill,
					Class103.anIntArray207[index], Static395.anIntArray502[index],
					Static395.anIntArray502[index]));
			}
		}
		return snapshots;
	}

	private client gameClient;

	private Applet loader;

	private boolean gameInitialized;

	/**
	 * Stands in for the game applet: the shell adds this to its game panel and
	 * calls {@link #init()} / {@link #start()}, so its lifecycle drives the
	 * game client's own.
	 */
	public DeobGameClient() {
	}

	/** Binds the game client whose lifecycle and state this facade serves. */
	public void attach(client gameClient) {
		this.gameClient = gameClient;
	}

	/**
	 * The launcher applet, which owns the game parameters and code base. The
	 * game reads both through its container, which is now this facade.
	 */
	public void setLoader(Applet loader) {
		this.loader = loader;
	}

	/** The game client this facade speaks for. */
	public client getGameClient() {
		return this.gameClient;
	}

	/**
	 * The shell's game panel calls this, exactly as it does for RuneLite's own
	 * client applet. Guarded so a second call cannot re-initialise a running
	 * game.
	 */
	@Override
	public void init() {
		if (this.gameClient == null || this.gameInitialized) {
			return;
		}
		this.gameInitialized = true;
		this.gameClient.init();
	}

	@Override
	public void start() {
		if (this.gameClient != null) {
			this.gameClient.start();
		}
	}

	@Override
	public void stop() {
		if (this.gameClient != null) {
			this.gameClient.stop();
		}
	}

	@Override
	public String getParameter(String name) {
		return this.loader == null ? super.getParameter(name) : this.loader.getParameter(name);
	}

	@Override
	public URL getCodeBase() {
		return this.loader == null ? super.getCodeBase() : this.loader.getCodeBase();
	}

	@Override
	public URL getDocumentBase() {
		return this.loader == null ? super.getDocumentBase() : this.loader.getDocumentBase();
	}

	@Override
	public Canvas getCanvas() {
		return Class164.aCanvas5;
	}

	@Override
	public int getCanvasWidth() {
		return GpuPointLight.anInt2881;
	}

	@Override
	public int getCanvasHeight() {
		return EffectiveVertex.anInt5346;
	}

	/**
	 * The canvas' real size, falling back to the logical view size while the
	 * canvas has no peer yet (the first frames before AWT realises it).
	 */
	@Override
	public Dimension getRealDimensions() {
		Canvas canvas = this.getCanvas();
		if (canvas != null && canvas.getWidth() > 0 && canvas.getHeight() > 0) {
			return canvas.getSize();
		}
		return new Dimension(this.getCanvasWidth(), this.getCanvasHeight());
	}

	/**
	 * Stock reallocates the game view on the next frame; the shell only needs
	 * the repaint half, because the loop owns the canvas size.
	 */
	@Override
	public void invalidateStretching(boolean resize) {
		Canvas canvas = this.getCanvas();
		if (canvas == null) {
			return;
		}
		if (resize) {
			canvas.setSize(this.getCanvasWidth(), this.getCanvasHeight());
			canvas.invalidate();
		}
		canvas.repaint();
	}

	@Override
	public void setAnimationSmoothingEnabled(boolean state) {
		if (!state) {
			AnimationSmoothing.setFilter(null);
		} else if (AnimationSmoothing.getFilter() == null) {
			AnimationSmoothing.setFilter(animationId -> true);
		}
	}

	@Override
	public boolean isAnimationSmoothingEnabled() {
		return AnimationSmoothing.getFilter() != null;
	}

	@Override
	public void setAnimationInterpolationFilter(IntPredicate filter) {
		AnimationSmoothing.setFilter(filter);
	}

	@Override
	public IntPredicate getAnimationInterpolationFilter() {
		return AnimationSmoothing.getFilter();
	}

	@Override
	public byte[][][] getTileSettings() {
		return new byte[0][][];
	}

	@Override
	public int[][][] getTileHeights() {
		return new int[0][][];
	}

	/**
	 * The camera the client draws the scene with: {@code Class4_Sub23.anInt3197}
	 * (x), {@code TextureOpIrregularBricks.anInt2024} (height) and
	 * {@code Static145.anInt2906} (z), all local units, written each frame by
	 * {@code Class4_Sub6_Sub16.setCameraPosition}.
	 */
	@Override
	public int getCameraX() {
		return Class4_Sub23.anInt3197;
	}

	@Override
	public int getCameraY() {
		return TextureOpIrregularBricks.anInt2024;
	}

	@Override
	public int getCameraZ() {
		return Static145.anInt2906;
	}

	/** {@code QuickChatPhrase.anInt7074}, the camera's pitch in 16384ths of a turn. */
	@Override
	public int getCameraPitch() {
		return QuickChatPhrase.anInt7074;
	}

	/** {@code FontMetrics.anInt2790}, the camera's yaw in 16384ths of a turn. */
	@Override
	public int getCameraYaw() {
		return FontMetrics.anInt2790;
	}

	/**
	 * Projects a local point with the camera and frustum the client is drawing
	 * that frame, so an overlay lands on the pixels the game's own geometry does.
	 * The camera matrix and projection numbers are the scene's own, the ones
	 * {@code Skybox} has just given the toolkit.
	 */
	@Override
	public Point projectLocalToCanvas(int localX, int localY, int height) {
		int[] projected = CameraProjection.project(localX, localY, height);
		return projected == null ? null : new Point(projected[0], projected[1]);
	}

	/**
	 * The scene is projected by the client itself, so a point it will not project
	 * is a point it does not draw: the shell must not reach for the 634 camera's
	 * fallback for it.
	 */
	@Override
	public boolean hasNativeProjection() {
		return true;
	}

	/**
	 * The scene's own ground height, including the client's bridge rule, so a
	 * projected tile sits on the ground the client drew rather than on the plane's
	 * floor: the neutral answer would put every marker at height zero.
	 */
	@Override
	public int getTileHeight(int localX, int localY, int plane) {
		return BufferedSocket.method135(localX, plane, localY);
	}

	@Override
	public int getPlane() {
		PlayerEntity player = SceneEntities.localPlayer();
		return player == null ? 0 : player.aByte82;
	}

	@Override
	public int getBaseX() {
		return SceneAccess.baseX();
	}

	@Override
	public int getBaseY() {
		return SceneAccess.baseY();
	}

	@Override
	public boolean isInInstancedRegion() {
		return false;
	}

	@Override
	public int[][][] getInstanceTemplateChunks() {
		return new int[0][][];
	}

	@Override
	public int[][] getCollisionMaps(int plane) {
		return new int[0][];
	}

	/** RuneLite X uses anInt6892 and Y uses anInt6893, opposite the 592 script axes. */
	@Override
	public int getLocalPlayerLocalX() {
		PlayerEntity player = SceneEntities.localPlayer();
		return player == null ? -1 : player.anInt6892;
	}

	@Override
	public int getLocalPlayerLocalY() {
		PlayerEntity player = SceneEntities.localPlayer();
		return player == null ? -1 : player.anInt6893;
	}

	/** The player's local position in whole scene tiles. */
	@Override
	public int getLocalPlayerSceneX() {
		PlayerEntity player = SceneEntities.localPlayer();
		return player == null ? -1 : player.anInt6892 >> 7;
	}

	@Override
	public int getLocalPlayerSceneY() {
		PlayerEntity player = SceneEntities.localPlayer();
		return player == null ? -1 : player.anInt6893 >> 7;
	}

	/** The player's own combat level, the number the client compares others against. */
	@Override
	public int getLocalPlayerCombatLevel() {
		PlayerEntity player = SceneEntities.localPlayer();
		return player == null ? 0 : player.anInt4345;
	}

	@Override
	public int getLocalPlayerSize() {
		PlayerEntity player = SceneEntities.localPlayer();
		return player == null ? 1 : player.getSize();
	}

	@Override
	public boolean hasLocalPlayer() {
		return SceneEntities.localPlayer() != null;
	}

	@Override
	public boolean isClientThread() {
		return ClientThreadBridge.isClientThread();
	}

	// --- Client state the shell's mouse-over tooltips read. Each answers from
	// the same field the 592 client itself reads when it draws its own mini-menu
	// text, so a plugin sees what the player sees.

	/**
	 * The client's mini menu, in RuneLite's order: entries toward the top of the
	 * menu have higher indices, so the entry under the cursor is the last one.
	 *
	 * <p>592 appends each new entry directly after the deque's sentinel and
	 * draws it at the top, so the sentinel's backward links already are the
	 * display order, oldest first. This is the live list, not a copy kept up to
	 * date by events: the client reorders and rebuilds it as the mouse moves,
	 * exactly as upstream {@code Client#getMenuEntries()} returns the client's
	 * own array.
	 */
	@Override
	public MenuEntry[] getMenuEntries() {
		List<MenuEntry> entries = new ArrayList<>();
		MenuState.forEachEntry(entry -> entries.add(toMenuEntry(entry)));
		return entries.toArray(new MenuEntry[0]);
	}

	@Override
	public void sortMenuEntries(Consumer<MenuEntry[]> sorter) {
		MenuState.sort(DeobGameClient::toMenuEntry, sorter);
	}

	/** One 592 menu entry as the shell's {@link MenuEntry}. */
	static MenuEntry toMenuEntry(OggOtherStream entry) {
		MenuEntry menuEntry = new MenuEntry();
		menuEntry.setOption(entry.aString55 == null ? "" : entry.aString55);
		menuEntry.setTarget(entry.aString56 == null ? "" : entry.aString56);
		menuEntry.setType(entry.anInt5699);
		menuEntry.setItemId(entry.anInt5695);
		menuEntry.setSceneKey(entry.aLong192);
		menuEntry.setIdentifier((int) entry.aLong192);
		menuEntry.setParam0(entry.anInt5696);
		menuEntry.setParam1(entry.anInt5697);
		return menuEntry;
	}

	/**
	 * Whether the player has shift-click on, which is the setting the client's
	 * own mini-menu text follows when shift is held.
	 */
	@Override
	public boolean isShiftClickEnabled() {
		return !MenuState.hasForcedDefault() && MenuState.isShiftClickEnabled();
	}

	/** Whether shift is held, from the client's key recorder. */
	@Override
	public boolean isShiftPressed() {
		return KeyState.isHeld(SHIFT_KEY);
	}

	/**
	 * Whether the right-click menu is up. 592 sets this flag while the menu is
	 * open and clears it when the menu closes; it is also what the client's own
	 * mouse-over text checks before drawing itself.
	 */
	@Override
	public boolean isMenuOpen() {
		return AbstractArbBufferGL.aBoolean599;
	}

	/**
	 * Whether the client is drawing a widget's own tooltip. 592 stores the
	 * component whose tooltip is on screen here and nulls it when the tooltip
	 * goes away.
	 */
	@Override
	public boolean isTooltipDisplayed() {
		return Static281.aClass247_12 != null;
	}

	/**
	 * The client's own cursor position, which is the position it hit-tests the
	 * menu with. The canvas is only a fallback for the first frames, before the
	 * recorder exists, and it reports null once the pointer leaves the canvas.
	 */
	@Override
	public Point getMouseCanvasPosition() {
		Preference recorder = MaterialType.aClass80_1;
		if (recorder != null) {
			int x = recorder.getLatestX();
			int y = recorder.getLatestY();
			if (x >= 0 && y >= 0) {
				return new Point(x, y);
			}
		}
		return super.getMouseCanvasPosition();
	}

	@Override
	public Rectangle[] getInventoryDragSlots() {
		return InventoryGridLayout.dragSlots();
	}

	// --- Scene entities the ported overlays read. NPC Indicators and Item
	// Highlights ask for every NPC and every ground item once per frame, and
	// draw from these payloads exactly as upstream reads the scene's own entity
	// arrays and tile piles.

	/** A tile is this many local units across; the scene stores positions at this scale. */
	private static final int LOCAL_TILE_SIZE = 128;

	/** Half a tile: local positions are tile centres, which is what the tile polygons take. */
	private static final int LOCAL_HALF_TILE_SIZE = LOCAL_TILE_SIZE / 2;

	@Override
	public GameClient.NpcInfo getNpc(int index) {
		return NpcEventHook.info(SceneEntities.npc(index), index);
	}

	/**
	 * Every live NPC, from the same 32768-slot array the update loop fills and
	 * the client's own picking reads. The payload is built by
	 * {@link NpcEventHook}, so a spawn event and a scene read describe an NPC the
	 * same way.
	 */
	@Override
	public List<GameClient.NpcInfo> getNpcs() {
		List<GameClient.NpcInfo> npcs = new ArrayList<>();
		SceneEntities.forEachNpc((entity, index) -> {
			GameClient.NpcInfo npc = NpcEventHook.info(entity, index);
			if (npc != null) {
				npcs.add(npc);
			}
		});
		return npcs;
	}

	/**
	 * The canvas hull of the NPC's model, taken while the client was drawing
	 * that model this frame: the outline of every face of it that is visible.
	 * Null when the NPC was not drawn or its model is not one that keeps its
	 * vertices where the hull can read them.
	 */
	@Override
	public GameClient.NpcHullInfo getNpcHull(int npcIndex) {
		int[] points = NpcHullTracker.get(SceneEntities.npc(npcIndex));
		return points == null ? null : new GameClient.NpcHullInfo(points);
	}

	@Override
	public void setNpcHullCapture(boolean enabled) {
		NpcHullTracker.setEnabled(enabled);
	}

	/**
	 * Every ground item on the player's plane, from the scene tiles the client
	 * draws them from.
	 *
	 * <p>592 keeps one pile per tile, and a pile holds up to three stacks in the
	 * same slots the client's own picking walks ({@code anInt755}/{@code anInt756},
	 * then {@code anInt758}/{@code anInt752}, then {@code anInt746}/{@code anInt749});
	 * an unused slot is {@code -1}. Positions are tile centres in local units, so
	 * the overlay's tile polygon and text land on the tile itself.
	 */
	@Override
	public List<GameClient.GroundItemInfo> getGroundItems() {
		List<GameClient.GroundItemInfo> items = new ArrayList<>();
		int plane = getPlane();
		SceneAccess.forEachPile(plane, (pile, x, y) -> addPile(items, pile, x, y, plane));
		return items;
	}

	/** Expands one tile's ground item pile into the stacks a plugin reads. */
	static void addPile(List<GameClient.GroundItemInfo> items, ObjStackEntity pile, int sceneX, int sceneY, int plane) {
		addStack(items, pile.anInt755, pile.anInt756, sceneX, sceneY, plane);
		addStack(items, pile.anInt758, pile.anInt752, sceneX, sceneY, plane);
		addStack(items, pile.anInt746, pile.anInt749, sceneX, sceneY, plane);
	}

	private static void addStack(List<GameClient.GroundItemInfo> items, int id, int quantity, int sceneX, int sceneY, int plane) {
		if (id < 0 || quantity <= 0) {
			return;
		}
		items.add(new GameClient.GroundItemInfo(
			id,
			quantity,
			itemName(id),
			sceneX * LOCAL_TILE_SIZE + LOCAL_HALF_TILE_SIZE,
			sceneY * LOCAL_TILE_SIZE + LOCAL_HALF_TILE_SIZE,
			plane));
	}

	/**
	 * The item's name from the client's item table, falling back to the id while
	 * the table is not loaded yet.
	 */
	static String itemName(int id) {
		ItemType type = Terrain.aClass206_3 == null ? null : Terrain.aClass206_3.method4703(id);
		return type == null || type.name == null ? "Item " + id : type.name;
	}

	/**
	 * Appends a RuneLite entry to the client's live menu through the same builder
	 * the client adds its own entries with, so the entry is drawn, hit-tested and
	 * executed like a stock one. 592 has no second array for plugin entries: the
	 * builder's deque is the menu.
	 *
	 * <p>The builder posts an added-event for every entry; {@link MenuEventHook}
	 * drops that event while this call is in flight, because upstream never tells
	 * a plugin about an entry another plugin added.
	 */
	@Override
	public void addMenuEntry(String option, String target, int type, int identifier, int param0, int param1) {
		MenuEventHook.beginPluginEntry();
		try {
			Static380.method5017(
				type,
				false,
				identifier,
				param0,
				target == null ? "" : target,
				true,
				option == null ? "" : option,
				param1,
				-1,
				-1);
		} finally {
			MenuEventHook.endPluginEntry();
		}
	}

	/**
	 * The key index the client records for shift: {@code 81} is what
	 * {@code Class186}'s key-code table maps {@code VK_SHIFT} to, and it is the
	 * same index the client's own shift-click checks use.
	 */
	private static final int SHIFT_KEY = Class186.anIntArray373[KeyEvent.VK_SHIFT];

	// --- Renderer knobs the shell exposes. Wired to the 592 state holders in
	// the renderer milestone; no-ops keep stock behaviour meanwhile.

	@Override
	public void setDetachedRendererEnabled(boolean enabled) {
	}

	@Override
	public void setDetachedRendererFpsTarget(int fps) {
	}

	@Override
	public void setAfkSaverEnabled(boolean enabled) {
	}

	@Override
	public void setAfkSaverGracePackets(int packets) {
	}

	@Override
	public void setShowFpsOverlay(boolean show) {
	}

	@Override
	public void setRenderDistance(int tiles) {
	}

	@Override
	public void setFogScale(int percent) {
	}

	@Override
	public void setCullingDisabled(boolean disabled) {
	}

	@Override
	public void setCullingDistance(int tiles) {
	}

	@Override
	public void setDrawRadiusScale(int percent) {
	}

	@Override
	public void setClampFogToBuiltMap(boolean clamp) {
	}

	@Override
	public void setViewCullingDisabled(boolean disabled) {
	}

	@Override
	public void setHideUpperFloors(boolean hide) {
	}

	@Override
	public void setZoom(int offset) {
	}

	@Override
	public void setFogColour(int rgb) {
	}

	@Override
	public void forceSceneRebuild() {
	}

	// --- 117 HD settings and status. The plugin publishes an immutable request;
	// the frame boundary in Skybox.method5247 applies it on the render thread.

	@Override
	public void setGpuDistanceWriter(java.util.function.IntConsumer writer) {
		com.jagex.game.runetek5.client.render.gpu.GpuController.setDistanceWriter(writer);
	}

	@Override
	public void requestGpuSettings(com.jagex.game.runetek5.client.render.gpu.GpuSettings settings) {
		com.jagex.game.runetek5.client.render.gpu.GpuController.request(settings);
	}

	@Override
	public void requestHdSettings(com.jagex.game.runetek5.client.render.hd.HdSettings settings) {
		com.jagex.game.runetek5.client.render.hd.HdController.request(settings);
	}

	@Override
	public String getHdStatus() {
		return com.jagex.game.runetek5.client.render.hd.HdController.statusDescription();
	}

	@Override
	public boolean isHdActive() {
		return com.jagex.game.runetek5.client.render.hd.HdController.isActive();
	}
}
