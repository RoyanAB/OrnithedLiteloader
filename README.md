# OrnithedLiteLoader

LiteLoader 1.12.2 ported to Fabric Loader for the Ornithed/Fabric 1.12.2 development environment.

## Layout

- `com.mumfrey.liteloader.*` — original LiteLoader 1.12.2 API and client code. It is kept as close to upstream as
  possible; every necessary change is marked with a `//port` comment.
- `cn.royan.ornithedliteloader.*` — the new Fabric layer:
    - `bootstrap` — Fabric `preLaunch` entrypoint and LiteLoader lifecycle bridge
    - `loader` — environment, properties, enumerator, litemod container, cache scanner, legacy mixin compatibility patch
    - `remap` — Mod Remapping API v2 context for litemods
    - `transform` — SPASM raw class transformer bridge for litemod `classTransformerClasses`, plus packet event
      injection replacing the old LaunchWrapper packet transformer
    - `api` — Fabric API provider/adapter around LiteLoader's client core API

## Build

Requires JDK 25 for Fabric Loom. Run Gradle without a daemon:

```sh
./gradlew build --no-daemon
```

Output: `build/libs/ornithedliteloader-<version>.jar`.

The dev `runClient` task can be run with:

```sh
./gradlew runClient --no-daemon
```

## How it works

### Mappings and runtime namespaces

- The project compiles LiteLoader's original MCP-named source with:
  `mappings ploceus.mcpMappings('stable', '1.12', '39')`.
- Production litemods are Notch/official-named because LiteLoader does not do runtime deobfuscation.
- Mod Remapping API's `ModRemapper` context (`liteloader`) maps litemods from `official` to the **current Fabric runtime
  namespace**:
    - development/test runs: `named`
    - production runs: `intermediary`
- No loader code hard-codes `named` or `intermediary`; remapping, mixin refmaps and class transformers all operate on
  the runtime-remapped litemod jars.
- The preLaunch/bootstrap logs print the current runtime namespace and development flag for verification.

### Litemod loading

1. Mod Remapping API discovers `.litemod`/`.jar`/`.zip` files in `mods/` and `mods/1.12.2/` and writes remapped jars
   into its `liteloader` cache.
2. The `preLaunch` entrypoint scans that cache, resolves enabled/dependency-valid litemods, applies the legacy
   mixin compatibility patch, adds the enabled jars to the Fabric classpath, registers litemod mixin configs, and
   loads litemod class transformers through SPASM (`BEFORE_MIXINS`). Disabled or dependency-missing litemods do not
   contribute mixins or transformers.
3. LiteLoader's original lifecycle is initialized from the existing `MixinMinecraft` hook. The original
   `LiteLoaderMods`, `ConfigManager`, API manager, plugin channels, permissions, resource packs and event broker are
   reused.

## Dependencies

- Minecraft 1.12.2
- Fabric Loader 0.17.3+
- [Mod Remapping API](https://modrinth.com/mod/mod-remapping-api) 1.30.0+.
    - In production, install Mod Remapping API as a normal mod. It brings its own nested dependencies (SpASM, WFVAIO,
      etc.).
    - In development, `mod-remapping-api` stays a plain `implementation` dependency so Loom does not remap it and its
      nested jars remain intact. `modImplementation` cannot be used for MRA here: Loom strips the nested `jars` entries
      from remapped mods, which breaks MRA's WFVAIO/SpASM nested mods at preLaunch.
    - SpASM is also declared explicitly as `modImplementation "maven.modrinth:spasm:0.2"` (matching the
      Fabricated-Rift build) so its transformer API is available to the compiler; Mod Remapping API still supplies its
      own nested runtime mods.
    - The client run config sets `fabric-mod-remapper-api.dev=true` so Mod Remapping API uses its bundled
      TinyRemapper/MappingIO classes in this dev setup.
- LaunchWrapper is embedded into the final jar only for legacy API type compatibility; its tweaker/classloader pipeline
  is not used.
- Realms is not present in production and has no build or runtime dependency. An empty
  `com.mojang.realmsclient.dto.RealmsServer` compatibility class is shipped in the final jar so the legacy
  `JoinGameListener` API keeps its signature; Realms-specific event hooks are no-ops and always pass `null`.
  `RealmsMainScreen`/the Realms UI and its mixin/optional mixin config were removed.
- ASM is supplied by Fabric Loader at runtime and is intentionally not bundled or relocated, because LiteLoader's public
  transformer API exposes `org.objectweb.asm` types to litemod transformers.

## Compatibility notes

- `loadingbar` now defaults to `false`; enable it explicitly in `liteconfig/liteloader.properties`.
- Reflection calls in litemods (e.g. `Class.forName`, `getDeclaredField`/`getDeclaredMethod`) are bridged through
  Mod Remapping API mappings, mirroring Fabricated-Rift's reflection compatibility helpers.
- `MixinNetHandlerPlayServer` targets `CPacketPlayer.getY` instead of the inherited `EntityPlayerMP.posY` field,
  because the inherited field target cannot be remapped reliably by Fabric's dev mixin remapper.
- `classTransformerClasses` from litemod metadata are supported via SPASM raw class transformations.
- Legacy (Mixin 0.7-era) `@Overwrite` methods with lower visibility than the target are widened to `public` in the
  remapped cache jar (needed by e.g. Carpet Client).
- `tweakClass` and old LiteLoader JSON `ModEvents`/legacy event-injection transformer classes are not supported and
  their dead source files were removed.
- Realms is no longer supported: `JoinGameListener` keeps its legacy signature, but its `RealmsServer` argument is
  always `null`.
- Packet events are injected into all LiteLoader packet classes by `PacketEventTransformer`; this drives
  `PluginChannelListener`, `ChatListener`/`ChatFilter`, `JoinGameListener`, `PreJoinGameListener`, `PostLoginListener`,
  `ServerChatFilter`, `PacketHandler` and the permissions manager.
- Tested in development with Carpet Client, Item Scroller, Litematica, MaLiLib, MiniHUD, TellMe and Tweakeroo:
  remapping, mixin application, class transformer execution, resource pack registration, packet event dispatch and
  gameplay startup all work.
