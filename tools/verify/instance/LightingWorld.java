import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import net.open592.common.task.WorldTask;
import net.open592.common.task.WorldTasksManager;
import net.open592.game.player.Player;
import net.open592.game.world.World;
import net.open592.game.world.WorldTile;
import net.open592.game.world.map.MapBuilder;
import net.open592.server.Launcher;

/** Optional standalone fixture compiled against the server distribution, never the client. */
public final class LightingWorld {
	public static void main(String[] args) throws Exception {
		if (!Paths.get("").toRealPath().endsWith(Paths.get("build", "hd21-world"))
				|| !Files.isDirectory(Paths.get("data", "saves", "characters")))
			throw new IllegalStateException("Run only inside the disposable build/hd21-world directory");
		System.setProperty("server.host", "127.0.0.1");
		System.setProperty("server.port", "43621");
		Launcher.main(new String[]{"false", "false", "false"});
		CountDownLatch entered = new CountDownLatch(1);
		WorldTasksManager.schedule(new WorldTask() {
			private boolean ready;
			private int ticks;

			@Override
			public void run() {
				if (!ready) {
					for (int x = 0; x < 8; x++) for (int z = 0; z < 8; z++) for (int p = 0; p < 4; p++)
						MapBuilder.copyChunk(400 + x, 400 + z, p, 800 + x, 800 + z, p, 0);
					ready = true;
					System.out.println("Lighting world ready");
				}
				for (Player player : World.getPlayers()) {
					if (player == null || !player.isRunning() || !player.hasStarted()
							|| !player.getUsername().matches("hd[0-9a-f]{8}")) continue;
					// Let the desktop verifier finish character setup before the rebuild.
					if (++ticks < 27) return;
					player.setNextWorldTile(new WorldTile(6440, 6426, 0));
					entered.countDown();
					stop();
					return;
				}
			}
		}, 0, 0);
		if (!entered.await(5, TimeUnit.MINUTES)) System.exit(1);
		Thread.sleep(60000);
		System.exit(0);
	}
}
