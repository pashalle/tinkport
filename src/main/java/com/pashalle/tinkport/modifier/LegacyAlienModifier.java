package com.pashalle.tinkport.modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.TConstruct;

/**
 * Restores Alien's slowly distributed, pre-rolled pool of 800 stat increments.
 * The event listener stores only how many increments have been applied; this
 * hook converts those counters into current TCon 3 tool stats on rebuild.
 */
public final class LegacyAlienModifier extends Modifier implements ToolStatsModifierHook {
    public static final net.minecraft.resources.ResourceLocation APPLIED_DURABILITY =
            TConstruct.getResource("legacy_alien_applied_durability");
    public static final net.minecraft.resources.ResourceLocation APPLIED_SPEED =
            TConstruct.getResource("legacy_alien_applied_speed");
    public static final net.minecraft.resources.ResourceLocation APPLIED_ATTACK =
            TConstruct.getResource("legacy_alien_applied_attack");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        var data = context.getPersistentData();
        ToolStats.DURABILITY.add(builder, data.getInt(APPLIED_DURABILITY));
        ToolStats.MINING_SPEED.add(builder, data.getInt(APPLIED_SPEED) * 0.007d);
        ToolStats.ATTACK_DAMAGE.add(builder, data.getInt(APPLIED_ATTACK) * 0.005d);
    }
}
