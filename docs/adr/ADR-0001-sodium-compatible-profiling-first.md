# ADR-0001: Use Public NeoForge Render Events Before Any Sodium or Sable Hook

**Status:** Accepted
**Date:** 2026-08-22
**Decision makers:** WPAI director; OmniFix NeoForge engineering
**Related Rule IDs:** DOC-ADR-001, ENG-RESEARCH-001, PERF-REASON-001, ENG-FW-001

## Context

All of Create Aeronautics is a large NeoForge 1.21.1 instance whose rendering stack includes Sodium,
Iris, Sodium Extra, ModernFix, Lithium, FerriteCore, ImmediatelyFast, and Sable. The earlier Forge
1.20.1 OmniFix renderer work targets vanilla chunk-rebuild internals and is not a safe substitute for
Sodium's meshing pipeline. Sable is also an intrusive moving-sublevel system with compatibility
constraints.

The user needs faster chunk rendering without removing content or relying on ordinary setting changes.
There was no controlled in-world bottleneck profile identifying a safe point to optimize.

## Decision

Version 0.1.0 uses only public NeoForge client render events and a bounded primitive metric accumulator.
It measures frame duration and time through `AFTER_SOLID_BLOCKS`, writes a fixed-window summary to the
local log, and makes no renderer mixin, reflection, thread, I/O, or world mutation.

No actual speed-up is claimed until the architecture's optimization admission gate is satisfied with
repeatable in-world evidence.

## Consequences

The release is compatible with the existing renderer ownership model and provides reproducible evidence
with negligible hot-path allocation. It does not immediately increase chunk-render speed and cannot
identify a specific offending mod by itself. A later optimization has a smaller compatibility surface
because it must be justified against baseline data.

## Alternatives considered

| Option | Pros | Cons |
|---|---|---|
| Copy old OmniFix vanilla renderer mixins | Fastest apparent path | Targets the wrong pipeline and risks duplicate rebuild work or crashes. |
| Patch Sodium internals immediately | Could expose detailed mesh data | Tight internal coupling, version fragility, and unsafe overlap with Sable/Iris. |
| Install another broad performance mod | Minimal implementation work | Duplicates an already extensive stack and violates evidence-first scope. |
| Public-event profiler first | Stable API, no content changes, controlled next decision | Produces evidence before an optimization is available. |

## Links

* Related code: `src/main/java/com/wpai/omnifix/client/ChunkRenderProfiler.java`
* Related test: `src/test/java/com/wpai/omnifix/client/RenderMetricWindowTest.java`
* Research: `docs/research/COMPARATIVE-RESEARCH.md`
