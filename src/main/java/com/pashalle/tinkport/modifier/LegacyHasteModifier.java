package com.pashalle.tinkport.modifier;

import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/**
 * Restores TCon 2 Haste's stat-specific redstone progression.
 *
 * There are 50 progress per level and five levels. Harvest tools use a
 * diminishing-return mining-speed curve, melee weapons gain attack speed,
 * and launchers gain a proportional draw-speed increase.
 */
public final class LegacyHasteModifier extends Modifier implements ToolStatsModifierHook {
    private static final int ITEMS_PER_LEVEL = 50;
    private static final int MAX_LEVEL = 5;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    private static int getTotalProgress(ModifierEntry modifier) {
        if (modifier.getNeeded() > 0) {
            return modifier.intEffectiveLevel() * ITEMS_PER_LEVEL + modifier.getAmount(0);
        }
        return Math.min(modifier.getLevel(), MAX_LEVEL) * ITEMS_PER_LEVEL;
    }

    private static float getMiningSpeed(float speed, int progress) {
        for (int count = progress; count > 0; count--) {
            if (speed <= 15.0f) {
                speed += 0.15f - 0.05f * speed / 15.0f;
            } else if (speed <= 25.0f) {
                speed += 0.1f - 0.05f * (speed - 15.0f) / 10.0f;
            } else {
                speed += 0.05f;
            }
        }
        // Each full level adds a separate +0.5, outside the diminishing curve.
        speed += (progress / ITEMS_PER_LEVEL) * 0.5f;
        return speed;
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        int progress = getTotalProgress(modifier);
        if (progress <= 0) {
            return;
        }

        if (context.hasTag(TinkerTags.Items.HARVEST)) {
            float originalSpeed = builder.getStat(ToolStats.MINING_SPEED);
            ToolStats.MINING_SPEED.add(builder, getMiningSpeed(originalSpeed, progress) - originalSpeed);
        }

        if (context.hasTag(TinkerTags.Items.MELEE_WEAPON)) {
            ToolStats.ATTACK_SPEED.add(builder, 0.2f * progress / ITEMS_PER_LEVEL);
        }

        if (context.hasTag(TinkerTags.Items.RANGED)) {
            float drawSpeed = builder.getStat(ToolStats.DRAW_SPEED);
            ToolStats.DRAW_SPEED.add(builder, drawSpeed * (0.1f * progress / ITEMS_PER_LEVEL));
        }
    }
}
