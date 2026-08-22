# ADR-0002: Keep Chunk-Acquisition Work Client-Read-Only Until a Supported Server Design Exists

**Status:** Accepted
**Date:** 2026-08-22
**Decision makers:** WPAI director; OmniFix NeoForge engineering
**Related Rule IDs:** DOC-ADR-001, ENG-RESEARCH-001, PERF-REASON-001, ENG-FW-001, SEC-INPUT-001

## Context

Aeronautics T10 watchdog captures show an integrated-server player-movement tick waiting on a chunk while
the client renderer remains below its frame budget and Sodium workers are idle. This shifts the working
hypothesis from client chunk meshing toward server-side chunk availability, but the prior profiler could
not distinguish stationary, paused, title, and active travel windows.

The target is a client-only NeoForge 21.1.248 mod. Version-specific source inspection shows that vanilla
chunk acquisition may add tickets and managed-block the server main thread. NeoForge chunk events that
would observe watch/load behavior are server-side, and its load event warns against eager level
interaction because it can deadlock. A client-side prefetch call would therefore violate ownership,
bounded-resource, and integrated-server safety constraints.

## Decision

OmniFix 0.2.0 adds only frame-aligned client travel evidence: active/paused/menu context, movement,
path/net displacement, chunk transitions, dimension transitions, and start/end dimension/chunk context.
Every completed 600-frame window receives a pure automatic-prefetch decision, but every decision remains
disabled. No `ServerChunkCache` method, chunk ticket, forced chunk, network packet, server access,
Sodium/Sable/Lithium/Alex's Caves hook, or scheduler change is added.

`STREAMING_TRAVEL` means a complete window was active, moving, and crossed chunk coordinates. It is an
admission-quality observation, not a claim that the destination was generated, loaded ahead, or
responsible for a stall.

## Consequences

The mod can now independently exclude title, loading, pause, and stationary data from travel analysis
without increasing server load, retaining chunks, changing a save, or risking an integrated-server
deadlock. It cannot make the observed server stall disappear; a further mitigation needs repeatable,
correlated travel evidence and director approval of a supported server-side design.

## Alternatives considered

| Option | Pros | Cons |
| --- | --- | --- |
| Call `ServerChunkCache` from the profiler | Directly addresses chunk availability | Can ticket, block, or race server work; client/server ownership violation. |
| Add bounded server tickets | Could make chunks available earlier | Still changes loading/generation lifetime and needs a server feature, precise bounds, and compatibility plan. |
| Force chunks | Simple vanilla API | Persists world state and can create sustained resource cost. |
| Patch third-party scheduling/collision code | Could target the observed stack | Prohibited unsafe overlap with Sodium, Sable, Lithium, and Alex's Caves. |
| Client-only evidence with disabled decision | Produces repeatable data without world or scheduler mutation | Does not itself mitigate the stall. |

## Links

* Previous decision: [ADR-0001](ADR-0001-sodium-compatible-profiling-first.md)
* Exact target research: [NeoForge 21.1.248 chunk-acquisition research](../research/NEOFORGE-21.1.248-CHUNK-ACQUISITION.md)
* Related code: `TravelContextWindow`, `TravelEvidenceDecision`, `ChunkRenderProfiler`
