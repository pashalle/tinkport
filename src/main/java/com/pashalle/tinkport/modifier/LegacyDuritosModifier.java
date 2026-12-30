package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.hook.behavior.ToolDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;

/**
 * Restores TCon 2 Duritos' deliberately erratic durability behavior:
 * 10% chance to double damage, 40% to cancel damage, 50% unchanged.
 */
public final class LegacyDuritosModifier extends Modifier implements ToolDamageModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_DAMAGE);
    }

    @Override
    public int onDamageTool(IToolStackView tool, ModifierEntry modifier, int amount,
                            @Nullable LivingEntity holder) {
        return amount;
    }

    @Override
    public int beforeDamageTool(IToolStackView tool, ModifierEntry modifier, int amount,
                                @Nullable LivingEntity holder, @Nullable ItemStack stack,
                                ModifierId cause) {
        if (amount <= 0) {
            return amount;
        }
        float roll = Modifier.RANDOM.nextFloat();
        if (roll < 0.1f) {
            return amount + amount;
        }
        if (roll < 0.5f) {
            return 0;
        }
        return amount;
    }
}
