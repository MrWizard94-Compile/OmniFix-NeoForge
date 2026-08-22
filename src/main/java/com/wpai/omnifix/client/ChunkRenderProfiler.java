package com.wpai.omnifix.client;

import com.mojang.logging.LogUtils;
import net.neoforged.neoforge.client.event.RenderFrameEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.slf4j.Logger;

/**
 * Collects bounded render timing evidence without changing render state or accessing renderer internals.
 *
 * <p>The solid-terrain timestamp contains the work through the primary chunk pass. It is an observable
 * performance signal, not an attribution claim: Sodium, Iris, Sable, and modded models may all contribute.
 * A report is emitted every 600 rendered frames, avoiding allocation and log traffic on hot paths.</p>
 */
public final class ChunkRenderProfiler {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final int SAMPLE_CAPACITY = 600;
    private static final long SIXTY_FPS_FRAME_BUDGET_NANOS = 16_666_667L;
    private static final RenderMetricWindow METRIC_WINDOW =
            new RenderMetricWindow(SAMPLE_CAPACITY, SIXTY_FPS_FRAME_BUDGET_NANOS);

    private static long frameStartNanos;
    private static long terrainPassNanos = -1L;

    private ChunkRenderProfiler() {
    }

    /** Marks the beginning of one physical client frame. */
    public static void onFrameStart(final RenderFrameEvent.Pre event) {
        frameStartNanos = System.nanoTime();
        terrainPassNanos = -1L;
    }

    /** Records when the primary solid chunk pass completes. */
    public static void onRenderStage(final RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_SOLID_BLOCKS && frameStartNanos != 0L) {
            terrainPassNanos = System.nanoTime() - frameStartNanos;
        }
    }

    /** Completes a frame sample and emits a bounded summary after a fixed observation window. */
    public static void onFrameEnd(final RenderFrameEvent.Post event) {
        if (frameStartNanos == 0L) {
            return;
        }

        final long frameNanos = System.nanoTime() - frameStartNanos;
        if (frameNanos <= 0L) {
            return;
        }

        METRIC_WINDOW.recordFrame(frameNanos);
        if (terrainPassNanos >= 0L) {
            METRIC_WINDOW.recordTerrainPass(terrainPassNanos);
        }
        if (METRIC_WINDOW.isFull()) {
            logWindow(METRIC_WINDOW.snapshotAndReset());
            resetFrameTiming();
        }
    }

    private static void logWindow(final RenderMetricWindow.RenderMetricSummary summary) {
        LOGGER.info(
                "OmniFix render window: frames={}, avgFrameMs={}, p95FrameMs={}, framesOver16_67Ms={}, avgSolidTerrainMs={}, terrainSamples={}",
                summary.frameCount(),
                round(summary.averageFrameMs()),
                round(summary.p95FrameMs()),
                summary.framesOverBudget(),
                round(summary.averageTerrainPassMs()),
                summary.terrainPassSamples()
        );
    }

    private static double round(final double value) {
        return Math.round(value * 100.0D) / 100.0D;
    }

    private static void resetFrameTiming() {
        frameStartNanos = 0L;
        terrainPassNanos = -1L;
    }
}
