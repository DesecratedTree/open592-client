package com.jagex.game.runetek5.client.animation;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jagex.game.runetek5.config.sequence.SeqType;
import java.util.function.IntPredicate;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Animation smoothing filter gating")
class AnimationSmoothingTest {

	private boolean previousTweening;

	@BeforeEach
	void reset() {
		previousTweening = Tweening.isEnabled();
		Tweening.reset();
		AnimationSmoothing.setFilter(null);
	}

	@AfterEach
	void restore() {
		AnimationSmoothing.setFilter(null);
		Tweening.setEnabled(previousTweening);
	}

	private static SeqType sequence(int id, boolean tweened) {
		SeqType sequence = new SeqType();
		sequence.id = id;
		sequence.tweened = tweened;
		return sequence;
	}

	@Test
	@DisplayName("no filter means smoothing is off and only stock tweened sequences tween")
	void noFilter_shouldOnlyAllowStockTweened() {
		assertNull(AnimationSmoothing.getFilter());
		assertFalse(AnimationSmoothing.isInterpolatable(1));
		assertTrue(AnimationSmoothing.shouldInterpolate(sequence(1, true)));
		assertFalse(AnimationSmoothing.shouldInterpolate(sequence(1, false)));
	}

	@Test
	@DisplayName("a filter enables only the animation ids it accepts")
	void filter_shouldGateByAnimationId() {
		IntPredicate filter = id -> id == 42;
		AnimationSmoothing.setFilter(filter);

		assertSame(filter, AnimationSmoothing.getFilter());
		assertTrue(AnimationSmoothing.isInterpolatable(42));
		assertFalse(AnimationSmoothing.isInterpolatable(43));
		assertTrue(AnimationSmoothing.shouldInterpolate(sequence(42, false)));
		assertFalse(AnimationSmoothing.shouldInterpolate(sequence(43, false)));
	}

	@Test
	@DisplayName("rejected animations stay stepped even with a filter installed")
	void rejectedAnimation_shouldNotTweenUnlessStockTweened() {
		AnimationSmoothing.setFilter(id -> id != 43);

		assertFalse(AnimationSmoothing.shouldInterpolate(sequence(43, false)));
		assertTrue(AnimationSmoothing.shouldInterpolate(sequence(43, true)));
	}

	@Test
	@DisplayName("the console force switch overrides the filter")
	void consoleForce_shouldOverrideFilter() {
		AnimationSmoothing.setFilter(id -> false);
		Tweening.setEnabled(true);

		assertTrue(AnimationSmoothing.shouldForceTween(43));
		assertTrue(AnimationSmoothing.shouldInterpolate(sequence(43, false)));
	}

	@Test
	@DisplayName("clearing the filter turns smoothing off again")
	void clearingFilter_shouldDisableSmoothing() {
		AnimationSmoothing.setFilter(id -> true);
		assertTrue(AnimationSmoothing.shouldForceTween(42));

		AnimationSmoothing.setFilter(null);

		assertNull(AnimationSmoothing.getFilter());
		assertFalse(AnimationSmoothing.shouldForceTween(42));
	}
}
