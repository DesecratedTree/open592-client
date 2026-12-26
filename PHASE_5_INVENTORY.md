# Phase 5 retained class inventory

[Handoff](REFACTOR_HANDOFF.md) · [Ownership guide](CLIENT_FEATURES.md)

The 5AH pass leaves **159** source files under [deob](src/client/src/main/java/com/jagex/game/runetek5/deob/), down from
261 at the start of Phase 5. These include 83 Class-numbered files, 49
Static-numbered files and 27 others. The 13 JNI classes are part of that last
group. Start with Class126, Class50_Sub1 and Static1 when tracing high-use client reads.

## Reading the tables

- **Users** counts distinct compiled outer classes within runetek5 that refer
  to each type, including field and signature dependencies. **Client** is the
  subset under runetek5.client. One example is shown, preferring a client user.
  The client subtree has 112 compiled users of 141 distinct deob types
  across 670 edges. Imports, reflective strings and native calls are excluded.
- **Fields** shows instance / static field counts. **Init** marks a compiled
  static initializer (136 types). A dash means none was found.
  Check any initialized class for singleton identity, array allocation and
  initialization order before moving it. For each row without a specific note,
  the final column samples declared static state or methods to trace first.
- No literal reflective lookup of a retained deob name was found in runetek5.
  The wheel listener now resolves in client.input.mouse. Dynamic names and
  native symbols still need runtime checks. A zero Java user count alone
  does not establish that a type can be removed.
- Recheck after compiling with JDK 8. Run `jdeps -verbose:class -filter:none build/classes/java/client/com/jagex/game/runetek5`.
  Filter destinations to runetek5.deob, fold nested callers into the outer
  class and remove self references. Use `javap -p -classpath build/classes/java/client`
  with the fully qualified class names for field and initializer checks.

## Entry points (2)

Preserve public compatibility paths while moving the implementations behind them.

| Type | Users | Client | Example user | Fields | Init | State or constraint |
| --- | ---: | ---: | --- | --- | :---: | --- |
| [client](src/client/src/main/java/com/jagex/game/runetek5/deob/client.java) | 33 | 8 | `GraphicsCommands` | 3 / 2 | yes | Applet and bootstrap entry point. Check launcher and shell consumers together. |
| [Static271](src/client/src/main/java/com/jagex/game/runetek5/deob/Static271.java) | 4 | 1 | `ClientScriptEngine` | 0 / 1 | yes | Original script delegates, profiling stubs and an unrelated cache. |

## JNI (13)

Keep these binary names, native signatures and inheritance relationships together. Check native loading on each supported platform.

| Type | Users | Client | Example user | Fields | Init | State or constraint |
| --- | ---: | ---: | --- | --- | :---: | --- |
| [qa](src/client/src/main/java/com/jagex/game/runetek5/deob/qa.java) | 12 | 0 | `UnlitEffect` | 12 / 12 | yes | JNI · Toolkit |
| [na](src/client/src/main/java/com/jagex/game/runetek5/deob/na.java) | 9 | 0 | `da` | 1 / 0 | – | JNI · MemoryPool |
| [n](src/client/src/main/java/com/jagex/game/runetek5/deob/n.java) | 3 | 0 | `da` | 13 / 0 | – | JNI · DrawableItem |
| [da](src/client/src/main/java/com/jagex/game/runetek5/deob/da.java) | 2 | 0 | `n` | 5 / 0 | – | JNI · Model |
| [ha](src/client/src/main/java/com/jagex/game/runetek5/deob/ha.java) | 1 | 0 | `qa` | 3 / 0 | – | JNI · Class65 |
| [i](src/client/src/main/java/com/jagex/game/runetek5/deob/i.java) | 1 | 0 | `qa` | 1 / 0 | – | JNI · Ground |
| [ia](src/client/src/main/java/com/jagex/game/runetek5/deob/ia.java) | 1 | 0 | `qa` | 1 / 0 | – | JNI · NativeSprite |
| [k](src/client/src/main/java/com/jagex/game/runetek5/deob/k.java) | 1 | 0 | `qa` | 1 / 0 | – | JNI · NativeSprite |
| [p](src/client/src/main/java/com/jagex/game/runetek5/deob/p.java) | 1 | 0 | `qa` | 1 / 0 | – | JNI · Shadow |
| [ra](src/client/src/main/java/com/jagex/game/runetek5/deob/ra.java) | 1 | 0 | `qa` | 1 / 0 | – | JNI · NativeSprite |
| [s](src/client/src/main/java/com/jagex/game/runetek5/deob/s.java) | 1 | 0 | `qa` | 1 / 0 | – | JNI · AbstractFontRenderer |
| [sa](src/client/src/main/java/com/jagex/game/runetek5/deob/sa.java) | 1 | 0 | `qa` | 1 / 0 | – | JNI · ComponentSurface |
| [ka](src/client/src/main/java/com/jagex/game/runetek5/deob/ka.java) | 0 | 0 | – | 1 / 0 | – | JNI · AbstractFontRenderer |

