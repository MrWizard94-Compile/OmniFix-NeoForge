package com.wpai.omnifix.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class RenderMetricWindowTest {
    private static final long NANOSECONDS_PER_MILLISECOND = 1_000_000L;
    private static final long FRAME_BUDGET_NANOS = 16_666_667L;

    @Test
    void summarizesCompletedWindowWithTerrainSamples() {
        final RenderMetricWindow window = new RenderMetricWindow(4, FRAME_BUDGET_NANOS);
        window.recordFrame(10L * NANOSECONDS_PER_MILLISECOND);
        window.recordTerrainPass(NANOSECONDS_PER_MILLISECOND);
        window.recordFrame(20L * NANOSECONDS_PER_MILLISECOND);
        window.recordFrame(30L * NANOSECONDS_PER_MILLISECOND);
        window.recordTerrainPass(2L * NANOSECONDS_PER_MILLISECOND);
        window.recordFrame(40L * NANOSECONDS_PER_MILLISECOND);

        assertTrue(window.isFull());
        final RenderMetricWindow.RenderMetricSummary summary = window.snapshotAndReset();

        assertEquals(4, summary.frameCount());
        assertEquals(25.0D, summary.averageFrameMs(), 0.0001D);
        assertEquals(40.0D, summary.p95FrameMs(), 0.0001D);
        assertEquals(3, summary.framesOverBudget());
        assertEquals(2, summary.terrainPassSamples());
        assertEquals(1.5D, summary.averageTerrainPassMs(), 0.0001D);
        assertFalse(window.isFull());

        window.recordFrame(NANOSECONDS_PER_MILLISECOND);
        window.recordFrame(NANOSECONDS_PER_MILLISECOND);
        window.recordFrame(NANOSECONDS_PER_MILLISECOND);
        window.recordFrame(NANOSECONDS_PER_MILLISECOND);
        assertTrue(window.isFull());
    }

    @Test
    void rejectsInvalidAndOutOfOrderSamples() {
        assertThrows(
                IllegalArgumentException.class,
                () -> new RenderMetricWindow(0, FRAME_BUDGET_NANOS)
        );
        assertThrows(
                IllegalArgumentException.class,
                () -> new RenderMetricWindow(1, 0L)
        );

        final RenderMetricWindow window = new RenderMetricWindow(1, FRAME_BUDGET_NANOS);
        assertThrows(IllegalArgumentException.class, () -> window.recordFrame(0L));
        assertThrows(IllegalArgumentException.class, () -> window.recordTerrainPass(-1L));
        assertThrows(IllegalStateException.class, window::snapshotAndReset);

        window.recordFrame(NANOSECONDS_PER_MILLISECOND);
        assertThrows(
                IllegalStateException.class,
                () -> window.recordFrame(NANOSECONDS_PER_MILLISECOND)
        );
    }
}
