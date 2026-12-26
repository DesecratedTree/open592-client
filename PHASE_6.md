# Phase 6 dependency inventory

The scope is Java sources under `runetek5/client`, including the RuneLite bridge.
Counts are literal owner/member occurrences after removing comments and imports,
including writes. The baseline is the staged 5AI tree. The final column lists
the original callers. Across these 14 references, direct uses fell from 251
to 26. This measure includes the new accessors themselves. For broader
package coupling see [Phase 5](PHASE_5_INVENTORY.md).

| Legacy reference | Before | After 6C | Original callers |
| --- | ---: | ---: | --- |
| `Static384.aClass244_1` | 51 | 5 | ClientBootstrap, CameraZoomController, ClientInput, MenuActionDispatcher, MenuSelection, DeobGameClient, InterfaceContent, InterfaceKeys, KeyboardOpcodes |
| `Class126.aClass183_28` | 7 | 1 | MenuActionDispatcher, MenuBuilder, MenuSelection, DeobGameClient |
| `Country.aBoolean692` | 6 | 2 | ClientBootstrap, SceneCommands, MenuSelection, DeobGameClient |
| `Static1.aClass16_Sub1_Sub5_Sub1_1` | 53 | 1 | CameraTransition, Class3_Sub4, SceneCommands, ClientDiagnostics, MenuActionDispatcher, DeobGameClient, EntityPlacement, InterfaceContent, AppearanceOpcodes, ChatOpcodes, ClientActionOpcodes, GameStateOpcodes, SocialOpcodes, StringOpcodes |
| `Class50_Sub1.anInt3453` | 27 | 1 | SceneCommands, ClientDiagnostics, MenuActionDispatcher, DeobGameClient, CameraOpcodes, GameStateOpcodes |
| `OpenGLTextureCache.anInt1771` | 27 | 1 | SceneCommands, ClientDiagnostics, MenuActionDispatcher, DeobGameClient, CameraOpcodes, GameStateOpcodes |
| `Class93.aClass16_Sub1_Sub5_Sub2Array1` | 15 | 2 | LoginScene, MenuActionDispatcher, DeobGameClient, EntityPlacement, OverheadSprites, SceneUpdates |
| `Static267.aClass16_Sub1_Sub5_Sub1Array1` | 12 | 1 | MenuActionDispatcher, EntityPlacement |
| `Class70.aClass164ArrayArrayArray5` | 5 | 5 | DeobGameClient, SceneTileEntities, SceneUpdates |
| `ParticleBinaryTree.method5121` | 15 | 1 | ComponentAccess, InterfaceHookQueue, ClientActionOpcodes, ComponentTreeOpcodes, ExplicitComponentOpcodes, OpcodeDispatcher |
| `EnvironmentSampler.method3230` | 7 | 1 | MenuActionDispatcher, InterfaceContent, ComponentActionOpcodes, ComponentTreeOpcodes, InterfaceOpcodes |
| `Class4_Sub36.aClass247ArrayArray2` | 6 | 1 | ComponentTreeOpcodes, InterfaceOpcodes, ScriptInterpreter |
| `MusicPatch.aBoolean507` | 6 | 2 | ClientBootstrap, DebugOverlay, FeatureCommands |
| `VertexDeclarationComponent.anInt6667` | 14 | 2 | ConsoleCommands, SystemCommands, GameState, Js5Connection, GameStateMapping, LoginOpcodes, WorldListOpcodes |

## Ownership

- **6A** Through 6C keyboard construction stayed in ClientBootstrap and polling in ClientInput.
  KeyState reads the attached keyboard. Camera, menu and script keycodes stay
  with their callers. MenuState owns access to the live deque and shift-click
  flag. RuneLite walks the links independently of the client traversal cursor.
- **6B** SceneEntities resolves the live local player and server slots. The
  RuneLite adapter still maps X to anInt6892 and Y to anInt6893. Script world
  coordinates use anInt6893 for X and anInt6892 for Y. SceneAccess reads the
  region origin and visits ground piles in X then Y order. Scene updates and
  tile mutation remain in their original owners.
- ComponentAccess.lookup preserves lazy loading and slot -1 for the parent.
  cachedGroup reads original component order without loading. ScriptInterface
  consumes just that group. The existing hook queues still schedule events.
- GameState.current reads the client state for console, scripts and RuneLite.
  JS5 still owns its fatal-error write.
- **6C** ClientFeatures.BuiltIn orders console handlers and preference callbacks.
  Camera, cursor and tweening persist. FPS visibility and the frame limit are
  session settings. DebugOverlay owns the visibility flag. Renderer setup and
  lifecycle reset requests stay separate. See [the feature guide](CLIENT_FEATURES.md).

- **6D** CanvasInput now owns device attachment, replacement and removal.
  ClientInput still polls and drains events. See the [extension guide](CLIENT_FEATURES.md)
  for game-thread ordering, focus reset and shutdown boundaries.
- **6E** CursorFeature handles local commands and script preference changes.
  MenuSelection owns hit testing. CursorController reads the existing applied
  ID and requests changes through SignLink. Static368.method4938 and
  BillowNoiseGenerator.method4409 remain annotated delegates. See the
  [worked example](CLIENT_FEATURES.md) for registration and verification.
