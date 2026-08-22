# Delivery Manifest: OmniFix NeoForge 0.2.0

Every file below is a source-controlled part of this delivery. Generated build
output, Gradle caches, development runs, and logs are excluded by `.gitignore`.

| Path | Purpose |
| --- | --- |
| `.gitattributes` | Enforces reproducible LF text normalization across platforms. |
| `.gitignore` | Excludes reproducible generated and local runtime files. |
| `AGENTS.md` | Project-local contribution and verification rules. |
| `AUDIT.md` | Scope, findings, verification, and residual-risk record. |
| `CHANGELOG.md` | Versioned change history. |
| `DELIVERY-REPORT.md` | Delivery outcome and acceptance evidence. |
| `LICENSE` | MIT license for the public source release. |
| `MANIFEST.md` | This source delivery inventory. |
| `README.md` | Build, install, usage, and scope documentation. |
| `build.gradle` | Locked NeoForge Java build, test, and Checkstyle configuration. |
| `gradle.lockfile` | Resolved dependency lock state. |
| `gradle.properties` | Version, group, and Gradle JVM configuration. |
| `settings.gradle` | Gradle project identity. |
| `gradlew` | Gradle wrapper launcher for POSIX hosts. |
| `gradlew.bat` | Gradle wrapper launcher for Windows hosts. |
| `gradle/wrapper/gradle-wrapper.jar` | Gradle wrapper bootstrap binary. |
| `gradle/wrapper/gradle-wrapper.properties` | Gradle wrapper distribution definition. |
| `config/checkstyle/checkstyle.xml` | Java style and static-quality rules. |
| `docs/ARCHITECTURE.md` | Runtime design, boundaries, and data flow. |
| `docs/INSTANCE-INTEGRATION.md` | Aeronautics installation and Faithless repair record. |
| `docs/TEST-STRATEGY.md` | Intended-behavior test strategy. |
| `docs/adr/ADR-0001-sodium-compatible-profiling-first.md` | Decision to measure before touching Sodium-adjacent internals. |
| `docs/adr/ADR-0002-client-only-evidence-no-server-prefetch.md` | Decision to retain a client-only, disabled-prefetch safety boundary. |
| `docs/research/COMPARATIVE-RESEARCH.md` | Version-specific upstream research and compatibility rationale. |
| `docs/research/NEOFORGE-21.1.248-CHUNK-ACQUISITION.md` | Target-version chunk-acquisition contracts and rejected unsafe alternatives. |
| `src/main/java/com/wpai/omnifix/OmniFixNeoForge.java` | NeoForge mod entry point and event registration. |
| `src/main/java/com/wpai/omnifix/client/ChunkRenderProfiler.java` | Client-side render and frame-aligned travel observer. |
| `src/main/java/com/wpai/omnifix/client/RenderMetricWindow.java` | Allocation-bounded metric aggregation and percentile calculation. |
| `src/main/java/com/wpai/omnifix/client/TravelContextWindow.java` | Bounded, side-effect-free travel-context aggregation and classification. |
| `src/main/java/com/wpai/omnifix/client/TravelEvidenceDecision.java` | Pure disabled-prefetch decision policy. |
| `src/main/resources/META-INF/neoforge.mods.toml` | NeoForge mod metadata and client-only dependency declaration. |
| `src/test/java/com/wpai/omnifix/client/RenderMetricWindowTest.java` | Behavioral tests for aggregation, reset, and rejected invalid samples. |
| `src/test/java/com/wpai/omnifix/client/TravelContextWindowTest.java` | Behavioral tests for travel classification and bounded error conditions. |
| `src/test/java/com/wpai/omnifix/client/TravelEvidenceDecisionTest.java` | Behavioral tests proving all automatic-prefetch outcomes remain disabled. |
