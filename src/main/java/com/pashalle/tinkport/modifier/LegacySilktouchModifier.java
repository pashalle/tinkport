package com.pashalle.tinkport.modifier;

import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.Enchantments;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.behavior.EnchantmentModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/**
 * Restores the 1.12 Silk Touch modifier's enchantment and stat penalties.
 * This is distinct from TCon 3's modern silky ability modifier.
 */
public final class LegacySilktouchModifier extends Modifier
        implements EnchantmentModifierHook.SingleEnchantment, ToolStatsModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.ENCHANTMENTS, ModifierHooks.TOOL_STATS);
    }

    @Override
    public Enchantment getEnchantment(IToolStackView tool, ModifierEntry modifier) {
        return Enchantments.SILK_TOUCH;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        float miningSpeed = builder.getStat(ToolStats.MINING_SPEED);
        ToolStats.MINING_SPEED.add(builder, Math.max(1.0f, miningSpeed - 3.0f) - miningSpeed);

        float attackDamage = builder.getStat(ToolStats.ATTACK_DAMAGE);
        ToolStats.ATTACK_DAMAGE.add(builder, Math.max(1.0f, attackDamage - 3.0f) - attackDamage);
    }
}
