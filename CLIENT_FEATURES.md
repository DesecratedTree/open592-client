# Adding a built-in feature to 592

The Java sources below live under `src/client/src/main/java/com/jagex/game/runetek5`.
Following [Void's 634 client](https://github.com/2011Scape/634-client), keep original
names and annotations intact. Mark added hooks in deobfuscated code with
`// Not part of the original client.`

## Example: custom cursors

1. `client/cursor/CursorSettings` owns the default, current value and saved key.
   `client/config/PreferenceFile` handles file access under `~/.open592` when the
   directory argument is null. Pass a temporary directory in tests.
2. `client/features/ClientFeatures.loadPreferences()` restores the setting from
   `client.init()`. Keep renderer-dependent settings at renderer setup, as
   `RenderCores` does.
3. `client/features/FeatureCommands.execute()` handles local console input after
   the permission check in `client/console/ConsoleCommands.execute()`.
   Return a message for a handled command and null for legacy dispatch.
4. The cursor application path in `Static368` consults the same setting.
   Other entry points, including scripts, should use the same state owner.

## Integration points

| Area | Where to make changes |
| --- | --- |
| Console | `GlVboElementsArrayBuffer.method5186` delegates to `ConsoleCommands`. It checks access, tries feature commands and then checks system, display, graphics, scene and diagnostic handlers in order. |
| Server commands | An unhandled command goes to the server while logged in. Keep the generated-command flag intact. The legacy `fps ` command can also change tick timing after forwarding. The local `maxfps` command controls frame pacing. |
| Tick input | `ClientInput.pollDevices()` latches devices and routes the wheel. After the toolkit and environment update, `dispatchEvents()` drains keys, mouse events and console input in order. Keep modifier precedence in `CameraZoomController`. |
| Overlays | `DebugOverlay.drawCompact` draws upward in the viewport. `drawWidget` draws downward and returns whether the widget needs a redraw. Both use the same FPS, renderer and heap summary. |
| Lifecycle | `ClientFeatures` loads and saves feature preferences. Start requests a pacer and statistics reset. Focus gain only requests a pacer reset. The loop applies both kinds of request. |

## Startup and scene rendering

- `client/bootstrap/StartupParameters` applies applet or standalone arguments.
  `RuntimeCompatibility` handles the JVM and applet checks before canvas creation.
- `client/loading/ClientLoading` runs one numbered stage each tick. The stage
  handlers cover archives and natives, renderer startup, definitions, and login
  resources. Preserve the stage numbers and wait for pending resources before
  advancing. The defaults decoder and error screen stay on the original client.
- `client/cycle/ClientLoop` runs the tick batch and passes the executed count to
  frame statistics. `client/frame/CanvasLayout` attaches the canvas and checks its
  size and position once per second using the same timestamp as the statistics.
- `client/scene/EntityPlacement` scores players and NPCs, records competing tile
  priorities and resolves ties during placement. Keep the recording and placement
  passes consistent when changing the tile footprint.

## Interfaces, login and shutdown

- `client/ui/InterfaceProcessor` walks each component's children, dynamic slots
  and attached interfaces. It keeps the supplied pointer coordinates separate
  from the mouse recorder's hover position. Use `InterfaceKeys` for shortcuts,
  `InterfaceContent` for special components such as maps, and `InterfaceHooks`
  for script events.
- `InterfaceHookQueue.drain()` runs timer, deferred mouse and general events
  in that order during login and gameplay. A dynamic child must still occupy
  its original slot when its hook runs.
- `client/login/LoginController` drives the login screen in state 10 and
  reconnects in state 40. `LoginScene` advances the background NPCs and camera.
  The existing network handlers retain their packet formats and retry rules.
- `client/lifecycle/ShutdownCoordinator` handles shell stop, destroy and loop
  exit. Release game resources in `ClientResources` before native unload.
  The desktop loader uses Swing's exit-on-close behavior. To exercise shell
  cleanup, call `GameShell.stop()` and allow the four-second grace period to
  elapse before checking for the shutdown completion message.

## Timing and verification

Keep game state in the tick. Advance visual effects through
`FramePresentation.beginFrame(delta)`, using elapsed time for easing.
Add tests under the matching package in `src/client/src/test/java`.
Run `./gradlew test :compileClientJava` and check defaults and changed
settings in `./gradlew runClient`.
