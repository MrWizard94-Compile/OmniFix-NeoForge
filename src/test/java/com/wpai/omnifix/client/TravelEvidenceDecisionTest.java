package com.wpai.omnifix.client;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class TravelEvidenceDecisionTest {
    @Test
    void keepsAutomaticPrefetchDisabledForQualifiedStreamingTravel() {
        final TravelContextWindow<String> travelWindow = new TravelContextWindow<>(2);
        travelWindow.recordActiveWorldFrame("minecraft:overworld", 0.0D, 160.0D, 0.0D, 0, 0);
        travelWindow.recordActiveWorldFrame("minecraft:overworld", 16.0D, 160.0D, 0.0D, 1, 0);

        final TravelEvidenceDecision.Decision decision = TravelEvidenceDecision.evaluate(
                renderSummary(1),
                travelWindow.snapshotAndReset()
        );

        assertEquals(TravelEvidenceDecision.Decision.DISABLED_NO_SUPPORTED_SERVER_API, decision);
    }

    @Test
    void rejectsNonTravelAndTerrainFreeEvidenceBeforeAnyPrefetchDecision() {
        final TravelContextWindow<String> menuWindow = new TravelContextWindow<>(1);
        menuWindow.recordMenuFrame();
        assertEquals(
                TravelEvidenceDecision.Decision.DISABLED_NOT_IN_WORLD,
                TravelEvidenceDecision.evaluate(renderSummary(0), menuWindow.snapshotAndReset())
        );

        final TravelContextWindow<String> travelWindow = new TravelContextWindow<>(2);
        travelWindow.recordActiveWorldFrame("minecraft:overworld", 0.0D, 160.0D, 0.0D, 0, 0);
        travelWindow.recordActiveWorldFrame("minecraft:overworld", 16.0D, 160.0D, 0.0D, 1, 0);
        assertEquals(
                TravelEvidenceDecision.Decision.DISABLED_NO_TERRAIN_EVIDENCE,
                TravelEvidenceDecision.evaluate(renderSummary(0), travelWindow.snapshotAndReset())
        );
    }

    private static RenderMetricWindow.RenderMetricSummary renderSummary(final int terrainSamples) {
        return new RenderMetricWindow.RenderMetricSummary(
                600,
                2.0D,
                3.0D,
                0,
                terrainSamples,
                terrainSamples == 0 ? 0.0D : 1.0D
        );
    }
}
