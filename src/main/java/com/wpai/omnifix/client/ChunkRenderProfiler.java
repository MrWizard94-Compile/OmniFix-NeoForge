package com.wpai.omnifix.client;

import com.mojang.logging.LogUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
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
    private static final TravelContextWindow<ResourceKey<Level>> TRAVEL_WINDOW =
            new TravelContextWindow<>(SAMPLE_CAPACITY);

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
        recordTravelContext();
        if (METRIC_WINDOW.isFull()) {
            final RenderMetricWindow.RenderMetricSummary renderSummary = METRIC_WINDOW.snapshotAndReset();
            final TravelContextWindow.TravelContextSummary<ResourceKey<Level>> travelSummary =
                    TRAVEL_WINDOW.snapshotAndReset();
            logWindow(renderSummary, travelSummary, TravelEvidenceDecision.evaluate(renderSummary, travelSummary));
            resetFrameTiming();
        }
    }

    private static void recordTravelContext() {
        final Minecraft minecraft = Minecraft.getInstance();
        final LocalPlayer player = minecraft.player;
        final Level level = minecraft.level;
        if (player == null || level == null) {
            TRAVEL_WINDOW.recordMenuFrame();
            return;
        }

        final ResourceKey<Level> dimension = level.dimension();
        final double x = player.getX();
        final double y = player.getY();
        final double z = player.getZ();
        final int chunkX = toChunkCoordinate(x);
        final int chunkZ = toChunkCoordinate(z);
        if (minecraft.isPaused()) {
            TRAVEL_WINDOW.recordPausedWorldFrame(dimension, x, y, z, chunkX, chunkZ);
        } else {
            TRAVEL_WINDOW.recordActiveWorldFrame(dimension, x, y, z, chunkX, chunkZ);
        }
    }

    static int toChunkCoordinate(final double coordinate) {
        return ((int) Math.floor(coordinate)) >> 4;
    }

    private static void logWindow(
            final RenderMetricWindow.RenderMetricSummary renderSummary,
            final TravelContextWindow.TravelContextSummary<ResourceKey<Level>> travelSummary,
            final TravelEvidenceDecision.Decision prefetchDecision
    ) {
        LOGGER.info(
                "OmniFix render window: frames={}, avgFrameMs={}, p95FrameMs={}, framesOver16_67Ms={}, avgSolidTerrainMs={}, terrainSamples={}, context={}, playerMoving={}, activeWorldFrames={}, pausedWorldFrames={}, menuFrames={}, movingFrames={}, pathDisplacementBlocks={}, netDisplacementBlocks={}, chunkTransitions={}, dimensionTransitions={}, startDimension={}, endDimension={}, startChunk={}, endChunk={}, automaticPrefetch={}",
                renderSummary.frameCount(),
                round(renderSummary.averageFrameMs()),
                round(renderSummary.p95FrameMs()),
                renderSummary.framesOverBudget(),
                round(renderSummary.averageTerrainPassMs()),
                renderSummary.terrainPassSamples(),
                travelSummary.context(),
                travelSummary.playerMoving(),
                travelSummary.activeWorldFrames(),
                travelSummary.pausedWorldFrames(),
                travelSummary.menuFrames(),
                travelSummary.movingActiveFrames(),
                round(travelSummary.pathDisplacementBlocks()),
                round(travelSummary.netDisplacementBlocks()),
                travelSummary.chunkTransitions(),
                travelSummary.dimensionTransitions(),
                dimensionName(travelSummary.startDimension()),
                dimensionName(travelSummary.endDimension()),
                formatChunk(travelSummary.startChunkX(), travelSummary.startChunkZ()),
                formatChunk(travelSummary.endChunkX(), travelSummary.endChunkZ()),
                prefetchDecision
        );
    }

    private static String dimensionName(final ResourceKey<Level> dimension) {
        return dimension == null ? "none" : dimension.location().toString();
    }

    private static String formatChunk(final int chunkX, final int chunkZ) {
        return "(" + chunkX + "," + chunkZ + ")";
    }

    private static double round(final double value) {
        return Math.round(value * 100.0D) / 100.0D;
    }

    private static void resetFrameTiming() {
        frameStartNanos = 0L;
        terrainPassNanos = -1L;
    }
}
