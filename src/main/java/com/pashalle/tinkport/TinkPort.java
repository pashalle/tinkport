package com.pashalle.tinkport;

import com.pashalle.tinkport.event.BeheadingCompatibilityEvents;
import com.pashalle.tinkport.event.LegacyEstablishedEvents;
import com.pashalle.tinkport.event.LegacyAlienEvents;
import com.pashalle.tinkport.event.LegacyFinsEvents;
import com.pashalle.tinkport.event.LegacyFlammableEvents;
import com.pashalle.tinkport.event.LegacyGlowingEvents;
import com.pashalle.tinkport.event.LegacyProjectileMovementEvents;
import com.pashalle.tinkport.event.LegacySpikyEvents;
import com.pashalle.tinkport.event.LegacySlimeyEvents;
import com.pashalle.tinkport.event.LegacyEnderferenceEvents;
import com.pashalle.tinkport.event.LegacyShockingEvents;
import com.pashalle.tinkport.event.LegacyTastyEvents;
import com.pashalle.tinkport.event.LegacyTimedEffectsEvents;
import com.pashalle.tinkport.event.MendingMossEvents;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Standalone legacy-feature addon for Tinkers' Construct 3. */
@Mod(TinkPort.MOD_ID)
public final class TinkPort {
    public static final String MOD_ID = "tinkport";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public TinkPort() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        TinkPortModifiers.register(modEventBus);
        TinkPortBlocks.register(modEventBus);
        TinkPortItems.register(modEventBus);
        TinkPortEntities.register(modEventBus);
        TinkPortRecipes.register(modEventBus);

        MinecraftForge.EVENT_BUS.register(new MendingMossEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyGlowingEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyFinsEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyProjectileMovementEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyAlienEvents());
        MinecraftForge.EVENT_BUS.register(new LegacySpikyEvents());
        MinecraftForge.EVENT_BUS.register(new LegacySlimeyEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyEnderferenceEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyShockingEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyTimedEffectsEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyTastyEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyEstablishedEvents());
        MinecraftForge.EVENT_BUS.register(new LegacyFlammableEvents());
        MinecraftForge.EVENT_BUS.register(new BeheadingCompatibilityEvents());
        LOGGER.info("TinkPort initialized");
    }
}
