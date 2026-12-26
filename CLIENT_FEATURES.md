# Adding a built-in feature to 592

See the [refactor handoff](REFACTOR_HANDOFF.md) for current checkpoints and the Phase 6 plan.

The Java sources below live under `src/client/src/main/java/com/jagex/game/runetek5`.
Following [Void's 634 client](https://github.com/2011Scape/634-client), keep original
names and annotations intact. Mark added hooks in deobfuscated code with
`// Not part of the original client.`

## Worked example – custom cursors

The cursor feature lives in `client/cursor`. Use the same division of work
when adding a setting that affects the canvas.

1. **Persist one setting.** `CursorSettings` defaults to enabled and owns
   `customCursor` in `~/.open592/cursor.properties`. `PreferenceFile` handles
   the file I/O. `ClientFeatures.BuiltIn` registers the callbacks together.

   ```java
   CURSOR(CursorSettings::load, CursorSettings::save, CursorFeature::executeCommand)
   ```

2. **Route changes.** After console access checks, `ClientFeatures.executeCommand`
   tries handlers in declaration order. `CursorFeature` accepts `cursor`,
   `cursoron` and `cursoroff` and saves immediately. A null response continues
   dispatch. Opcode 6028 uses the same setter and preserves the original
   preferences record write. Opcode 6128 reads the local switch. Startup
   and shutdown use the registered load and save callbacks.
3. **Select the cursor.** `MenuSelection.cursorId()` shares default and
   shift-click entry selection with click handling. For an open menu, hover
   includes the pixel three below the text baseline in both layouts. Standard
   clicks exclude that pixel. Reading a cursor never consumes an event.
   `CursorController.update()` tries menu, component, then script default.
4. **Apply at the existing draw site.** `CursorController.apply` skips an
   unchanged ID, requests sprite data from JS5 and passes pixels and hotspot
   to SignLink. `CustomCursor` handles image assembly. Disabling restores
   the system cursor. Missing sprites retry on the next draw. The original
   `ClientScript.cameraPitch` field stores the installed ID, despite its name.
   `CanvasInput` invalidates that ID when replacing the canvas.
5. **Verify the whole path.** Run `CursorPreferenceTest` for console, opcodes
   and file reload, `MenuSelectionTest` for row edges, `CursorControllerTest`
   for priority and reset, and `CanvasInputTest` for replacement. The desktop
   check uses a JS5 sprite on the RuneLite canvas at the login screen.

## Reading client state

Use `cycle.GameState.current()` for the live state code and `input.keyboard.KeyState`
for held keys. Read menu entries through `menu.MenuState.forEachEntry`. Use
`scene.SceneEntities` for player and NPC slots and `scene.SceneAccess` for the
region origin and ground piles. Keep live entities on the game thread.
Use `ui.ComponentAccess.cachedGroup` for loaded data and `lookup` when lazy
loading is appropriate. See [the dependency inventory](PHASE_6.md) for axis
conventions and writer ownership.

## Integration points

| Area | Where to make changes |
| --- | --- |
| Console | `GlVboElementsArrayBuffer.method5186` delegates to `ConsoleCommands`. It checks access, tries feature commands and then checks system, display, graphics, scene and diagnostic handlers in order. |
| Server commands | An unhandled command goes to the server while logged in. Keep the generated-command flag intact. The legacy `fps ` command can also change tick timing after forwarding. The local `maxfps` command controls frame pacing. |
| Tick input | `ClientInput.pollDevices()` latches devices and routes the wheel. After the toolkit and environment update, `dispatchEvents()` drains keys, mouse events and console input in order. Keep modifier precedence in `CameraZoomController`. |
| Overlays | `DebugOverlay.drawCompact` draws upward in the viewport. `drawWidget` draws downward and returns whether the widget needs a redraw. Both use the same FPS, renderer and heap summary. |
| Lifecycle | `ClientFeatures` loads and saves feature preferences. Start requests a pacer and statistics reset. Focus gain only requests a pacer reset. The loop applies both kinds of request. |

## Extending a running client

Use a direct call at the boundary that owns the work. The same game loop runs
in vanilla and RuneLite. Keep console registration in `ClientFeatures.BuiltIn`.

1. **Input**. Attach AWT recorders in `input.CanvasInput`. On canvas replacement
   remove listeners from the old canvas before attaching to the new one. Retain
   the wheel so queued notches survive the switch. Record intent in AWT callbacks.
   In `ClientInput.pollDevices` consume wheel input once and pass the unused delta
   to scrolling. Route queued commands in `dispatchEvents` before game state advances.
2. **Tick**. Put game-state work in `cycle.ClientTick` at its state boundary.
   Check `GameState.current()` after loading because a region can finish mid-tick.
   `ClientLoop.runFrame` runs zero or more ticks through `TickBatch`, drains the
   RuneLite frame hook once, records executed ticks, syncs the canvas, draws and
   pumps AWT once if any tick ran. A tick can reset the legacy tick counter.
3. **Frame**. Sample pointer movement and advance visual easing in
   `frame.FramePresentation.beginFrame(deltaMillis)`. A four-tick catch-up frame
   still advances presentation once. Only `ClientFrameClock` installs the pacer.
   AWT focus and start callbacks request resets for the next loop iteration.
4. **Shutdown**. `ShutdownCoordinator.begin` admits one shutdown owner before
   saving preferences. Release game resources in `ClientResources`. Input
   cleanup runs in a finally block before native unload. `CanvasLayout.detach`
   removes resize and shell focus listeners before removing the canvas.

Run `ClientLoopTest`, `CanvasInputTest`, `FramePresentationTest` and
`ShutdownCoordinatorTest` for these boundaries. The desktop check in the
[handoff](REFACTOR_HANDOFF.md) verifies focus recovery and canvas listener
counts in both modes and checks replacement on each RuneLite renderer change.

## Startup and scene rendering

- `client/bootstrap/StartupParameters` applies applet or standalone arguments.
  `ShellBootstrap` sets up the host window, SignLink and game thread.
  `RuntimeCompatibility` handles the JVM and applet checks before canvas creation.
  `ClientBootstrap` initializes game services, with endpoints in
  `ConnectionSettings` and cache file ownership in `CacheBootstrap`.
- `client/loading/ClientLoading` runs one numbered stage each tick. The stage
  handlers cover archives and natives, renderer startup, definitions, and login
  resources. Preserve the stage numbers and wait for pending resources before
  advancing. `ClientDefaults` decodes the defaults archive.
- `client/diagnostics/ClientDiagnostics` collects crash context.
  `ClientErrorHandler` reports crashes and handles native allocation failures.
  The shell guards against displaying the error page twice.
- `client/cycle/ClientLoop` runs the tick batch and passes the executed count to
  frame statistics. `client/frame/CanvasLayout` attaches the canvas and checks its
  size and position once per second using the same timestamp as the statistics.
- `client/scene/EntityPlacement` scores players and NPCs, records competing tile
  priorities and resolves ties during placement. Keep the recording and placement
  passes consistent when changing the tile footprint. `SceneUpdates` manages
  planes, NPC updates and temporary entities. `OverheadSprites` stacks markers
  for overlapping entities.
- `client/frame/ViewportLayout` sizes the scene within the canvas and draws its
  margins. Mesh texture projection lives in `client/render/CylindricalMapping`.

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

## Tick, JS5 and frame order

- `client/cycle/GameState` names the native 592 codes. Its accessor reads
  `VertexDeclarationComponent.anInt6667`. The shell API has a separate mapping.
- `ClientTick` samples network counters, polls JS5, updates input and advances
  the active state. Read the state again after loading. Region completion can
  change 25 to 30 or 28 to 10 within the same tick.
- `client/network/Js5Connection` can advance several ready handshake stages
  in one tick. `Js5RetryPolicy` owns retry delays, port selection and fatal
  response precedence. A fatal response also notifies the RuneLite shell.
- `js5/request/remote/RemoteArchiveWorker` verifies and fetches groups for one
  archive. `RemoteRequestQueue` tracks urgent and prefetch requests across
  reconnects. A send moves a request to the in-flight list only after the
  socket accepts the write.
- `network/packet/InboundPackets.processTick()` caps reads at 100 per tick.
  `processSafely()` handles disconnects and diagnostics. `processNext()` frames
  one server message and calls `ServerPacketDispatcher`. Keep partial reads
  out of the handlers. Preserve route order, payload cursor and stop signals.
  Follow `PlayerMenuPacket` when extracting another family. Read the whole
  payload even if the update targets an invalid slot. Preserve the handler's
  return value and the disconnect path in `Class6.method4188`.
- `ClientLoop` invokes `FrameHook.beginFrame()` after the tick batch and before
  statistics and canvas sync. `client/frame/FrameRenderer` advances presentation
  once, runs `DisplayManager`, draws the active state and lets `RedrawManager`
  composite overlays immediately before a full or partial swap.

## Data formats and audio

- `vardomain/PersistedVariables` reads the second client preferences file.
  Only persistent entries can update the live table.
- `encoding/HuffmanCodec` uses exclusive end positions and returns the encoded
  byte count. The original `Huffman` methods adapt the legacy argument order.
- `cache/node/DequeCursor` saves the successor before returning the current
  node. `ByteArrayNode` shares the supplied array with the cache.
- `config/flo/FloorOverlay` and `config/flu/FloorUnderlay` decode terrain
  definitions. The type lists own caching. Call `finish()` once per overlay
  after assigning the ID, including when the archive has no data for it.
- `config/quickchat/QuickChatValues` resolves the original value types by ID.
  `sound/PcmResampler` handles PCM conversion. Use `scalePosition` for loop
  points and `scaleLength` for lengths because only positions include delay.

## Phase 5D–5F owners

- `client/script/ClientScriptEngine` is the single entry point for hook execution,
  interface on-load scripts and script profiling calls. `HookArguments` expands
  the hook argument placeholders before the interpreter copies them into locals.
  See the current script owners below for the execution path.
- `client/window/GameCanvas` keeps its annotated canvas methods and forwards
  paint and update to its `aComponent2` target. `client/window/GameWindow`
  builds the standalone AWT window and owns the outer-size inset calculation.
- `client/input/mouse/MouseInput` owns the AWT modifier and button mapping used by
  `MouseManager`. `LegacyMouseManager` (`client!sc`) is a texture combiner, not a
  second mouse collector; the AWT listener remains `MouseManager` (`client!gf`).
- `client/menu/MenuBuilder` owns the per-frame menu queue, its 500 entry limit and
  the reset/announce path. `Static380.method5017` and `Class70_Sub1.method1816`
  delegate to it.
- `graphics/map/worldmap/WorldMapPalette` owns floor HSL recolouring.
  `WorldMapTiles` owns world-map tile spans, tile edges and tile drawing;
  `Static148` delegates with its annotated entry points intact.
- Entities now live beside their peers: `ObjStackEntity` in `entity.grounditem`,
  `SceneLocEntity` in `entity.gameobject`, and `PositionedGfx` and `SpotAnimation`
  in `entity`. Renderer helpers moved to `toolkit.opengl.buffer`
  (`GlVboElementsArrayBuffer`) and `toolkit.opengl.effect`
  (`ReflectingTextureEffect`, `WaterfallEffect`). Sprites moved to
  `graphics.sprite` (`SpriteSM`, `Class57_Sub1_Sub1`). Original class names and
  annotations are unchanged.

## Current owners after 5AB–5AI

- Route scripts through `ClientScriptEngine`. Inside `client/script/opcode`,
  `ScriptInterpreter` runs core instructions and shares the instruction limit
  across nested calls. `ScriptState` owns stacks, frames and active components.
  `ScriptErrors` builds failure context.
- Add extended commands to the matching family in `OpcodeDispatcher` and test
  through the interpreter. For component setters and resize hooks the dispatcher
  pops an explicit component ID before the handler reads its arguments.
- `network/packet/ClientScriptPacket` assembles hook arguments in reverse
  wire order. Add other payloads to the matching packet family and test
  both the callback and final cursor in `InboundPacketsTest`.
- `network/packet/NpcUpdates.decode` reads retained movement, signed offsets
  and update blocks from the dispatched buffer. Keep the pet flag first in
  the extended mask. Validate the payload position before publishing the update.
- `js5/Js5Container` reads the packed and unpacked lengths and routes raw,
  Bzip and gzip payloads. The headerless Bzip implementation and its workspace
  live together in `core/compress/Static139`.
- `client/input/mouse/MouseEventBuffer` swaps pending and readable events
  under the `MouseManager` lock. Use the latest coordinates for presentation
  and the latched coordinates and events for tick processing.
- `client/menu/MenuSelection` orders entries and handles immediate and deferred
  clicks. `MenuActionDispatcher.execute(x, y, entry)` stops on a consumed
  event before crosshair changes and packet writes. The legacy wrapper
  `GlFramebuffer.method3617(y, entry, x)` has a different argument order.
- `graphics/map/worldmap/WorldMapAreaDecoder` reads full regions and partial
  chunks into the existing tile buffers. `WorldMapUnderlays` applies the
  original rolling colour window. `Static148` owns buffer lifetime.
- `client/scene/SceneTileEntities` removes temporary entities from all covered
  tiles and chooses the owner of stacked overhead sprites. Keep frame cleanup
  in `SceneUpdates` and sprite grouping in `OverheadSprites`.
- `client/scene/SceneLighting` tracks which lights have been applied.
  `WallOcclusion` handles wall orientation and height tests.
- `client/camera/CameraTransition` owns the scripted camera return and its
  starting values. Its 100-tick curve still runs at the original rendering
  call site. `core/time/Class168.now()` supplies adjusted wall time.
  Keep presentation delta publication in `ClientFrameClock`.
- Use `core/datastruct/ParallelSort` for matching key and value ranges.
  `Static459` in that package owns the original bulk array operations.
  The applet bridge is `client/window/Static458`. The wheel factory loads
  `client.input.mouse.Class14_Sub1` by its fully qualified name.

See the [retained class inventory](PHASE_5_INVENTORY.md) for original
state owners and the [handoff](REFACTOR_HANDOFF.md) for the live checks.

The 5G–5AA notes below describe earlier moves. References to opcode execution
in `Static271` now refer to the corresponding family under `client/script/opcode`.

## Pass 5G script helpers and scene/effect moves

- `client/script/ScriptArithmetic` owns the pure arithmetic and bitwise opcodes
  4000–4018, including long-intermediate scaling and interpolation. `Static271`
  keeps stack reads and pointer updates and calls the helpers.
- `client/script/ScriptStrings` owns the custom string helpers: append char,
  length and tag stripping. Simple string opcodes stay inline in `Static271`,
  which keeps both stacks and pointers.
- `Class31_Sub2` moved to `scene.ground`, `Class3_Sub3`, `Class28` and `Class103`
  moved to `scene`, and `Class9_Sub3` and `Class9_Sub4` moved to
  `toolkit.opengl.effect`. Original class names and annotations are unchanged.

## Pass 5H script scene queries and scene/texture moves

- `client/script/ScriptScene` owns pure map element opcodes 3903–3913.
  `Static271` keeps the stack pointer logic and calls it.
- The `Class16` scene tile entity hierarchy and `Class164` moved to
  `scene.tile`. `TextureOperation` subclasses in `deob`, including
  `TextureOpBlend` and `TextureOpBoxBlur`, moved to
  `config.material.texture.operation`. `Class79`, `Class79_Sub1`, `Class48`,
  `Class48_Sub1` and `Class48_Sub1_Sub1` moved to `graphics.texture`. Original
  class names and annotations are unchanged.

## Pass 5I script character/coordinate helpers and scene/renderer moves

- `client/script/ScriptStrings` also owns character classification and case
  conversion for opcodes 4113–4116 and 4122–4123. `client/script/ScriptScene`
  owns the packed coordinate plane/x/y helpers for opcodes 3309–3311.
  `Static271` keeps the stack reads and pointer updates.
- `Class9` moved to `toolkit.opengl.effect` beside its effect subclasses.
  `Class64_Sub1` moved to `toolkit.opengl.buffer`. `TextureCombinerOp` and
  `Class27_Sub1`–`Class27_Sub4` moved to `graphics.texture`. `Class224` and
  `Class39` moved to `scene.ground` beside `JavaGround`. Original class names
  and annotations are unchanged.

## Pass 5J script calendar helpers and shader/scene moves

- `client/script/ScriptCalendar` owns game time opcodes 6300–6304: elapsed
  minutes, rune day, date-to-rune-day conversion, year lookup and the leap year
  rule (including the pre-1582 and negative-year cases). `Static271` keeps stack
  reads and pointer updates and calls the helpers.
- `Class267` and `Class210` moved to `graphics.shader`, and `Class7` moved to
  `scene.tile`. Original class names and annotations are unchanged.

## Pass 5K script viewport clamps and texture/shader moves

- `client/script/ScriptViewport` owns the viewport default and range clamps
  for opcodes 6200–6202, including the legacy short truncation. `Static271`
  keeps stack reads and pointer updates and calls the helpers.
- `Class6` and `Class6_Sub2` moved to `graphics.texture`, and `Class225` moved
  to `graphics.shader`. Original class names and annotations are unchanged.

## Pass 5L script display option clamps and water texture move

- `client/script/ScriptDisplayOptions` owns the range clamp and fallback rules
  for display option opcodes 6001, 6011, 6016, 6018–6020, 6023–6025, 6027
  and 6031–6033. `Static271` keeps stack reads and pointer updates and calls
  the helpers.
- `Static267` moved to `graphics.texture.water` beside `NativeWaterTexture`.
  Original class names and annotations are unchanged.

## Pass 5M script login screen gates and texture moves

- `client/script/ScriptLogin` owns the login screen state and modal gate rules
  for opcodes 5600, 5603–5605, 6503 and 6509. `Static271` keeps stack reads
  and pointer updates and calls the helpers.
- `OpenGl2DTexture` and `Class4_Sub10` moved to `graphics.texture` beside
  `Class6` and `RectangularTextureGL`. Original class names and annotations
  are unchanged.

## Pass 5N script chat lookups and renderer/scene moves

- `client/script/ScriptChat` owns the bounded chat table lookups and label check
  for opcodes 5003–5004, 5010–5012 and 5018–5019. `Static271` keeps stack reads
  and pointer updates and calls the helpers.
- `Class25` moved to `toolkit.opengl.effect` and `Class4_Sub37` moved to `scene`.
  Original class names and annotations are unchanged.

## Pass 5O world map coordinates and camera/effect moves

- `client/script/ScriptWorldMap` packs plane, x and y for the world map
  opcodes 5212–5213. The world map coordinate unpacking at 5206 and
  5210 reuses `ScriptScene.x` and `ScriptScene.y`; `Static271` keeps stack reads
  and pointer updates.
- `Class3_Sub4` moved to `client.camera` and `Static242` moved to
  `toolkit.opengl.effect`. Original class names and annotations are unchanged.

## Pass 5P quick-chat tables and software drawable queue move

- `client/script/ScriptQuickChat` owns the null-safe quick-chat table lengths
  and character lookups for opcodes 5051–5057 and 5062–5065.
  `Static271` keeps index reads, stack reads and pointer updates.
- `Static404` moved to `graphics.loginscreen` beside `DrawableItem`. Original
  class name and annotations are unchanged.

## Pass 5Q modifier key status and software polygon move

- `client/script/ScriptKeyboard` owns modifier key status for opcodes 5100–5102
  (Shift, Ctrl and Alt). `Static271` keeps stack reads and pointer updates.
- `Static144` moved to `graphics.software`. Original class name and annotations
  are unchanged.

## Pass 5R display option flags and fallback surface move

- `client/script/ScriptDisplayOptions` owns the display option flag checks at
  opcodes 6002–6035. `isTrue` matches `value == 1` and `isNonZero` matches
  `value != 0`. `Static271` keeps stack reads and pointer updates.
- `JavaFallbackSurface` moved to `graphics.software`. Original class name and
  annotations are unchanged.

## Pass 5S interface lookups and billboard state move

- `client/script/ScriptInterface` owns interface title, count, name, trigger and
  packed id helpers for opcodes 6702–6705 and 6707–6717. `Static271` keeps
  stack reads and pointer updates.
- `Class85` moved to `graphics.model.billboard`. Original class name and
  annotations are unchanged.

## Pass 5T world map markers and scene light move

- `client/script/ScriptWorldMap` owns marker count, coordinate and lookup helpers
  for opcodes 5302, 5303 and 5305 beside the packed coordinate helper.
  `Static271` keeps stack reads and pointer updates.
- `Class191` moved to `scene.light`. Original class name and annotations are
  unchanged.

## Pass 5U string opcodes, world map element helpers and scene helper move

- `client/script/ScriptStrings` owns string composition, lowercase, integer text and
  string choice helpers for opcodes 4100, 4101, 4102, 4103, 4106 and 4110.
  `Static271` keeps stack reads and pointer updates.
- `client/script/ScriptWorldMap` owns world map element id, packed coordinate and zoom
  helpers for opcodes 5206, 5210 and 5218. Null elements return -1 or 0 as before.
  `Static271` keeps stack reads and pointer updates.
- `Class243` moved to `scene`. Original class name and annotations are unchanged.

## Pass 5V chat truncation, world map name helpers and world map placement move

- `client/script/ScriptChat` owns chat message null handling and the 80 character
  truncation rule for opcode 5002. `Static271` keeps stack reads and pointer updates.
- `client/script/ScriptWorldMap` owns the world map element name helper for opcode 5207
  and reuses the element id helper for the area id at opcode 5235. Missing elements
  still give an empty name or -1. `Static271` keeps stack reads and pointer updates.
- `Class4_Sub41` moved to `graphics.map.worldmap` beside `WorldMapElement`.
  Original class name and annotations are unchanged.

## Pass 5W world map bounds and mode helpers and scene renderer move

- `client/script/ScriptWorldMap` owns the world map element width and height helpers
  for opcode 5211 and the view mode range check for opcodes 5307 and 5309.
  A missing element still gives width 0 and height 0. `Static271` keeps stack reads
  and pointer updates.
- `Class70`, `Class70_Sub1` and `Class70_Sub2` moved to `scene.render`.
  Original class names and annotations are unchanged.

## Pass 5X script date text, rendered element check and world map category move

- `client/script/ScriptCalendar` owns the rune day date text helper for opcode 4104,
  with the month names kept beside the calendar rules. `Static271` keeps stack reads
  and pointer updates.
- `client/script/ScriptWorldMap` owns the rendered element id check for opcode 5215.
  `Static271` keeps stack reads and pointer updates.
- `Class4_Sub3` moved to `graphics.map.worldmap` beside `WorldMapElement`.
  Original class name and annotations are unchanged.

## Pass 5Y walk animation opcode and login screen entry move

- `client/script/ScriptBasType` owns the walk animation choice for opcode 4600,
  including the first entry rule on a tie and the single animation fallback.
  `Static271` keeps stack reads and pointer updates.
- `client/script/ScriptWorldMap` owns the loaded map check for opcode 5220.
  `Static271` keeps stack reads and pointer updates.
- `Class78` and `Class78_Sub1` moved to `graphics.loginscreen`.
  Original class names and annotations are unchanged.

## Pass 5Z highlighted area opcodes and scene helper move

- `client/script/ScriptWorldMap` owns highlighted area add, remove and check helpers
  for opcodes 5231-5234, including the null table guards. `Static271` keeps stack
  reads and pointer updates.
- `Static73` moved to `scene` beside the other scene helpers. Original name and
  annotations are unchanged.

## Pass 5AA string escaping, long formatting and login entry move

- `client/script/ScriptStrings` owns angle bracket text escaping for opcode 4111
  and grouped long text formatting for opcode 4124. `Class16_Sub1_Sub1.method297`
  and `Class30.method748` delegate to these helpers, so all callers share one copy.
  `Static271` keeps stack reads and pointer updates.
- `Class10` moved to `graphics.loginscreen` beside `Class78` and `Class78_Sub1`.
  Original class name and annotations are unchanged.

## Timing and verification

Keep game state in the tick. Advance visual effects through
`FramePresentation.beginFrame(delta)`, using elapsed time for easing.
Add tests under the matching package in `src/client/src/test/java`.
Run `./gradlew test :compileClientJava` and check defaults and changed
settings in `./gradlew runClient`.
