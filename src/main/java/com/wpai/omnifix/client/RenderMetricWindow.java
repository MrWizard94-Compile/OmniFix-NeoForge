package com.wpai.omnifix.client;

import java.util.Arrays;

/**
 * Bounded, allocation-free-per-frame metric accumulator for a fixed render observation window.
 *
 * <p>Only the completed window is copied and sorted to calculate p95. This keeps frame-event work
 * constant while retaining a percentile that is useful for diagnosing visible chunk-render stutter.</p>
 */
final class RenderMetricWindow {
    private static final double NANOSECONDS_PER_MILLISECOND = 1_000_000.0D;
    private static final double P95_PERCENTILE = 0.95D;

    private final long[] frameSamplesNanos;
    private final long frameBudgetNanos;

    private long totalFrameNanos;
    private long totalTerrainPassNanos;
    private int terrainPassSamples;
    private int framesOverBudget;
    private int sampleCount;

    RenderMetricWindow(final int capacity, final long frameBudgetNanos) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        if (frameBudgetNanos <= 0L) {
            throw new IllegalArgumentException("frameBudgetNanos must be positive");
        }
        this.frameSamplesNanos = new long[capacity];
        this.frameBudgetNanos = frameBudgetNanos;
    }

    void recordFrame(final long frameNanos) {
        if (frameNanos <= 0L) {
            throw new IllegalArgumentException("frameNanos must be positive");
        }
        if (isFull()) {
            throw new IllegalStateException("a full metric window must be summarized before reuse");
        }

        frameSamplesNanos[sampleCount] = frameNanos;
        sampleCount++;
        totalFrameNanos += frameNanos;
        if (frameNanos > frameBudgetNanos) {
            framesOverBudget++;
        }
    }

    void recordTerrainPass(final long terrainPassNanos) {
        if (terrainPassNanos < 0L) {
            throw new IllegalArgumentException("terrainPassNanos cannot be negative");
        }
        totalTerrainPassNanos += terrainPassNanos;
        terrainPassSamples++;
    }

    boolean isFull() {
        return sampleCount == frameSamplesNanos.length;
    }

    RenderMetricSummary snapshotAndReset() {
        if (!isFull()) {
            throw new IllegalStateException("only a complete metric window can be summarized");
        }

        final long[] sortedSamples = Arrays.copyOf(frameSamplesNanos, sampleCount);
        Arrays.sort(sortedSamples);
        final RenderMetricSummary summary = new RenderMetricSummary(
                sampleCount,
                nanosToMillis(totalFrameNanos / (double) sampleCount),
                nanosToMillis(sortedSamples[percentileIndex(sampleCount)]),
                framesOverBudget,
                terrainPassSamples,
                terrainPassSamples == 0
                        ? 0.0D
                        : nanosToMillis(totalTerrainPassNanos / (double) terrainPassSamples)
        );
        reset();
        return summary;
    }

    private static int percentileIndex(final int count) {
        return Math.max(0, (int) Math.ceil(count * P95_PERCENTILE) - 1);
    }

    private static double nanosToMillis(final double nanos) {
        return nanos / NANOSECONDS_PER_MILLISECOND;
    }

    private void reset() {
        totalFrameNanos = 0L;
        totalTerrainPassNanos = 0L;
        terrainPassSamples = 0;
        framesOverBudget = 0;
        sampleCount = 0;
    }

    record RenderMetricSummary(
            int frameCount,
            double averageFrameMs,
            double p95FrameMs,
            int framesOverBudget,
            int terrainPassSamples,
            double averageTerrainPassMs
    ) {
    }
}
