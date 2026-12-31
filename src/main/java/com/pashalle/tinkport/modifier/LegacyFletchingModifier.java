package com.pashalle.tinkport.modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/**
 * Restores the TCon 2 fletching accuracy and durability multiplier.
 * The legacy arrow has one fletching part, so these values are applied
 * directly to the assembled ammo tool's stats.
 */
public final class LegacyFletchingModifier extends Modifier implements ToolStatsModifierHook {
    private final float legacyAccuracy;
    private final float durabilityMultiplier;

    public LegacyFletchingModifier(float legacyAccuracy, float durabilityMultiplier) {
        this.legacyAccuracy = legacyAccuracy;
        this.durabilityMultiplier = durabilityMultiplier;
    }

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier,
                             ModifierStatsBuilder builder) {
        // TCon 3 defaults ammo accuracy to 0.75; TCon 2 stored the final
        // fletching accuracy directly (1.0 for Feather, 0.5 for Leaves).
        ToolStats.ACCURACY.add(builder,
                legacyAccuracy - ToolStats.ACCURACY.getDefaultValue());
        // Match ProjectileNBT.fletchings(): round(base durability * modifier).
        ToolStats.DURABILITY.multiply(builder, durabilityMultiplier);
    }
}