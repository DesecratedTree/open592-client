# 592 refactor handoff

## Resume here

**HD-21 — server instance and model lighting.** See the
[lighting notes](117HD_PLAN.md#hd-21--server-instances-and-height-aware-lighting)
and [disposable test world](tools/verify/instance/README.md). The login
socket uses Skybox.anInt6723. Only the verifier changes the login port.
Keep the regular JS5 service up on port 43594 during this check.

- 847 tests passed. The isolated server copied Lumbridge and sent a
  dynamic rebuild to a disposable player. The bridge walk at scene base
  6392,6376 exercised blended model selection. A controlled ray one unit
  above a real wall at local 8,43 (top −480) cleared it and one below was
  blocked. No naturally occurring over-wall rays were counted on this
  route. The final 180-frame median/p95/max was 20.03/21.60/22.81 ms.
  The standalone fixture passed with 2,547 shared model snapshots and
  283 skipped atlas uploads across the run.
- Ten activation cycles, rotated dungeon and all three shadow quality
  checks passed. Dungeon lighting brightened 415 pixels and disabling
  HD returned to the baseline with zero drift.
- `build/hd21-all.log` includes the live bridge, stacked planes and
  furnace. The fixed bridge measured 20.01/21.64/22.03 ms and the route
  skipped 1,172 atlas uploads. After adding snapshot sharing and skipping
  unused uniforms, `build/hd21-final.log` passed tests, compilation,
  activation, gameplay, overlays and the server-created instance.
- **Frame spikes remain open.** Normal gameplay median/p95/max was
  20.02/30.46/67.86 ms over 120 frames versus HD-20's 20.02/30.16/65.58.
  Fewer uploads did not produce a measured frame-time improvement. Next,
  capture per-pass timings on slow frames during activation and steady
  gameplay and isolate shadows, water, lighting and post-processing.
  Exact corner crossings and unmeasured geometry retain conservative
  blocking. Models can still replace a light when more than four distinct
  sources compete.

**HD-20 — crowded zones, instances and occlusion.** See the
[HD plan](117HD_PLAN.md#hd-20--crowded-lighting-and-instance-rebuilds).
Terrain and water blend neighboring lights using the receiver's visibility
mask. Model selection still uses the origin zone. Native lamps take
precedence over nearby decorative duplicates. Instance rebuilds discard
old slots. The shared map loader uses the copied light's destination
plane and height, including outside HD.

- `build/hd20-full.log` passed 843 tests, compilation, ten activation
  cycles, instance, shadow, bridge and gameplay checks. The GPU rendered
  identical pixels with and without a duplicate lamp. Adjacent crowded
  pixels gained 19/17 red. Open/closed/open wall gain was 31/0/31 across
  the wall and 108 throughout on the near side.
- `checkHdInstance` loaded a dungeon chunk with three native lights in
  four rotations and an upstairs copy. The camera crossed tiles 54–57
  and returned to 55. This uses the client's instance rebuild at login.
  The shadow check found 544 brighter pixels and zero drift after disable.
- Live disposable Lumbridge routes exercised crowded and overlapping
  lights through a base change and stacked bridges. The furnace gained
  433 warm pixels. The fixed bridge median/p95 was 20.07/21.37 ms,
  gameplay 20.02/30.16 ms. HD and restored overlays passed.
- Next, walk a server-created instance, profile frame spikes and compare
  model lighting across zone edges. Walls still use tile collision flags,
  so low walls and elevated lights need height-aware visibility checks.

**HD-19 — zone lighting and walls.** See [the HD plan](117HD_PLAN.md).
Keep the current 592 IDs. The rolling grid selects four lights per 8×8
zone. Projectile collision flags approximate wall visibility at tile level.
Older GL contexts retain per-plane uniforms.

- 838 tests passed. Across a zone boundary the GPU red-channel gain was
  31/0/31 with the wall open/closed/open and 108 throughout on the near
  side. Ten activation cycles, dungeon shadows and the live Lumbridge
  bridge checks passed. The dungeon sampled 18 lit zones and 79 blocked
  paths. Fixed bridge median/p95 was 19.98/21.30 ms at the frame cap.
  The final Gradle run passed compilation, tests, activation, Phase 5
  fixtures and both GPU and HD gameplay sweeps including overlay checks.
- NPC menu action 22 now uses the local server's OPNPCT packet (34).
  A live cast showed caster 129, target 131 and 7 damage. The check
  expected Air Strike and failed. The verifier now selects Fire Blast
  explicitly. Its retry could not reach a wandering target. The user
  confirmed manual testing. Automated combat remains unverified.
- For future automated combat use a stationary adjacent target
  and verify the selected spell before casting. See the opt-in instructions
  in the plan. Run desktop checks serially.

**HD-18 — object and effect lighting.** See [the HD plan](117HD_PLAN.md#hd-18--object-and-spell-lights).
The Lumbridge inventory in `build/hd18-locs.log` identified 14 object
definitions. Spell IDs come from the local 592 server's `ModernSpellScript`.
Keep the four-slot shader budget and independent light switch.

- `HdEmitters` reads wall decorations, locations, actor graphics, positioned
  effects and moving projectile coordinates. `HdLightSelection` handles
  contention, duplicate origins, retention and time-based fades. Snapshot
  state belongs to the render thread and clears on discontinuities.
- `build/hd18-final.log` passed the desktop tasks including ten activation
  cycles, dungeon shadows, HD/GPU gameplay, overlays and fixtures. The
  aggregate build failed on a unit-test call signature. After correcting
  the test, `build/hd18-tests.log` passed client compilation and 829 tests.
  Fire Strike warmed 4,038 pixels on the left and 3,993 on the right before
  expiring. The effect was injected in the live client without combat.
  The base change passed all 17,485 bank and parapet samples. At the north
  bank the cumulative counts were 8,681 contested plane selections, 4,887
  object slots, 70 effect slots and 386 partially faded slots.
- `build/hd18-crossing.log` passed the tightened bridge verifier. Compare
  `hd-fire-strike-left.png` and `hd-fire-strike-right.png` in `build/hd-verify`
  (4,042 and 4,021 warmer pixels). Compare `hd-bridge-north-west.png` with
  `hd-furnace-off.png` on the floor between the furnace and barrels. The
  sample excludes the smith and grate, with 489/510 warmer pixels. The
  fixed view measured median/p95 20.01/21.08 ms at the frame cap.

**HD-16 and HD-17.** See [the HD plan](117HD_PLAN.md#hd-16--reflection-culling-elevations-and-moving-models).
The fixed view at 3247,3226 fell from 185 to about 135 mirror submissions
per capture including animated poses. The northern crossing at 3235,3261
passed in game with source planes 0/1/2. The OpenGL fixture verified both
reflection slots. Lumbridge itself used one water height.

- **Lighting.** Point lights follow shadows by default and can now be
  controlled independently. Terrain and water share per-plane selections.
  Rank from the local player during play and the camera for login views.
  Keep model assignments native. Local terrain light uses the texture
  before baked shade. Preserve the native additive mesh for direct diffuse.
- **Regression check.** Light submission counts alone missed identical
  screenshots. The original left torch lands behind a cage and login panel.
  Use the second camera in `checkHdShadows`. With shadows off, 601 pixels
  on the right brightened by at least two red-channel levels at 100% versus
  0% (`build/hd17-wall.log`). A repeat measured 464. The off baseline
  restored with zero drift.
- **Verification.** `build/hd17-sweep.log` covers the live bridge route,
  GPU gameplay, wheel controls and overlay restoration. All 17,485 sampled
  bank and parapet pixels stayed within tolerance. After refining the
  lighting, `build/hd17-final.log` covers 824 tests, client compilation,
  ten activation cycles, the dungeon, fixtures and HD gameplay. Terrain
  and model fixtures each changed 2,603 pixels with zero far-sample delta.

**HD-15 — static scene shadows, planar reflections, bridge links and GPU Alt-scroll.**
See [HD-15](117HD_PLAN.md#hd-15--static-scenery-planar-reflections-and-gpu-distance).
Use a single Gradle invocation with `-I tools/verify/phase5.gradle`.
The desktop tasks require OpenGL and the localhost 592 server. Keep the
viewport at 856×529 for the bridge comparison.

- `HdStaticScene` selects opaque static walls and scenery in the 20-tile
  window at native visibility selection. Keep roof masks and existing model
  ownership for partially visible locations. Only four hidden meshes may
  prewarm per collection. Do not retain references across scene changes.
- HD-16 supersedes the original single-height mirror. Underwater pass
  changes still invalidate the resolve and mirror. The ground below the
  surface limits refraction near shore.
- GPU Alt-scroll writes the plugin's tile radius through ConfigManager,
  then frame presentation eases projection and visibility together.
  Alt+Ctrl remains zoom. Vanilla fog is independent. `hd15-gpu.log`
  confirmed 30 → 26 → 30 with vanilla 140. Its activation check counted
  three snapshots after adding a fourth case. Each check now verifies
  its own count and the shallow-floor case has its own capture.
- `build/hd15-final.log` passed 816 tests and ten activation cycles.
  The GPU fixture recorded 5,193 offscreen reflection pixels, 4,031
  refracted pixels over deep water and zero shifts over the shallow floor.
  The localhost bridge walk changed base X from 3168 to 3208 and backtracked
  to 3247,3226. Zero of 17,485 sampled bank/parapet pixels exceeded tolerance.
  The final sample logged earlyShadows=59670, hiddenMirrors=60176,
  linkedTiles=42060, underwaterTransitions=2350 and stale=0. Counters are
  cumulative draws and pass changes, not unique objects or player dives.
  Three linked levels were tested synthetically. The live route covers
  Lumbridge's bridge and native underwater rendering.
- Final serial run succeeded in 5m 27s with `test :compileClientJava
  checkHdActivation checkHdBridge checkGpuGameplay checkHdGameplay
  checkHdShadows checkPhaseFiveFixture`. Alt-scroll again passed
  30 → 26 → 30, vanilla 140. All overlay probes and shutdown checks passed.
  Dungeon Performance, Balanced and High each drew 85 casters with no
  drops, stale draws or restored drift. The shore fixture restored all
  baseline pixels and recovered from software mode.

**HD-10/11/12 follow-up — bridge continuity, camera culling and water.**
See [implementation and next steps](117HD_PLAN.md#hd-10-through-hd-12--region-shifts-offscreen-shadows-and-water).
Run the desktop checks serially. Parallel Gradle invocations can rebuild
client classes under a running verifier. That happened in `hd14-final.log`
and caused class-loading errors during shutdown.

- `build/hd14-bridge2.log` passed the localhost walk from the courtyard
  across Lumbridge bridge and back. At tile 3247,3226 the scene base X
  changed from 3168 to 3208. Compare `build/hd-verify/hd-bridge-before.png`
  and `hd-bridge-after.png`. The two riverbank patches had zero pixels
  outside a two-level per-channel tolerance. One of 4,160 parapet pixels
  exceeded it. The route now includes those comparisons with allowance
  for crossing NPCs. Keep the 856×529 default camera for those probes.
- The walk recorded 14,964 offscreen model range replays and zero stale
  draws. Only resident opaque models reaching GlModel.render qualify.
  Earlier scene culls and never-uploaded objects still need separate work.
- The water snapshot is world-only and precedes the first depth-water draw.
  It cannot include geometry drawn later. Depth and colour attachments
  must match the source, with matching read/draw buffers. Keep the sky
  fallback for misses, unsupported targets and flat water.
- `build/hd14-route-final.log` passed 811 tests and the render fixture
  (4,031 refracted pixels, 42 reflected wall pixels, both terrain origins
  and plane changes, ten toggles). The final bridge walk repeated the
  base change, with 2,077 snapshots for 2,077 water draws, 15,126
  offscreen draws and zero stale draws. The bank checks changed
  0/2,925 and 1,325/10,400 pixels. A goblin was present on the second
  bank only in the first image. The unobstructed 7,250 pixels were
  within tolerance. The parapet changed 1/4,160. The HD gameplay sweep,
  full camera turn, overlay probes and clean shutdown also passed.
- `build/hd14-serial.log` passed the GPU/HD sweep, shadow and shore
  checks, including clean shutdown. All three dungeon budgets drew 87
  casters with zero stale draws, drops or restored drift. HD off matched
  the baseline exactly. Software fallback and GL recovery passed.
- Next, test earlier scene culling with a fixed shadow receiver and
  stacked bridge planes. Check underwater transitions and models that
  render too late for the current water snapshot.

**HD-10 multi-material blending and moving GPU terrain — gameplay verified.**
Keep native layer keys, vertex ownership and draw order. The old overlay sort
bit is gone. Texture coordinate 1 now carries the role and sorted owner rank.
`terrain.vert` computes current and cumulative material membership per corner,
and `terrain.frag` converts normalized shares to source-over alpha. This covers
same-role and shared-role opaque materials. Missing owners and unsupported
effects retain native alpha. See [HD-10 follow-up](117HD_PLAN.md#hd-10-follow-up--multi-material-ground).

`GpuTerrain.layerDirty` compares the ordered contributing tiles per material
inside a changed 16×16 zone. Unchanged layers can keep drawing the packed
buffer during movement. `build/hd13-play.log` passed 810 tests, compile,
`checkGpuGameplay` and `checkHdGameplay` on localhost. Lumbridge walk,
camera rotation, GPU toggles, HD and overlay pixel probes passed.
The GPU sweep grew from 126 to 4,325 nonempty layer reuses, ending at
37,965 zone reuses, 5,645 zone rebuilds and 7,525 zone uploads. These are
counters across the sweep, not a frame-time comparison. The runs overlapped
other GL tests. Repeat uncapped timings in isolation.

`build/hd13-activation.log` passed 10 toggles and 82,080 RGB triangle samples
(three role cases × six orders × 4,560 interior pixels, tolerance two per
channel). An earlier fixture ran the RGB draws between reference grass and
gravel and broke the gravel comparison. The RGB check now runs before both,
with a clear and lighting reset. The combined rerun in
`build/hd13-final.log` passed test, compile, activation, `checkHdShadows`
and `checkPhaseFiveFixture`. All three dungeon budgets drew 85 casters
with zero stale draws or drops. Restored drift was zero. The shore check
restored the baseline exactly and recovered after switching to software
and back to OpenGL.

**Next** — capture the same bridge and grass/path seam across a scene rebase,
including a native-effect boundary. Native grass and dirt variants remain
until authorized artwork is available. Test lower-end GL varying limits.
See [next passes](117HD_PLAN.md#next-passes) for shadows and water.

**Earlier HD-10 ground corner role pass (superseded above).**
`HdGroundRoles` records per-corner overlay/underlay roles from Terrain,
uploads one role float per vertex as texture coordinate 1, and keeps native
layer keys, owner selection and triangle base selection unchanged. Mixed
triangles normalize underlay layers by underlay share, overlay layers by
overlay share, then apply upstream `clamp(2O - 1, 0, 1)`; single-role
triangles keep the native layer weight. Layers shared by both roles fall
back to native alpha. `HdRenderer.drawSummary()` now reports `roleLayers`
and `overlayLayers`. `build/hd12-roles-gameplay4.log` passed
`checkHdGameplay` (Balanced `roleLayers=2282 overlayLayers=815`);
`build/hd12-roles-gpu2.log` passed `checkGpuGameplay` (Balanced
`roleLayers=13024 overlayLayers=4629`); `build/hd12-roles-shadows5.log`
passed `checkHdShadows` with `roleLayers=20` and zero restored drift;
`build/hd12-roles-activation2.log` passed ten activation cycles. Unit tests
and compile passed. An earlier role-in-layer-key version caused dark streaks
on Lumbridge pathways by changing vertex owner selection; the final form
records role per corner and preserves native ownership, and the replaced
screenshots show no streaks.

**HD-10 ground UV scale parity verified in game.**
`build/hd11-terrain-scale-shadows2.log` passed `checkHdShadows` with
`scaled=20`/`terrainDraws=20` in the dungeon crypt for PERFORMANCE and
BALANCED, and `22`/`22` for HIGH. `build/hd11-terrain-scale-gameplay.log`
and `build/hd11-terrain-scale-gpu.log` passed the full HD and GPU gameplay
sweeps with grass/dirt variation and native layer scales (HD Balanced
`varied=1162 scaled=664`; GPU Balanced `varied=1148 scaled=820`). The GPU
run kept partial zone rebuilds and stationary packed draws
(`zonesReused=49315 zonesRebuilt=7035` after movement; 78,527 ns native
versus 8,094 ns cached submit). `HdTerrainMaterial.uvScale` now feeds the
`terrainUvScale` uniform from `GlGroundLayer.textureScale`, so mapped
materials and grass/dirt variants use native area scales such as 256 and
192 instead of a fixed 128. `scaled` appears in `drawSummary`.
`build/hd11-terrain-scale-activation.log` passed ten activation cycles and
unit tests passed. Corner roles and separate weights are covered by the
newer entry above; upstream grass/dirt images are not CC0 and
unlock-framerate p95 stays open.

**HD-11 shadow and lighting crowd checks verified.**
`build/hd11-shadows-second.log` passed `checkHdShadows` at dungeon base
3560,9728: PERFORMANCE/BALANCED/HIGH each had 85 casters, zero skipped/stale
casters and zero budget drops, 1 light with 140 lit model draws, and zero
pixel drift after restoring HD off. `build/hd11-gameplay-third.log` and
`build/hd11-gpu-gameplay.log` passed `checkHdGameplay` and `checkGpuGameplay`
with the new crowd budget sweep: Balanced kept 217–249 casters, PERFORMANCE
capped at 128 with expected budget drops and no stale casters, and HIGH after
settle kept 217–251 casters with budget 1024 and no new drops. The rotation
sweep now checks `stale=0` / `stalePositions=0` because intentional budget
drops accumulate; both runs still saw native lights (2 in HD, 1–2 in GPU)
and clean shutdown. Next: measure moving-actor and offscreen-building caster
changes, then add an independent light-space caster list if needed and cutout
shadows for verified alpha-tested materials. See
[HD-11 section](117HD_PLAN.md#hd-11-shadow-and-lighting-crowd-checks).

**GPU packed stationary zone draws verified.**
`build/gpu-hd10-live.log` passed `checkGpuGameplay` with both plugins:
overlay probes, walk and full rotation, `GPU gameplay passed`, `HD gameplay
sweep passed`, `Phase 5 checks passed`, clean shutdown and released canvas
listeners. Terrain zones went from 0 reused / 245 rebuilt / 118 uploads
before movement to 33,337 reused / 5,275 rebuilt / 11,422 uploads after.
Stationary terrain submit was 100.57 µs native vs 18.67 µs cached across
670 passes (per-zone draws cost more at rest; movement uploads are partial).
Grass and dirt now use upstream three-entry group selection and three-view
vertex blending; dirt keeps 0.13/18 gloss and 0.50 normal strength, grass
stays matte. `build/gpu-hd10-units.log` passed the full test suite,
`:compileClientJava` and `checkHdActivation` (10 cycles, 9,216 ground pixels).
Stationary frames now pack cached zone bytes into one buffer per layer and
draw once per layer; moving frames keep partial zone uploads. In
`build/gpu-hd11-merged2-live.log` stationary submit was 92.20 µs native vs
9.84 µs cached across 665 passes (was 18.67 µs per-zone), p95 20.81 ms,
game-on p95 21.58 ms with the full walk/rotation and all overlay/HD checks
passing. `mergedUploads=296` before and `3531` after movement;
`zonesReused=45575 zonesRebuilt=6463`. `build/gpu-hd11-units.log` passed
full tests and compile. Unlock-framerate p95 and larger-zone/multi-draw tests stay open. See
[GPU limitations](CLIENT_FEATURES.md#gpu-opt-in).

See [HD-9 verification](117HD_PLAN.md#hd-9-verification) and
[next passes](117HD_PLAN.md#next-passes). `build/hd-live8.log` passed
741 shadow passes without a stale or over-budget draw. Both gameplay
overlay checks passed. `build/gpu-live1.log` passed the GPU plugin toggle,
MSAA context reloads, the walk, camera rotation with HD and GPU together
and the return to stock. The stationary scene reused 845 terrain lists
after five builds. `build/gpu-live2.log` passed both launchers and the
shoreline rollback check. The first resident-buffer comparison in
`build/gpu-live3.log` averaged 92.94 µs native vs 7.95 µs cached per ground
pass with the frame cap held constant. See [measurement scope](117HD_PLAN.md#gpu-integration-and-measurements).
GPU is opt-in and can run with 117 HD. Run
`./gradlew -I tools/verify/phase5.gradle checkGpuGameplay` on an authorized
local test world for both plugins. Inspect `vboUploads`, `budgetDrops`,
`outsideShadow` and `stale`. Use the built-in 592 render loop and preserve
the native path when both plugins are disabled.

### HD-8 gameplay baseline
The user authorized disposable local characters. The opt-in Gradle task
`checkHdGameplay` in tools/verify/phase5.gradle creates one on loopback
per invocation, confirms default appearance, walks and rotates 360°.
It is separate from the title checks. Run only against a disposable local
test world. Each run overwrites build/hd-verify/game-*.png.
The first state 30 sweep passed at base 3168,3168 with 902 skipped draws
in 601 shadow passes (build/hd-live3.log). Replaying before terrain upload
reduced this to 413 stale draws in 714 passes with zero budget drops on a
walk and turn (build/hd-live5.log). Game frame times for 120 samples were
20.22/29.53 ms median/p95 off and 20.75/29.47 ms on. The same run passed
tests, 10 GL cycles, 9,216 ground pixels, the overlay test with bound sampler,
unpack buffer and transparent gaps, and the fixed shore with no off drift.
HD-9 moved replay before scene uploads, added opaque untextured casters
and retained dynamic positions. Check staleTerrain, stalePositions,
budgetDrops, streamed and solids on future sweeps.

### Earlier HD-8 checkpoints

**HD-8 shoreline shading and frame-time evidence.** The title shoreline
fixture water is material 669, effect 4, coordinates 3 and reaches the HD
water shader. Its ripples looked flat from the overhead camera, so `water.frag`
now lights the procedural ripple slopes from the sun azimuth for non-flat
water; flat water keeps its constant tint. `build/hd8-crest.log` passed the
fixture check with visible ripple shading in `build/hd-verify/hd8-shore.png`.
`FrameTiming` samples frame intervals from `FrameHook` and `PhaseFiveCheck`
logs median/p95 frame time on the fixed shore scene (856x529, 120 frames after
30 warmup frames): HD off 5.56 / 9.16 ms, HD on 5.23 / 8.01 ms
(build/hd8-frametime.log, RTX 4070, GL 4.6, GLSL 4.60). These are title-scene
numbers, not gameplay frame times.

**HD-8 shadow and lighting follow-up.** The 1024² world-aligned shadow
map uses nine filtered depth comparisons on both terrain and models.
Camera-motion and scene-base tests passed. Recheck with moving actors as
the renderer still retains previous-frame casters. Gravel, dirt, concrete
and rock use pinned gloss and strength settings. Grass stays matte.
All 778 tests passed (build/hd8-units.log). The GPU and shoreline checks
passed (build/hd8-light.log) with 46 water draws and no disabled drift.
Vanilla and RuneLite exited cleanly. The second scene at 3560,9728 had
24 water draws (651/4/3) and zero disabled drift. Its cumulative shadowSkipped
reached 4,117 over 24 passes. Check caster budget and streaming-buffer
revisions there if movement still causes popping.

**HD-8 desktop checks passed. Gameplay verification remains open.**
See [terrain and water review](117HD_PLAN.md#hd-8-terrain-and-water-review).
The JS5 verifier now records all 109 referenced overlay and underlay materials.
Grass and dirt interpolate native variants per vertex. Two gravel overlays
use upstream's coverage curve. Full upstream parity still requires the
actual grass and dirt images and separate overlay flags at triangle corners.

The water shader uses independent 28/24/21 second waves and a 50 second flow.
The desktop fixture loads a fixed shore at base 3736,2768. The scene drew
669/4/3 (material, effect, coordinates). No obvious plaid was visible in
build/hd-verify/hd8-shore.png. The title map has a visible edge at left.
Both this scene and the RuneLite scene at 2600,3248 restored the original
image with zero changed pixels. See build/hd8-settle.log. The local JS5
server was accessible outside the sandbox. No login was attempted.

**Next for HD-8.** In an authorized state 30 session, enable Water explicitly.
Revisit the reported shoreline. Record camera pitch, yaw and location with
HdController.drawSummary() on the client thread. Check waterDraws, flatWater
and waterId/effect/coords before attributing any pattern to this shader.
Compare a bridge, rotated view, region reload, underwater transition and
moving casters. Check grass/dirt boundaries, tooltips, overlays and matched
frame times. Test snow at base 2848,3672 if it appears. Its specular-only
terrain stayed native during review. The verifier now expects identical
pixels for that specific case.

Run `.\gradlew.bat -I tools/verify/phase5.gradle test :compileClientJava checkHdActivation`
for desktop checks independent of the server. This catches the shadow
framebuffer activation regression and validates water and ground pixels.
The renderer retains 592 layer coverage. See the [HD-6 review](117HD_PLAN.md#hd-6-review).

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
  temporary home. Cursor defaults on and tweening defaults off; RuneLite's
  Animation Smoothing plugin enables per-animation smoothing. Changed values reload and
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

## Menu Entry Swapper follow-up

- [x] Ported the [upstream rules and configuration](https://github.com/runelite/runelite/tree/188cf9ea33a66a2e47582f8c0ff746c28b57e7a9/runelite-client/src/main/java/net/runelite/client/plugins/menuentryswapper)
  with original notices. See [the feature guide](CLIENT_FEATURES.md) for
  the flat Shift menu, custom preferences and 592 limitations.
- [x] Java 8 compilation and 612 tests passed. The opt-in desktop check
  discovered the plugin, enabled it in the isolated shell, dispatched Bank
  instead of Talk-to for simulated NPC index 31000, consumed the click locally
  and restored the enable setting. Both launch modes shut down cleanly.
  The RuneLite renderer and inventory checks passed. See `build/mes-live.log`.
- [ ] No authenticated session was available. Verify a live bank interaction,
  Shift deposits and withdrawals, and customized item actions after a restart.
