# OmniFix NeoForge Contributor Guide

Start with the repository [README](README.md), then read the architecture and test strategy in `docs/`.
The binding engineering law is the WPAI AGENTS Constitution; this file narrows it to this repository.

## Current product boundary

OmniFix NeoForge 0.2.0 is a client-side, evidence-gathering release for Minecraft 1.21.1 and
NeoForge 21.1.248. It records bounded render timings together with frame-aligned player-travel context.
It does not claim a chunk-render or server-tick speed improvement until controlled in-world evidence
identifies a safe, measurable target.

## Compatibility rules

- Sodium owns this instance's chunk-meshing pipeline. Do not copy the old Forge 1.20.1 OmniFix
  vanilla-renderer mixins into this project.
- Sable is an intrusive moving-sublevel physics library. Do not change thread ownership, chunk I/O,
  render scheduling, or Sable internals without a version-specific design, automated coverage, and
  a repeatable in-world profile.
- Do not add renderer mixins, reflection, access transformers, or native code merely to make a
  benchmark appear faster. A measurable bottleneck and a compatibility analysis are prerequisites.
- The mod must remain client-only and must not alter gameplay, recipes, worlds, entities, resource
  packs, or networking.
- Do not call `ServerChunkCache`, add chunk tickets, force chunks, or access the integrated server from
  client render/tick events. The 1.21.1 source contract can synchronously wait for chunk work and is not
  a client-safe prefetch seam.

## Engineering rules

- Java 21 only. Match the NeoForge 21.1.248 event APIs in `build.gradle`.
- Keep frame-event work allocation-free: use bounded primitive storage and defer sorting/logging to
  a completed observation window.
- Add unit tests for pure aggregation logic and an explicit runtime test for every event/API change.
- Treat compiler, Checkstyle, and runtime warnings introduced by OmniFix as release blockers.
- Keep generated `build/`, `.gradle/`, `run/`, `runs/`, and logs untracked.

## Verification

```powershell
.\gradlew.bat check --no-daemon --warning-mode all --console=plain
.\gradlew.bat build --no-daemon --warning-mode all --console=plain
```

Both commands must finish successfully with no project compiler, test, or Checkstyle warnings.
Runtime validation must confirm both a title/menu window and a fully active `STREAMING_TRAVEL` window;
automatic prefetch must remain disabled unless a separately approved, supported server-side design exists.
