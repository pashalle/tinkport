package com.pashalle.tinkport;

import com.pashalle.tinkport.event.MendingMossEvents;
import com.pashalle.tinkport.event.LegacyGlowingEvents;\nimport com.pashalle.tinkport.event.LegacyFinsEvents;
import com.pashalle.tinkport.event.BeheadingCompatibilityEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Standalone legacy-feature addon for Tinkers' Construct 3.
 *
 * TCon remains the source of truth for tool, material, and modifier internals.
 */
@Mod(TinkPort.MOD_ID)
public final class TinkPort {
    public static final String MOD_ID = "tinkport";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public TinkPort() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        TinkPortModifiers.register(modEventBus);
        TinkPortItems.register(modEventBus);
        TinkPortRecipes.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(new MendingMossEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyGlowingEvents());\n        MinecraftForge.EVENT_BUS.register(new LegacyFinsEvents());
        MinecraftForge.EVENT_BUS.register(new BeheadingCompatibilityEvents());
        LOGGER.info("TinkPort initialized");
    }
}
