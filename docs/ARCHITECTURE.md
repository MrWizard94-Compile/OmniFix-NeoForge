# Architecture

## Purpose

OmniFix NeoForge 0.2.0 establishes a low-risk evidence boundary around client frame work and
frame-aligned player travel. T10 watchdog evidence points to an integrated-server movement stall while
obtaining a chunk, whereas the same period's client p95 values remained low and Sodium workers were idle.
That is a server-side chunk-availability hypothesis, not proof that a client prefetch, chunk ticket, or
renderer change is safe.

Sodium owns the target instance's chunk meshing implementation, while Sable changes fundamental world
and renderer assumptions for moving sub-levels. OmniFix observes public NeoForge render events and public
vanilla client state only. It does not call `ServerChunkCache`, create tickets, force chunks, access the
integrated server, send packets, or change world data.

## Component map

```text
RenderFrameEvent.Pre
        │ monotonic frame start
        ▼
RenderLevelStageEvent.AFTER_SOLID_BLOCKS ─► primary-solid timing
        │
RenderFrameEvent.Post
        ├──► RenderMetricWindow (600 primitive frame samples)
        └──► TravelContextWindow (600 scalar client-state samples)
                  │ public player/level/isPaused query only
                  ▼
      TravelEvidenceDecision ──► automaticPrefetch=DISABLED_…
                  │
                  ▼
          one completed structured local log line
```

`OmniFixNeoForge` registers the three event listeners on `NeoForge.EVENT_BUS`. The implementation is
client-only through NeoForge metadata and it has no configuration, command, packet, persistence, or
renderer-internal integration surface. Both accumulators have the same fixed capacity and snapshot
together, so travel context and render timings always describe the same 600 physical frames.

## Timing contract

`RenderFrameEvent.Pre` records a monotonic frame start. When
`RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS` occurs in that frame, the profiler records elapsed time
as a primary-solid-terrain signal. `RenderFrameEvent.Post` records the full frame duration and one
client-state sample: no player/world is a menu/loading frame; a local player with `isPaused()` is a
paused-world frame; otherwise it is an active-world frame with a dimension identifier, player position,
and derived chunk coordinate.

`RenderMetricWindow` retains 600 frame values and scalar totals. `TravelContextWindow` retains only
scalar counters, first/last coordinates, first/last chunk coordinates, and the prior active position. It
calculates path displacement from consecutive active samples, net displacement only when the dimension is
stable, and chunk transitions only between consecutive active same-dimension samples. Once full, both
windows snapshot, one 600-element render copy is sorted for p95, the disabled prefetch decision is made,
one log line is emitted, and both windows reset.

The emitted context is deterministic: `MENU`, `PAUSED_WORLD`, `MIXED_CONTEXT`, `STATIONARY_WORLD`,
`MOVING_WITHIN_CHUNK`, `STREAMING_TRAVEL`, or `DIMENSION_TRANSITION`. `STREAMING_TRAVEL` requires a
fully active window with player movement and at least one chunk transition. It proves observed movement
across client chunk coordinates, not newly generated terrain or the cause of a server stall.

This is a timing signal, not causal attribution. Sodium, Iris, Sable, modded block models, GUI work,
and the GPU may contribute. `terrainSamples == 0` means the observation occurred where the solid stage
did not fire, such as the title screen; it is not a chunk-render benchmark.

## Invariants

- No allocation occurs on each normal frame-event record.
- A completed window contains exactly 600 positive frame samples.
- A completed travel window contains exactly the same 600 frame-aligned context samples.
- p95 is the element at `ceil(0.95 × count) - 1` after ascending sort.
- Invalid capacities, budgets, sample durations, coordinates, and out-of-order snapshot requests fail fast.
- A paused, menu, mixed, or dimension-transition window cannot be classified as streaming travel.
- Every automatic-prefetch result is disabled; no runtime path can load, generate, force, or retain a chunk.
- Frame event handling changes no render state and does not cancel events.
- The mod performs no I/O except a bounded log record once per 600 frames.

## Data and trust boundaries

All input originates from trusted public NeoForge client events and public client state. The mod accepts no
player text, network packets, file paths, configuration, resource data, reflection handles, or external
code. Logs contain aggregate timings plus local dimension identifiers and chunk coordinates so a test route
can be independently classified; they contain no account identifier, chat, block interaction, or
filesystem path.

## Performance budget

The normal per-frame path performs timestamp arithmetic, primitive-array writes, scalar updates, and
existing client-object reads. It allocates no collection, position object, chunk object, ticket, task, or
worker. Sorting and the sole render-array copy occur once per 600 samples, keeping the expensive work
outside the typical hot path. The fixed sample array uses 4,800 bytes plus object overhead. The travel
accumulator adds fixed scalar fields and two dimension references; it retains no history, map, queue,
chunk handle, or position. Temporary strings are created only while the completed log line is formatted.

## Optimization admission gate

A server-side mitigation may be proposed only when all conditions are met:

1. At least three fully active `STREAMING_TRAVEL` windows are collected on the same documented route,
   world, resource-pack state, shader state, render settings, and mod list.
2. The window timestamps correlate with repeatable server-side evidence, not merely low or high client
   frame timings.
3. A version-specific supported server API, threading model, bounded request limit, expiration path,
   integrated-server compatibility plan, and rollback plan are documented and approved by the director.
4. The proposal does not alter Sodium, Sable, Lithium, Alex's Caves, other third-party internals, saved
   chunks, or world generation without separate authority.
5. Feature-specific tests, a before/after route, safety limits, and Faithless regression validation pass
   before an installation is changed.

Until then, `DISABLED_NO_SUPPORTED_SERVER_API` is the correct and safe automated outcome. The detailed
version-specific boundary is recorded in
[NeoForge 21.1.248 chunk-acquisition research](research/NEOFORGE-21.1.248-CHUNK-ACQUISITION.md).
