package com.pashalle.tinkport.event;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.living.EnderTeleportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.shared.TinkerEffects;

/** Cancels Enderman teleportation while the native TCon Enderference effect is active. */
public final class LegacyEnderferenceEvents {
    @SubscribeEvent
    public void onEnderTeleport(EnderTeleportEvent event) {
        if (event.getEntity().getType() == EntityType.ENDERMAN
                && event.getEntity().hasEffect(TinkerEffects.enderference.get())) {
            event.setCanceled(true);
        }
    }
}
