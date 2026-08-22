package com.wpai.omnifix.client;

import java.util.Objects;

/**
 * Applies OmniFix's conservative automatic-prefetch safety boundary to completed evidence.
 *
 * <p>NeoForge 21.1.248 exposes no client-safe API that can request integrated-server chunks ahead of
 * player movement. Every result therefore keeps automatic prefetch disabled while identifying whether a
 * completed window is useful travel evidence for a later, separately approved server-side investigation.</p>
 */
final class TravelEvidenceDecision {
    private TravelEvidenceDecision() {
    }

    static Decision evaluate(
            final RenderMetricWindow.RenderMetricSummary renderSummary,
            final TravelContextWindow.TravelContextSummary<?> travelSummary
    ) {
        Objects.requireNonNull(renderSummary, "renderSummary cannot be null");
        Objects.requireNonNull(travelSummary, "travelSummary cannot be null");

        if (travelSummary.context() == TravelContextWindow.TravelContext.MENU) {
            return Decision.DISABLED_NOT_IN_WORLD;
        }
        if (travelSummary.context() == TravelContextWindow.TravelContext.PAUSED_WORLD
                || travelSummary.context() == TravelContextWindow.TravelContext.MIXED_CONTEXT) {
            return Decision.DISABLED_PAUSED_OR_MIXED_CONTEXT;
        }
        if (!travelSummary.isStreamingTravel()) {
            return Decision.DISABLED_NOT_STREAMING_TRAVEL;
        }
        if (renderSummary.terrainPassSamples() == 0) {
            return Decision.DISABLED_NO_TERRAIN_EVIDENCE;
        }
        return Decision.DISABLED_NO_SUPPORTED_SERVER_API;
    }

    /** Explicit automatic-prefetch outcomes; none requests or loads a chunk. */
    enum Decision {
        DISABLED_NOT_IN_WORLD,
        DISABLED_PAUSED_OR_MIXED_CONTEXT,
        DISABLED_NOT_STREAMING_TRAVEL,
        DISABLED_NO_TERRAIN_EVIDENCE,
        DISABLED_NO_SUPPORTED_SERVER_API
    }
}
