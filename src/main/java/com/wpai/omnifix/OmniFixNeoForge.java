package com.wpai.omnifix;

import com.mojang.logging.LogUtils;
import com.wpai.omnifix.client.ChunkRenderProfiler;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Entry point for client-side, evidence-led performance work on NeoForge 1.21.1.
 *
 * <p>The initial release deliberately contains no renderer mixins. Sodium owns the chunk
 * meshing pipeline, so optimization must be preceded by a compatible, measured diagnosis.</p>
 */
@Mod(OmniFixNeoForge.MOD_ID)
public final class OmniFixNeoForge {
    public static final String MOD_ID = "omnifix";
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Registers bounded client render instrumentation. */
    public OmniFixNeoForge() {
        NeoForge.EVENT_BUS.addListener(ChunkRenderProfiler::onFrameStart);
        NeoForge.EVENT_BUS.addListener(ChunkRenderProfiler::onRenderStage);
        NeoForge.EVENT_BUS.addListener(ChunkRenderProfiler::onFrameEnd);
        LOGGER.info("OmniFix NeoForge initialized; bounded chunk-render telemetry is active.");
    }
}
