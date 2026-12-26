package com.jagex.game.runetek5.client.runelite;

import java.util.IdentityHashMap;
import java.util.Map;

/**
 * The canvas hulls of the NPCs the client drew this frame.
 *
 * <p>A model only exists while its entity is being drawn: {@code
 * NPCEntity.method5335} builds it, draws it and nulls it again, so an overlay
 * that runs after the frame's geometry cannot go back and look. The capture
 * therefore happens while the model is alive, and this holds the hull it
 * produced, keyed by the entity whose model it is.
 *
 * <p>Only NPC Indicators asks for these, so nothing is captured until the
 * plugin turns the tracker on.
 */
public final class NpcHullTracker {

	/** How long a hull stays usable; a frame of the client at any normal rate. */
	private static final long MAX_AGE_MILLIS = 100L;

	private static final Map<Object, Hull> HULLS = new IdentityHashMap<Object, Hull>();

	private static boolean enabled;

	private NpcHullTracker() {
	}

	public static void setEnabled(boolean value) {
		enabled = value;
		if (!value) {
			HULLS.clear();
		}
	}

	public static boolean isEnabled() {
		return enabled;
	}

	/**
	 * @param points {@code {x0, y0, x1, y1, ...}} in canvas space, or null when
	 *               the entity's model had no hull this frame
	 */
	public static void put(Object entity, int[] points) {
		if (!enabled || entity == null) {
			return;
		}
		if (points == null || points.length < 6) {
			HULLS.remove(entity);
		} else {
			HULLS.put(entity, new Hull(points));
		}
	}

	public static int[] get(Object entity) {
		if (!enabled || entity == null) {
			return null;
		}
		Hull hull = HULLS.get(entity);
		if (hull == null) {
			return null;
		}
		if (System.currentTimeMillis() - hull.capturedAt > MAX_AGE_MILLIS) {
			HULLS.remove(entity);
			return null;
		}
		return hull.points;
	}

	private static final class Hull {
		final int[] points;
		final long capturedAt = System.currentTimeMillis();

		Hull(int[] points) {
			this.points = points;
		}
	}
}
