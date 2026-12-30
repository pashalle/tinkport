package com.pashalle.tinkport.event;

import com.pashalle.tinkport.TinkPortModifiers;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** Restores the old Flammable retaliation and blocking behavior. */
public final class LegacyFlammableEvents {
    private static ItemStack getFlammableTool(Player player) {
        ItemStack main = player.getMainHandItem();
        if (!main.isEmpty() && ToolStack.from(main).getModifierLevel(TinkPortModifiers.LEGACY_FLAMMABLE.get()) > 0) {
            return main;
        }
        ItemStack off = player.getOffhandItem();
        if (!off.isEmpty() && ToolStack.from(off).getModifierLevel(TinkPortModifiers.LEGACY_FLAMMABLE.get()) > 0) {
            return off;
        }
        return ItemStack.EMPTY;
    }

    @SubscribeEvent
    public void onPlayerHurt(LivingHurtEvent event) {
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        ItemStack stack = getFlammableTool(player);
        if (stack.isEmpty()) {
            return;
        }
        Entity attacker = event.getSource().getEntity();
        if (attacker instanceof LivingEntity livingAttacker) {
            livingAttacker.setSecondsOnFire(3);
        }
        if (player.isBlocking()) {
            if (event.getSource().is(DamageTypeTags.IS_FIRE)) {
                event.setCanceled(true);
                ToolDamageUtil.damage(ToolStack.from(stack), 3, player, stack);
            }
        }
    }
}
