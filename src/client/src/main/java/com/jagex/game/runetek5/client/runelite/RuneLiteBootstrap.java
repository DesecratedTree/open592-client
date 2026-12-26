package com.jagex.game.runetek5.client.runelite;

import java.applet.Applet;
import java.io.File;

import com.google.inject.Guice;
import com.google.inject.Injector;
import com.jagex.game.runetek5.deob.client;

import net.runelite.client.RuneLite;
import net.runelite.client.RuneLiteModule;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.game.GameStateBridge;
import net.runelite.client.plugins.PluginManager;
import net.runelite.client.ui.ClientUI;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.tooltip.TooltipOverlay;

/**
 * Starts the ported RuneLite shell inside this client.
 *
 * <p>The upstream fork boots through {@code RuneLite.main()}, which creates its
 * own game applet and its own window. This client already has the game, so the
 * injector is built directly from {@link RuneLiteModule} and the shell's own
 * start-up sequence is run here: configuration, plugins, {@link ClientUI} (the
 * frame, its chrome and the sidebar), the overlay manager, then the frame is
 * shown.
 *
 * <p>The shell owns the window. Its game panel adds {@link DeobGameClient} and
 * calls the applet lifecycle, which is what starts the game — the game canvas
 * parents into the facade because the facade is the applet the launcher gives
 * to {@code SignLink}. That is the same arrangement upstream uses with its own
 * client applet.
 *
 * <p>On by default: the shell owns the window and the sidebar, which is what a
 * plain launch gets. {@code --vanilla} turns it off and restores the stock
 * frame. Every failure is contained: a shell that cannot start logs once and
 * leaves the game running.
 */
public final class RuneLiteBootstrap {

	private static volatile boolean enabled;

	private static volatile boolean running;

	private static volatile Injector injector;

	private static volatile DeobGameClient facade;

	private RuneLiteBootstrap() {
	}

	/** Sets whether the shell may start; parsed from {@code --runelite}. */
	public static void setEnabled(boolean value) {
		enabled = value;
	}

	public static boolean isEnabled() {
		return enabled;
	}

	public static boolean isRunning() {
		return running;
	}

	/** The shell's injector, or null while it is not running. */
	public static Injector getInjector() {
		return injector;
	}

	/**
	 * The applet the shell will host, or null when the shell is off.
	 *
	 * <p>Created before the game client so the launcher can hand it to
	 * {@code SignLink}: the game then builds its canvas inside this applet,
	 * which is the component the shell's game panel shows.
	 */
	public static DeobGameClient createFacadeIfEnabled() {
		if (!enabled) {
			return null;
		}
		DeobGameClient created = new DeobGameClient();
		facade = created;
		RuneLite.clientA = created;
		return created;
	}

	/**
	 * Builds the shell and shows its window.
	 *
	 * <p>The game client is started by the shell's game panel calling
	 * {@link DeobGameClient#init()}, so this must run instead of an explicit
	 * {@code init()} on the game.
	 *
	 * @return true when the shell is running afterwards
	 */
	public static boolean startShell(client gameClient, Applet loader) {
		if (!enabled || running) {
			return running;
		}
		DeobGameClient shell = facade;
		if (shell == null) {
			shell = createFacadeIfEnabled();
		}
		if (shell == null) {
			return false;
		}
		try {
			shell.attach(gameClient);
			shell.setLoader(loader);
			RuneLite.clientA = shell;

			File directory = RuneLite.RUNELITE_DIR;
			directory.mkdirs();

			Injector created = Guice.createInjector(new RuneLiteModule(
				() -> RuneLite.clientA,
				false,
				false,
				false,
				new File(directory, "session"),
				new File(directory, "settings.properties")));
			RuneLite.setInjector(created);
			injector = created;
			running = true;

			startInterface(created);
			System.out.println("[runelite] shell started (window chrome + sidebar)");
			return true;
		} catch (Throwable error) {
			System.err.println("[runelite] shell failed to start: " + error);
			error.printStackTrace();
			RuneLiteEvents.clear();
			running = false;
			injector = null;
			return false;
		}
	}

	/**
	 * RuneLite's own start-up order, minus the parts this port does not carry
	 * (external plugins, the session manager and the launcher's update check).
	 *
	 * <p>{@code ClientUI.init()} creates the frame and its chrome, adds the game
	 * panel (which is what initialises and starts the game client), and the
	 * plugin panels follow from the plugins started below.
	 */
	private static void startInterface(Injector injector) throws Exception {
		ConfigManager configManager = injector.getInstance(ConfigManager.class);
		configManager.load();

		PluginManager pluginManager = injector.getInstance(PluginManager.class);
		pluginManager.setOutdated(false);
		pluginManager.loadCorePlugins();
		pluginManager.loadDefaultPluginConfiguration(null);

		ClientUI clientUI = injector.getInstance(ClientUI.class);
		clientUI.init();

		EventBus eventBus = injector.getInstance(EventBus.class);
		// The deob call sites post through this seam; before it is installed they
		// are inert, which is what keeps a vanilla launch and unit tests clean.
		RuneLiteEvents.install(eventBus::post);
		eventBus.register(clientUI);
		eventBus.register(pluginManager);
		eventBus.register(injector.getInstance(GameStateBridge.class));

		OverlayManager overlayManager = injector.getInstance(OverlayManager.class);
		eventBus.register(overlayManager);
		eventBus.register(configManager);
		overlayManager.add(injector.getInstance(TooltipOverlay.class));

		// The shell's per-frame callbacks: client tick, game tick, deferred
		// events, scheduled tasks and the client-thread queue. Installed before
		// the plugins start so their first invocation lands on a queue the frame
		// already drains.
		installCallbacks(injector);

		pluginManager.startPlugins();
		clientUI.show();
	}

	/**
	 * Hands the frame seam the shell's callbacks. A callback surface that cannot
	 * be built is reported and skipped: the game and the window still work, only
	 * the per-frame events are missing.
	 */
	private static void installCallbacks(Injector injector) {
		try {
			ShellCallbacks.install(injector.getInstance(net.runelite.client.callback.Hooks.class));
		} catch (Throwable error) {
			System.err.println("[runelite] callbacks unavailable: " + error);
			error.printStackTrace();
		}
	}

	/** Stops the shell; the game keeps running. */
	public static void stop() {
		RuneLiteEvents.clear();
		ShellCallbacks.uninstall();
		running = false;
		injector = null;
		facade = null;
	}
}
