package com.pashalle.tinkport.event;

import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.EntityTeleportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.shared.TinkerEffects;

/** Cancels random Enderman teleportation while the native TCon Enderference effect is active. */
public final class LegacyEnderferenceEvents {
    @SubscribeEvent
    public void onEnderTeleport(EntityTeleportEvent.EnderEntity event) {
        if (event.getEntityLiving().getType() == EntityType.ENDERMAN
                && event.getEntityLiving().hasEffect(TinkerEffects.enderference.get())) {
            event.setCanceled(true);
        }
    }
}
