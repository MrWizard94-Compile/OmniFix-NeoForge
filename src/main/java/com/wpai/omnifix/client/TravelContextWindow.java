package com.wpai.omnifix.client;

import java.util.Objects;

/**
 * Bounded frame-aligned player-travel evidence for one render-metric window.
 *
 * <p>This accumulator records only scalar state. It never requests, loads, or retains chunks; a completed
 * summary can therefore distinguish title/menu, paused, stationary, and active cross-chunk observations
 * without creating a server-side chunk-loading surface.</p>
 *
 * @param <T> stable dimension identifier supplied by the caller
 */
final class TravelContextWindow<T> {
    private static final double MOVEMENT_EPSILON_SQUARED = 0.000001D;

    private final int capacity;

    private int sampleCount;
    private int menuFrames;
    private int pausedWorldFrames;
    private int activeWorldFrames;
    private int movingActiveFrames;
    private long chunkTransitions;
    private int dimensionTransitions;
    private double pathDisplacementBlocks;

    private boolean hasWorldSample;
    private T startDimension;
    private T endDimension;
    private int startChunkX;
    private int startChunkZ;
    private int endChunkX;
    private int endChunkZ;
    private double startX;
    private double startY;
    private double startZ;
    private double endX;
    private double endY;
    private double endZ;

    private boolean hasPreviousWorldDimension;
    private T previousWorldDimension;
    private boolean hasPreviousActiveSample;
    private T previousActiveDimension;
    private int previousActiveChunkX;
    private int previousActiveChunkZ;
    private double previousActiveX;
    private double previousActiveY;
    private double previousActiveZ;

    TravelContextWindow(final int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
    }

    /** Records a rendered frame where no client player/world context is available. */
    void recordMenuFrame() {
        ensureSpace();
        sampleCount++;
        menuFrames++;
        hasPreviousWorldDimension = false;
        hasPreviousActiveSample = false;
    }

    /** Records a rendered frame in a paused local world without treating it as movement evidence. */
    void recordPausedWorldFrame(
            final T dimension,
            final double x,
            final double y,
            final double z,
            final int chunkX,
            final int chunkZ
    ) {
        recordWorldFrame(dimension, x, y, z, chunkX, chunkZ, false);
    }

    /** Records a rendered frame in an active local world. */
    void recordActiveWorldFrame(
            final T dimension,
            final double x,
            final double y,
            final double z,
            final int chunkX,
            final int chunkZ
    ) {
        recordWorldFrame(dimension, x, y, z, chunkX, chunkZ, true);
    }

    boolean isFull() {
        return sampleCount == capacity;
    }

    TravelContextSummary<T> snapshotAndReset() {
        if (!isFull()) {
            throw new IllegalStateException("only a complete travel window can be summarized");
        }

        final TravelContext context = classifyContext();
        final double netDisplacementBlocks = calculateNetDisplacementBlocks();
        final TravelContextSummary<T> summary = new TravelContextSummary<>(
                sampleCount,
                menuFrames,
                pausedWorldFrames,
                activeWorldFrames,
                movingActiveFrames,
                pathDisplacementBlocks,
                netDisplacementBlocks,
                chunkTransitions,
                dimensionTransitions,
                context,
                startDimension,
                endDimension,
                startChunkX,
                startChunkZ,
                endChunkX,
                endChunkZ
        );
        reset();
        return summary;
    }

    private void recordWorldFrame(
            final T dimension,
            final double x,
            final double y,
            final double z,
            final int chunkX,
            final int chunkZ,
            final boolean active
    ) {
        ensureSpace();
        validateWorldSample(dimension, x, y, z);
        sampleCount++;

        if (!hasWorldSample) {
            initializeWorldContext(dimension, x, y, z, chunkX, chunkZ);
        } else {
            endDimension = dimension;
            endChunkX = chunkX;
            endChunkZ = chunkZ;
            endX = x;
            endY = y;
            endZ = z;
        }

        if (hasPreviousWorldDimension && !previousWorldDimension.equals(dimension)) {
            dimensionTransitions++;
        }
        previousWorldDimension = dimension;
        hasPreviousWorldDimension = true;

        if (active) {
            activeWorldFrames++;
            recordActiveTravel(dimension, x, y, z, chunkX, chunkZ);
        } else {
            pausedWorldFrames++;
            hasPreviousActiveSample = false;
        }
    }

    private void initializeWorldContext(
            final T dimension,
            final double x,
            final double y,
            final double z,
            final int chunkX,
            final int chunkZ
    ) {
        hasWorldSample = true;
        startDimension = dimension;
        endDimension = dimension;
        startChunkX = chunkX;
        startChunkZ = chunkZ;
        endChunkX = chunkX;
        endChunkZ = chunkZ;
        startX = x;
        startY = y;
        startZ = z;
        endX = x;
        endY = y;
        endZ = z;
    }

