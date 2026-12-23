package com.pashalle.tinkport;

import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Standalone legacy-feature addon for Tinkers' Construct 3.
 *
 * Keep TCon's own registries and mechanics authoritative; this mod supplies
 * compatibility implementations and restored legacy features.
 */
@Mod(TinkPort.MOD_ID)
public final class TinkPort {
    public static final String MOD_ID = "tinkport";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public TinkPort() {
        LOGGER.info("TinkPort initialized");
    }
}
