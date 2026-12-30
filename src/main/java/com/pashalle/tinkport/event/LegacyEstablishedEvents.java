package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPortModifiers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingExperienceDropEvent;
import net.minecraftforge.event.level.BlockEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** Restores Established's bonus block XP and increased mob XP drops. */
public final class LegacyEstablishedEvents {
    private boolean hasTrait(Player player) {
        ItemStack stack = player.getMainHandItem();
        return !stack.isEmpty() &&
                ToolStack.from(stack).getModifierLevel(TinkPortModifiers.LEGACY_ESTABLISHED.get()) > 0;
    }

    @SubscribeEvent
    public void onExperienceDrop(LivingExperienceDropEvent event) {
        Player player = event.getAttackingPlayer();
        if (player == null || !hasTrait(player)) {
            return;
        }
        int experience = event.getDroppedExperience();
        if (experience == 0) {
            if (Math.random() < 0.03) {
                event.setDroppedExperience(1);
            }
            return;
        }
        float updated = experience * 1.25f + (float)Math.random() * 0.25f;
        event.setDroppedExperience(1 + Math.round(updated));
    }

    @SubscribeEvent
    public void onBlockBreak(BlockEvent.BreakEvent event) {
        Player player = event.getPlayer();
        if (hasTrait(player) && Math.random() < 0.33f) {
            event.setExpToDrop(event.getExpToDrop() + 1);
        }
    }
}
