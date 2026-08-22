# Audit Report: OmniFix NeoForge 0.2.0

**Audit date:** 2026-08-22
**Scope:** OmniFix NeoForge source for Minecraft 1.21.1 / NeoForge 21.1.248.

## Executive result

OmniFix 0.2.0 is a client-only evidence release. It adds a bounded 600-frame
travel-context record to the existing render window and always keeps automatic
chunk prefetch disabled. It does not claim to fix the observed integrated-server
chunk stall.

The clean locked-dependency build generated the 0.2.0 jar, Checkstyle passed,
and all nine behavioral tests passed. The source jar was copied to the closed
instance, matched by SHA-256, and started successfully. Faithless remained
selected through a new ResourceManager reload and Minecraft returned to a
normal rendered title screen.

## Findings

| ID | Severity | Finding | Disposition |
| --- | --- | --- | --- |
| OFN-A-001 | Medium | Faithless had 1.21.8 assets incompatible with the target instance. | Previously remediated non-destructively and revalidated selected through the 0.2.0 reload. |
| OFN-A-002 | High | T10 watchdog captures show an approximately 40-second integrated-server player-movement tick waiting through `ServerChunkCache#getChunk`, while client rendering stayed under budget. | Evidence supports a server-side chunk-availability hypothesis, not causation or a safe fix. |
| OFN-A-003 | High | `ServerChunkCache#getChunkFuture(..., load=true)` can add tickets and managed-block server work; eager chunk event interaction also has a deadlock warning. | Automatic prefetch rejected for this client-only release; ADR-0002 records the hard boundary. |
| OFN-A-004 | Low | Existing Aeronautics logs contain unrelated third-party warning/error noise. | Inherited; neither hidden nor attributed to OmniFix or Faithless without evidence. |
| OFN-A-005 | Informational | Changing Sodium, Sable, Lithium, Alex's Caves, renderer hooks, or schedulers would violate compatibility constraints. | No such change is present. |

## Source verification

```text
Command: .\\gradlew.bat clean build --no-daemon --warning-mode all --console=plain
Result: 0.2.0 jar and sources jar regenerated successfully
Tests: 9, failures 0, errors 0, skipped 0
Checkstyle: passed through Gradle check
Dependency lock: unchanged
Whitespace check: git diff --check passed
```

The Gradle one-use daemon notice is expected when `--no-daemon` is used with
the configured JVM settings; it is not a compiler, test, Checkstyle, or
runtime warning from OmniFix.

## Security review

No dependency was added, updated, or removed. The source contains no server
chunk-cache access, ticket/forced-chunk operation, packet channel, network
endpoint, file parser, command execution, reflection, mixin, access
transformer, native library, or external configuration surface. Each frame
records scalar client state only; full-window logging is bounded. No Sodium,
Sable, Lithium, Alex's Caves, Faithless, mod-pack, or saved-world content is
modified by the source.

## Runtime integration evidence

The closed instance contained only `omnifix-neoforge-0.2.0.jar` after the
replacement. Its SHA-256 exactly matched the source build:
`6D1A6771B677AB4EDF84E253FC47FFBE07B6C9DBEDAB1B7D4B280F822A50E0F0`.
The previous `omnifix-neoforge-0.1.0.jar` was copied and hash-verified at
`backups/omnifix/20260822-1600/omnifix-neoforge-0.1.0.jar` before its sole
copy in `mods` was removed.

At `16:07:11.113`, the fresh instance logged `OmniFix NeoForge initialized;
bounded render and travel telemetry is active.` At `16:08:54.655`, the log
listed `file/Faithless 1.21.8.zip` in `Reloading ResourceManager`. The pack was
visibly selected both before and after that reload, and the title screen again
rendered normally. The post-launch search found zero OmniFix WARN/ERROR/FATAL
lines and zero Faithless fatal-resource-load signatures.

The reload retained two non-fatal, pre-existing compatibility warnings: a
Continuity unknown-block entry for `minecraft:resin_brick_wall` and Sodium's
notice that listed Faithless shader files should be ignored. Neither was a
`Failed to load resources`, malformed-JSON, or `dynamictransforms.glsl` failure.

## Residual risk and admission gate

The travel classifier establishes observation quality, not chunk-generation or
stall causation. A future mitigation requires at least three fully active
`STREAMING_TRAVEL` windows with terrain samples, timestamp correlation to
server evidence, a supported server-side architecture, explicit director
approval, and a new compatibility/safety review. Until then,
`automaticPrefetch=DISABLED_NO_SUPPORTED_SERVER_API` is the intended safe
result for a qualified travel window.

## Sign-off

Engineering review: source scope passed

Security review: source scope passed

Runtime integration: passed for 0.2.0 startup, unchanged Faithless reload, and rendered title screen

Performance-improvement claim: intentionally not made
