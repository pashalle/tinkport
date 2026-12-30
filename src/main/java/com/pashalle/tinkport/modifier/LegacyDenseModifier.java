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
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;

/** Restores TCon 2 Dense's cubic chance to reduce damage as a tool wears down. */
public final class LegacyDenseModifier extends Modifier implements ToolDamageModifierHook {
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
        float maxDurability = tool.getStats().get(ToolStats.DURABILITY);
        if (maxDurability <= 0) {
            return amount;
        }
        float wear = Math.max(0, Math.min(1, tool.getDamage() / maxDurability));
        float chance = 0.75f * wear * wear * wear;
        if (Modifier.RANDOM.nextFloat() < chance) {
            return Math.max(0, amount - Math.max(amount / 2, 1));
        }
        return amount;
    }
}