## Instance types (69)

Separate unrelated static behavior from object state before moving the instance type. Check constructors, superclass access and shared caches.

| Type | Users | Client | Example user | Fields | Init | State or constraint |
| --- | ---: | ---: | --- | --- | :---: | --- |
| [Class126](src/client/src/main/java/com/jagex/game/runetek5/deob/Class126.java) | 69 | 27 | `GameShell` | 3 / 6 | yes | Menu deque, skill table and SignLink. Separate readers before moving the deque. |
| [Class50_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/Class50_Sub1.java) | 101 | 23 | `ClientBootstrap` | 2 / 6 | yes | Preferences also expose scene coordinates and lookup tables. Preserve preference decoding. |
| [Class83](src/client/src/main/java/com/jagex/game/runetek5/deob/Class83.java) | 190 | 15 | `Class173` | 1 / 1 | yes | Localized labels constructed across many classes. Move chat behavior first. |
| [Class183](src/client/src/main/java/com/jagex/game/runetek5/deob/Class183.java) | 114 | 15 | `PingWorker` | 2 / 6 | yes | Deque sentinel and iteration state. Preserve intrusive node identity. |
| [Class4_Sub12_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub12_Sub1.java) | 88 | 15 | `PingWorker` | 2 / 2 | yes | Shared bit cursor and frame pacer. Keep one publisher for frame time. |
| [Class4_Sub1_Sub11](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub1_Sub11.java) | 65 | 11 | `FrameRenderer` | 4 / 18 | yes | Pending changes, protocol data and clock delegates. Check initialization order. |
| [Class196](src/client/src/main/java/com/jagex/game/runetek5/deob/Class196.java) | 36 | 11 | `ViewportLayout` | 4 / 5 | yes | NPC definitions and interface helpers. Check cache availability before moving readers. |
| [Class93](src/client/src/main/java/com/jagex/game/runetek5/deob/Class93.java) | 49 | 10 | `DefinitionLoading` | 3 / 8 | yes | NPC slot array is shared by scene, updates and plugins. |
| [Class4_Sub43](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub43.java) | 39 | 10 | `SceneCommands` | 2 / 4 | yes | `aClass76_99`, `aClass49_2`, `method5410()` |
| [Class215](src/client/src/main/java/com/jagex/game/runetek5/deob/Class215.java) | 107 | 9 | `PingWorker` | 1 / 4 | yes | Outbound packet descriptors. Keep opcode and size tables in lockstep. |
| [Class186](src/client/src/main/java/com/jagex/game/runetek5/deob/Class186.java) | 38 | 9 | `GameShell` | 1 / 9 | yes | Trigger definitions and startup constants. Preserve trigger identity. |
| [Class180](src/client/src/main/java/com/jagex/game/runetek5/deob/Class180.java) | 28 | 9 | `DefinitionLoading` | 2 / 3 | yes | `aClass183_39`, `aClass247_16`, `method4115()` |
| [Class133](src/client/src/main/java/com/jagex/game/runetek5/deob/Class133.java) | 32 | 8 | `CameraTransition` | 4 / 2 | – | `aClass249_1`, `anInt4125`, `method3349()` |
| [Class4_Sub18](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub18.java) | 31 | 8 | `GameShell` | 1 / 1 | – | Interface loading posts the loaded event before marking the group ready. |
| [Class249](src/client/src/main/java/com/jagex/game/runetek5/deob/Class249.java) | 30 | 8 | `GraphicsCommands` | 2 / 4 | yes | `aFloat213`, `aClass83_143`, `method5323()` |
| [Game](src/client/src/main/java/com/jagex/game/runetek5/deob/Game.java) | 51 | 7 | `ClientBootstrap` | 2 / 4 | yes | `aClass22_160`, `anInt3569`, `method2942()` |
| [Class4_Sub23](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub23.java) | 31 | 7 | `CameraTransition` | 15 / 3 | – | `aClass57_16`, `aClass76_39` |
| [Class222](src/client/src/main/java/com/jagex/game/runetek5/deob/Class222.java) | 27 | 7 | `CacheBootstrap` | 4 / 4 | yes | `aClass212_8`, `aClass219_6`, `method4980()` |
| [Class230](src/client/src/main/java/com/jagex/game/runetek5/deob/Class230.java) | 26 | 7 | `ArchiveLoading` | 1 / 6 | yes | `aClass76_90`, `aString62`, `method5094()` |
| [Class120](src/client/src/main/java/com/jagex/game/runetek5/deob/Class120.java) | 25 | 6 | `DisplayCommands` | 6 / 4 | yes | `aClass83_113`, `anInt5352`, `method4107()` |
| [Class190](src/client/src/main/java/com/jagex/game/runetek5/deob/Class190.java) | 20 | 6 | `StartupParameters` | 4 / 3 | yes | `aClass22_257`, `anIntArray376`, `method4216()` |
| [Class269](src/client/src/main/java/com/jagex/game/runetek5/deob/Class269.java) | 20 | 6 | `DisplayCommands` | 10 / 1 | – | `anInt7339`, `method5661()` |
| [Class60](src/client/src/main/java/com/jagex/game/runetek5/deob/Class60.java) | 18 | 6 | `CacheBootstrap` | 1 / 3 | yes | `aClass76_23`, `aClass139_1`, `method1588()` |
| [Class22](src/client/src/main/java/com/jagex/game/runetek5/deob/Class22.java) | 117 | 5 | `DebugOverlay` | 2 / 1 | yes | Server packet descriptors are compared by identity. Retain singleton registration order. |
| [Huffman](src/client/src/main/java/com/jagex/game/runetek5/deob/Huffman.java) | 30 | 5 | `LoginLoading` | 1 / 5 | yes | `aClass83_74`, `aClass22_159`, `method2932()` |
| [Class177](src/client/src/main/java/com/jagex/game/runetek5/deob/Class177.java) | 29 | 5 | `ClientBootstrap` | 4 / 6 | yes | `aClass57_20`, `aShortArray179`, `method4087()` |
| [Class229](src/client/src/main/java/com/jagex/game/runetek5/deob/Class229.java) | 22 | 5 | `LoginController` | 2 / 2 | yes | `aClass89_10`, `aClass215_85`, `method5086()` |
| [Class149](src/client/src/main/java/com/jagex/game/runetek5/deob/Class149.java) | 20 | 5 | `ClientLoop` | 2 / 5 | yes | `aClass83_95`, `aClass83_96`, `method3558()` |
| [RuntimeException_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/RuntimeException_Sub1.java) | 20 | 5 | `DisplayCommands` | 2 / 4 | yes | `aBoolean425`, `anInt4620`, `method3624()` |
| [Class4_Sub17](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub17.java) | 19 | 5 | `ViewportLayout` | 6 / 4 | yes | `aClass215_27`, `aShort18`, `method2015()` |
| [Class120_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/Class120_Sub1.java) | 16 | 5 | `ShellBootstrap` | 3 / 4 | yes | Scene worker with an audio helper. Keep its renderer thread lifecycle intact. |
| [Class4_Sub7](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub7.java) | 41 | 4 | `ArchiveLoading` | 1 / 6 | yes | `aClass7_2`, `aClass83_18`, `method631()` |
| [Class111](src/client/src/main/java/com/jagex/game/runetek5/deob/Class111.java) | 23 | 4 | `SceneCommands` | 1 / 7 | yes | `aClass22_150`, `aBoolean282`, `method2809()` |
| [Class4_Sub25](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub25.java) | 17 | 4 | `DefinitionLoading` | 2 / 4 | yes | `aClass104_2`, `aClass197_1` |
| [Class75](src/client/src/main/java/com/jagex/game/runetek5/deob/Class75.java) | 17 | 4 | `DefinitionLoading` | 2 / 6 | yes | `aClass215_31`, `aClass22_102` |
| [Class145_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/Class145_Sub1.java) | 17 | 4 | `DefinitionLoading` | 1 / 3 | – | `aClass81_2`, `aFloat222`, `method5615()` |
| [Class62](src/client/src/main/java/com/jagex/game/runetek5/deob/Class62.java) | 13 | 4 | `DefinitionLoading` | 3 / 1 | – | `aFloat49`, `method1606()` |
| [Class4_Sub29](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub29.java) | 12 | 4 | `StartupParameters` | 1 / 3 | yes | `aBoolean423`, `anInt4588`, `method3601()` |
| [Class65](src/client/src/main/java/com/jagex/game/runetek5/deob/Class65.java) | 55 | 3 | `SceneCommands` | 4 / 0 | – | Native terrain implementation ha extends this base. Verify JNI descriptors. |
| [QuickChatValueType](src/client/src/main/java/com/jagex/game/runetek5/deob/QuickChatValueType.java) | 30 | 3 | `Js5GroupLoader` | 4 / 4 | yes | `aClass21_9`, `aBoolean269` |
| [Class4_Sub1_Sub2](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub1_Sub2.java) | 27 | 3 | `ClientBootstrap` | 1 / 5 | yes | `aShortArrayArray1`, `aStringArray2`, `method156()` |
| [TileLighting](src/client/src/main/java/com/jagex/game/runetek5/deob/TileLighting.java) | 25 | 3 | `ArchiveLoading` | 13 / 4 | yes | `aClass76_50`, `aClass83_99`, `method3694()` |
| [Class4_Sub36](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub36.java) | 24 | 3 | `ComponentTreeOpcodes` | 8 / 2 | yes | Interface arrays share this type with reflection request state. |
| [Class26](src/client/src/main/java/com/jagex/game/runetek5/deob/Class26.java) | 23 | 3 | `KeyRecordEntry` | 2 / 2 | yes | `aClass199_3`, `aClass4_Sub1_Sub17Array4`, `method643()` |
| [Class136](src/client/src/main/java/com/jagex/game/runetek5/deob/Class136.java) | 20 | 3 | `CacheBootstrap` | 18 / 6 | yes | `aClass222_2`, `aClass215_46`, `method3438()` |
| [Class204](src/client/src/main/java/com/jagex/game/runetek5/deob/Class204.java) | 20 | 3 | `StartupParameters` | 2 / 5 | yes | `aByteArrayArray26`, `aClass117_6`, `method4675()` |
| [Class4_Sub9](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub9.java) | 18 | 3 | `EntityPlacement` | 12 / 3 | yes | `aClass215_9`, `aClass215_10`, `method759()` |
| [TileMessage](src/client/src/main/java/com/jagex/game/runetek5/deob/TileMessage.java) | 17 | 3 | `DisplayManager` | 7 / 4 | yes | Original JS5 decoder delegate and loaded interface flags. |
| [Class217](src/client/src/main/java/com/jagex/game/runetek5/deob/Class217.java) | 16 | 3 | `RedrawManager` | 2 / 3 | yes | `aRectangleArray2`, `anInt6319` |
| [Class4_Sub14](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub14.java) | 14 | 3 | `SceneCommands` | 9 / 3 | yes | `aClass265_2`, `aClass83_32` |
| [Class15](src/client/src/main/java/com/jagex/game/runetek5/deob/Class15.java) | 13 | 3 | `GameShell` | 6 / 3 | yes | `aCharArray1`, `anIntArray13`, `method215()` |
| [Class50](src/client/src/main/java/com/jagex/game/runetek5/deob/Class50.java) | 13 | 3 | `GameStateOpcodes` | 34 / 3 | yes | Preference base shared by all renderer settings. |
| [Class4_Sub1_Sub6_Sub2](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub1_Sub6_Sub2.java) | 12 | 3 | `PingWorker` | 3 / 2 | yes | Request subtype with shared state. Preserve worker and queue ownership. |
| [Class38](src/client/src/main/java/com/jagex/game/runetek5/deob/Class38.java) | 25 | 2 | `EntityPlacement` | 9 / 3 | yes | `aClass76_15`, `aClass68_4`, `method841()` |
| [Class4_Sub1_Sub17](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub1_Sub17.java) | 23 | 2 | `SocialOpcodes` | 3 / 2 | yes | `aStringArray26`, `anInt5487`, `method4208()` |
| [Class4_Sub45](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub45.java) | 22 | 2 | `CameraOpcodes` | 2 / 9 | yes | `aClass3_Sub1_Sub1_Sub1Array2`, `aFloat227` |
| [Class208](src/client/src/main/java/com/jagex/game/runetek5/deob/Class208.java) | 20 | 2 | `ArchiveLoading` | 2 / 6 | yes | `aFloat187`, `aClass76_79`, `method4720()` |
| [Class4_Sub1_Sub9](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub1_Sub9.java) | 16 | 2 | `CylindricalMapping` | 2 / 2 | yes | Zone payload handling still reaches the shared packet. Trace cursor changes first. |
| [Resampler](src/client/src/main/java/com/jagex/game/runetek5/deob/Resampler.java) | 15 | 2 | `FrameRenderer` | 1 / 2 | yes | `aClass83_148`, `aBoolean676`, `method5547()` |
| [Class58](src/client/src/main/java/com/jagex/game/runetek5/deob/Class58.java) | 14 | 2 | `GameShell` | 8 / 3 | yes | `aClass57_10`, `aLong59`, `method1510()` |
| [Class101](src/client/src/main/java/com/jagex/game/runetek5/deob/Class101.java) | 11 | 2 | `MenuSelection` | 17 / 1 | yes | `aClass68_16`, `method2677()` |
| [Class223](src/client/src/main/java/com/jagex/game/runetek5/deob/Class223.java) | 11 | 2 | `DefinitionLoading` | 3 / 1 | yes | `aClass98_17`, `method4999()` |
| [Class145_Sub2](src/client/src/main/java/com/jagex/game/runetek5/deob/Class145_Sub2.java) | 17 | 1 | `LoginScene` | 2 / 2 | yes | `anIntArrayArray64`, `anIntArrayArray65`, `method5628()` |
| [Class4_Sub1_Sub8_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub1_Sub8_Sub1.java) | 15 | 1 | `FrameRenderer` | 1 / 4 | yes | `aShortArray161`, `anInt4897`, `method3771()` |
| [Class92](src/client/src/main/java/com/jagex/game/runetek5/deob/Class92.java) | 9 | 1 | `GameShell` | 3 / 2 | yes | `aClass199_6`, `aLongArray6`, `method2425()` |
| [Class154](src/client/src/main/java/com/jagex/game/runetek5/deob/Class154.java) | 7 | 1 | `ScriptStrings` | 7 / 1 | yes | Keep graph state distinct from the NPC compatibility delegate. |
| [Class170](src/client/src/main/java/com/jagex/game/runetek5/deob/Class170.java) | 6 | 1 | `ArchiveLoading` | 3 / 1 | – | Separate string encoding from config decode and the sound archive. |
| [Class4_Sub19](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub19.java) | 18 | 0 | `JavaThreadResource` | 1 / 3 | yes | `aClass212_4`, `aString29`, `method2096()` |
| [Class4_Sub1_Sub9_Sub2](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub1_Sub9_Sub2.java) | 6 | 0 | `PlayerEntity` | 1 / 1 | – | `aFloat103`, `method2573()` |

