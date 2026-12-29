package com.jagex.game.runetek5.client.animation;

import java.util.function.IntPredicate;

import com.jagex.game.runetek5.config.sequence.SeqType;
import com.jagex.game.runetek5.deob.OutputStream_Sub1;

/**
 * The animation interpolation filter RuneLite's Animation Smoothing plugin drives.
 *
 * <p>A null filter means smoothing is off. A non-null filter enables smoothing
 * only for the animation ids it accepts, which mirrors upstream RuneLite:
 * {@code Client.setAnimationInterpolationFilter(null)} turns interpolation off
 * and the plugin installs a predicate that rejects broken animations.
 *
 * <p>Sequences that already ask to tween ({@link SeqType#tweened}) still tween,
 * as they do in stock. The console's forced-tweening switch overrides the
 * filter so the debug command still works.
 */
public final class AnimationSmoothing {

	private static volatile IntPredicate filter;

	private AnimationSmoothing() {
	}

	/** Installs the filter, or clears it when null. */
	public static void setFilter(IntPredicate value) {
		filter = value;
	}

	/** The installed filter, or null while smoothing is off. */
	public static IntPredicate getFilter() {
		return filter;
	}

	/** True only when a filter is installed and accepts this animation id. */
	public static boolean isInterpolatable(int animationId) {
		IntPredicate current = filter;
		return current != null && current.test(animationId);
	}

	/** True when the console force switch is on or the filter accepts the id. */
	public static boolean shouldForceTween(int animationId) {
		return OutputStream_Sub1.aBoolean244 || isInterpolatable(animationId);
	}

	/** True when a sequence should interpolate between its frames. */
	public static boolean shouldInterpolate(SeqType sequence) {
		return sequence.tweened || shouldForceTween(sequence.id);
	}
}
