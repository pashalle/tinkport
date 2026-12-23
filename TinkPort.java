package com.pashalle.tinkport;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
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
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        TinkPortModifiers.register(modEventBus);
        TinkPortRecipes.register(modEventBus);
        LOGGER.info("TinkPort initialized");
    }
}
