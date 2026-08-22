# Architecture

## Purpose

OmniFix NeoForge establishes a low-risk evidence boundary around client frame and chunk-render-adjacent
work. Sodium owns the target instance's chunk meshing implementation, while Sable changes fundamental
world and renderer assumptions for moving sub-levels. The first release therefore observes the public
NeoForge rendering lifecycle instead of patching either implementation.

## Component map

```text
RenderFrameEvent.Pre
        │ System.nanoTime()
        ▼
ChunkRenderProfiler ── AFTER_SOLID_BLOCKS ──► terrain elapsed time
        │
RenderFrameEvent.Post
        ▼
RenderMetricWindow (600 primitive long samples)
        │ every completed window only
        ▼
sorted copy + p95 + single structured log line
```

`OmniFixNeoForge` registers the three event listeners on `NeoForge.EVENT_BUS`. The implementation is
client-only through NeoForge metadata and it has no configuration, command, packet, persistence, or
renderer-internal integration surface.

## Timing contract

`RenderFrameEvent.Pre` records a monotonic frame start. When
`RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS` occurs in that frame, the profiler records elapsed time
as a primary-solid-terrain signal. `RenderFrameEvent.Post` records the full frame duration. A single
`RenderMetricWindow` retains at most 600 frame values and scalar totals. Once full, it creates one
600-element copy to calculate p95, emits one log line, and resets.

This is a timing signal, not causal attribution. Sodium, Iris, Sable, modded block models, GUI work,
and the GPU may contribute. `terrainSamples == 0` means the observation occurred where the solid stage
did not fire, such as the title screen; it is not a chunk-render benchmark.

## Invariants

- No allocation occurs on each normal frame-event record.
- A completed window contains exactly 600 positive frame samples.
- p95 is the element at `ceil(0.95 × count) - 1` after ascending sort.
- Invalid capacities, budgets, sample durations, and out-of-order snapshot requests fail fast.
- Frame event handling changes no render state and does not cancel events.
- The mod performs no I/O except a bounded log record once per 600 frames.

## Data and trust boundaries

All input originates from trusted public NeoForge client events. The mod accepts no player text,
network packets, file paths, configuration, resource data, reflection handles, or external code. Logs
contain aggregate timings only; they contain no account, world, player, or filesystem information.

## Performance budget

The normal per-frame path performs timestamp arithmetic, primitive-array writes, and scalar updates.
Sorting and the sole array copy occur once per 600 samples, keeping the expensive work outside the
typical hot path. The fixed sample array uses 4,800 bytes plus object overhead. The temporary snapshot
array is the same size and becomes collectible immediately after logging.

## Optimization admission gate

A future optimization may be considered only when all conditions are met:

1. Three baseline windows are collected in the same world, route, resource pack, shader state, and
   render settings with `terrainSamples > 0`.
2. The bottleneck is repeatable and attributable enough to a public NeoForge or Sodium-supported seam.
3. The proposed work does not duplicate Sodium, ModernFix, Lithium, Iris, Sable, or an installed
   performance mod.
4. A feature-specific test, compatibility plan, rollback path, and before/after measurement are written
   before the optimization enters the release jar.

The current release deliberately fails this gate rather than inventing a renderer hook without evidence.
