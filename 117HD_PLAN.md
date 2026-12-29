# 117 HD for open592

**HD-9 moving shadows and overlay isolation verified in Lumbridge.**
The gameplay verifier enters state 30, walks and turns through 360°.
The first GPU integration pass also passed with both plugins active.
Keep both plugins opt-in. See [current verification](#hd-9-verification)
for the reproducible checks, feature gaps and upcoming work.

Pinned upstream: [117HD/RLHD](https://github.com/117HD/RLHD) commit
`7084736a64b3c768eb6e7a3de838623fce6366f6` (2026-12-25). Upstream is BSD 2-Clause
with separate terms for third-party assets. The GLSL is local. The eight
CC0 images used since HD-7 are listed in [the notices](THIRD_PARTY_NOTICES.md).

## Architecture and source references

- Review [RLHD](https://github.com/117HD/RLHD), its [entry point](https://github.com/117HD/RLHD/blob/master/src/main/java/rs117/hd/HdPlugin.java)
  and [build](https://github.com/117HD/RLHD/blob/master/build.gradle). Upstream installs
  GPU flags and DrawCallbacks on RuneLite. This client exposes Java2D overlay callbacks
  through ShellCallbacks and lacks that geometry API. Port shader logic, settings and
  data selectively behind a 592 adapter. Avoid importing a second RuneLite client.
- [build.gradle](build.gradle) already supplies LWJGL 3 and lwjgl3-awt.
  [GlContext](src/client/src/main/java/jaggl/GlContext.java) owns the canvas and
  context. Use the existing current context and swap. Preserve compatibility
  functions used by jaggl. macOS currently requests legacy GL 2.1, so capability
  checks must allow a clean unsupported result.
- Put the disabled-by-default plugin and config in
  `src/runelite/src/main/java/net/runelite/client/plugins/hd` for PluginManager
  discovery. Package GLSL and approved data under the matching resources path.
  Use a small settings/status contract through `com.GameClient` and
  `client.runelite.DeobGameClient`. Keep GL resources in `client.render.hd`
  under `com.jagex.game.runetek5`. These are proposed additions.
- In [Skybox.method5247](src/client/src/main/java/com/jagex/game/runetek5/Skybox.java),
  trace camera setup, Class62.method1610, CubeMapSpecularEffect.method2701
  and OverlayCompositor.composeScene. Complete world effects before scene overlays,
  overheads and interfaces. Preserve native picking, culling, animation and frame timing.
  Leave FramePresentation, ClientFrameClock and tick accounting in charge.
- Trace `scene.ground.GlGround` and `cache.node.GlGroundLayer` for terrain,
  `graphics.model.GlModel` for meshes. Their shared `GlToolkit.method1967`
  also draws light and shadow batches. Select draws at the typed callers so
  the shader cannot accidentally affect every indexed draw or inventory preview.

## Implementation order

Each checkbox needs its exit evidence. Record partial work and blocked gameplay
checks separately. HD-0 through HD-4 are sequential. HD-5 and HD-6 can proceed
independently after HD-4. Finish both before final tuning.

- [x] **HD-0 — Establish the baseline and upstream scope.** *(Scope table, license review, baseline tests and matched title/login-screen stock/HD captures done in `build/hd-verify`; driver/GLSL strings and title-scene frame times recorded. Gameplay frame times remain under HD-8.)* Read AGENTS.md and
  inspect staged work. Pin an RLHD commit SHA, record its shader includes,
  renderer requirements and Java/API differences, and make a table of port,
  adapt and defer decisions. Check the [BSD license and asset exception](https://github.com/117HD/RLHD/blob/master/LICENSE).
  Preserve notices in copied files and THIRD_PARTY_NOTICES.md. Track each
  external asset's source and redistribution terms. Start with native 592
  textures where rights or mappings are unresolved. Run the checks below and
  capture stock screenshots, driver/GLSL versions and frame times.

  | Upstream area | Decision | 592 mapping / reason |
  | --- | --- | --- |
  | GLSL terrain/model/water shaders and includes | Adapt, do not copy this pass | New GLSL 1.20-compatible shaders use the client's fixed-function arrays (`gl_Vertex`, `gl_Color`, `gl_MultiTexCoord0`) through ARB shader objects. Upstream uses modern core-profile attributes and VBO layouts. |
  | GPU flags and DrawCallbacks | Adapt | 592 has no RuneLite DrawCallbacks geometry API in this tree. Typed hooks at `GlGroundLayer` and `GlToolkit`/`GlModel` call sites replace it. |
  | Plugin lifecycle and config | Port | `HdPlugin`/`HdConfig` live under `net.runelite.client.plugins.hd`; settings cross `GameClient`/`DeobGameClient` as immutable requests applied at the frame boundary. |
  | RLHD scene data (environments, lights, overrides, textures) | Defer | JSON data and texture assets carry the upstream asset exception and need 592 mappings/rights first. Start with native 592 material IDs. |
  | Models, water, shadows, post-processing | Defer after HD-2 | Plan waits for verified normals, environments, retained geometry and framebuffer checks; pending config toggles stay on the native path. |
  | Renderer requirements | Adapt | ARB shader objects + vertex/fragment shader extension (or GL 2.0 core), optional EXT_framebuffer_object and depth texture; software and GL 2.1 macOS fall back cleanly. |
- [x] **HD-1 — Plugin lifecycle and fallback.** *(Desktop check discovered the opt-in plugin, restored the off baseline and GL state, and passed GL → software → GL fallback with clean shutdown; resize/logout and authenticated gameplay remain pending.)* Publish immutable requested
  settings from plugin start, config change and stop. Apply changes at a safe
  frame boundary on the context-owning thread. Distinguish requested from active
  and report unsupported capabilities or compile errors once in the UI/log.
  Probe actual shader, framebuffer, texture and depth support per effect.
  Release resources before toolkit disposal, rebuild after context replacement
  and handle resize, logout and shutdown. Test enable twice, disable twice,
  plugin off, software, missing features, failed initialization and GL → software
  → GL. Exit when the plugin is discoverable and toggling it changes no pixels.
- [x] **HD-2 — Prove the terrain path.** *(Matched frozen-title captures show terrain pixels change with HD on and return to the exact baseline with HD off; UI is unchanged, GL state is restored and shader compile failures stay covered by tests.)* Trace a visible opaque ground layer
  from GlGround.method4029 through its layer draw. Record stride, offsets,
  UVs, color packing, normals, transforms and existing fog. Compile a small
  shader from packaged resources. First match stock output, then shade one
  known material using a directional light. Keep unsupported batches native.
  Restore program, buffers, attributes, texture units, framebuffer, viewport,
  depth, culling, blend and scissor in a finally block, including toolkit
  cached state. Inject a bad shader and confirm stock rendering recovers.
  Save matched on/off captures showing changed terrain and unchanged UI.
  If required data is discarded, capture it at terrain build time before
  expanding the renderer. Document that decision and its memory cost.
- [ ] **HD-3 — Terrain and materials.** *HD-6 replaced the original partner textures. Live boundary and bridge checks remain.* Map 592 material IDs using the native
  material provider and OpenGLTextureCache. Build a small verified mapping
  for grass, stone and paths. Port applicable RLHD material sampling, normal
  mapping and terrain blending. Preserve unknown textures and animated UVs.
  Test signed IDs, missing maps, seams, bridges, region reloads and cache
  invalidation. Compare the same boundary from both sides.
- [ ] **HD-4 — Models and environments.** *(In progress: opt-in model batch shader `model.{vert,frag}` and hook in `GlModel.method2797` shade verified opaque, normals-bearing batches; face-alpha batches stay native for translucent ordering. `HdEnvironment` selects lighting from the native 592 region/plane state, flips downward native sun vectors upward, applies underwater/interior/upper-plane scales and leaves `gl_Fog`/`FogDistance` untouched. Title-screen runs restore modelview/texture matrices, restore the exact off baseline and log environment plus model draw counts. Equipment, roofs, indoor transitions, moving characters and recolor tuning remain open.)* Feed static and animated GlModel
  batches through the shared material path. Validate normals, transforms,
  recolors, alpha cutouts and translucent ordering. Keep particles and
  unsupported effects native. Adapt environment selection to verified 592
  regions and planes. Combine ambient light, sunlight, sky and fog with
  existing FogDistance scaling exactly once. Check characters, equipment,
  roofs, indoor transitions and camera movement against stock picking.
- [ ] **HD-5 — Lights and shadows.** *(In progress: `HdPointLights` snapshots up to four native 592 scene lights through a read-only `GlToolkit.snapshotHdPointLights` accessor. `HdShadowMap`/`HdShadowCaster`/`HdShadowPass` implement one directional 512x512 orthographic shadow map with packed 24-bit RGBA depth, retained casters capped at 512, sun-basis fallback, back-face culling and depth bias; `HdRenderer` renders one lazy shadow pass per frame, samples it on texture unit 2 and degrades with `HdPlan.withoutShadows()` on failure. `HdFixture`/`HdFixtureRenderer` also draw a fixed caster and verify shadow-only darkening, deterministic repeat pixels and GL/matrix restore; writes `build/hd-verify/hd-fixture-{terrain,model}-{unlit,lit,shadowed}.png`. Title-scene shadow passes compile and run with retained casters; live moving-caster, low-sun, teleport/light-removal checks remain open.)* Start with a bounded set of native
  point lights and a single directional depth map. *(Fixture added: `HdFixture`/`HdFixtureRenderer` draw fixed unlit/lit terrain and model quads into an offscreen target through the active shader programs; `checkPhaseFiveFixture` runs `PhaseFiveCheck --runelite --hd-fixture`, checks near-light brightening, warm colour shift, small far-region change, shadow darkening, deterministic repeat pixels and GL/matrix restore, and writes `build/hd-verify/hd-fixture-{terrain,model}-{unlit,lit,shadowed}.png`.)* Determine which visible
  batches need retained geometry for a second pass. Avoid replaying scene
  logic or doubling native shadows. Add quality limits, bias and culling.
  Verify moving casters, low sun angles, light removal, no stale lights after
  teleport and graceful fallback without shadow resources.
- [ ] **HD-6 — Water and transparency.** *Implemented and GPU tested on a fixture. Live scene checks remain.* Identify water by native material
  and terrain data. Add animated normals and depth-aware shoreline shading,
  then optional reflection/refraction where supported. Check depth writes,
  underwater views, bridges, translucent models and particles. Preserve stock
  water if depth sampling fails. Verify stable animation at multiple frame rates.
- [x] **HD-7 — World composition and tuning.** Add optional color grading,
  bloom and antialiasing in a viewport-sized scene target. Resolve multisampling
  before sampling. Respect viewport offsets, existing MSAA and resize events.
  Keep minimap, chat, menus, indicators and overlays out of post-processing.
  Provide conservative presets, resource caps and independent effect toggles.
  Test framebuffer failure and disable/re-enable without restarting.
- [ ] **HD-8 — Release verification.** *(In progress: effect 2 flat water path for
  IDs 1, 137 and 174, vertex-weighted grass/dirt variation, sun-lit ripple
  crests, frame-time capture and supported-hardware/limits notes are in place.
  Authenticated gameplay, gameplay frame times and 1:1 upstream ground blending
  remain open.)* Compare the HD-0 scope table to
  delivered features, document omissions and supported hardware in
  CLIENT_FEATURES.md, and update REFACTOR_HANDOFF.md. Record matched screenshots,
  performance deltas and open bugs. Keep HD opt-in until the user approves
  any default change.

## Verification and handoff

Run from the repository root in PowerShell. Use JUnit 5 tests mirroring the
source packages for capability gates, lifecycle transitions, material lookup,
geometry conversion and cleanup after failures.

```powershell
git status -sb
git diff --cached --stat
$env:JAVA_HOME="$HOME/.jdks/liberica-1.8.0_514"
.\gradlew.bat test :compileClientJava
.\gradlew.bat -I tools/verify/phase5.gradle test :compileClientJava verifyPhaseFive --rerun-tasks
```

The last command needs a desktop, OpenGL and matching JS5 on 127.0.0.1 port
43594. Extend [PhaseFiveCheck](tools/verify/PhaseFiveCheck.java) for discovery,
shader loading, renderer switching and clean shutdown. It reaches the login
screen. For repeatable GPU checks without login, add an opt-in fixed terrain
fixture using the same draw path and read back pixels before overlays.

For gameplay sign-off use an authorized state 30 session. Repeat a fixed camera
route through grass, a crowded bank, water and a dark interior. Compare
software, stock GL, HD off and HD on at matched settings. Verify menu targets,
zoom, fog, resizing, region hops, logout and ten toggle cycles. Record median
and p95 frame time after warmup, draw calls, live GL object counts and texture
bytes. Require no GL errors, no resource growth across repeated identical
cycles and unchanged deterministic stock frames when disabled. Leave missing
hardware or gameplay evidence explicitly pending.

After each pass append the date, upstream SHA, changed paths, commands/results,
capture locations, limitations and next exact step here. Preserve deob names
and annotations. Stage only the pass files, run `git diff --cached --check`
and leave commits to the user.

## Pass log

### 2026-12-26 — HD-0..HD-2 implementation pass

- **Upstream SHA:** `7084736a64b3c768eb6e7a3de838623fce6366f6` (RLHD, BSD 2-Clause;
  no upstream shaders or data copied).
- **Changed paths:** new `client/render/hd/` package
  (`HdSettings`, `HdFeature`, `HdCapabilities`, `HdPlan`, `HdMaterialMap`,
  `HdMaterialCategory`, `HdShaderSource`, `HdProgram`, `HdRenderer`,
  `HdController`), new plugin `net/runelite/client/plugins/hd/`
  (`HdPlugin`, `HdConfig`) and `shaders/terrain.{vert,frag}`,
  `GameClient`/`DeobGameClient` settings/status contract, frame-boundary hook in
  `Skybox.method5247`, terrain draw hook in `GlGroundLayer.method1462`, toolkit
  shutdown hook in `GlToolkit.stop()`. Tests mirror the packages.
- **Commands/results:** `./gradlew test :compileClientJava --console=plain -q`
  passed (exit 0) on JDK 8; all tests pass with no skips/failures, including new
  HD settings, capability, gating, material-gate, shader-resource, controller
  and plugin config tests.
- **Captures:** none yet. No desktop/authenticated session was used in this
  pass, so stock/HD screenshots, driver/GLSL strings and frame times are pending.
- **Limitations:** only terrain shading is active; `HdPlan` keeps models, water
  and shadows native until their passes land. `HdMaterialMap` has no verified
  592 material IDs yet. Terrain shading uses its own GLSL 1.20 program and
  derivative-based normals rather than RLHD shader includes. The plugin is
  opt-in and defaults off, so stock/software pixels are unchanged.
- **Next exact step:** start HD-3 by recording 592 material IDs from the native
  material provider.

### 2026-12-26 — HD-1/HD-2 desktop verification

- **Changed paths:** `HdPlugin` (added `@Provides HdConfig provideConfig(ConfigManager)`
  for RuneLite's plugin injector), `tools/verify/PhaseFiveCheck.java` (HD
  discovery/toggle/capture checks), `117HD_PLAN.md`, `CLIENT_FEATURES.md`,
  `REFACTOR_HANDOFF.md`.
- **Command/result:** `./gradlew -I tools/verify/phase5.gradle verifyPhaseFive
  --rerun-tasks --console=plain > build/hd-verify.log 2>&1` exited 0. Vanilla
  and RuneLite passed login/title entry, focus, inventory visibility, software
  ↔ OpenGL switching and clean shutdown (`clean:true`, canvas listeners
  released). Log: `build/hd-verify.log`.
- **HD results (RuneLite title screen, 856x529):** plugin discovered as
  `117 HD` with `enabledByDefault=false`; captures `build/hd-verify/hd-off.png`,
  `hd-on.png`, `hd-off-after.png`, `hd-on-after-gl.png`. Ticks were paused
  during the matched captures (`Class149.anInt4535 = 60000`) and restored
  before renderer switching. The fresh isolated config wrote `runelite.hdplugin=false`
  with terrain on and model/water/shadow toggles off. HD on changed 120,931 of
  452,824 pixels (26.7%) in terrain while the title UI stayed unchanged. GL
  state matched before/after the HD draw: `[0, 33984, 5888, 146, 0, 0, 1, 1, 0]`
  (program, active texture, matrix mode, texture binding, framebuffer binding,
  depth/blend/cull/scissor).
  HD off restored the exact baseline frame (`changedFromBaseline=0` pixels,
  status `off`). Switching to software produced renderer 0 on `JavaToolkit`
  with status `off` and `active=false`; switching back to OpenGL produced
  renderer 1 with status `active (terrain)` and `active=true`.
- **Limitations:** verification is on the title/login screen in the RuneLite
  shell only; no authenticated state 30 session, resize/logout cycles, driver
  and GLSL version capture or median/p95 frame times. The test checks the
  configured toggle path (disabling any prior persisted plugin state for the
  off baseline and restoring it afterwards). `HdPlan` keeps models/water/shadows
  native.
- **Next exact step:** start HD-3 by recording 592 material IDs from the native
  material provider.

### 2026-12-26 — HD-3 material ID recording

- **Changed paths:** `HdMaterialMap` (verified 592 category map),
  `HdMaterialMapTest` (category and gate coverage),
  `tools/verify/PhaseFiveCheck.java` (`recordHdMaterials` on the RuneLite shell
  run), `117HD_PLAN.md`, `CLIENT_FEATURES.md`, `REFACTOR_HANDOFF.md`.
- **Command/result:** `./gradlew -I tools/verify/phase5.gradle
  checkPhaseFiveRunelite --rerun-tasks --console=plain` exited 0.
  `recordHdMaterials` read floor overlay group 4 (199 overlays) and resolved all
  78 referenced material IDs through `materialProvider` (`Js5TextureSource`).
  The first pass was blocked while JS5 groups loaded asynchronously, so recording
  retries until each texture config and its sprite group arrive. Evidence is
  written to `build/hd-verify/materials` (`overlays.txt`, `materials.txt`,
  `material-<id>.png`, `contact-sheet.png`). `./gradlew test :compileClientJava
  --console=plain -q` and `compilePhaseFiveCheck` exited 0.
- **Recorded 592 IDs (native 64x64 tiles):**
  - GRASS: 276 (green grass blade tile; floor overlay 28 tint 17183).
  - STONE: 43 (light grey paving tiles), 301 (grey cracked stone blocks),
    507 (pale stone tiles), 600 (grey stone slabs).
  - PATH: 154, 181, 197, 499, 508, 512 (beige/sandy gravel and dirt path
    tiles; overlays 14, 21/22/87/130/139, 88/144, 9/24/190, 72/81/82,
    76/100/125/143/164).
  - Water-like and other materials (for example 1, 137, 651, 669) stay `OTHER`.
- **Limitations:** recording uses the title-screen cache view and maps only
  materials referenced by floor overlays; model/character material IDs,
  animation state, seams, bridges, region reloads and cache invalidation are
  still open. Categories currently feed the terrain gate only; HD-3 sampling,
  normal mapping and blending are not implemented yet.
- **Next exact step:** port RLHD-style material sampling and normal mapping for
  the recorded grass/stone/path IDs and add terrain blend coverage.

### 2026-12-26 — HD-3 normal mapping and terrain blending

- **Changed paths:** new `client/render/hd/HdTerrainMaterial.java` and
  `HdNormalMap.java` (category normal strengths, verified blend partners,
  wrapped seam-safe normal reference math), `HdMaterialMap` (`isVerified`),
  `HdProgram` (partner/blend/normal uniforms), `HdRenderer` (cached partner
  tile texture on unit 1 with state restore, per-draw stats), `HdController`
  (`drawSummary`), packaged `shaders/terrain.frag` (wrapped neighbor normal
  map and luminance-masked partner blend), `tools/verify/PhaseFiveCheck.java`
  (logs terrain material draw counts), new `HdTerrainMaterialTest` and
  `HdNormalMapTest`, extended `HdShaderSourceTest`, `117HD_PLAN.md`,
  `CLIENT_FEATURES.md`, `REFACTOR_HANDOFF.md`.
- **Commands/results:** `./gradlew test :compileClientJava --console=plain -q`
  exited 0 (716 tests, new seam/unknown/missing-partner coverage passes).
  `./gradlew -I tools/verify/phase5.gradle checkPhaseFiveRunelite
  --rerun-tasks --console=plain > build/hd-material-normal-verify.log 2>&1`
  exited 0 with `Phase 5 checks passed`, `Shutdown complete - clean:true` and
  `Canvas listeners released`. HD on changed 210,767 of 452,824 pixels; draw
  stats `terrainDraws=90 normalMapped=15 blended=15 partnerTextures=1`; GL
  state matched before/after HD and HD off restored the exact baseline
  (`changedFromBaseline=0`). Captures: `build/hd-verify/hd-off.png`,
  `hd-on.png`, `hd-off-after.png`, `hd-on-after-gl.png`. The reviewed off/on
  pair shows shaded, detailed grass and stone terrain with identical UI.
- **Limitations:** normal mapping samples the existing tile luminance in the
  fragment shader with wrapped neighbors (no separate normal texture asset).
  Blending mixes a category's verified partner tile inside one layer because
  each 592 `GlGroundLayer` carries one material ID; true cross-layer boundary
  blending needs multi-layer geometry. Verified on the title/login screen in
  the RuneLite shell only; animated UVs, bridges, region reloads, cache
  invalidation, driver/GLSL strings, frame times and authenticated gameplay
  remain open.
- **Next exact step:** cover HD-3 animated UVs, bridges, region reloads and
  cache invalidation in tests/verification, then start HD-4 model batches.

### 2026-12-26 — HD-3 completion checks and HD-4 model pass start

- **Changed paths:** `HdTerrainMaterial` (animated-UV guard),
  `HdMaterialMap` (`isShadeableModel` for verified opaque normals-bearing
  batches), `HdPlan` (`MODELS_IMPLEMENTED = true`), `HdShaderSource` plus new
  `shaders/model.{vert,frag}`, `HdRenderer` (model program, model counters,
  lazy `invalidateMaterialCache`), `HdController` (`drawModel`,
  `invalidateMaterialCache`), `GlModel.method2797` model draw hook,
  `OpenGLTextureCache.method1550` cache-clear hook, `HdConfig` model
  description, `tools/verify/PhaseFiveCheck.java` model capture,
  `HdTerrainMaterialTest` / `HdMaterialMapTest` / `HdPlanTest` /
  `HdShaderSourceTest` / `HdControllerTest`, `117HD_PLAN.md`,
  `CLIENT_FEATURES.md`, `REFACTOR_HANDOFF.md`.
- **Commands/results:** `./gradlew test :compileClientJava --console=plain -q`
  exited 0; `compilePhaseFiveCheck` exited 0. `checkPhaseFiveRunelite
  --rerun-tasks` exited 0 with `Phase 5 checks passed`,
  `Shutdown complete - clean:true`, `Canvas listeners released`. The title
  scene that run was the dark login variant: terrain-only changed 114,038 of
  452,824 pixels (`terrainDraws=56`, all unrecorded material IDs so
  `normalMapped=0`), enabling models reached `active (terrain,models)` with
  `modelDraws=3779 modelShaded=3779` and changed 8,526 pixels from terrain-only.
  HD off restored the exact baseline (`changedFromBaseline=0`), GL state
  matched, and GL → software → GL fallback passed. Captures:
  `build/hd-verify/hd-off.png`, `hd-on.png`, `hd-on-models.png`,
  `hd-off-after.png`, `hd-on-after-gl.png`. The reviewed models capture is the
  same login screen with subtly lit models and identical UI. The earlier grass
  title scene run recorded `normalMapped=15 blended=15 partnerTextures=1`.
- **Limitations:** model shading starts with textured opaque batches from the
  recorded floor-overlay IDs; model materials outside that mapping, alpha
  planes, translucent ordering, environments and animated model transforms
  stay native. The title screen camera/cache view varies per run, so the
  recorded-material terrain counters depend on the visible scene. Bridges,
  region reloads, driver/GLSL strings, frame times and authenticated gameplay
  remain unverified on a live session.
- **Next exact step:** continue HD-4 with environment selection and
  animated-model transforms, and add a fixed terrain/model fixture for
  deterministic screenshots.

### 2026-12-26 — HD-4 environment selection and animated-model transform checks

- **Changed paths:** new `client/render/hd/HdEnvironment.java` (pure native
  region/plane/sun/underwater selector with plane dimming and tints), new
  test `HdEnvironmentTest`, `HdProgram` (`setLighting` takes settings and
  environment), `HdRenderer` (per-frame environment read from `SceneAccess`,
  `SceneEntities` and `GlToolkit` state, environment summary, face-alpha model
  gate), `HdController` (`environmentSummary`, `drawModel` face-alpha flag),
  `HdMaterialMap` (`isShadeableModel` face-alpha overload), `GlModel.method2797`
  passes `aByteArray38 != null`, `tools/verify/PhaseFiveCheck.java`
  (modelview/texture matrix snapshots before/after HD and model draws,
  environment logging), `HdMaterialMapTest`, `HdControllerTest`, `117HD_PLAN.md`,
  `CLIENT_FEATURES.md`, `REFACTOR_HANDOFF.md`.
- **Commands/results:** `./gradlew test :compileClientJava --console=plain -q`
  exited 0; `compilePhaseFiveCheck` exited 0. `checkPhaseFiveRunelite
  --rerun-tasks` exited 0 with `Phase 5 checks passed`,
  `Shutdown complete - clean:true`, `Canvas listeners released`. Grass title
  scene: `kind=OUTDOOR region=4096,5784 plane=0 sun=0.539,0.647,0.539`
  (downward native sun flipped up), terrain `changedPixels=210,732`,
  `terrainDraws=99 normalMapped=16 blended=16 partnerTextures=1`, models
  `modelDraws=486 modelShaded=486 changedFromTerrain=412`, modelview and
  texture matrices identical before/after both draws, HD off restored
  (`changedFromBaseline=0`), GL → software → GL passed. A desert scene before
  the flip confirmed the reason for upward correction. Captures:
  `build/hd-verify/hd-off.png`, `hd-on.png`, `hd-on-models.png`,
  `hd-off-after.png`, `hd-on-after-gl.png`. Reviewed off/on/models images show
  bright shaded desert/grass terrain, subtly lit models and identical UI.
- **Limitations:** environment uses the native per-region/per-plane sun,
  brightness and fog state rather than a separate 117 HD JSON table. Interior,
  underwater and upper-plane selection and face-alpha rejection are covered by
  unit tests; no authenticated session verified indoor transitions, roofs,
  equipment, moving characters or recolor tuning. Animated-model transforms
  are checked by matrix restore and off/on captures, not live animation.
- **Next exact step:** add a fixed terrain/model fixture for deterministic
  captures and continue HD-4 with live indoor/roof/equipment checks.

### 2026-12-26 — HD-5 start: bounded native point lights

- **Changed paths:** new `client/render/hd/HdPointLights.java` and test
  `HdPointLightsTest.java`; `HdFeature` (`LIGHTS`), `HdCapabilities`
  (`LIGHTS` needs shaders), `HdPlan` (`isLights`, `LIGHTS_IMPLEMENTED`,
  describe/list/hash include `lights`; `shadows` stays off), `HdProgram`
  (explicit `hdLightCount`, `hdLightPos0..3` and `hdLightColour0..3`
  locations and `setPointLights`), `HdRenderer` (per-draw snapshot when the
  plan has lights, `litDraws`/`lights=max` counters), `GlToolkit`
  (`snapshotHdPointLights` marked `// Not part of the original client.`),
  `terrain.{vert,frag}` and `model.{vert,frag}` (view-space point-light
  attenuation and diffuse added after sun/ambient lighting), `HdConfig`
  (shadows toggle renamed "Shadows and lights", description updated),
  `HdShaderSourceTest`, `HdPlanTest`, `HdCapabilitiesTest`, `PhaseFiveCheck`
  (new `hd-on-lights` capture and matrix check), `117HD_PLAN.md`,
  `CLIENT_FEATURES.md`, `REFACTOR_HANDOFF.md`.
- **Commands/results:** `./gradlew test :compileClientJava --console=plain -q`
  exited 0; `compilePhaseFiveCheck` exited 0. `checkPhaseFiveRunelite
  --rerun-tasks` exited 0 with `Phase 5 checks passed`,
  `Shutdown complete - clean:true`, `Canvas listeners released` and glsl
  compiled without errors. A title scene with native lights logged
  `modelDraws=8989 modelShaded=8989 litDraws=1705`, `changedFromModels=17
  of 452824`; a later scene with no native scene lights logged `litDraws=0
  lights=0` and `changedFromModels=0`. Matrix snapshots matched before and
  after point-light draws; HD off restored `changedFromBaseline=0`; GL →
  software → GL passed. Capture: `build/hd-verify/hd-on-lights.png`.
- **Limitations:** point lights use explicit uniforms and view-space
  attenuation like the native fixed-function lights; there is no depth-map
  shadow pass yet and `HdPlan.isShadows()` stays false. Native lights are read
  from the previous scene-light copy, so teleport/light-removal and crowded
  scenes need an authenticated check. Title-scene point lights changed few
  pixels, so visual tuning needs a lit interior.
- **Next exact step:** add the single directional depth-map shadow pass with
  a retained-geometry second pass, or add a fixed capture fixture for
  deterministic terrain/model/light images.

### 2026-12-26 — HD-5 fixed terrain/model/light fixture

- **Changed paths:** new `client/render/hd/HdFixture.java` (fixed settings,
  environment, warm point light, pixel measurement and deterministic checks)
  and `HdFixtureRenderer.java` (offscreen RGBA framebuffer draws through the
  active terrain/model programs with full state restore); `HdRenderer`
  (`renderFixture`), `HdController` (`renderFixture`), new `HdFixtureTest`,
  `tools/verify/PhaseFiveCheck.java` (`--hd-fixture` flag, fixture capture and
  checks), `tools/verify/phase5.gradle` (new opt-in `checkPhaseFiveFixture`
  task), `117HD_PLAN.md`, `CLIENT_FEATURES.md`, `REFACTOR_HANDOFF.md`.
- **Commands/results:** `./gradlew test :compileClientJava --console=plain -q`
  exited 0; `compilePhaseFiveCheck` exited 0.
  `./gradlew -I tools/verify/phase5.gradle checkPhaseFiveFixture --rerun-tasks
  --console=plain > build/hd-fixture-verify.log 2>&1` exited 0 with
  `Phase 5 checks passed`, `Shutdown complete - clean:true` and
  `Canvas listeners released`. The fixture logged
  `terrain=changedPixels=4096 nearBrightnessDelta=158 farBrightnessDelta=28
  nearRedDelta=81 nearBlueDelta=26` and the same for the model pass, plus
  `deterministic=true matricesRestored=true stateRestored=true`. Captures:
  `build/hd-verify/hd-fixture-terrain-unlit.png`, `hd-fixture-terrain-lit.png`,
  `hd-fixture-model-unlit.png`, `hd-fixture-model-lit.png` show a warm light
  falloff toward the upper-right of the fixed quad.
- **Limitations:** the fixture uses a 1x1 white texture and fixed orthographic
  geometry, so it verifies shader point-light math and pixel determinism, not
  native scene geometry or live scene-light changes. The depth-map shadow pass
  and authenticated gameplay checks remain open.
- **Next exact step (at time of that pass):** add the single directional
  depth-map shadow pass with a retained-geometry second pass, or continue HD-4
  live indoor/roof/equipment
  checks when an authenticated session is available.

### 2026-12-26 — HD-5 single directional depth-map shadow pass

- **Changed paths:** new `client/render/hd/HdShadowMap.java` (sun-basis fallback, orthographic projection, camera-position extraction, affine inverse/multiply), `HdShadowCaster.java` (retained caster record), `HdShadowPass.java` (shadow shader compile, 512x512 RGBA FBO, packed 24-bit depth render/fixture replay, culling and clear), `shaders/shadow.vert` and `shaders/shadow.frag` (packed depth from world position), `HdShadowMapTest`; `HdProgram` (shadow/model uniform locations, `setShadow`, `setModelTransform`, texture unit 2 binding), `HdShaderSource` (shadow resources), `terrain.{vert,frag}` and `model.{vert,frag}` (shadow sampling and model world position), `HdPlan` (`SHADOWS_IMPLEMENTED`, `withoutShadows`), `HdRenderer`/`HdController` (retained casters, lazy frame shadow pass, caster cap, model transform hooks, unit 2 save/restore, failure degradation), `GlGroundLayer.method1462` and `GlModel.method2797` (attributes and model transform hooks), `HdFixture`/`HdFixtureRenderer` (fixed caster and shadow verification), `HdFixtureTest`/`HdShaderSourceTest`/`HdPlanTest`, `tools/verify/PhaseFiveCheck.java` (shadow status prefix, shadow summary, shadow fixture checks and captures), `117HD_PLAN.md`, `CLIENT_FEATURES.md`, `REFACTOR_HANDOFF.md`.
- **Commands/results:** `./gradlew test :compileClientJava --console=plain -q` exited 0 (773 tests); `compilePhaseFiveCheck` exited 0. `./gradlew -I tools/verify/phase5.gradle checkPhaseFiveFixture --rerun-tasks --console=plain > build/hd-fixture-verify.log 2>&1` exited 0 with `Phase 5 checks passed`, `Shutdown complete - clean:true` and `Canvas listeners released`. The title scene logged `shadowPasses=8 shadowCasters=66 shadowSkipped=0` and `HdController.shadowSummary()` reported `sun=0.539,0.647,0.539 centre=8639.0,-1362.0,6322.998 extents=4096.0,4096.0 depthRange=16384.0`. The fixture logged `terrainShadow=darkerPixels=1459 brighterPixels=0 maxDarkening=106 modelShadow=darkerPixels=1459 brighterPixels=0 maxDarkening=106 deterministic=true matricesRestored=true stateRestored=true`. Captures viewed: `build/hd-verify/hd-fixture-terrain-shadowed.png` and `hd-fixture-model-shadowed.png` show a dark shadow square over the lit fixture quad; unlit captures stay flat grey.
- **Limitations:** the shadow pass uses casters retained from the previous frame, so it has one-frame caster latency; the scene box is fixed around the camera at 4096 extent and 16384 depth range. The packed 24-bit RGBA depth target avoids true depth-texture sampling. Title-scene shadow passes compile and run, but live moving-caster, low-sun, indoor/roof, teleport/light-removal and crowded-scene checks remain open; driver/GLSL strings, frame times and authenticated gameplay are still pending.
- **Next exact step:** run authenticated HD-4/HD-5 live checks (moving casters, teleport, indoor and low-sun shadows, roofs/equipment), then start HD-6 water or capture driver/frame-time evidence.

### 2026-12-26 — HD-5 activation freeze

- Reproduced with the existing jaggl context and packaged shaders. Immediately
  after shadow allocation, framebuffer 0 and texture 1 had changed to 1 and 2.
  The earlier fixture saved state after allocation and missed this change.
- HdShadowPass now restores both bindings on every exit. HdFixtureRenderer
  saves and restores the matrix on texture unit zero. HdRenderer restores
  scene attributes after shadow replay. HdShadowCaster snapshots position
  layouts and skips rewritten native and VBO buffers using upload revisions.
  A skipped batch may temporarily miss its shadow.
- Ran `.\gradlew.bat -I tools/verify/phase5.gradle test :compileClientJava checkHdActivation`.
  All 774 tests passed. The standalone GPU check completed ten creation and
  teardown cycles across three texture units, with changing window back-buffer
  pixels, visible terrain and model shadow effects and no GL errors.
- Local JS5 appeared offline in the sandbox. Next verify toggling the plugin with shadows already
  selected in a live scene, including camera movement and region changes.

## HD-6 review

Compared the 592 implementation with pinned upstream 7084736a.
[Upstream ground groups](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/scene/ground_materials.json)
include three variants in GRASS_1. The [scene shader](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/scene_frag.glsl)
combines three vertex materials and treats overlays and underlays separately.
[Upstream water](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/utils/water.glsl)
uses animated maps, view-dependent sky reflection and foam. HD-6 imported no upstream art or shader files. Exact pixel parity is absent.

- **Ground.** HD-3 mixed a fixed second material into every fragment based
  on luminance. Grass 276 received path 181 even on uniform grass. Removed
  that shader path, the redundant cache and its tests. GlGround already
  assigns actual layers by triangle and sets per-vertex coverage.
  The terrain shader now respects that alpha, uses continuous UV derivatives
  across repeats and matches the native 64 or preference-sized texture.
  Plain opaque layers outside the normal-map list receive directional shading
  on their own texture. Translucent, animated, underwater and other special
  effects stay native unless the water pass applies.
- **Water.** HdWater and the water shaders run for material effects 4, 8 and 9
  with a third terrain coordinate carrying depth, outside the underwater pass.
  The animation uses the frame clock. A bound native environment cube supplies
  reflections for reflective effects. Otherwise the shader estimates sky colour
  from the reflection angle and fog. Alpha and foam vary with shore depth.
  Effect 2 flat water (IDs 1, 137 and 174) and effect 4 without a depth
  coordinate (669, 651 and 671) use a tinted flat path that keeps depth writes
  and takes alpha from vertex coverage. No screen-space object reflections or
  sampled scene refraction are implemented.
  Native order and depth testing remain in effect, depth writes pause only
  for water and opaque preview models stay outside the world transform hook.
- **Earlier passes.** Model normals and point lights now share world coordinates.
  The packed shadow target has a depth renderbuffer so later distant casters
  cannot overwrite nearer ones. Its bindings are restored during activation.
  The retained caster pass still has one frame of latency.
- **GPU evidence.** JDK 8, RTX 4070, GL 4.6 NVIDIA 621.47, GLSL 4.60.
  `test :compileClientJava checkHdActivation` passed with ten
  activation cycles, overlapping caster checks and no GL errors. HdSurfaceCheck
  used recorded tiles 276 and 181. All 9,216 pixels matched the expected
  coverage within two channel levels. 7,775 pixels changed with time and 8,689
  responded to a test sky cube. Verified phase wrap, background transmission,
  opaque occlusion and state restoration. Captures are in
  `build/hd-verify/hd6-grass-path.png` and `hd6-water.png`. The test uses
  solid substitute tiles if the material recordings are absent.
- **Desktop review.** The initial RuneLite pass returned to an identical off
  baseline. A different login background at region 2640,5272 exposed a zero-draw
  regression when only mapped IDs were accepted. The renderer now gates plain terrain by the
  native opaque bit and effect. Normal generation stays limited to
  recorded materials. The camp scene also showed overly dark pebble models.
  Model draws now use native ambient brightness and light orientation. The
  1,000-pixel threshold and GL state assertions are unchanged.
- **Server verification.** With JS5 reachable on 127.0.0.1 port 43594 outside
  the sandbox, `verifyPhaseFive checkPhaseFiveFixture` passed on the corrected
  material gate. Vanilla and RuneLite reached login. Two different RuneLite
  title scenes (3736,2768 and 4096,5784) drew 10 and 12 water batches during
  their measurement intervals. Both returned to zero changed pixels after
  disabling HD and switched successfully through software and back to GL.
  See `build/hd6-scene.log`. These runs preceded the final lighting adjustment.
  Use native fill and smooth normals to reduce visible differences between
  lit ground and adjacent native foliage.
- **Lighting follow-up.** Restored the native directional and fill levels for
  terrain with a normal stream. Interpolate the terrain normals before adding
  material relief. Preserve baked lighting when the mesh lacks normals.
  `test :compileClientJava checkHdActivation checkPhaseFiveFixture` passed,
  including 753 tests with no skips. The previously problematic dungeon
  background (2640,5280) had 193 ground draws, 131,270 changed pixels and an
  identical disabled baseline. This scene had no water or eligible model
  draws. The GPU fixtures exercised both. See `build/hd6-lighting.log`.
- **Final desktop repeat.** `verifyPhaseFive` passed after lighting changes.
  At 1824,3184 the scene recorded 288 terrain draws, 144 with normal detail,
  3,388 model draws, three lights, ten shadow passes and zero changed pixels
  after disabling HD. This river kept its native draw (zero HD water batches).
  Both clients exited cleanly. See `build/hd6-repeat.log`. Next check in-game
  transparency at bridge edges and underwater transitions before HD-7.

### 2026-12-26 — HD-8 flat water and native ground variation

- **Upstream SHA:** `7084736a64b3c768eb6e7a3de838623fce6366f6`.
- **Changed paths:** `HdWater` (effect 2 flat routing for 592 IDs 1, 137, 174;
  coordinate-2 effect 4 flat routing for 669, 651, 671; testable `flatTint`),
  `HdProgram` (`flatTint` water uniform, `nativeVariation` terrain uniform),
  `HdTerrainMaterial` (`nativeVariation` for verified grass and path IDs),
  `HdRenderer` (passes native variation for non-replacement tiles and logs
  `flatWater`/water id/effect/coords), `shaders/water.frag` (flat surface path:
tinted body, no foam, vertex alpha, keeps depth writes), `shaders/terrain.frag`
  (rotates the native grass/dirt tile per 128-unit world cell), `HdWaterTest`,
  `HdTerrainMaterialTest`, `HdShaderSourceTest`, `HdSurfaceCheck`
  (`build/hd-verify/hd6-water-flat.png`, `hd6-grass-varied.png`).
- **Commands/results:** `./gradlew test :compileClientJava -I
  tools/verify/phase5.gradle compilePhaseFiveCheck` exited 0 with 763 tests,
  zero failures, errors or skips. `checkHdActivation` exited 0: water
  `motion=6869 reflected=8693 transmission=66 flatMotion=6792`, flat-water
  alpha within two levels of vertex coverage, grass variation changed pixels
  and all 9,216 ground coverage pixels matched within two levels. Ten activation
  cycles passed. `checkPhaseFiveFixture --rerun-tasks` exited 0 with
  `Phase 5 checks passed`, `Shutdown complete - clean:true` and
  `Canvas listeners released`; the fixture accepted `deterministic=true
  matricesRestored=true stateRestored=true`, and off restored the exact
  baseline. `verifyPhaseFive` exited 0 for vanilla and RuneLite.
- **Limitations:** no authenticated state 30 session was run, so in-game
  tooltips, natural shores, bridges and grass/dirt boundaries were not viewed.
  The flat-water tint uses measured native tile averages, not upstream art.
  Grass and dirt keep native 592 tiles rotated per world cell; upstream GRASS,
  DIRT and GRAVEL variants and three-way per-vertex material blending need
  licensed assets and geometry not present here. 1:1 parity is not reached.
  One desktop run hit a title scene with zero terrain draws and was repeated
  on a scene with 85 terrain draws; no code changed between those runs.
- **Next exact step:** run an authorized state 30 session with terrain, models,
  water and shadows on. Check grass/dirt boundaries, shorelines and overlay
  tooltips, record `waterDraws`/`flatWater` and `groundDraws`, then compare
  matched screenshots and frame times.

## HD-7 review

- Skybox calls HdController.finishScene before overlays and overheads.
  HdPostProcess resolves the world rectangle with a nearest blit, optionally
  extracts bright pixels and blurs on two reduced targets, then composites
  FXAA, bloom and colour grading. It restores the original read and draw
  framebuffers separately. Disabled effects need no post targets. The 64 MiB
  budget includes both blur textures. See [controls](CLIENT_FEATURES.md#117-hd-opt-in).
- HdSettings now lives under plugin-api with the same Java package. Legacy
  requests keep the new flags off. The plugin enables ground replacements
  when terrain is active. It leaves all three screen effects off by default.
  Swap caster lists between frames to avoid copying them. Quality limits the
  retained draws and bloom resolution.
- HdCompositionTest checks all eight packaged Git blob IDs against 7084736a.
  HdGroundTextures uses gravel for 181/425/499/508, rock_3 for 400/408/593,
  rock_4 for 422/501/506/602 and hd_concrete for 424. These are visual
  correspondences from the 592 contact sheet. The colour gains follow
  [RLHD materials](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/scene/materials.json).
  The 592 UV scale, layer alpha and light model remain local. Full parity
  requires matching tile overrides, variant selection, three-way blending
  and additional licensed assets, including the native grass and dirt replacements.
- Water uses drifting, irregular slopes at three scales. Fade the short
  ripples as the projected pixel footprint grows. This removes the prior
  intersecting wave bands from both the normals and shoreline foam. Check
  the reported plaid location in game and record waterDraws before drawing
  conclusions about native fallback surfaces.

### HD-7 verification

Run the checks with JDK 8, a desktop and JS5 on 127.0.0.1:43594.

    .\gradlew.bat -I tools/verify/phase5.gradle test :compileClientJava checkHdActivation checkPhaseFiveFixture verifyPhaseFive

- 758 tests passed, none skipped. HdPostCheck on a GeForce RTX 4070 (GL 4.6)
  checked an offset viewport, resize, scissor and texture restoration,
  split framebuffer bindings and incomplete-target bypass. FXAA softened
  144 samples on the diagonal. Bloom spread beyond the highlight and grading
  left pixels outside the viewport unchanged. Ten activation cycles passed.
- At 1280x720 with 4x MSAA, the three presets used 3,801,600 / 4,147,200 /
  5,529,600 target bytes. After 30 warmup passes, 60 passes averaged
  0.80 / 0.26 / 1.22 ms respectively in build/hd7-live.log. This synthetic
  test checks resolve and post only. Timing varies with GPU clocks and load.
  Use matched gameplay frame times for HD-8.
- HdSurfaceCheck drew all four colour and normal pairs. Native grass/path
  coverage passed for 9,216 pixels. Water changed at 6,869 pixels with time
  and 8,693 with a test sky. Phase wrap, transmission and occlusion passed.
- The first local JS5 login check (build/hd7-gpu.log) recorded 12 replacement
  draws and 6 post frames using three targets. Switching HD off restored
  the original image exactly. Software fallback and GL reactivation passed.
- The full suite in build/hd7-live.log passed. The fixture and standard
  RuneLite runs processed 14 and 11 frames using three targets each, with
  zero changed pixels after deactivation. The latter recorded 22 replacement
  draws and three point lights. Vanilla and RuneLite shut down cleanly.
  No HD-7 login background reached the HD water path, including the fountain.
  Authenticated scene validation and full texture parity remain open.

## HD-8 terrain and water review

- The verifier records group 1 along with group 4 in build/hd-verify/materials.
  The earlier overlay-only inventory missed common grass IDs 312, 495, 519,
  520 and gravel 515. Keep underlay discoveries out of model eligibility.
- [Upstream groups](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/scene/ground_materials.json)
  specify three grass variants. The 592 shader now interpolates vertex
  selections using three continuous views of native grass and two for dirt.
  It no longer changes UV orientation abruptly at a tile boundary. Grass
  uses the mesh normal. Disabling HD ground textures disables variation.
- [Upstream overlay coverage](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/scene_frag.glsl#L300-L359)
  remaps overlay weight with clamp(2w - 1, 0, 1). Apply it to partial
  coverage for all overlay layers using recorded triangle corner roles.
  Keep ambiguous IDs like 181 linear when a layer contains both roles.
  Native variants and layer compositing still differ from upstream texture
  arrays and single-pass material selection.
- Water now samples the ripple field at world coordinates across scene
  rebuilds. Verify actual routed materials using waterId/effect/coords.
- [Upstream water timing](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/utils/water.glsl#L40-L59)
  uses 28, 24 and 21 seconds per wave layer and 50 seconds for flow at
  standard duration. Local procedural slopes now use those periods and a
  broad 15-tile flow field. They share a full cycle after 4,200 seconds.
  The implementation still uses procedural slopes and native depth data.

### HD-8 verification after review

- Run the HD-7 command above with a desktop and local JS5. The fixture
  moves the title camera through the normal map loader to base 3736,2768.
  It stops the old camera spline and waits for the five-second native
  environment transition to finish before capturing. The earlier fixed wait
  caused colour drift. This is a login scene, without player authentication.
- build/hd8-flow.log records 776 passing tests, no skips, ten activation
  cycles and GPU checks. Depth water changed at 6,511 pixels, flat water
  at 6,514 and sky reflections at 8,670. Native and remapped coverage were
  checked within two channel levels on a grid of 32 triangles.
- The repeat in build/hd8-settle.log reached water 669/4/3 on the real
  592 shoreline. It recorded 36 HD water draws, 24 varied ground draws,
  13 replacements, 13 post frames, zero disabled drift, software fallback
  and GL reactivation. Inspect build/hd-verify/hd8-shore.png. The left edge
  of this title map ends abruptly. The observed water has no obvious grid.
  The overlay-only gravel rule was exercised by the GPU fixture, as this
  particular location had no 499/508 draws.
- The same run passed vanilla and RuneLite verification. A second scene at
  2600,3248 reported 96 varied draws and zero disabled drift. The snow-only
  title at 2848,3672 had zero terrain draws and zero pixel changes earlier
  in build/hd8-flow.log. The former generic assertion required a visible
  terrain change even for native specular effects. This exact case now
  requires zero changes. Other scenes retain the existing change threshold.
- No authenticated gameplay session was used. Recheck the exact reported
  location with Water enabled and compare matching camera views before
  signing off on the remaining HD-8 checklist.

### HD-8 moving shadows

- Doubled map resolution to 1024², or eight scene units per texel across
  the existing 64-tile span. RGBA8 plus depth24 uses about 8 MiB with
  padded depth. Allocate empty storage and clear on first draw.
- HdShadowMap.forScene aligns the world camera centre to texels in the
  light's right/up plane. The projected grid survives changes to scene base.
  Keep nearest sampling for packed depth. The shared shadow_filter.glsl
  compares nine samples, blends the results with quadratic weights and
  fades over the outer 10 percent of the projection.
- Check HdShadowMapTest for camera translations and region rebasing.
  HdActivationCheck requires partially shaded edge pixels for both terrain
  and model receivers. The previous-frame caster delay remains. Check
  moving actors and roofs during an authenticated session.

### HD-8 material lighting

- Compared [the pinned specular function](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/utils/specular.glsl)
  and [material definitions](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/resources/rs117/hd/scene/materials.json).
  Apply view-dependent highlights to directional light and the existing
  bounded point lights. Directional highlights receive the filtered shadow.
  Keep grass matte. Strength/gloss pairs are gravel 0.4/130, both rocks
  0.4/20, concrete 0.3/20 and both dirt views 0.13/18. Local normal and
  lighting inputs still affect output. The fixture also draws each replaced
  material with strength zero to check the visible contribution.

### HD-8 latest verification

- The title shoreline draws material 669 effect 4 coordinates 3 through the HD
  water shader, but the output looked flat from the overhead camera because
  ripple normals only changed the fresnel term. `water.frag` now lights the
  procedural slopes from the sun azimuth for non-flat water. `build/hd8-crest.log`
  passed the fixture check with visible crest shading in
  build/hd-verify/hd8-shore.png; flat water keeps its constant tint.
- build/hd8-units.log passed test and :compileClientJava with 778 tests,
  zero skips, failures or errors. build/hd8-light.log passed all ten
  activation cycles including intermediate shadow intensity on both types
  of receiver. With highlights enabled, 768 gravel pixels, 2,502 rock_3
  pixels, 2,730 rock_4 pixels and 1,871 concrete pixels brightened by
  more than one blue channel level on the RTX 4070.
- The fixed shore recorded 46 shadow passes, 46 water draws, 31 varied
  layers and 18 replacement draws with the lighting changes. HD off
  restored the exact image. The desktop verifier waits for a new scene
  frame before reading the front buffer, establishes the off baseline
  after region lighting settles and leaves the test window non-focusable.

### 2026-12-27 — HD-8 release evidence pass

- **Upstream SHA:** `7084736a64b3c768eb6e7a3de838623fce6366f6`.
- **Changed paths:** `shaders/water.frag` (sun-azimuth crest light for
  non-flat water), `HdShaderSourceTest` (crest source check), new
  `client/runelite/FrameTiming.java` plus `FrameHook.beginFrame` call,
  `tools/verify/PhaseFiveCheck.java` (`measureFrameTimes` for HD off and on),
  `CLIENT_FEATURES.md` (supported hardware and limits, crest shading, frame-time
  logging), `REFACTOR_HANDOFF.md`, `117HD_PLAN.md`.
- **Commands/results:** `./gradlew test --tests '*HdShaderSourceTest'
  --tests '*HdWaterTest' :compileClientJava --console=plain` exited 0
  (`build/hd8-crest-units.log`). `./gradlew -I tools/verify/phase5.gradle
  test :compileClientJava compilePhaseFiveCheck checkPhaseFiveFixture
  --console=plain` exited 0 (`build/hd8-frametime.log`, `Phase 5 checks passed`,
  `Shutdown complete - clean:true`). `./gradlew test --tests
  '*HdShaderSourceTest' -I tools/verify/phase5.gradle checkPhaseFiveFixture`
  exited 0 (`build/hd8-crest.log`). The final fixture run logged water 669/4/3
  with 44 water draws, 14 casters and 20 post frames.
- **Frame times (fixed shore, 856x529, 120 frames after 30 warmup):**
  HD off median 5.56 ms, p95 9.16 ms, max 12.59 ms; HD on median 5.23 ms,
  p95 8.01 ms, max 53.63 ms. GPU strings logged by `HdSurfaceCheck`:
  NVIDIA GeForce RTX 4070/PCIe/SSE2, GL 4.6.0 NVIDIA 621.47, GLSL 4.60 NVIDIA.
- **Captures:** `build/hd-verify/hd8-shore.png` shows visible ripple crest
  shading on the shore water after the shader change.
- **Limitations:** these are title-shore measurements, not an authenticated
  gameplay session. The shoreline fixture shows the HD shader output changed
  with the crest light, but screenshots were not compared against upstream
  117 HD. No gameplay frame times, moving-caster, indoor, teleport or
  1:1 grass/dirt parity evidence was collected.
- **Next exact step:** run an authorized state 30 session with all HD features
  on; record matched frame times, water/shore checks, bridges, underwater
  transitions, moving casters and tooltips.

## HD-9 verification

Run `./gradlew -I tools/verify/phase5.gradle test :compileClientJava checkHdActivation checkPhaseFiveFixture verifyPhaseFive`
for JUnit, a real GL context, a fixed shoreline and both launchers.
The separate `checkHdGameplay` and `checkGpuGameplay` tasks each create a
new default character on a local test server. Run them individually when
authorized. They use a separate user home, write images under
`build/hd-verify` and close the client at the end. No credentials are stored
in the project. The second task includes the HD sweep.

- **Shadow replay.** With opaque untextured casters enabled, the original
  Balanced budget lost 15,187 draws and mutable positions invalidated
  3,049 more in 718 passes (`build/hd-live6.log`). At the same spawn and
  yaw sweep, `build/hd-live7.log` reported 727 passes, 3,239 streamed
  caster submissions and zero skipped draws. Some views used 445 casters.
  The native contact shadow cache now compares the resulting alpha bytes
  under HD and invalidates neighbouring tiles at the one-pixel filter edge.
  `build/hd-live8.log` passed 741 shadow passes without drops. The renderer
  still replays the previous scene. Objects outside the camera frustum,
  transparent geometry and larger crowds need separate checks.
- **Terrain.** Match the pinned [ground selector](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/java/rs117/hd/scene/ground_materials/GroundMaterial.java)
  and [default UV orientation](https://github.com/117HD/RLHD/blob/7084736a64b3c768eb6e7a3de838623fce6366f6/src/main/java/rs117/hd/renderer/zone/SceneUploader.java).
  A nearest-sampled lookup stores world tile and active plane choices.
  Mapped materials repeat once per tile. Native 592 grass and dirt views,
  lighting, bridge planes and layer weights still differ.
- **Overlays.** The compositor releases its texture on toolkit shutdown
  and isolates sampler, upload buffer, blend, texture generation and
  program state. The live check reads 768 pixels across the scene and
  topmost overlay layers, including the transparent centre. The GPU fixture
  adds conflicting GL state, old pixels and half-alpha panels.

## GPU integration and measurements

The [upstream settings](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/java/net/runelite/client/plugins/gpu/GpuPluginConfig.java)
and [colour correction](https://github.com/runelite/runelite/blob/master/runelite-client/src/main/resources/net/runelite/client/plugins/gpu/colorblind.glsl)
inform this adaptation. The upstream renderer consumes OSRS scene callbacks.
Here the existing GL toolkit owns model geometry and the context. The GPU
plugin uses the existing ground meshes and retains one element buffer per
nonempty material layer. One exact comparison of visible tile IDs per mesh
replaces rebuilding every layer when the tile list and order match.
The 592 streaming allocator can select client memory on NVIDIA, so the
terrain cache requests resident storage. Check `vboUploads` in the log.

`build/gpu-live3.log` recorded the following with the local RTX 4070, 856×529,
50 tiles, 2× MSAA, GPU only, VSync off and a 60 FPS target in Lumbridge.
The verifier bypassed and then enabled the cache at the same camera pose.

| Terrain indices | Mean CPU submit time per ground pass | Median frame | p95 frame |
| --- | ---: | ---: | ---: |
| Native, 665 passes | 92.94 µs | 16.65 ms | 17.78 ms |
| Cached VBO, 670 passes | 7.95 µs | 16.65 ms | 17.81 ms |

Frame intervals cover 120 samples after 10 warmup frames. CPU submission
includes warmup and spans the material loop. It excludes the visibility
scan, lighting passes and driver completion. This stationary measurement
does not establish an uncapped FPS gain. Recheck while moving before
optimizing uploads. The live probe verified 4× filtering, deuteranope mode
selection and overlay pixels before and after MSAA context changes.

With the GPU radius of 50 instead of 46, the 512-draw shadow budget had
991 drops in `build/gpu-live2.log`. Rejecting projected cylinders wholly
outside the light box reduced this to 202 in `build/gpu-live3.log`.
Balanced now allows 640 draws. The live test checks for zero cumulative
drops throughout the default Lumbridge sweep. This assertion is specific
to that test scene and quality setting.

`build/gpu-final.log` passed the walk and rotation with 761 shadow passes,
4,070 retained dynamic submissions, 36,064 models or batches culled outside
the light box, zero stale draws and zero budget drops. The equal-length
comparison measured 84.24 µs native and 7.44 µs cached across 670 ground
passes each. Both median frame intervals were 16.67 ms. GPU alone,
GPU with colour correction, GPU with HD, HD disabled and GPU disabled all
passed the live overlay probes.

## HD-10 terrain and GPU zone pass

**GPU partial zone rebuilds.** `GpuTerrain` now partitions the visible
ground mesh into 16×16 world-tile zones and keeps one element buffer per
layer per zone. `GlGroundLayer` builds indices per zone and draws only
nonempty zones; `GpuController` reports `zonesReused`, `zonesRebuilt`
and `zoneUploads`. `buildIndices(tiles, count)` is shared with the native
path and returns the triangle count from `Picket.currentPosition / 2`.
The old little-endian count loop could overcount; the visible-prefix hit
still guards the full-list comparison. `GpuTerrainTest` covers stationary
reuse, two-of-four dirty zones when one column is revealed, bucket order,
scratch aliasing, 50×33 grid zone indexing and plugin-off defaults.

`build/gpu-hd10-live.log` passed `checkGpuGameplay` on the local RTX 4070
with both plugins, 5 live overlay checks, the walk and full rotation:

| Stage | zonesReused | zonesRebuilt | zoneUploads |
| --- | ---: | ---: | ---: |
| Before walk/rotation | 0 | 245 | 118 |
| After walk/rotation | 33,337 | 5,275 | 11,422 |

A full rebuild of all 49 zones × 5 layers would cost 245 zone uploads per
changed frame; the sweep averaged about 5 rebuilt zones per layer-frame
once the view moved. Stationary `Terrain native=true passes=670
meanSubmitNs=100567` versus `native=false passes=670 meanSubmitNs=18667`:
partial zones add per-zone draw calls, so stationary submit time rose from
the earlier 7.44 µs to 18.67 µs while movement upload cost dropped. Frame
medians stayed near 16.6–17.0 ms (60 FPS cap); game-on p95 34.22 ms /
max 57.01 ms includes plugin toggles and scene loads. Re-measure with
an uncapped target before tuning zone size or batching zones.

**Grass and dirt upstream blending.** `HdTerrainMaterial` maps grass IDs to
the three-entry GRASS_1 group and dirt IDs to the three-entry VARIED_DIRT
layout, using the pinned `GroundMaterial.getRandomMaterial` 48-bit seed
modulo group size. `HdGroundTextures` writes both second and third variant
weights into the choice lookup; `terrain.frag` already blends three views
with barycentric weights. Dirt now takes the dirt branch for gloss
0.13/18 and keeps its 0.50 normal strength while grass stays matte with
the mesh normal. The normal-map gate no longer depends on the variant
count. `HdSurfaceCheck` runs dirt with the dirt flag; `checkHdActivation`
passed 10 cycles, 9,216 ground pixels and the dirt/rock/gravel highlight
probes. `HdTerrainMaterialTest` checks slot selection against upstream
seed math across planes and coordinates.

**Stationary packed zone draws.** Per-zone draws raised stationary submit
from 7.44 µs to 18.67 µs because every layer repeated shader setup for each
zone. `GpuTerrain.Batch` now caches each zone's index bytes and packs them
in zone order into one merged buffer per layer. Stationary frames (`begin`
prefix hit) draw that buffer with one call per layer; moving frames keep
per-zone partial uploads and invalidate the merged buffer. `mergedUploads`
counts packed buffer uploads. `build/gpu-hd11-merged2-live.log` passed
`checkGpuGameplay`: stationary submit was 92.20 µs native vs 9.84 µs cached
across 665 passes (median 19.99/20.02 ms at the 50 FPS cap here, p95
20.81 ms; game-on p95 21.58 ms, max 56.45 ms on a scene load). Before
movement `zonesReused=12345 zonesRebuilt=1424 zoneUploads=2312
mergedUploads=296`; after walk/rotation `zonesReused=45575
zonesRebuilt=6463 zoneUploads=13638 mergedUploads=3531`, with all overlay,
HD sweep, clean shutdown and canvas-listener checks passing. The merged
buffer is packed from cached bytes, not rebuilt from tiles; `GpuTerrainTest`
checks zone order, empty-zone dropping and source aliasing. Remaining:
measure unlock-framerate p95 and try larger zones or multi-draw; the first
run (`build/gpu-hd11-merged-live.log`) rebuilt from tiles and measured
41.16 µs cached, which showed the packing cost.

## HD-11 shadow and lighting crowd checks

**Dungeon base 3560,9728.** The opt-in `checkHdShadows` task (`--runelite
--hd-shadows`) loads the crypt scene through the title verifier, freezes
simulation ticks, sets a fixed camera, and cycles HD off, PERFORMANCE,
BALANCED and HIGH. In `build/hd11-shadows-second.log` all three qualities
reported `shadowCasters=85 shadowSkipped=0 stale=0 budgetDrops=0
shadowPasses=10 modelDraws=450 modelShaded=450 litDraws=140 lights=1`, with
`build/hd-verify/hd-shadows-{performance,balanced,high,off,restored}.png`.
The shadow view was `sun=0.539,0.647,0.539
centre=6141.483,-1387.465,6108.075 extents=4096.0,4096.0
depthRange=16384.0`, and restoring HD off produced zero pixel drift. This
crypt has fewer casters than the Performance budget, so it verifies indoor
lighting and quality toggles but not budget pressure.

**Crowd budget pressure.** `checkGameplayCrowdBudgets` runs during
`checkHdGameplay` and `checkGpuGameplay`. At Lumbridge base 3168,3168 the
Balanced view had 217–249 casters, zero drops and zero stale casters. A
PERFORMANCE request applied at the next frame boundary and capped casters at
128 while `budgetDrops` rose; stale stayed 0. After one settle frame, HIGH
reported `shadowBudget=1024`, kept the full 217–251 casters, and added no
further budget drops or skipped casters. The check then restores BALANCED.
The rotation sweep now asserts `stale=0` and `stalePositions=0` instead of
`shadowSkipped=0`, because intentional Performance budget drops stay in the
cumulative counters; the completed sweeps also logged 2 native lights and
181–2,433 lit model draws with zero stale casters. Logs:
`build/hd11-gameplay-third.log` and `build/hd11-gpu-gameplay.log`.

`HdRenderer.drawSummary()` now exposes `shadowBudget=` for the active quality.
`HdSettingsTest` locks the 128/640/1024 caster budgets and 8/4/2 bloom
divisors. `PhaseFiveCheck` prints caught stack traces to stdout so Gradle
keeps failure details. Remaining HD-11 work: measure moving-actor and
offscreen-building caster changes across the frustum, build an independent
light-space caster list when that measurement needs it, and add cutout
shadows for verified alpha-tested materials.

**Native ground UV scale parity.** HD gravel, rock, concrete and the
grass/dirt variant paths now divide world coordinates by the layer's native
`textureScale` instead of a fixed 128. `HdTerrainMaterial.uvScale` rejects
non-positive scales with the 128 fallback; `HdProgram` exposes
`terrainUvScale`, and `terrain.vert` keeps the old 128 fallback when a
caller leaves the uniform unset. `HdRenderer` reports `scaled` draws when a
shaded layer uses a non-128 scale. This brings area overrides such as
overlay scales 256, 192 and 160 back to their native repeat density.
`HdTerrainMaterialTest` covers 128, 256, 192 and fallback values, and
`HdShaderSourceTest` checks the uniform and shader expression.

In game, `build/hd11-terrain-scale-shadows2.log` passed `checkHdShadows`
with `scaled=20` of `terrainDraws=20` in the dungeon crypt for PERFORMANCE
and BALANCED, and `scaled=22` of 22 for HIGH, with zero restored drift.
`build/hd11-terrain-scale-gameplay.log` and `build/hd11-terrain-scale-gpu.log`
passed the full HD and GPU gameplay sweeps with varied grass/dirt draws and
non-128 scales (for example Balanced `varied=1162 scaled=664` in the HD run
and `varied=1148 scaled=820` in the GPU run). The GPU run still passed partial
zones and stationary packed draws: `zonesReused=15884 zonesRebuilt=2001`
before movement and `zonesReused=49315 zonesRebuilt=7035` after; stationary
submit was 78,527 ns native versus 8,094 ns cached across 665 passes.
`build/hd11-terrain-scale-activation.log` passed ten activation cycles.

**Per-triangle corner overlay/underlay roles.** Terrain marks overlay
corners while building ground arrays. `HdGroundRoles` keeps those roles per
tile, uploads one role float per vertex through a secondary texture-coordinate
buffer (`gl_MultiTexCoord1.x`), and leaves native layer cache keys, owner
selection and triangle base selection unchanged. Layers with one role use
separate weight rules: mixed triangles normalize underlay layers by total
underlay weight, normalize overlay layers by total overlay weight, and apply
`clamp(2O - 1, 0, 1)`; single-role triangles keep the native layer weight.
Layers used by both roles fall back to native alpha. A final HD layer sort
puts overlay-role layers after underlay layers only for draw order.

This fixed dark streaks on pathways: an initial attempt added role to the
native layer key and vertex owner, which changed owner selection and dropped
overlay triangles at shared vertices. The final form records role per corner
and keeps native ownership unchanged. `HdTerrainMaterial.layerWeight` has
unit tests for fallback, single-role, underlay normalization and overlay
curve values; shader tests check the role uniforms and curve.

In game, `build/hd12-roles-gameplay4.log` passed `checkHdGameplay` with
Balanced `terrainDraws=3260 roleLayers=2282 overlayLayers=815`, full walk and
rotation, and `HD gameplay sweep passed`. `build/hd12-roles-gpu2.log` passed
`checkGpuGameplay` with Balanced `roleLayers=13024 overlayLayers=4629` and
`GPU gameplay passed`. `build/hd12-roles-shadows5.log` passed `checkHdShadows`
with `roleLayers=20` in the dungeon crypt and zero restored drift.
`build/hd12-roles-activation2.log` passed ten activation cycles. Screenshots
after the fix show no black streaks on Lumbridge pathways.

### HD-10 follow-up — multi-material ground

The previous role sorting and single-role fallback above have been replaced.
Keep the 592 layer key, corner owner and native draw order. Upload the sorted
owner rank beside the role. In the vertex shader, compute membership in the
current material and the materials drawn through this pass before interpolation.
For opaque shader-compatible triangles, normalize by role and apply the
overlay curve once. Source-over alpha is the current contribution divided by
the cumulative contribution. Each later draw therefore preserves the ratio
between earlier materials, even when a material owns corners in both roles.
An unsupported corner keeps the triangle on the native alpha path.

Upstream `grass_*.jpg` / `dirt_*.jpg` are not CC0 in the pinned licence
list, so native rotated views remain.

### HD-10 through HD-12 — region shifts, offscreen shadows and water

- Store the source plane before bridge linking and cache a variant texture
  for each plane. Reduce the scene origin modulo the layer repeat length
  before adding local coordinates. `checkHdActivation` compares the same
  world patch at scale 192 with two origins and different player planes.
- `checkHdBridge` walks from the courtyard to 3247,3226 and on to 3262,3226,
  then returns to 3247,3226. Compare the two banks and stone parapet in
  the 856×529 captures. Run with a local 592 server and a fresh default
  verification profile. The route signs in with a disposable character.
- Collect ready, opaque model ranges at all three camera rejection points.
  Copy the model transform immediately. Cull against the light box, check
  buffer revisions on replay and apply the same budget as visible casters.
  Prioritize using the model translation axes (6893 = X, 6892 = Z).
- Resolve the current world rectangle once before the first depth-water
  draw. Test refracted offsets against foreground and clear depth. March
  up to twelve eye-space reflection samples, fading edge hits to the sky.
  The GL test measures green displacement from submerged stripes and
  red reflections from a wall outside the measured pixels.

### HD-15 — static scenery, planar reflections and GPU distance

- `Class16_Sub1.method5344` publishes the selected scene bounds after
  tile visibility is known. `HdStaticScene` walks linked bridge tiles and
  filters roof masks, face alpha, unsupported materials and streamed models.
  Camera-hidden ranges feed the next light pass. A visible corner leaves
  that object's shadow to the existing model path.
- `HdWaterMirror` reflects the static ranges about the first depth-water
  height into an isolated 384×384 colour and depth target. Missing surfaces
  and other heights retain the earlier screen-space and sky paths.
  Native underwater batches run independently. On return to the surface
  resolve fresh colour and depth. Refraction fades over the final 32 eye-space
  units above a submerged object.
- `checkHdActivation` covers an object fully outside an orthographic view
  and a submerged striped floor at two depths. `checkHdBridge` requires
  early shadow submissions, hidden mirror draws, linked tiles and underwater
  pass changes. A unit test constructs a three-level linked tile stack.
- `checkGpuGameplay` dispatches Alt and wheel input to the game canvas.
  It checks the saved plugin distance, effective radius, far plane and
  unchanged vanilla fog, then restores the previous plugin value.

### HD-16 — reflection culling, elevations and moving models

- `HdWaterLevels` records flat native triangles by tile. Each layer ranks
  up to 16 visible height candidates by tile count and breaks ties by
  height. The first two distinct levels submitted across layers get
  scissored 384×384 slots in a shared colour and depth target. Other
  heights use the existing fallback. A pass change clears slot validity.
- `HdMirrorFrustum` tests transformed bounds against six reflected clip
  planes and the waterline before binding geometry. With water and model
  shading enabled, `HdAnimatedReflections` retains up to 64 streamed opaque
  batches for one frame. Two sets of bounded shadow streams keep current
  uploads from overwriting the prior pose. Changed buffers or a change
  of region or plane invalidate the old pose.
- Before and after at 3247,3226, yaw 0, 856×529, 30 warmup frames and
  180 measured frames. The original fixed interval logged 39,405 mirror
  draws across 213 captures. The new interval logged 28,820 including
  3,260 animated draws across 213 captures. Median/p95 moved from
  20.04/21.51 to 20.02/21.06 ms at the frame cap. NPCs vary between runs.
  See `build/hd16-start.log` and `build/hd16-lit.log` for these intervals.
- The live route now crosses the northern covered bridge via 3248,3255,
  3235,3261 and 3229,3261. At the middle tile the linked riverbed, deck
  and upper tile had source planes 0/1/2. The upper tile occupies scene
  plane 1 after the native bridge shift. See `build/hd-verify/hd-bridge-stacked.png`.
  Both Lumbridge crossings showed a single water height.

### HD-17 — local lighting

- The plugin exposes independent point lights and strength (0–200%).
  Defaults follow the existing shadow switch at 100%. At zero the render
  plan omits HD point lights. The native additive ground pass stays intact.
- Terrain and water share an immutable selection for each source plane
  per surface pass. `HdSceneLights` ranks native light volumes relative to
  the player (camera for login views) and honours upward and downward propagation. Models retain
  native per-draw assignments. Shared Hermite falloff reaches zero at the
  radius. Apply local terrain light to the texture before baked shade.
  Water receives diffuse light and ripple highlights. Where native
  ground lights already add direct diffuse colour, HD adds a soft indirect
  tint and material highlights.
- Verify with `checkHdActivation` for offscreen water and atlas sampling,
  `checkHdShadows` for the dungeon with independent lighting at 100 and 0,
  and `checkPhaseFiveFixture` for terrain and model colour and shadow deltas.

### HD-18 — object and spell lights

- `HdEmitters` uses the 592 scene definitions observed in Lumbridge
  (`build/hd18-locs.log`). Candles 37007, 45270 and 45272–45277, lantern
  45269, torch 45271, ranges 114 and 45319, fireplace 36815 and furnace
  45310 have local profiles. Colours, heights and radii are tuned locally.
  Fire, water and earth graphics use the local server's
  `ModernSpellScript` cast, projectile and impact IDs. `HdSpellEmitters`
  reproduces the upstream RLHD `lights.json` entries for the elemental
  spells, including offsets, colours, radii, strengths and multi-emitter
  casts and projectiles. The port scales upstream strength by 0.1 at the
  emit boundary. An actor contributes at most one active profile. Unknown
  IDs add no light.
- `HdSceneLights` inspects a 14-tile radius around the player or login
  camera during surface selection. Respect roof masks and the linked tile's
  source plane. Projectile positions come from the interpolated render
  coordinates. Model draws preserve native assignments, adding intersecting
  emitters from the active plane only when a slot is free.
- `HdLightSelection` bounds each plane to four slots. Rank by distance   to the volume, with a 64-unit advantage for incumbents, 256 for short
  spells and one full collection window of priority for travelling
  projectiles. Duplicate effects at the same origin share a slot, while distinct
  emitter parts of one source keep separate slots. A departing
  source fades for 120 ms before replacement. Object and native lights
  rise over 160 ms and effects over 40 ms. The first view starts fully lit.
  The frame clock drives these changes with a 50 ms step limit. Clear
  history on a rebase, floor switch, large jump, disabled lights or a
  gap longer than 500 ms.
- `checkHdBridge` injects a temporary client-local Fire Strike
  projectile, compares both sides of the courtyard path and checks expiry.
  The route then checks selection under contention, bank continuity and
  the northern stack. Compare the furnace at 3229,3261 with point lights
  enabled and disabled. Counters are cumulative per-plane selections.

### HD-19 — zone lighting and wall visibility

- Each plane tracks a rolling 5×5 grid of 8×8 tile zones. A zone keeps
  four slots with the HD-18 fade and retention rules. Reuse overlapping
  zones as the player moves. Reset a slot when its zone key changes.
  The collector covers a 24-tile radius around the player or login camera.
- On OpenGL 3+ `HdLightAtlas` supplies a nearest-filtered 64×64 RGBA32F
  texture on unit four per rendered plane. See HD-20 for the updated
  visibility mask and position/colour layout.
  This preserves the existing material batches. Earlier contexts retain
  per-plane uniforms. Model origins use CPU zone lookup.
- `HdLightWalls` follows the collision map's projectile-blocking edges,
  including diagonal walls and map offsets. A ray through a tile corner
  can pass if either route is open. This is a tile approximation. It
  does not model wall height or clip against individual triangles.
- Use the current 592 spell IDs from `ModernSpellScript`. Fire Strike
  uses 99/100/101, Air Strike uses 90/91/92. Air, binding, god spells
  and Storm of Armadyl use local colours and radii.
- `checkHdActivation` tests a light across a zone boundary while a wall
  opens and closes. `checkHdBridge` checks zone uploads, occlusion, a
  moving projectile and the furnace. `checkHdCombat` is a separate
  loopback-only test for a prepared character supplied through process
  variables `HD_TEST_PLAYER` and `HD_TEST_LOGIN`. It may move the
  character and consume runes. It selects Fire Blast (component 63,
  graphics 129/130/131) and checks caster and impact graphics, damage,
  effect lighting and atlas activity. NPC action 22 uses `NpcTarget`
  to encode OPNPCT (34) for the local server.

### HD-20 — crowded lighting and instance rebuilds

- Terrain and water blend up to four zone selections near corners.
  Each 8×8 zone has a one-tile border in the visibility atlas. The five
  by five masks occupy 50×50 texels. Columns 50–57 hold four pairs of
  position/radius and colour values per zone row. Every contributing
  selection checks the same receiver tile, including across closed walls.
  Models still use the origin zone and preserve native assignments.
- A new surface array invalidates selection history even at the same base.
  Instance rays use destination collision flags and reject absent chunks.
  The shared map loader registers copied lights on the destination plane
  using its height. Projectile-solid scenery blocks rays through intermediate
  tiles. An occupied endpoint may still emit or receive light.
- A native light takes precedence over decorative emitters on the same
  tile within 64 horizontal and 128 vertical scene units. Cast effects
  and separate native entries remain independent. The native additive
  ground pass is unchanged. Diagnostics count zone selections per frame,
  so `nativeOverlaps`, `crowdedZones` and `instanceZones` can count a
  single source multiple times.
- `checkHdInstance` finds a well-lit dungeon chunk from the local cache,
  feeds rotated copies through the client instance loader and moves the
  camera across the boundary and back. A copy upstairs checks destination
  plane registration. This controlled scene runs at the login screen.
  `checkHdActivation` checks pixels for duplicate lamps, adjacent crowded
  selections and a closing wall. `checkHdBridge` and `checkHdGameplay`
  use disposable characters on the loopback server.

### HD-21 — server instances and height-aware lighting

- `HdWallHeights` records the top of static cardinal wall models around
  the player. At a projectile-blocking edge, compare interpolated ray Y
  against that top. Smaller Y is higher. Receivers use the terrain height
  at the tile centre or the transformed model midpoint. Unknown geometry,
  diagonal walls, exact corner crossings and solid intervening objects
  retain conservative collision checks. Water uses the terrain sample.
- `HdModelLights` blends independently faded selections over the same
  two-tile band as the terrain shader. Merge by source identity and part,
  keep visible native assignments, then take the largest remaining
  weighted gains up to four slots. More than four distinct sources can
  still compete. `blendedModels` counts models in the transition band.
- Zone atlas packing reads the reusable selection buffer directly. Equal
  planes skip redundant texture uploads. The renderer reuses a selection
  within each model transform and shares identical packed light snapshots
  across models. The shader receives only slots below `hdLightCount`.
  Inspect `atlasReuses`, `modelLightReuses`, `sharedModels`, `measuredWalls`
  and `clearedWalls` alongside frame p95 and maximum. Counts accumulate
  across frames.
- [Server fixture](tools/verify/instance/README.md) exercises a real
  dynamic rebuild and movement. Keep the rotated login scene for testing
  upstairs copies and independent chunk rotations.

## Next passes

1. **Terrain.** Capture a second live multi-level location and an instance.
   Compare authorized grass and dirt images when available.
2. **Shadows.** Quantify shadow changes at a fixed receiver during camera
   rotation. Extend coverage to static decorations and verified cutouts.
3. **Water.** Find a live location with two visible pool heights and check
   slot selection while moving. Profile textured cutouts and animated
   silhouettes without changing the native transparency order.
4. **Lighting.** Test rotated multi-plane chunks through the server,
   diagonal and animated wall geometry, water receiver height and
   over-budget model selections. Stabilize the combat
   fixture with a stationary NPC and confirm spell selection before casting.
   Audit player targeting separately.
5. **GPU follow-up.** Profile moving views with zone batching or
   multi-draw to recover stationary submit time, compare CPU submission,
   bytes uploaded and frame p95 at equal uncapped settings, and test other
   zone sizes. Audit 592 map streaming and UI scaling separately before
   offering OSRS-specific controls.
