package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPort;
import com.pashalle.tinkport.TinkPortBlocks;
import com.pashalle.tinkport.TinkPortItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterColorHandlersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.world.block.FoliageType;

/** Applies the native TCon slime-foliage tint to restored legacy leaf blocks and items. */
@Mod.EventBusSubscriber(modid = TinkPort.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LegacySlimeColorEvents {
    private LegacySlimeColorEvents() {}

    @SubscribeEvent
    public static void registerBlockColors(RegisterColorHandlersEvent.Block event) {
        event.register((state, world, pos, tintIndex) -> FoliageType.SKY.getColor(),
                TinkPortBlocks.BLUE_SLIME_LEAVES.get());
        event.register((state, world, pos, tintIndex) -> FoliageType.ICHOR.getColor(),
                TinkPortBlocks.ORANGE_SLIME_LEAVES.get());
        event.register((state, world, pos, tintIndex) -> FoliageType.ENDER.getColor(),
                TinkPortBlocks.PURPLE_SLIME_LEAVES.get());
    }

    @SubscribeEvent
    public static void registerItemColors(RegisterColorHandlersEvent.Item event) {
        event.register((stack, tintIndex) -> FoliageType.SKY.getColor(),
                TinkPortItems.BLUE_SLIME_LEAVES.get());
        event.register((stack, tintIndex) -> FoliageType.ICHOR.getColor(),
                TinkPortItems.ORANGE_SLIME_LEAVES.get());
        event.register((stack, tintIndex) -> FoliageType.ENDER.getColor(),
                TinkPortItems.PURPLE_SLIME_LEAVES.get());
    }
}
