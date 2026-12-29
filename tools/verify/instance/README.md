# HD server instance check

`LightingWorld.java` is an optional, single-use test launcher for the
local open592-server distribution. It runs independently of the client
build. The regular 592 service on loopback port 43594 supplies JS5.
The verifier directs its disposable character login to port 43621.

1. Create a dedicated `build/hd21-world` directory inside the client.
   Extract the matching server distribution's `server-1.0/lib` here.
   Use a disposable copy of the server's game data, including the cache,
   item, map, music, NPC, shop and censorship files. Create empty
   `data/saves/characters` and `data/logs/global` directories. Leave
   player saves and production integrations out of the test world.
2. Configure the test world's `server.properties` with
   `cache.path=data/cache/` and `rsa.privateKeyPath` pointing to the
   existing local server login key. Provide the matching grab-server
   token through the server process environment (`RS_AUTH_GRABSERVERTOKEN`).
   Keep private configuration outside version control.
3. From `build/hd21-world` use the server JDK (tested with 25) on Windows.

   ```powershell
   javac -cp "server-1.0/lib/*" -d . ../../tools/verify/instance/LightingWorld.java
   java -Xmx1g -cp ".;server-1.0/lib/*" LightingWorld
   ```

4. After `Lighting world ready`, run the following from the client root
   in a separate terminal. Run desktop checks one at a time.

   ```powershell
   .\gradlew.bat -I tools/verify/phase5.gradle checkHdServerInstance
   ```

The server copies all four planes of the 3200,3200 map square to
6400,6400. After setup, the server moves the disposable character into
that copy. The client requires a dynamic rebuild, walks through the zone
edge on the bridge, checks a measured wall with two synthetic rays and
samples 180 frames. Captures are under `build/hd-verify`. The launcher
exits one minute after teleport or after five minutes without a player.
