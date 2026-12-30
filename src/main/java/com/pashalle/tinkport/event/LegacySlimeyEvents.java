package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPortModifiers;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.server.level.ServerLevel;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** Handles Slimey procs after a confirmed kill, rather than before damage is applied. */
public final class LegacySlimeyEvents {
    @SubscribeEvent
    public void onLivingDeath(LivingDeathEvent event) {
        if (!(event.getEntity().level() instanceof ServerLevel level)) {
            return;
        }
        if (!(event.getSource().getEntity() instanceof LivingEntity attacker)) {
            return;
        }

        ItemStack weapon = attacker.getMainHandItem();
        ToolStack tool = ToolStack.from(weapon);
        int green = tool.getModifiers().getLevel(TinkPortModifiers.LEGACY_SLIMEY_GREEN.get().getId());
        int blue = tool.getModifiers().getLevel(TinkPortModifiers.LEGACY_SLIMEY_BLUE.get().getId());

        if (green == 0 && blue == 0) {
            tool = ToolStack.from(attacker.getOffhandItem());
            green = tool.getModifiers().getLevel(TinkPortModifiers.LEGACY_SLIMEY_GREEN.get().getId());
            blue = tool.getModifiers().getLevel(TinkPortModifiers.LEGACY_SLIMEY_BLUE.get().getId());
        }

        if (green > 0) {
            TinkPortModifiers.LEGACY_SLIMEY_GREEN.get().trySpawnAfterKill(
                    level, attacker, event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ());
        }
        if (blue > 0) {
            TinkPortModifiers.LEGACY_SLIMEY_BLUE.get().trySpawnAfterKill(
                    level, attacker, event.getEntity().getX(), event.getEntity().getY(), event.getEntity().getZ());
        }
    }
}
