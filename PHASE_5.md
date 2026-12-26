# Phase 5 – Organize the remaining 592 client code

This is the original scope and baseline. See the [live handoff](REFACTOR_HANDOFF.md)
for progress through 5AI, outstanding checks and the proposed Phase 6 work.
The [retained class inventory](PHASE_5_INVENTORY.md) covers 159 remaining
types, their callers and initialization constraints.

Start with the data read by the client, then follow it through the network,
scripts, interfaces and scene. Give each responsibility one named entry point
that future features can use without depending on a numbered class.

## Baseline and boundaries

The Java source root below is `src/client/src/main/java/com/jagex/game/runetek5`.
At planning time `deob/` contains 261 Java files. Of these, 163 start with
`Class` and a number, 57 start with `Static` and a number, and 41 have other
names. Thirteen files declare native methods. The latter group overlaps the 41.
There are 67 Java files under `client/` with explicit imports from `deob`.

The [634 package tree](https://github.com/2011Scape/634-client/tree/50152f5f6ecd3ffa2f93ef8205de66c867b3337e/src/commonMain/kotlin/com/jagex/game/runetek5)
separates input, windows, encoding, JS5 requests, configuration, world maps,
entities and rendering. Follow those ownership boundaries in Java. Reuse
existing 592 packages and keep this revision's packet formats, script opcodes
and lifecycle. Proposed class names below describe new code.

For each candidate, trace callers, mutable fields, static initialization,
package-private access and any reflective or native references. Move a cohesive
type with its original name and annotations only when its consumers can follow.
For mixed classes, extract one responsibility at a time and keep the annotated
method as a delegate. Keep one copy of mutable state. Avoid widening visibility
just to move a file.

## 5A – Encoding and persisted settings

1. Start with `GameCanvas.method4864`, called from `PcmPlayer`. Identify the
   persisted variable table and move its record reader to `vardomain`. Leave
   AWT painting untouched. Test versions 0 and 1, short input, exact six-byte
   record lengths, invalid indices, disabled entries and restricted values.
   Assert both table changes and the final packet cursor.
2. Isolate the instance codec in `Huffman` under `encoding`. Check known
   encoded bytes, nonzero offsets, and consumed and produced byte counts.
   Leave unrelated static methods and protocol constants with their owners
   until classified.
3. Review `DequeIterator` and `CacheableNodeByteArray` against `cache.node`.
   Check traversal order, removal during iteration and byte-array ownership.
   Keep unrelated model and UI helpers out of the cache package.

Deliver the settings reader and its tests first. Review the codec and cache
changes separately so each can be reverted independently.

## 5B – Remote requests and inbound packets

- Put the remote request lifecycle from `RemoteFileWorker` under
  `js5.request.remote`, beside `js5.request.local`. Keep connection retries in
  `client.network.Js5Connection`. Test priority order, interrupted reads,
  reconnect requeueing and completion exactly once.
- Trace `Class6.method4188` into `FloType.method2816`. The latter reads and
  dispatches server packets inside a floor definition class. Extract framing
  into `network.packet` first. Preserve the outer disconnect and diagnostic
  paths. Test fragmented headers, fixed and variable lengths, consecutive
  packets and the return value when more input is needed.
- Move dispatch one packet family at a time, starting with a small handler
  with observable state. Verify cursor position, packet history and callbacks
  after each fixture. Keep the tick's packet budget unchanged.

## 5C – Definitions and audio

- After 5B, isolate floor decoding in `config.flo` and `config.flu` alongside
  `FloTypeList` and `FluTypeList`. Review `QuickChatValueType` with
  `config.quickchat`. Check missing values, defaults, terminators, derived
  colours and cache reuse against 592 fixtures.
- Separate `Resampler` sample conversion into `sound`. Check identical output
  samples, lengths, offsets and equal-rate behaviour. Leave unrelated strings
  used by `FrameRenderer` until their initialization order is understood.

## 5D – Script execution and interface hooks

`Static271` spans 5,230 lines. Route hook execution and interface on-load
calls through a small `client.script` API first. Keep queue order and dynamic
child validation in `client.ui.InterfaceHookQueue`. Retain a single interpreter
state while extracting individual opcode groups. Start with arithmetic or
string operations before UI mutations. Check stack contents and pointers,
argument order, nested calls, instruction limits and failure diagnostics.
Keep opcode extraction separate from any change to script storage.

## 5E – Window, mouse and menu handling

After 5A, isolate the canvas host in `client.window`. Compare `MouseManager`
with `LegacyMouseManager` before extracting event collection into
`client.input.mouse`. Keep menu construction and selection in `client.menu`.
Verify focus loss, button release, wheel modifier precedence, menu order and
RuneLite event consumption. Keep camera easing in `FramePresentation` and
leave tick accounting and frame-clock ownership unchanged.

## 5F – World map, entities and rendering

- Extract `Static148` map decoding and tile drawing separately into
  `graphics.map.worldmap`. Check tile edges, underlay colours and clipping.
- Review `ObjStackEntity` for `entity.grounditem`, `SceneLocEntity` for
  `entity.gameobject`, and `PositionedGfx` and `SpotAnimation` for `entity`.
  Keep update, placement and drawing separate. Check spawn and expiry ticks,
  planes, stacking order and overlay coordinates.
- Move texture operations into `config.material.texture.operation` and review
  `Class57_Sub1_Sub1` alongside `SpriteSM` for `graphics.sprite`. Handle
  `GlVboElementsArrayBuffer`, `ReflectingTextureEffect` and `WaterfallEffect`
  separately under `toolkit.opengl.buffer` and `toolkit.opengl.effect`.
  Compare matched software and OpenGL scenes with the pre-pass baseline.
  Check resource release and renderer switching.

## Completion checks

- For each slice, record the old entry point, new owner, migrated callers,
  tests and any remaining compatibility dependency. Recount direct imports
  and identify which callers still need numbered members. Preserve the
  `deob.client` entry point and leave native classes in place until their
  binary bindings can be verified. Record uncertain ownership explicitly.
- Run `./gradlew test :compileClientJava` on Java 8 after each slice. Check
  test and skip counts, including real-GL proofs where present. Exercise
  vanilla and RuneLite startup, login screen and clean shutdown. For gameplay
  changes, also verify the affected in-game path or record the blocker.
- Check the staged diff for annotation loss, duplicate state, unrelated edits
  and whitespace errors. Keep changes staged for user review.
