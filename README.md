# OmniFix NeoForge

OmniFix NeoForge is a client-side NeoForge 1.21.1 diagnostics foundation for large Sodium-based
modpacks. Version 0.1.0 measures chunk-render-adjacent frame work before any renderer optimization is
attempted. This prevents unsafe duplication of Sodium, ModernFix, Lithium, Iris, or Sable internals.

## What it does

Every 600 rendered frames, OmniFix writes one bounded summary to `logs/latest.log`:

```text
OmniFix render window: frames=600, avgFrameMs=…, p95FrameMs=…,
framesOver16_67Ms=…, avgSolidTerrainMs=…, terrainSamples=…
```

- `avgFrameMs` and `p95FrameMs` show average and tail frame cost.
- `framesOver16_67Ms` counts frames that missed the 60 FPS budget.
- `avgSolidTerrainMs` reports the elapsed time from frame start to the completion of the primary solid
  terrain pass.
- `terrainSamples` must be greater than zero before drawing any conclusion about chunk rendering.

The profiler writes no files, changes no game state, creates no worker threads, and performs no
reflection or renderer mixins. It is not yet a claimed speed-up; it is the evidence gate for a future,
measured optimization.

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

The release jar is `build/libs/omnifix-neoforge-0.1.0.jar` and the source jar is placed beside it.
Dependency locking is enabled; after a deliberate dependency update, run
`.\gradlew.bat dependencies --write-locks` and review the resulting `gradle.lockfile` in the same
change.

## Install

1. Close Minecraft.
2. Copy `build/libs/omnifix-neoforge-0.1.0.jar` into the target instance's `mods` folder.
3. Launch the instance.
4. Confirm `OmniFix NeoForge initialized; bounded chunk-render telemetry is active.` in `logs/latest.log`.
5. Enter the same world and repeatable route used for the baseline. Collect at least three completed
   600-frame windows with `terrainSamples > 0`.

## Project documentation

- [Architecture](docs/ARCHITECTURE.md)
- [Comparative research](docs/research/COMPARATIVE-RESEARCH.md)
- [Test strategy](docs/TEST-STRATEGY.md)
- [ADR-0001](docs/adr/ADR-0001-sodium-compatible-profiling-first.md)
- [Audit report](AUDIT.md)

## Scope boundaries

- No gameplay, recipe, world-generation, entity, or physics change.
- No threaded chunk I/O rewrite.
- No unguarded reflection into Sodium, Sable, Iris, or Minecraft renderer internals.
- No external telemetry, account use, or network transmission.

The next implementation decision requires controlled in-world evidence. See the architecture document
for the acceptance criteria and rollback boundary.
