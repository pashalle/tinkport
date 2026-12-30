package com.pashalle.tinkport.event;

import com.pashalle.tinkport.modifier.LegacyEndspeedModifier;
import com.pashalle.tinkport.modifier.LegacyHoveringModifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

/**
 * Applies the old projectile movement callbacks after vanilla/TCon movement.
 * TCon 3 does not expose the legacy per-projectile movement callback.
 */
public final class LegacyProjectileMovementEvents {
    private static final double AIR_SLOWDOWN = 0.99d;
    private static final double LEGACY_GRAVITY = 0.05d;

    @SubscribeEvent
    public void onLevelTick(TickEvent.LevelTickEvent.Post event) {
        if (!(event.level instanceof ServerLevel level)) {
            return;
        }
        for (Entity entity : level.getAllEntities()) {
            if (!(entity instanceof AbstractArrow arrow)) {
                continue;
            }
            ModDataNBT data = PersistentDataCapability.getOrWarn(arrow);
            boolean hovering = data.getBoolean(LegacyHoveringModifier.FLAG);
            boolean endspeed = data.getBoolean(LegacyEndspeedModifier.FLAG);
            if (!hovering && !endspeed) {
                continue;
            }

            double slowdown = arrow.isInWater()
                    ? data.getFloat(LegacyHoveringModifier.WATER_INERTIA)
                    : AIR_SLOWDOWN;
            if (!Double.isFinite(slowdown) || slowdown <= 0.0d) {
                slowdown = arrow.isInWater() ? 0.6d : AIR_SLOWDOWN;
            }

            Vec3 velocity = arrow.getDeltaMovement();
            if (hovering) {
                // Undo the ordinary drag, then leave only 5% of normal gravity.
                velocity = velocity.scale(AIR_SLOWDOWN / slowdown)
                        .add(0.0d, LEGACY_GRAVITY * 0.95d, 0.0d);
            }
            if (endspeed) {
                // Endspeed cancels all ordinary drag and applies only a minute
                // downward acceleration, while the projectile itself has no gravity.
                velocity = velocity.scale(1.0d / slowdown)
                        .add(0.0d, -LEGACY_GRAVITY / 250.0d, 0.0d);
            }
            arrow.setDeltaMovement(velocity);
        }
    }
}
