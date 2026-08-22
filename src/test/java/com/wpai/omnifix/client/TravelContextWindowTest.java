package com.wpai.omnifix.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TravelContextWindowTest {
    @Test
    void classifiesCompleteActiveCrossChunkTravel() {
        final TravelContextWindow<String> window = new TravelContextWindow<>(4);

        window.recordActiveWorldFrame("minecraft:overworld", 0.0D, 160.0D, 0.0D, 0, 0);
        window.recordActiveWorldFrame("minecraft:overworld", 8.0D, 160.0D, 0.0D, 0, 0);
        window.recordActiveWorldFrame("minecraft:overworld", 16.0D, 160.0D, 0.0D, 1, 0);
        window.recordActiveWorldFrame("minecraft:overworld", 32.0D, 160.0D, 0.0D, 2, 0);

        final TravelContextWindow.TravelContextSummary<String> summary = window.snapshotAndReset();

        assertEquals(TravelContextWindow.TravelContext.STREAMING_TRAVEL, summary.context());
        assertTrue(summary.playerMoving());
        assertTrue(summary.isStreamingTravel());
        assertEquals(4, summary.activeWorldFrames());
        assertEquals(3, summary.movingActiveFrames());
        assertEquals(32.0D, summary.pathDisplacementBlocks(), 0.0001D);
        assertEquals(32.0D, summary.netDisplacementBlocks(), 0.0001D);
        assertEquals(2L, summary.chunkTransitions());
        assertEquals(0, summary.dimensionTransitions());
        assertEquals("minecraft:overworld", summary.startDimension());
        assertEquals("minecraft:overworld", summary.endDimension());
        assertEquals(0, summary.startChunkX());
        assertEquals(2, summary.endChunkX());
    }

    @Test
    void separatesMenuPausedAndMixedWorldFramesFromTravelEvidence() {
        final TravelContextWindow<String> menuWindow = new TravelContextWindow<>(2);
        menuWindow.recordMenuFrame();
        menuWindow.recordMenuFrame();
        assertEquals(TravelContextWindow.TravelContext.MENU, menuWindow.snapshotAndReset().context());

        final TravelContextWindow<String> pausedWindow = new TravelContextWindow<>(2);
        pausedWindow.recordPausedWorldFrame("minecraft:overworld", 0.0D, 160.0D, 0.0D, 0, 0);
        pausedWindow.recordPausedWorldFrame("minecraft:overworld", 0.0D, 160.0D, 0.0D, 0, 0);
        final TravelContextWindow.TravelContextSummary<String> pausedSummary = pausedWindow.snapshotAndReset();
        assertEquals(TravelContextWindow.TravelContext.PAUSED_WORLD, pausedSummary.context());
        assertFalse(pausedSummary.playerMoving());

        final TravelContextWindow<String> mixedWindow = new TravelContextWindow<>(2);
        mixedWindow.recordActiveWorldFrame("minecraft:overworld", 0.0D, 160.0D, 0.0D, 0, 0);
        mixedWindow.recordPausedWorldFrame("minecraft:overworld", 16.0D, 160.0D, 0.0D, 1, 0);
        assertEquals(TravelContextWindow.TravelContext.MIXED_CONTEXT, mixedWindow.snapshotAndReset().context());
    }

    @Test
    void preventsFalseTravelClassificationAcrossDimensions() {
        final TravelContextWindow<String> window = new TravelContextWindow<>(2);
        window.recordActiveWorldFrame("minecraft:overworld", 0.0D, 160.0D, 0.0D, 0, 0);
        window.recordActiveWorldFrame("minecraft:the_nether", 16.0D, 160.0D, 0.0D, 1, 0);

        final TravelContextWindow.TravelContextSummary<String> summary = window.snapshotAndReset();

        assertEquals(TravelContextWindow.TravelContext.DIMENSION_TRANSITION, summary.context());
        assertFalse(summary.isStreamingTravel());
        assertEquals(1, summary.dimensionTransitions());
        assertEquals(0.0D, summary.netDisplacementBlocks(), 0.0001D);
        assertEquals(0L, summary.chunkTransitions());
    }

    @Test
    void derivesMinecraftChunkCoordinatesAcrossTheNegativeOrigin() {
        assertEquals(0, ChunkRenderProfiler.toChunkCoordinate(0.0D));
        assertEquals(0, ChunkRenderProfiler.toChunkCoordinate(15.999D));
        assertEquals(1, ChunkRenderProfiler.toChunkCoordinate(16.0D));
        assertEquals(-1, ChunkRenderProfiler.toChunkCoordinate(-0.001D));
        assertEquals(-1, ChunkRenderProfiler.toChunkCoordinate(-16.0D));
        assertEquals(-2, ChunkRenderProfiler.toChunkCoordinate(-16.001D));
    }

    @Test
    void rejectsIncompleteFullAndInvalidSamples() {
        assertThrows(IllegalArgumentException.class, () -> new TravelContextWindow<String>(0));

        final TravelContextWindow<String> window = new TravelContextWindow<>(1);
        assertThrows(IllegalStateException.class, window::snapshotAndReset);
        assertThrows(
                NullPointerException.class,
                () -> window.recordActiveWorldFrame(null, 0.0D, 160.0D, 0.0D, 0, 0)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> window.recordActiveWorldFrame("minecraft:overworld", Double.NaN, 160.0D, 0.0D, 0, 0)
        );

        window.recordMenuFrame();
        assertThrows(IllegalStateException.class, window::recordMenuFrame);
    }
}