## Static owners (75)

These classes declare no instance fields of their own. Some inherit state. Move one related group of methods and fields at a time and retain annotated delegates where needed.

| Type | Users | Client | Example user | Fields | Init | State or constraint |
| --- | ---: | ---: | --- | --- | :---: | --- |
| [Static1](src/client/src/main/java/com/jagex/game/runetek5/deob/Static1.java) | 76 | 21 | `CameraTransition` | 0 / 6 | yes | Local player, loading stage and scene count have different lifetimes. |
| [Class244](src/client/src/main/java/com/jagex/game/runetek5/deob/Class244.java) | 35 | 16 | `ClientBootstrap` | 0 / 4 | yes | Keep key state and AWT callbacks on the existing input path. |
| [Static384](src/client/src/main/java/com/jagex/game/runetek5/deob/Static384.java) | 28 | 11 | `ClientBootstrap` | 0 / 5 | yes | `aClass84_8`, `aClass244_1` |
| [Class36](src/client/src/main/java/com/jagex/game/runetek5/deob/Class36.java) | 40 | 10 | `GameShell` | 0 / 3 | yes | `aClass76_29`, `aClass102_11`, `method2249()` |
| [Class30](src/client/src/main/java/com/jagex/game/runetek5/deob/Class30.java) | 31 | 10 | `SystemCommands` | 0 / 3 | yes | `anInt775`, `anInt770`, `method743()` |
| [Class4_Sub5](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub5.java) | 17 | 9 | `ClientInput` | 0 / 2 | yes | Mouse records, a localized label and a zone descriptor are still coupled. |
| [Class259](src/client/src/main/java/com/jagex/game/runetek5/deob/Class259.java) | 40 | 8 | `GameShell` | 0 / 5 | yes | `aByteArrayArray30`, `aByteArray103`, `method5501()` |
| [CacheableNodeByteArray](src/client/src/main/java/com/jagex/game/runetek5/deob/CacheableNodeByteArray.java) | 28 | 8 | `SceneCommands` | 0 / 6 | yes | `aClass226_1`, `aClass215_48`, `method3543()` |
| [Static441](src/client/src/main/java/com/jagex/game/runetek5/deob/Static441.java) | 21 | 8 | `ConsoleCommands` | 0 / 1 | yes | `anInt7199`, `method5566()` |
| [Static395](src/client/src/main/java/com/jagex/game/runetek5/deob/Static395.java) | 16 | 7 | `ArchiveLoading` | 0 / 3 | yes | `aClass76_92`, `aString63`, `method5162()` |
| [Static368](src/client/src/main/java/com/jagex/game/runetek5/deob/Static368.java) | 24 | 6 | `CameraTransition` | 0 / 2 | yes | `aClass83_124`, `aFloat192`, `method4938()` |
| [Class174](src/client/src/main/java/com/jagex/game/runetek5/deob/Class174.java) | 16 | 6 | `GameShell` | 0 / 4 | yes | Applet lifecycle and cache factory. KeyedSoftReferenceFactory is loaded reflectively. |
| [Static209](src/client/src/main/java/com/jagex/game/runetek5/deob/Static209.java) | 14 | 6 | `ArchiveLoading` | 0 / 2 | – | `aClass76_48`, `anInt3921` |
| [Static283](src/client/src/main/java/com/jagex/game/runetek5/deob/Static283.java) | 49 | 5 | `ClientDiagnostics` | 0 / 3 | yes | `aClass247_13`, `anInt5187`, `method3963()` |
| [Class14](src/client/src/main/java/com/jagex/game/runetek5/deob/Class14.java) | 35 | 5 | `ClientBootstrap` | 0 / 6 | yes | Wheel contract also exposes the shared inbound packet and protocol constants. |
| [Static145](src/client/src/main/java/com/jagex/game/runetek5/deob/Static145.java) | 23 | 5 | `CameraTransition` | 0 / 5 | yes | `aClass215_37`, `anInt2904`, `method2449()` |
| [Class95_Sub3_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/Class95_Sub3_Sub1.java) | 19 | 5 | `ClientBootstrap` | 0 / 4 | yes | `aFloat194`, `aClass83_128`, `method4994()` |
| [Class189](src/client/src/main/java/com/jagex/game/runetek5/deob/Class189.java) | 18 | 5 | `ClientBootstrap` | 0 / 5 | yes | `aClass215_70`, `anIntArrayArrayArray12`, `method4175()` |
| [Static281](src/client/src/main/java/com/jagex/game/runetek5/deob/Static281.java) | 17 | 5 | `LoginController` | 0 / 3 | yes | `aClass183_34`, `aClass247_12`, `method3960()` |
| [Class193](src/client/src/main/java/com/jagex/game/runetek5/deob/Class193.java) | 16 | 5 | `GameShell` | 0 / 4 | yes | `aClass76_69`, `aClass22_261`, `method4384()` |
| [Static173](src/client/src/main/java/com/jagex/game/runetek5/deob/Static173.java) | 12 | 5 | `GameShell` | 0 / 4 | yes | `aClass215_38`, `aLong118`, `method2814()` |
| [Static17](src/client/src/main/java/com/jagex/game/runetek5/deob/Static17.java) | 11 | 5 | `GameShell` | 0 / 3 | yes | `anInt220`, `anInt222`, `method177()` |
| [Static107](src/client/src/main/java/com/jagex/game/runetek5/deob/Static107.java) | 10 | 5 | `ConnectionSettings` | 0 / 4 | yes | `aClass57Array6`, `aClass22_96`, `method1990()` |
| [Static298](src/client/src/main/java/com/jagex/game/runetek5/deob/Static298.java) | 8 | 5 | `FrameRenderer` | 0 / 3 | yes | `aClass183_38`, `aClass83_112`, `method4083()` |
| [Static308](src/client/src/main/java/com/jagex/game/runetek5/deob/Static308.java) | 28 | 4 | `DebugOverlay` | 0 / 7 | yes | `aBoolean485`, `aClass63_1`, `method4154()` |
| [Static14](src/client/src/main/java/com/jagex/game/runetek5/deob/Static14.java) | 21 | 4 | `MenuActionDispatcher` | 0 / 6 | yes | `aClass215_2`, `aShort1`, `method143()` |
| [Static277](src/client/src/main/java/com/jagex/game/runetek5/deob/Static277.java) | 17 | 4 | `DiagnosticCommands` | 0 / 4 | yes | `aClass22_231`, `anIntArray336`, `method3932()` |
| [Static47](src/client/src/main/java/com/jagex/game/runetek5/deob/Static47.java) | 15 | 4 | `SceneCommands` | 0 / 4 | yes | `aClass155_1`, `anInt809`, `method768()` |
| [Static449](src/client/src/main/java/com/jagex/game/runetek5/deob/Static449.java) | 14 | 4 | `GraphicsCommands` | 0 / 4 | yes | `aBoolean688`, `aBoolean689`, `method5652()` |
| [Class95_Sub2](src/client/src/main/java/com/jagex/game/runetek5/deob/Class95_Sub2.java) | 12 | 4 | `ClientDefaults` | 0 / 4 | yes | `aClass138Array2`, `anIntArray490`, `method5013()` |
| [Class99_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/Class99_Sub1.java) | 24 | 3 | `ShellBootstrap` | 0 / 7 | yes | `aClass66_5`, `aByteArrayArray15`, `method3233()` |
| [Static148](src/client/src/main/java/com/jagex/game/runetek5/deob/Static148.java) | 23 | 3 | `LoginLoading` | 0 / 41 | yes | Map buffers and rendering. Preserve allocation, colour passes and release order. |
| [Static231](src/client/src/main/java/com/jagex/game/runetek5/deob/Static231.java) | 21 | 3 | `SceneLighting` | 0 / 3 | yes | `aFloat138`, `anInt4434`, `method3474()` |
| [Static380](src/client/src/main/java/com/jagex/game/runetek5/deob/Static380.java) | 19 | 3 | `Class3_Sub4` | 0 / 2 | yes | `aClass22_294`, `aFloat195`, `method5016()` |
| [Class4_Sub21_Sub2](src/client/src/main/java/com/jagex/game/runetek5/deob/Class4_Sub21_Sub2.java) | 17 | 3 | `MenuActionDispatcher` | 0 / 3 | yes | `aClass68_22`, `aStringArray15`, `method3166()` |
| [Class56](src/client/src/main/java/com/jagex/game/runetek5/deob/Class56.java) | 16 | 3 | `LoginScene` | 0 / 5 | yes | Colour conversion and legacy startup helpers. Gzip state has moved to Js5Container. |
| [Static167](src/client/src/main/java/com/jagex/game/runetek5/deob/Static167.java) | 14 | 3 | `SystemCommands` | 0 / 3 | yes | `aString35`, `aClass22_144`, `method2736()` |
| [Static391](src/client/src/main/java/com/jagex/game/runetek5/deob/Static391.java) | 13 | 3 | `ArchiveLoading` | 0 / 3 | yes | `aClass76_91`, `aClass83_132`, `method5117()` |
| [Static433](src/client/src/main/java/com/jagex/game/runetek5/deob/Static433.java) | 13 | 3 | `RedrawManager` | 0 / 4 | yes | `aClass70_1`, `aClass22_326`, `method5498()` |
| [FluType](src/client/src/main/java/com/jagex/game/runetek5/deob/FluType.java) | 12 | 3 | `DiagnosticCommands` | 0 / 2 | yes | `aClass76_85`, `aClass83_125`, `method4958()` |
| [DequeIterator](src/client/src/main/java/com/jagex/game/runetek5/deob/DequeIterator.java) | 11 | 3 | `MenuActionDispatcher` | 0 / 2 | yes | `aClass186_7`, `anInt1847`, `method1613()` |
| [Static102](src/client/src/main/java/com/jagex/game/runetek5/deob/Static102.java) | 20 | 2 | `SocialOpcodes` | 0 / 6 | yes | `aFloat56`, `aStringArray8`, `method1794()` |
| [Static57](src/client/src/main/java/com/jagex/game/runetek5/deob/Static57.java) | 19 | 2 | `SocialOpcodes` | 0 / 3 | yes | `aClass19_7`, `aClass247_1` |
| [RemoteFileWorker](src/client/src/main/java/com/jagex/game/runetek5/deob/RemoteFileWorker.java) | 18 | 2 | `DebugOverlay` | 0 / 2 | yes | `anInt4487`, `anIntArray299`, `method3519()` |
| [Static331](src/client/src/main/java/com/jagex/game/runetek5/deob/Static331.java) | 18 | 2 | `FrameRenderer` | 0 / 4 | yes | `aClass46_10`, `aClass215_78`, `method4515()` |
| [Static105](src/client/src/main/java/com/jagex/game/runetek5/deob/Static105.java) | 17 | 2 | `ClientInput` | 0 / 7 | yes | Includes large-offset NPC packet identity. |
| [Static211](src/client/src/main/java/com/jagex/game/runetek5/deob/Static211.java) | 17 | 2 | `ScriptInterpreter` | 0 / 3 | yes | `aClass215_41`, `aClass102_18`, `method3200()` |
| [Static99](src/client/src/main/java/com/jagex/game/runetek5/deob/Static99.java) | 16 | 2 | `EntityPlacement` | 0 / 3 | yes | `aClass83_39`, `aClass229_1`, `method1755()` |
| [Class105](src/client/src/main/java/com/jagex/game/runetek5/deob/Class105.java) | 14 | 2 | `StartupParameters` | 0 / 4 | yes | `aLong210`, `aBoolean607`, `method5277()` |
| [Static166](src/client/src/main/java/com/jagex/game/runetek5/deob/Static166.java) | 14 | 2 | `ClientBootstrap` | 0 / 4 | yes | `aClass247Array1`, `aByteArray37`, `method2734()` |
| [Static232](src/client/src/main/java/com/jagex/game/runetek5/deob/Static232.java) | 10 | 2 | `SceneCommands` | 0 / 3 | yes | `aClass68_25`, `aClass247_9` |
| [Static312](src/client/src/main/java/com/jagex/game/runetek5/deob/Static312.java) | 10 | 2 | `ArchiveLoading` | 0 / 3 | yes | `aClass76_66`, `aClass186_13`, `method4172()` |
| [Static179](src/client/src/main/java/com/jagex/game/runetek5/deob/Static179.java) | 8 | 2 | `ArchiveChecksum` | 0 / 2 | yes | `aClass21_10`, `aBoolean288`, `method2846()` |
| [Static366](src/client/src/main/java/com/jagex/game/runetek5/deob/Static366.java) | 8 | 2 | `ArchiveLoading` | 0 / 3 | yes | `aClass76_83`, `aClass76_100`, `method4930()` |
| [Class95](src/client/src/main/java/com/jagex/game/runetek5/deob/Class95.java) | 7 | 2 | `StartupParameters` | 0 / 1 | – | `aClass117_9`, `method5011()` |
| [Static347](src/client/src/main/java/com/jagex/game/runetek5/deob/Static347.java) | 7 | 2 | `LoginOpcodes` | 0 / 1 | yes | `aLongArray8`, `method4678()` |
| [Static78](src/client/src/main/java/com/jagex/game/runetek5/deob/Static78.java) | 5 | 2 | `ClientBootstrap` | 0 / 3 | yes | `aShortArrayArray4`, `aShortArray46`, `method1389()` |
| [Class21](src/client/src/main/java/com/jagex/game/runetek5/deob/Class21.java) | 37 | 1 | `PreferenceOpcodes` | 0 / 7 | yes | `aFloatArray3`, `aFloatArray2`, `method522()` |
| [Static410](src/client/src/main/java/com/jagex/game/runetek5/deob/Static410.java) | 17 | 1 | `ComponentStyleOpcodes` | 0 / 6 | yes | `aClass76_95`, `aClass57Array17`, `method5269()` |
| [Class95_Sub3](src/client/src/main/java/com/jagex/game/runetek5/deob/Class95_Sub3.java) | 16 | 1 | `InterfaceProcessor` | 0 / 4 | yes | `aClass19_37`, `aBoolean584`, `method4993()` |
| [OutputStream_Sub1](src/client/src/main/java/com/jagex/game/runetek5/deob/OutputStream_Sub1.java) | 15 | 1 | `Tweening` | 0 / 3 | yes | `aBoolean244`, `anInt2675`, `method2266()` |
| [Class53](src/client/src/main/java/com/jagex/game/runetek5/deob/Class53.java) | 11 | 1 | `ChatOpcodes` | 0 / 4 | yes | `aClass4_Sub33_1`, `aClass22_73`, `method1365()` |
| [Static411](src/client/src/main/java/com/jagex/game/runetek5/deob/Static411.java) | 11 | 1 | `SoundOpcodes` | 0 / 4 | yes | `aByteArray95`, `anInt6741`, `method5273()` |
| [Static2](src/client/src/main/java/com/jagex/game/runetek5/deob/Static2.java) | 10 | 1 | `ChatOpcodes` | 0 / 3 | yes | `aClass164ArrayArrayArray1`, `aFloatArray1`, `method6()` |
| [FloType](src/client/src/main/java/com/jagex/game/runetek5/deob/FloType.java) | 9 | 1 | `LoginController` | 0 / 1 | yes | `aLong119`, `method2816()` |
| [Static340](src/client/src/main/java/com/jagex/game/runetek5/deob/Static340.java) | 8 | 1 | `ChatOpcodes` | 0 / 3 | yes | `aClass98_15`, `aClass83_119`, `method4613()` |
| [Class135](src/client/src/main/java/com/jagex/game/runetek5/deob/Class135.java) | 7 | 1 | `MenuActionDispatcher` | 0 / 5 | yes | `aClass105_1`, `aClass215_44` |
| [Static32](src/client/src/main/java/com/jagex/game/runetek5/deob/Static32.java) | 7 | 1 | `PreferenceOpcodes` | 0 / 1 | yes | `aBoolean63`, `method625()` |
| [Class130](src/client/src/main/java/com/jagex/game/runetek5/deob/Class130.java) | 6 | 1 | `DefinitionLoading` | 0 / 1 | yes | `anInt3932`, `method3206()` |
| [Static133](src/client/src/main/java/com/jagex/game/runetek5/deob/Static133.java) | 6 | 1 | `ConnectionSettings` | 0 / 2 | yes | `aClass21_8`, `anInt2755` |
| [Static363](src/client/src/main/java/com/jagex/game/runetek5/deob/Static363.java) | 6 | 1 | `RendererLoading` | 0 / 5 | yes | `aClass4_Sub15_Sub1_3`, `aClass83_122` |
| [Static45](src/client/src/main/java/com/jagex/game/runetek5/deob/Static45.java) | 5 | 1 | `FrameRenderer` | 0 / 1 | yes | `aClass22_49`, `method764()` |
| [Static214](src/client/src/main/java/com/jagex/game/runetek5/deob/Static214.java) | 9 | 0 | `IdkType` | 0 / 3 | yes | `aClass164ArrayArrayArray4`, `aClass22_178`, `method3224()` |
| [Static258](src/client/src/main/java/com/jagex/game/runetek5/deob/Static258.java) | 8 | 0 | `FileOnDisk` | 0 / 4 | yes | `aClass212_6`, `aClass186_12`, `method3728()` |
| [Static398](src/client/src/main/java/com/jagex/game/runetek5/deob/Static398.java) | 4 | 0 | `NPCType` | 0 / 2 | yes | Separate sequence scratch storage from interpolated environment colour. |
