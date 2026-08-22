# Test Strategy

## Intended behavior

The metric accumulator accepts only positive frame durations, accepts zero or positive terrain-pass
durations, summarizes exactly a full fixed window, calculates average and p95 deterministically, counts
frames beyond the 16.666667 ms budget, and resets cleanly for the next window. The travel accumulator
accepts only finite world coordinates and non-null dimensions, retains only bounded scalar state, and
classifies each complete window without requesting a chunk.

## Automated coverage

`RenderMetricWindowTest` verifies:

| Behavior | Test evidence |
|---|---|
| Aggregate calculation | A four-frame window produces the expected average, p95, over-budget count, terrain count, and terrain average. |
| Reset | A completed snapshot leaves the window available for a new observation. |
| Invalid input | Zero/negative capacity, budget, and frame duration are rejected. |
| Invalid lifecycle | Snapshot before completion and writing past a completed window are rejected. |
| Active cross-chunk travel | A complete active window records movement, path/net displacement, start/end chunks, and `STREAMING_TRAVEL`. |
| Menu, pause, and mixed context | Menu-only and paused windows are separated; any mixed window is not travel evidence. |
| Dimension transition | Cross-dimension coordinates never become a false travel measurement. |
| Invalid travel samples | Invalid capacity, null dimension, non-finite coordinates, incomplete snapshots, and writes past capacity are rejected. |
| Prefetch safety gate | Even qualified travel evidence resolves to `DISABLED_NO_SUPPORTED_SERVER_API`; no test path can authorize a chunk request. |

The tests are intentionally against the metric contract rather than implementation details. They run on
JUnit Jupiter through the Gradle `test` task.

## Static and build verification

```powershell
.\gradlew.bat check --no-daemon --warning-mode all --console=plain
.\gradlew.bat build --no-daemon --warning-mode all --console=plain
```

Expected result: `BUILD SUCCESSFUL`, all JUnit tests pass, Checkstyle reports no violations, and the
distribution contains the normal and sources jars.

## Runtime acceptance

1. Install the built jar into a closed NeoForge 1.21.1 instance.
2. Launch the target instance and verify the OmniFix initialization log line.
3. Confirm a 600-frame summary is emitted without an exception.
4. Enter a repeatable in-world route and collect three fully active `STREAMING_TRAVEL` windows with
   `terrainSamples > 0`, non-zero `chunkTransitions`, and no mixed/paused context.
5. Preserve the exact mod list, resource-pack state, shader state, and settings used for every
   comparison.
6. Confirm `automaticPrefetch` remains disabled. A client-side render log cannot prove or resolve a
   server-side chunk wait by itself.

The current Aeronautics title-screen validation proves lifecycle registration and bounded logging. It
does not satisfy the in-world performance baseline because `terrainSamples` is zero at the title screen.

## Regression policy

Any future hook into Sodium or Sable must add a deterministic regression reproduction and a compatibility
test for the target versions. A metric improvement without equal functional/render correctness is a
failure, not a pass.
