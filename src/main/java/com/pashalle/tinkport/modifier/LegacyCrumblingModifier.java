package com.pashalle.tinkport.modifier;

import net.minecraft.core.Direction;
import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedContext;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/** Restores TCon 2 Crumbling's large bonus against blocks needing no tool. */
public final class LegacyCrumblingModifier extends Modifier implements BreakSpeedModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BREAK_SPEED);
    }

    @Override
    @Deprecated
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                             PlayerEvent.BreakSpeed event, Direction sideHit,
                             boolean isEffective, float miningSpeedModifier) {
    }

    @Override
    public float modifyBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                                  BreakSpeedContext context, float speed) {
        if (!context.state().requiresCorrectToolForDrops()) {
            return speed * tool.getStats().get(ToolStats.MINING_SPEED) * 0.5f;
        }
        return speed;
    }
}
