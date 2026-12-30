package com.pashalle.tinkport.modifier;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores Pig Iron's automatic, chance-based tool nibbling. */
public final class LegacyTastyModifier extends Modifier implements InventoryTickModifierHook {
    private static final int DURABILITY_COST = 5;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.INVENTORY_TICK);
    }

    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level world,
                                LivingEntity holder, int itemSlot, boolean isSelected,
                                boolean isCorrectSlot, ItemStack stack) {
        if (world.isClientSide || !isSelected || !(holder instanceof Player player)
                || tool.isBroken() || tool.getCurrentDurability() < DURABILITY_COST) {
            return;
        }

        FoodData food = player.getFoodData();
        if (!food.needsFood()) {
            return;
        }

        float chance = 0.01f;
        if (player.getHealth() < player.getMaxHealth()) {
            chance += 0.02f;
        }
        if (food.getFoodLevel() <= 10) {
            chance += (10 - food.getFoodLevel()) * 0.0025f;
            chance -= food.getSaturationLevel() * 0.005f;
        }

        if (world.getRandom().nextFloat() < chance) {
            ToolDamageUtil.damage(tool, DURABILITY_COST, player, stack);
            food.eat(1, 0.0f);
            player.playSound(SoundEvents.GENERIC_EAT, 0.8f, 1.0f);
        }
    }
}
