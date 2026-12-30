package com.pashalle.tinkport.modifier;

import net.minecraft.world.item.Tiers;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/**
 * Restores the 1.12 Emerald modifier's durability and harvest-tier changes.
 * The durability bonus is based on original material durability, not the
 * current value after other modifiers.
 */
public final class LegacyEmeraldModifier extends Modifier implements ToolStatsModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        int originalDurability = LegacyModifierStats.getOriginalDurability(context);
        ToolStats.DURABILITY.add(builder, originalDurability / 2);
        builder.updateStat(ToolStats.HARVEST_TIER, tier -> tier.value =
                LegacyModifierStats.advanceTier(builder.getStat(ToolStats.HARVEST_TIER), Tiers.DIAMOND));
    }
}
