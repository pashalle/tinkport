package com.pashalle.tinkport.event;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.List;

/** Ticks legacy Magnetic, Momentum, and Insatiable effects stored on living entities. */
public final class LegacyTimedEffectsEvents {
    @SubscribeEvent
    public void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity living = event.getEntity();
        if (living.level().isClientSide) {
            return;
        }
        if (LegacyTimedEffects.tick(living, "magnetic") && (living.tickCount & 1) == 0) {
            pullItems(living, LegacyTimedEffects.getLevel(living, "magnetic"));
        }
        LegacyTimedEffects.tick(living, "momentum");
        LegacyTimedEffects.tick(living, "insatiable");
        LegacyTimedEffects.tick(living, "splintering");
    }

    private static void pullItems(LivingEntity living, int level) {
        double range = 1.8d + level * 0.3d;
        Vec3 origin = living.position();
        AABB bounds = new AABB(origin.x - range, origin.y - range, origin.z - range,
                origin.x + range, origin.y + range, origin.z + range);
        List<ItemEntity> items = living.level().getEntitiesOfClass(ItemEntity.class, bounds);
        int pulled = 0;
        for (ItemEntity item : items) {
            if (pulled > 200) {
                break;
            }
            if (item.getItem().isEmpty() || item.isRemoved()) {
                continue;
            }
            Vec3 offset = origin.subtract(item.position());
            if (offset.lengthSqr() < 1.0E-8) {
                continue;
            }
            item.setDeltaMovement(item.getDeltaMovement().add(offset.normalize().scale(0.07d)));
            pulled++;
        }
    }
}