    private void recordActiveTravel(
            final T dimension,
            final double x,
            final double y,
            final double z,
            final int chunkX,
            final int chunkZ
    ) {
        if (hasPreviousActiveSample && previousActiveDimension.equals(dimension)) {
            final double deltaX = x - previousActiveX;
            final double deltaY = y - previousActiveY;
            final double deltaZ = z - previousActiveZ;
            final double displacementSquared = deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ;
            if (displacementSquared > MOVEMENT_EPSILON_SQUARED) {
                movingActiveFrames++;
                pathDisplacementBlocks += Math.sqrt(displacementSquared);
            }
            chunkTransitions += Math.abs((long) chunkX - previousActiveChunkX)
                    + Math.abs((long) chunkZ - previousActiveChunkZ);
        }

        previousActiveDimension = dimension;
        previousActiveChunkX = chunkX;
        previousActiveChunkZ = chunkZ;
        previousActiveX = x;
        previousActiveY = y;
        previousActiveZ = z;
        hasPreviousActiveSample = true;
    }

    private void validateWorldSample(final T dimension, final double x, final double y, final double z) {
        Objects.requireNonNull(dimension, "dimension cannot be null");
        if (!Double.isFinite(x) || !Double.isFinite(y) || !Double.isFinite(z)) {
            throw new IllegalArgumentException("world coordinates must be finite");
        }
    }

    private void ensureSpace() {
        if (isFull()) {
            throw new IllegalStateException("a full travel window must be summarized before reuse");
        }
    }

    private TravelContext classifyContext() {
        if (menuFrames == sampleCount) {
            return TravelContext.MENU;
        }
        if (activeWorldFrames == 0 && pausedWorldFrames > 0 && menuFrames == 0) {
            return TravelContext.PAUSED_WORLD;
        }
        if (menuFrames > 0 || pausedWorldFrames > 0) {
            return TravelContext.MIXED_CONTEXT;
        }
        if (dimensionTransitions > 0) {
            return TravelContext.DIMENSION_TRANSITION;
        }
        if (movingActiveFrames == 0) {
            return TravelContext.STATIONARY_WORLD;
        }
        if (chunkTransitions > 0L) {
            return TravelContext.STREAMING_TRAVEL;
        }
        return TravelContext.MOVING_WITHIN_CHUNK;
    }

    private double calculateNetDisplacementBlocks() {
        if (!hasWorldSample || dimensionTransitions > 0 || !startDimension.equals(endDimension)) {
            return 0.0D;
        }

        final double deltaX = endX - startX;
        final double deltaY = endY - startY;
        final double deltaZ = endZ - startZ;
        return Math.sqrt(deltaX * deltaX + deltaY * deltaY + deltaZ * deltaZ);
    }

    private void reset() {
        sampleCount = 0;
        menuFrames = 0;
        pausedWorldFrames = 0;
        activeWorldFrames = 0;
        movingActiveFrames = 0;
        chunkTransitions = 0L;
        dimensionTransitions = 0;
        pathDisplacementBlocks = 0.0D;
        hasWorldSample = false;
        startDimension = null;
        endDimension = null;
        startChunkX = 0;
        startChunkZ = 0;
        endChunkX = 0;
        endChunkZ = 0;
        startX = 0.0D;
        startY = 0.0D;
        startZ = 0.0D;
        endX = 0.0D;
        endY = 0.0D;
        endZ = 0.0D;
        hasPreviousWorldDimension = false;
        previousWorldDimension = null;
        hasPreviousActiveSample = false;
        previousActiveDimension = null;
        previousActiveChunkX = 0;
        previousActiveChunkZ = 0;
        previousActiveX = 0.0D;
        previousActiveY = 0.0D;
        previousActiveZ = 0.0D;
    }

    /** Describes whether a completed frame window is valid travel evidence. */
    enum TravelContext {
        MENU,
        PAUSED_WORLD,
        MIXED_CONTEXT,
        STATIONARY_WORLD,
        MOVING_WITHIN_CHUNK,
        STREAMING_TRAVEL,
        DIMENSION_TRANSITION
    }

    /** Immutable travel and world-context evidence aligned to one completed render window. */
    record TravelContextSummary<T>(
            int frameCount,
            int menuFrames,
            int pausedWorldFrames,
            int activeWorldFrames,
            int movingActiveFrames,
            double pathDisplacementBlocks,
            double netDisplacementBlocks,
            long chunkTransitions,
            int dimensionTransitions,
            TravelContext context,
            T startDimension,
            T endDimension,
            int startChunkX,
            int startChunkZ,
            int endChunkX,
            int endChunkZ
    ) {
        boolean playerMoving() {
            return movingActiveFrames > 0;
        }

        boolean isStreamingTravel() {
            return context == TravelContext.STREAMING_TRAVEL;
        }
    }
}
