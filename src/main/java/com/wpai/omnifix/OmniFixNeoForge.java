package com.wpai.omnifix;

import com.mojang.logging.LogUtils;
import com.wpai.omnifix.client.ChunkRenderProfiler;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Entry point for client-side, evidence-led performance work on NeoForge 1.21.1.
 *
 * <p>The mod deliberately contains no renderer mixins, server chunk requests, or scheduler
 * changes. Sodium owns the chunk meshing pipeline, while the observed T10 stalls occur on the
 * integrated-server movement path; both require compatible, measured diagnosis before changes.</p>
 */
@Mod(OmniFixNeoForge.MOD_ID)
public final class OmniFixNeoForge {
    public static final String MOD_ID = "omnifix";
    private static final Logger LOGGER = LogUtils.getLogger();

    /** Registers bounded client render and frame-aligned travel instrumentation. */
    public OmniFixNeoForge() {
        NeoForge.EVENT_BUS.addListener(ChunkRenderProfiler::onFrameStart);
        NeoForge.EVENT_BUS.addListener(ChunkRenderProfiler::onRenderStage);
        NeoForge.EVENT_BUS.addListener(ChunkRenderProfiler::onFrameEnd);
        LOGGER.info("OmniFix NeoForge initialized; bounded render and travel telemetry is active.");
    }
}
