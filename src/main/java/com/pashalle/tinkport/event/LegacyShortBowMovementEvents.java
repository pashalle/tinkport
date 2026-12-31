package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPort;
import com.pashalle.tinkport.TinkPortItems;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.MovementInputUpdateEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Restores TCon 2 Shortbow's half-speed movement while drawing. */
@Mod.EventBusSubscriber(modid = TinkPort.MOD_ID, value = Dist.CLIENT)
public final class LegacyShortBowMovementEvents {
    private LegacyShortBowMovementEvents() {}

    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        if (event.getEntity().getUseItem().getItem() == TinkPortItems.SHORTBOW.get()) {
            event.getInput().forwardImpulse *= 2.5f;
            event.getInput().leftImpulse *= 2.5f;
        }
    }
}
