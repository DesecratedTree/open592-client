package net.runelite.client.plugins.animsmoothing;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.jagex.game.runetek5.client.animation.AnimationSmoothing;
import com.jagex.game.runetek5.client.runelite.DeobGameClient;
import java.lang.reflect.Field;
import java.util.function.IntPredicate;
import net.runelite.client.plugins.PluginDescriptor;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

@DisplayName("Animation Smoothing plugin")
class AnimationSmoothingPluginTest {

	private static final int[] EXCLUDED_IDS = {
		6566, 8266, 8267, 8270, 8271, 4652, 5530, 5531, 5583, 6818, 244, 1051,
		5857, 6495, 7898, 9450, 8977, 367, 3558, 4519, 9493, 15305, 8499, 11291
	};

	private final DeobGameClient client = new DeobGameClient();
	private final AnimationSmoothingPlugin plugin = new AnimationSmoothingPlugin();

	@AfterEach
	void cleanup() {
		AnimationSmoothing.setFilter(null);
	}

	private void injectClient() throws Exception {
		Field field = AnimationSmoothingPlugin.class.getDeclaredField("client");
		field.setAccessible(true);
		field.set(plugin, client);
	}

	@Test
	@DisplayName("starts disabled like upstream")
	void descriptor_shouldBeDisabledByDefault() {
		PluginDescriptor descriptor = AnimationSmoothingPlugin.class.getAnnotation(PluginDescriptor.class);
		assertNotNull(descriptor);
		assertFalse(descriptor.enabledByDefault());
	}

	@Test
	@DisplayName("start installs the filter and stop clears it")
	void startUpAndShutDown_shouldToggleFilter() throws Exception {
		injectClient();

		plugin.startUp();
		assertNotNull(client.getAnimationInterpolationFilter());

		plugin.shutDown();
		assertNull(client.getAnimationInterpolationFilter());
	}

	@Test
	@DisplayName("the filter rejects every upstream excluded animation and accepts others")
	void filter_shouldRejectExcludedIds() throws Exception {
		injectClient();
		plugin.startUp();

		IntPredicate filter = client.getAnimationInterpolationFilter();
		assertNotNull(filter);
		for (int id : EXCLUDED_IDS) {
			assertFalse(filter.test(id), "animation " + id + " should be excluded");
		}
		assertTrue(filter.test(0));
		assertTrue(filter.test(12345));
	}
}
