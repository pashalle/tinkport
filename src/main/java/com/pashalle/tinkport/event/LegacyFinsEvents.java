package com.pashalle.tinkport.event;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import com.pashalle.tinkport.modifier.LegacyFinsModifier;

/**
 * Applies the legacy Fins water-drag correction after each server-side
 * projectile tick. Only arrows carrying the modifier are examined.
 */
public final class LegacyFinsEvents {
    private static final ModifierId LEGACY_FINS = new ModifierId("tinkport", "legacy_fins");
    private static final double LEGACY_WATER_DRAG = 0.992d;

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent.Post event) {
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }

        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof AbstractArrow arrow) || !arrow.isInWater()) {
                continue;
            }

            if (EntityModifierCapability.getOrEmpty(arrow).getLevel(LEGACY_FINS) <= 0) {
                continue;
            }

            ModDataNBT data = PersistentDataCapability.getOrWarn(arrow);
            float waterInertia = data.getFloat(LegacyFinsModifier.WATER_INERTIA);
            if (waterInertia <= 0.0f || !Float.isFinite(waterInertia)) {
                waterInertia = 0.6f;
            }

            // Vanilla/TCon water drag has already been applied this tick.
            // Convert that result to the legacy Fins drag of 0.992.
            double correction = LEGACY_WATER_DRAG / waterInertia;
            if (Double.isFinite(correction) && correction > 0.0d) {
                arrow.setDeltaMovement(arrow.getDeltaMovement().scale(correction));
            }
        }
    }
}
