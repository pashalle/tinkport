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
 * Restores the 1.12 Diamond modifier's direct stat additions.
 * TCon 3's native Diamond has different stat values and tier behavior.
 */
public final class LegacyDiamondModifier extends Modifier implements ToolStatsModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        ToolStats.DURABILITY.add(builder, 500);
        ToolStats.ATTACK_DAMAGE.add(builder, 1.0);
        ToolStats.MINING_SPEED.add(builder, 0.5);
        builder.updateStat(ToolStats.HARVEST_TIER, tier -> tier.value =
                LegacyModifierStats.advanceTier(builder.getStat(ToolStats.HARVEST_TIER), Tiers.NETHERITE));
    }
}
