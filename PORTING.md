# PolyCompose 1.20.4 Fabric port

This copy of PolyCompose (upstream 3.1.7) adds Minecraft **1.20.4 on Fabric** as a new
Stonecutter node at `versions/1.20.4-fabric`, next to the existing 1.21.1 / 1.21.11 /
26.x nodes. It sits next to the OneConfig 1.20.4 port in `../oneconfig` — build this
first and publish it locally, then build OneConfig (see `../README.md`).

The port was written source-only: **nothing was built** (no Gradle run).

## What changed for 1.20.4

### Build / version wiring

- `settings.gradle.kts`: registered `"1.20.4-fabric" to "1.20.4"`.
- `stonecutter.properties.toml`: new `["1.20.4"]` section — Loader **0.16.10** (last
  Java-17 line; the global pin is 0.19.5), Fabric API **0.97.0+1.20.4**,
  `fabric-resource-loader-v0`. No Controlify pin, so the `controlify` constant is off
  and the Controlify compat code compiles out.
- `build.gradle.kts` (root): Java target **17** for this node (`java_level` in
  `fabric.mod.json` follows automatically, e.g. `"java": ">=17"`), source level capped
  at 21 for the other nodes as before. Error Prone checks are skipped on the 17
  toolchain (Error Prone needs a JDK 21+ javac).
- `core/build.gradle.kts`: `polycompose-core` now compiles to bytecode/toolchain **17**
  so it loads on 1.20.4's JVM; still runs on Java 21/25. Error Prone block removed for
  the same reason (plugin stays applied, checks just don't run).

### Source

The bridge already targets 1.21.1 as its oldest Fabric version, and 1.20.4 shares
almost all of that API surface (Mojang mappings, `GuiGraphics`, immediate-mode
`GlHost` render path, `schedule`→`tell` aliasing). Only one file needed changes:

- `McItemAtlas.kt`: the `> 1.8.9` item-identity branch used DataComponents (1.20.5+)
  and `BakedModel.usesBlockLight()` (renamed from `useBlockLight()`). Two `//~` swaps
  now produce `stack.nbt?.hashCode() ?: 0` and `useBlockLight()` on 1.20.4.

Everything 1.21.8+ (`GuiRenderState`/`BlazeRenderer`/`RenderPipelines`), 1.21.10+
(`KeyEvent`/`CharacterEvent` input), 1.21.4+ (`getDeltaTracker()`, `PostChain`
effects) and 26.x (`GuiGraphicsExtractor`, SDL) was already behind version gates that
1.20.4 falls through correctly — it uses the same paths as 1.21.1.

### Verification done without building

- A Stonecutter-condition simulator processed the edited `McItemAtlas.kt` for
  1.20.4 / 1.21.1 / 26.4 / 1.8.9: output is byte-identical to upstream for
  1.21.1+, and 1.20.4 gets the NBT/`useBlockLight()` forms.
- Remaining `DeltaTracker`, `RenderPipelines`, `nextStratum`, `SubmitNodeCollector`,
  `addVertexWith2DPose`, `textInputManager` and Controlify references are all behind
  gates that are inactive on 1.20.4.

## First-build checklist

1. `./gradlew ":1.20.4-fabric:build"` (JDK 21+ for Gradle; node targets Java 17).
   The jar lands in `versions/1.20.4-fabric/build/libs/`.
2. `./gradlew ":1.20.4-fabric:publishToMavenLocal"` so OneConfig's
   `org.polyfrost:polycompose-1.20.4-fabric:3.1.7` dependency resolves locally.
3. If Loom 1.19-SNAPSHOT refuses Minecraft 1.20.4, pin an older Loom in
   `stonecutter.properties.toml` (`loomx.loom_version`) and adjust
   `build.gradle.kts` if its APIs moved.
4. At launch, confirm Fabric Language Kotlin **1.14.4+kotlin.2.5.0** (the global pin,
   kept so the bundled stdlib matches the Kotlin 2.5.0 compile metadata) declares
   1.20.4 in its own `depends.minecraft`. If it doesn't, use the newest FLK whose
   range includes 1.20.4 and downgrade the compile Kotlin in both this project and
   OneConfig to that FLK's bundled Kotlin version.
5. Run the client and check a Compose screen, HUD rendering, and text fields.
