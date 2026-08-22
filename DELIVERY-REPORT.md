# Delivery Report: OmniFix NeoForge 0.2.0

## Outcome

OmniFix NeoForge 0.2.0 is a complete client-only evidence and decision
release for All of Create Aeronautics on Minecraft 1.21.1 / NeoForge 21.1.248.
It retains the bounded 600-frame render/solid-terrain profiler and adds
frame-aligned player/world context: menu, paused, active, movement, path/net
displacement, chunk transitions, dimension transitions, and start/end world
coordinates at chunk granularity.

The new `STREAMING_TRAVEL` classification makes a completed window eligible
for correlation with server evidence only when it was fully active, moving,
and crossed chunk coordinates. Every automatic-prefetch decision is disabled.
The implementation does not access server chunk APIs, request/generate chunks,
retain tickets, modify a world, or hook Sodium, Sable, Lithium, Alex's Caves,
or any other third-party mod.

## Verification performed

| Check | Result |
| --- | --- |
| Clean locked-dependency build | Passed; 0.2.0 jar and sources jar regenerated. |
| Unit tests | Passed: 9 tests, 0 failures, 0 errors, 0 skipped. |
| Checkstyle | Passed through `gradlew build`. |
| Dependency review | Passed: no dependency or lockfile change. |
| Security review | Passed for source scope: no networking, file/config input, command, reflection, mixin, server chunk, ticket, or forced-chunk surface. |
| Artifact identity | Passed: installed 0.2.0 jar matches source SHA-256 `6D1A6771B677AB4EDF84E253FC47FFBE07B6C9DBEDAB1B7D4B280F822A50E0F0`. |
| Rollback preservation | Passed: 0.1.0 jar copied and hash-verified at `backups/omnifix/20260822-1600/` before removal from `mods`. |
| Mod startup | Passed: fresh instance logged the 0.2.0 render-and-travel initialization at 16:07:11.113. |
| Faithless reload | Passed: a 16:08:54.655 ResourceManager reload listed `file/Faithless 1.21.8.zip`; the pack remained selected and the rendered title screen returned. |
| Fatal-signature review | Passed: 0 OmniFix WARN/ERROR/FATAL lines and 0 Faithless malformed-JSON, `dynamictransforms.glsl`, or `Failed to load resources` signatures. |

## Constitution self-audit

| Area | Result |
| --- | --- |
| Dependency-first and reproducible build | Passed; Gradle dependency locking is committed. |
| Exact-version research | Passed; target 21.1.248 source contracts are documented before choosing the client-only path. |
| Complete behavior and limits | Passed; fixed 600-frame capacity, input validation, complete-window rejection, context exclusion, and always-disabled decisions are implemented and tested. |
| Warning discipline | Passed for source work; inherited mod-pack noise is documented without suppression. |
| Documentation and inventory | Passed; architecture, ADR, research, tests, audit, manifest, and delivery report are synchronized. |
| Security and input review | Passed; no new untrusted input or privileged interface exists. |
| IP and invention hygiene | Passed; target API facts are independently recorded and no third-party implementation was copied. |
| Multi-agent artifacts | Not applicable; this source delivery has no delegated code artifact. |
| Clean package | Passed; generated output remains ignored and source inventory is explicit. |

## Runtime validation and next evidence gate

The runtime gate passed: the closed instance received only the verified 0.2.0
jar, launched to a normal title screen, and completed the unchanged Faithless
reload. The pack's Continuity unknown-block and Sodium shader-ignore warnings
remain non-fatal compatibility noise and are documented in `AUDIT.md` rather
than hidden.

The next performance-evidence step still requires at least three complete,
director-authorized active `STREAMING_TRAVEL` windows with non-zero terrain
samples and timestamp correlation to server evidence. The expected decision is
`DISABLED_NO_SUPPORTED_SERVER_API`; it is evidence, not a mitigation claim.
