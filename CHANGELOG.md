# Changelog

All notable changes are documented in this file.

## 0.2.0 - 2026-08-22

- Added bounded, frame-aligned player/world context to every completed OmniFix render window.
- Added deterministic classifications for menu, paused, mixed, stationary, within-chunk movement,
  cross-chunk travel, and dimension transitions.
- Added an explicit automatic-prefetch decision pipeline that always remains disabled because NeoForge
  21.1.248 has no client-safe integrated-server chunk-request API.
- Added unit coverage for travel classification, invalid values, capacity boundaries, dimension transitions,
  and no-prefetch decisions.
- Recorded the observed Aeronautics server-side chunk-availability stalls and the target-version API
  boundary without modifying Sodium, Sable, Lithium, Alex's Caves, world content, or chunk tickets.

## 0.1.0 - 2026-08-22

- Added a NeoForge 1.21.1 client-side render telemetry foundation.
- Added a bounded 600-frame metric window with average, p95, 60-FPS-budget, and solid-terrain-pass
  measurements.
- Added JUnit coverage for valid aggregation, reset behavior, and invalid/out-of-order samples.
- Added exact dependency locking, Checkstyle, architecture, research, and verification documentation.
- Validated the production jar in All of Create Aeronautics alongside Sodium, Sable, ModernFix,
  Lithium, FerriteCore, ImmediatelyFast, and Faithless.

## Compatibility commitment

No gameplay content, world data, recipe data, entity behavior, physics behavior, or resource-pack
content is modified by OmniFix NeoForge.
