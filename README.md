# OmniFix NeoForge

OmniFix NeoForge is a client-side NeoForge 1.21.1 diagnostics foundation for large Sodium-based
modpacks. Version 0.2.0 measures frame work and frame-aligned player travel before any chunk-loading or
renderer optimization is attempted. This prevents unsafe duplication of Sodium, ModernFix, Lithium, Iris,
or Sable internals.

## What it does

Every 600 rendered frames, OmniFix writes one bounded summary to `logs/latest.log`:

```text
OmniFix render window: frames=600, avgFrameMs=…, p95FrameMs=…,
framesOver16_67Ms=…, avgSolidTerrainMs=…, terrainSamples=…, context=…,
playerMoving=…, pathDisplacementBlocks=…, chunkTransitions=…,
automaticPrefetch=…
```

- `avgFrameMs` and `p95FrameMs` show average and tail frame cost.
- `framesOver16_67Ms` counts frames that missed the 60 FPS budget.
- `avgSolidTerrainMs` reports the elapsed time from frame start to the completion of the primary solid
  terrain pass.
- `terrainSamples` must be greater than zero before drawing any conclusion about chunk rendering.
- `context` is one of `MENU`, `PAUSED_WORLD`, `MIXED_CONTEXT`, `STATIONARY_WORLD`,
  `MOVING_WITHIN_CHUNK`, `STREAMING_TRAVEL`, or `DIMENSION_TRANSITION`.
- `STREAMING_TRAVEL` requires a fully active in-world window with player movement and one or more chunk
  transitions. It proves observed player travel across chunk coordinates, not newly generated terrain.
- `pathDisplacementBlocks`, net displacement, start/end dimensions, and start/end chunk coordinates make
  every completed window independently classifiable. A mixed, paused, loading, or menu window is never
  reported as streaming travel.
- `automaticPrefetch` is deliberately disabled in every 0.2.0 outcome. The supported 1.21.1 APIs do not
  provide a client-safe way to request integrated-server chunks ahead of a player; see
  [ADR-0002](docs/adr/ADR-0002-client-only-evidence-no-server-prefetch.md).

The profiler writes no files, changes no game state, creates no worker threads, and performs no
reflection, renderer mixins, chunk tickets, chunk loads, packet sends, or server calls. It is not a
claimed speed-up or a server-stall fix; it is the evidence gate for a future, measured and separately
approved optimization.

## Target environment

- Minecraft 1.21.1
- NeoForge 21.1.248 or a newer release in the 21.1 line
- Java 21
- A Sodium-based client. The Aeronautics validation stack also contains Sable, ModernFix, Lithium,
  FerriteCore, ImmediatelyFast, AllTheLeaks, GPU Memory Leak Fix, and Sodium Extra.

## Build

```powershell
.\gradlew.bat check --no-daemon --warning-mode all
.\gradlew.bat build --no-daemon --warning-mode all
```

The release jar is `build/libs/omnifix-neoforge-0.2.0.jar` and the source jar is placed beside it.
Dependency locking is enabled; after a deliberate dependency update, run
`.\gradlew.bat dependencies --write-locks` and review the resulting `gradle.lockfile` in the same
change.

## Install

1. Close Minecraft.
2. Replace the previous OmniFix jar with `build/libs/omnifix-neoforge-0.2.0.jar` in the target instance's
   `mods` folder. Never keep two OmniFix jars with the same mod ID installed.
3. Launch the instance.
4. Confirm `OmniFix NeoForge initialized; bounded chunk-render telemetry is active.` in `logs/latest.log`.
5. Enter the same world and repeatable route used for the baseline. Collect at least three completed,
   fully active `STREAMING_TRAVEL` windows with `terrainSamples > 0`; retain the exact log timestamps.
6. Treat `automaticPrefetch=DISABLED_NO_SUPPORTED_SERVER_API` as the expected safety result, not a failed
   configuration.

## Project documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Comparative research](docs/research/COMPARATIVE-RESEARCH.md)
- [Test strategy](docs/TEST-STRATEGY.md)
- [ADR-0001](docs/adr/ADR-0001-sodium-compatible-profiling-first.md)
- [ADR-0002](docs/adr/ADR-0002-client-only-evidence-no-server-prefetch.md)
- [NeoForge 21.1.248 chunk-acquisition research](docs/research/NEOFORGE-21.1.248-CHUNK-ACQUISITION.md)
- [Audit report](AUDIT.md)

## Scope boundaries

- No gameplay, recipe, world-generation, entity, or physics change.
- No threaded chunk I/O rewrite.
- No server-chunk-cache call, chunk ticket, forced chunk, or integrated-server prefetch.
- No unguarded reflection into Sodium, Sable, Iris, or Minecraft renderer internals.
- No external telemetry, account use, or network transmission.

The next implementation decision requires controlled in-world evidence. See the architecture document
for the acceptance criteria and rollback boundary.
