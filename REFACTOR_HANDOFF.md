# 592 refactor handoff

## Resume here

**6A–6E implementation and login-screen verification complete.** Resume with
an authorized state 30 session. Check menu hover and shift-click selection,
cursor commands and the interface toggle alongside the pending 5AI checks.
See the [dependency inventory](PHASE_6.md). The 5AI authenticated gameplay
check below remains open.

- Start with `git status -sb`, `git diff --stat` and `git diff --cached --stat`.
  The work is on main and was already extensively staged at HEAD `716706b28`.
  The index includes unrelated RuneLite work. Preserve it. Stage only the files
  you edited. The user owns commits and pushes.
- Read [AGENTS.md](AGENTS.md), [Phase 5](PHASE_5.md) and
  [the ownership guide](CLIENT_FEATURES.md). Paths below are relative to
  `src/client/src/main/java/com/jagex/game/runetek5`. Tests mirror that tree.
  Follow [634's package boundaries](https://github.com/2011Scape/634-client/tree/50152f5f6ecd3ffa2f93ef8205de66c867b3337e/src/commonMain/kotlin/com/jagex/game/runetek5).
  Keep 592 behavior, original member names, annotations, wire formats and JNI names.
- Run `./gradlew test :compileClientJava` on JDK 8. On this Windows machine use
  `$env:JAVA_HOME="$HOME/.jdks/liberica-1.8.0_514"` and `.\gradlew.bat test :compileClientJava`.
  Check XML totals in `build/test-results/test`, then `git diff --cached --check`
  and `git ls-files -u`. Compare original annotations by owner, name and descriptor
  across files, since moving a member changes its source path.
- For the 5AI and Phase 6 desktop checks, run the following on a desktop with JDK 8,
  OpenGL support and a matching local JS5 listener on 127.0.0.1 port 43594.
  This opt-in task launches each client with its own home under build/phase5.
  The native cache can still be shared. No login credentials are used.

    `.\gradlew.bat -I tools/verify/phase5.gradle test :compileClientJava verifyPhaseFive --rerun-tasks`

## Phase 5 checkpoints

5A–5AA are represented in the staged tree. The baseline was 261 deob files,
167 remained after 5AG and 159 remain after 5AH. At 5AH, 112 client classes
directly reference 141 distinct deob types. The package splits increased
the number of files importing shared globals. See [the Phase 6 inventory](PHASE_6.md) for selected field and lookup counts.

- [x] **5AB** Restored `client!nr` month names and date formatting metadata.
  `MenuEventHook.postOptionClicked` now reports consumption. `GlFramebuffer.method3617`
  returns before vanilla side effects. `DeobCallSiteTest` covers consumed,
  unconsumed, unknown and inactive clicks. Java 8 passed 552 tests, zero skips.
- [x] **5AC** `client/script/ClientScriptEngine` routes hooks, interface on-load
  and triggers into `client/script/opcode/ScriptInterpreter`. `ScriptState`
  holds the only stacks and frames. `ScriptErrors` formats failure context.
  `ScriptInterpreterTest` covers nested calls, argument order, limits, arrays
  and reset after failure. Java 8 passed 556 tests, zero skips.
- [x] **5AD** `OpcodeDispatcher` routes extended commands to 34 family handlers.
  `OpcodeDispatcherTest` exercises component selection, hook arguments, recursion
  limits, mode guards and unsupported commands. All 557 numeric command comparisons
  matched the pre-extraction inventory, including repeated values. All 31 original
  `client!nr` member annotations match HEAD.
- [x] **5AE** `InboundPackets` owns the tick budget, framing and error paths.
  `ServerPacketDispatcher` preserves all 110 routes in order. Payloads live in
  12 family classes, `ClientScriptPacket` and `PlayerMenuPacket`. Compared 90
  family bodies with the pre-split code. `InboundPacketsTest` covers fragmented
  history, reversed hook arguments, reconnect handoff and the 100-read cap.
  Java 8 passed 564 tests, zero skips.
- [x] **5AF** `MouseEventBuffer` owns the two tick queues under the mouse
  manager lock. `MouseInput` uses AWT button names. `MenuSelection` owns
  priority, hit testing and deferred selection. `MenuActionDispatcher` checks
  consumption before vanilla actions. The original entry points delegate.
  Java 8 passed 569 tests, zero skips, including queue order, pointer timing,
  popup consumption, listener detach, stable action order and both row layouts.
- [x] **5AG** `WorldMapAreaDecoder` reads full regions, partial chunks and
  multi-location tiles. `WorldMapUnderlays` owns the rolling colour calculation.
  `SceneTileEntities` removes temporary links, rebuilds masks and selects the
  overhead sprite owner. Java 8 passed 575 tests with zero skips, including
  map edges, layer colours, clipping, removal and stacking ties. Matched
  software/OpenGL views still need an authenticated session.
- [x] **5AH NPC updates** Both routes pass the dispatched buffer to
  `network/packet/NpcUpdates`. It owns retained movement, additions, masks,
  the two work lists, despawns and validation. Annotated legacy delegates
  still accept the global buffer. Java 8 passed 579 tests, zero skips.
- [x] **5AH packages** Moved eight cohesive types. The reflective wheel factory
  now resolves `client.input.mouse.Class14_Sub1`. Separated camera return,
  lighting, wall occlusion, menu labels, paired sorting and JS5 compression.
  All 29 time consumers share `core.time.Class168.now()`. The applet bridge
  and array helpers moved to client/window and core/datastruct. The frame
  clock and tick accounting are unchanged.
- [x] **5AH inventory** The [per-class audit](PHASE_5_INVENTORY.md)
  records caller counts, sample users, fields and initialization constraints.
  All 13 JNI types retain their binary names.
- [x] **5AI automated verification** All 590 Java 8 tests passed with
  zero skips. Compared the complete runetek5 annotation lists with HEAD
  including duplicates. All 9,377 original members and 475 classes match.
  Both vanilla and RuneLite reached state 10 and reported clean shutdown.
  On RuneLite's client thread, interface 149 component 0 was loaded from
  cache, toggled, read back and restored via opcodes 2003 and 2504.
  Switching to software and back to OpenGL kept the client at state 10.
  The [verification task](tools/verify/phase5.gradle) repeats these checks.
- [ ] **5AI authenticated gameplay** No authorized test account was supplied.
  In state 30 check inventory actions, consumed menu clicks and NPC movement,
  then compare the same map area, zoom and camera on both renderers.
  Record the result here before declaring full gameplay parity.

## Phase 6 – Prepare for new features

| Pass | Change | Completion evidence |
| --- | --- | --- |
| 6A | Map dependencies from built-in features and RuneLite to remaining globals. Pick the highest-use reads for named accessors. | A caller inventory and tests for default and unavailable state. |
| 6B | Consolidate read access to player, scene and interface state around existing game-thread owners. | Migrate one caller at a time. Confirm unchanged coordinates, slots, entity indices and event order. |
| 6C | Centralize feature registration, preference loading and console routing around `ClientFeatures`. | Round-trip settings in a temporary home. Check stock defaults, disabled values and unknown command forwarding. |
| 6D | Document and test input, tick, frame and shutdown extension points. Keep presentation in `FramePresentation`, accounting in `TickBatch` and clock publication in `ClientFrameClock`. | Test catch-up ticks, frame resets, focus changes and listener cleanup in both clients. |
| 6E | Migrate one existing feature end to end as an example, then update the ownership guide. | No duplicate state or behavior changes at defaults. Repeat builds, both renderers, login, gameplay and shutdown checks. |

### Phase 6 checkpoints

- [x] **6A** Recorded the 5AI caller baseline and centralized held keys, menu
  traversal and shift-click state. Java 8 `test :compileClientJava` passed
  with 591 tests, including the detached keyboard and menu adapter checks.

- [x] **6B** Moved live scene, entity, interface and game-state reads behind
  named accessors. Java 8 `test :compileClientJava` passed with 593 tests.
  Added RuneLite coordinate and logout coverage and cached group and slot checks.

- [x] **6C** Registered preference callbacks and local command handlers in
  `ClientFeatures.BuiltIn`. Camera, cursor and tweening round-trip through a
  temporary home. Cursor and tweening default on. Disabled values reload and
  FPS visibility stays session-local. Console tests verify the fallback receives
  the original command and generated flag. No live commands were sent.
- [x] **6A–6C verification** Java 8 `test :compileClientJava` passed with 595
  tests and no failures, errors or skips. The opt-in `verifyPhaseFive` task
  passed for vanilla and RuneLite at state 10 with clean shutdown in both.
  RuneLite restored inventory visibility and switched to software and back
  to OpenGL at 140% zoom and fog. See `build/phase6-final.log` locally.
  The 5AI authenticated gameplay check remains open.

- [x] **6D** Centralized canvas input lifetime and cleanup, including resize
  listeners. Preference saving now follows the single-owner shutdown guard.
  Tested four catch-up ticks, one draw and focus reset. All 598 tests passed.
  Both clients retained the pacer, resumed ticks after focus and released
  canvas listeners on shutdown. RuneLite passed both renderer replacements.
  Local log `build/6d-live.log`.

- [x] **6E implementation** Moved custom cursor commands, script preference
  updates, menu lookup and canvas application into their feature packages.
  Added the [worked example](CLIENT_FEATURES.md). All 602 tests passed,
  including temporary-home reload, opcodes 6028 and 6128, selection priority,
  the one-pixel hover boundary, missing sprites and reset suppression.

- [x] **6E desktop verification** The full Java 8 build, 602 tests and both
  launch modes passed with `--rerun-tasks` in `build/6e-live.log`. Both clients
  reached state 10, retained the pacer after focus changes, resumed ticks and
  released their canvas listeners at clean shutdown. RuneLite installed a JS5
  cursor and restored the system cursor, restored inventory visibility and
  switched to software and back to OpenGL at 140% zoom and fog.
- [ ] **6E authenticated gameplay** No test account was available. In state 30
  compare default and shift-click cursor selection, open-menu row edges and
  interface cursor changes before and after switching renderers. Verify the
  saved switch on restart and restore the original setting.

## NPC Indicators follow-up

- [x] Shift + right-click now offers Tag and Tag-All on 592 NPC Examine (1003).
  Single tags use the NPC index. Tag-All edits the configured name list.
  NPC tag actions use RUNELITE_NPC so Item Highlights ignores them.
  Ground item Examine is 1009. Opcode 1008 belongs to the world map.
- [x] Java 8 `test :compileClientJava` passed with 605 tests. NpcShiftTagTest
  drives the keyboard recorder, menu builder, event bus and plugin with a
  test NPC, including releasing Shift before selecting the option.
- [ ] In an authenticated session, Shift + right-click one of two same-name
  NPCs. Verify Tag highlights just that NPC and Tag-All highlights both.
  Check both removal actions and that nearby ground items remain unchanged.

## Inventory Grid follow-up

- [x] The overlay reads the active 592 component drag through
  `GameClient.getInventoryDragSlots()`. Interface 149 script 1613 creates two
  layers of 28 children. The grid follows their canvas bounds and uses the
  live pointer. The plugin remains opt-in.
- [x] Java 8 compilation and 605 tests passed. A local login-screen probe
  loaded the inventory script and rendered the plugin into an offscreen image
  with a simulated drag in software and OpenGL modes. All 28 slot centers
  painted and the gap stayed clear. Local log `build/inventory-render.log`.
- [ ] With an authenticated session, drag a backpack item in fixed and
  resizable modes and verify the hover follows the pointer through release.
