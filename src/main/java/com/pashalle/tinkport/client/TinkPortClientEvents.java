package com.pashalle.tinkport.client;

import com.pashalle.tinkport.TinkPort;
import com.pashalle.tinkport.TinkPortEntities;
import net.minecraft.client.renderer.entity.SlimeRenderer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Client-only rendering registration for legacy entities. */
@Mod.EventBusSubscriber(modid = TinkPort.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class TinkPortClientEvents {
    private TinkPortClientEvents() {}

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(TinkPortEntities.LEGACY_BLUE_SLIME.get(), SlimeRenderer::new);
    }
}
