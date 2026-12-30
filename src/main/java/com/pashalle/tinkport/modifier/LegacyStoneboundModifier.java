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

import javax.annotation.Nullable;

/** Restores the original logarithmic TCon 2 Stonebound mining-speed bonus. */
public final class LegacyStoneboundModifier extends Modifier implements BreakSpeedModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BREAK_SPEED);
    }

    private static float bonus(IToolStackView tool) {
        return (float)(Math.log(tool.getDamage() / 72.0d + 1.0d) * 2.0d);
    }

    @Override
    @Deprecated
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                             PlayerEvent.BreakSpeed event, Direction sideHit,
                             boolean isEffective, float miningSpeedModifier) {
        if (isEffective) {
            event.setNewSpeed(event.getNewSpeed() + bonus(tool));
        }
    }

    @Override
    public float modifyBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                                  BreakSpeedContext context, float speed) {
        return context.isEffective() ? speed + bonus(tool) : speed;
    }
}
