# Comparative Research: Sodium-Compatible Chunk Rendering

**Research date:** 2026-08-22

**Target:** All of Create Aeronautics, Minecraft 1.21.1, NeoForge 21.1.248

**Decision:** Profile first; do not duplicate installed optimizers or patch Sodium/Sable internals without
controlled evidence.

**0.2.0 update:** The observed 40-second integrated-server stalls occurred while client render windows
remained below the 60 FPS budget and Sodium workers were idle. This strengthens a server-side
chunk-availability hypothesis, but does not prove a safe prefetch fix. Target-version source inspection
found no client-safe NeoForge seam for requesting integrated-server chunks ahead of player movement.
OmniFix therefore records independently classifiable travel evidence and keeps automatic prefetch
disabled. See [NeoForge 21.1.248 chunk-acquisition research](NEOFORGE-21.1.248-CHUNK-ACQUISITION.md).

## Comparison matrix

| Project | Primary role | Relevant strength | Constraint for OmniFix |
|---|---|---|---|
| [Sodium](https://github.com/CaffeineMC/sodium) | Client renderer | Replaces the normal rendering path and reduces micro-stutter; supports NeoForge from 0.6. | Owns chunk meshing; no copied vanilla rebuild mixins. |
| [Lithium](https://github.com/CaffeineMC/lithium) | Game logic | Broad client/server logic optimization without intended gameplay changes. | Already present; do not replicate world/tick optimizations. |
| [ModernFix](https://github.com/embeddedt/ModernFix) | Load, memory, fixes | Targets launch, world-load, memory, and engine issues. | Already present; preserve its higher-priority redirects. |
| [FerriteCore](https://github.com/malte0811/FerriteCore) | Memory | Deduplicates states, model predicates, multipart models, and quads. | Memory fixes are already covered; avoid another model cache. |
| [ImmediatelyFast](https://github.com/RaphiMC/ImmediatelyFast) | Immediate rendering | Batches immediate-mode draw work for entities, block entities, particles, text, and GUI. | It does not own chunk meshing; avoid overlapping immediate buffers. |
| [AllTheLeaks](https://github.com/pietro-lopes/AllTheLeaks) | Leak remediation | Addresses memory leaks in Minecraft, mods, and (Neo)Forge. | Not a direct FPS substitute; it is already installed. |
| [MoreCulling](https://github.com/fxmorin/MoreCulling) | Selective culling | Demonstrates narrow visibility/culling changes. | Adding culling must be assessed against Sodium and resource-pack visuals. |
| [spark](https://github.com/lucko/spark) | Profiling | Lightweight CPU/memory health profiling for Minecraft workloads. | Good evidence model, but its full profiler/online viewer is not a runtime dependency for OmniFix. |
| [Sable](https://github.com/ryanhcode/sable) | Moving sub-level physics | Provides interactive moving structures with normal chunks and entities. | Intrusive mixins and sub-level renderer require conservative compatibility boundaries. |
| [Resource Pack Overrides](https://github.com/Fuzss/resource-pack-overrides/tree/1.21.1) | Resource-pack persistence | Restores configured default packs after a failed reload. | It owns pack selection recovery; use its documented config instead of editing `options.txt`. |

## Component decomposition

| Concern | Existing owner in Aeronautics | OmniFix 0.2.0 position |
|---|---|---|
| Chunk meshing and draw submission | Sodium | Observe public render stages only. |
| Shader integration | Iris + Sodium + Faithless | Do not replace shaders or change shader state. |
| Moving physics/sub-level rendering | Sable | No hooks, queues, or thread changes. |
| General game logic | Lithium | Do not duplicate. |
| Loading and memory | ModernFix, FerriteCore, AllTheLeaks, GPU Memory Leak Fix | Do not duplicate. |
| Immediate objects/UI | ImmediatelyFast | Do not duplicate. |
| Resource-pack selection recovery | Resource Pack Overrides | Keep Faithless in its default-pack config. |
| Evidence collection | OmniFix | Local bounded telemetry only. |

## Findings

1. Sodium is the primary renderer and already supplies the supported chunk-update controls. A direct
   copy of old vanilla dispatcher hooks is inappropriate.
2. Sable's upstream project calls itself intrusive and warns about broad mixin compatibility. Treat it
   as a hard boundary until a specific, repeatable Sable/Sodium defect is observed.
3. The instance already has the standard load, memory, immediate-render, and leakage optimizers. Another
   generic optimizer would be more likely to duplicate work than provide a measured improvement.
4. The right gap is a client-only observation layer that can distinguish title-screen metrics from
   in-world solid-terrain samples before any optimization is selected.
5. Resource Pack Overrides is the correct persistent recovery mechanism for Faithless because it is
   designed to restore declared default packs when `options.txt` is reset after a failed load.
6. The current T10 evidence includes an integrated-server watchdog tick blocked in the vanilla movement
   path while acquiring a chunk. It is a hypothesis for later server-side investigation, not an
   authorization to call `ServerChunkCache`, add tickets, or bypass Sable, Lithium, or Alex's Caves.

## Local stack verification

The target launch log confirms Sodium, Lithium, ModernFix, FerriteCore, ImmediatelyFast, Sable,
AllTheLeaks, GPU Memory Leak Fix, Iris, Sodium Extra, and Resource Pack Overrides. OmniFix's runtime
test was therefore performed against the actual intended compatibility stack, not a reduced test pack.

## Research limits

This study does not claim that an upstream project is defect-free or that its current development branch
is safe for the target. It uses upstream documentation to establish ownership boundaries. The actual
target versions and in-world profiler data remain the decision source for a later optimization.
