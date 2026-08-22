# Audit Report: OmniFix NeoForge 0.1.0

**Audit date:** 2026-08-22
**Scope:** The OmniFix NeoForge source tree and its installation in All of
Create Aeronautics on Minecraft 1.21.1 / NeoForge 21.1.248.

## Executive result

The source release is clean: its locked-dependency Gradle build, Checkstyle
gate, and two behavior tests passed. The installed jar matches the source jar
by SHA-256. Faithless now remains active through a successful resource reload.

This is a profiling release, not a claim that chunk rendering has already
become faster. A real-world route must supply terrain-pass observations before
any rendering intervention is justified.

## Findings

| ID | Severity | Finding | Disposition |
| --- | --- | --- | --- |
| OFN-A-001 | Medium | Faithless contained malformed JSON assets. | Remediated and strict JSON-validated. |
| OFN-A-002 | High | Faithless 1.21.8 core shaders require an unavailable 1.21.8 GLSL ABI. | Remediated non-destructively; all 30 shader entries are preserved outside the active shader namespace. |
| OFN-A-003 | Medium | Resource reload could reset the selected external Faithless pack. | Remediated through Resource Pack Overrides required default-pack configuration. |
| OFN-A-004 | Low | The Aeronautics log retains unrelated warnings from existing mods, Connector, and compatibility mixins. | Accepted as inherited instance noise; no source suppression or unsafe workaround was added. |
| OFN-A-005 | Informational | Direct Sodium renderer hooks, mixins, reflection, thread-pool changes, and Sable changes would carry a high compatibility risk. | Avoided by ADR-0001 and enforced by the current architecture. |

## Source verification

```text
Command: .\\gradlew.bat build --no-daemon --warning-mode all --console=plain
Result: BUILD SUCCESSFUL
Tasks: 33 actionable; 3 executed, 30 up-to-date
Tests: 2, failures 0, errors 0, skipped 0
Checkstyle: passed through Gradle check
```

The Gradle one-use daemon notice is expected when `--no-daemon` is used with
the configured JVM settings; it is not a compiler, test, Checkstyle, or
runtime warning from OmniFix.

## Security review

OmniFix exposes no network endpoint, file parser, command execution path,
reflection access, mixin, or externally writable configuration. Its client
event listeners record primitive duration values and emit bounded aggregate log
messages. The code does not handle credentials or personal data.

## Sign-off

Engineering review: passed

Security review: passed for the stated scope

Runtime integration: passed for OmniFix load and Faithless resource reload

Performance-improvement claim: intentionally not made without in-world data
