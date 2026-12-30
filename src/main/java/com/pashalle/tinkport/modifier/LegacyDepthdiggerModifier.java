package com.pashalle.tinkport.modifier;

import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedContext;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores the old Depthdigger speed bonus below Y=72. */
public final class LegacyDepthdiggerModifier extends Modifier implements BreakSpeedModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BREAK_SPEED);
    }

    @Override
    @Deprecated
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier, PlayerEvent.BreakSpeed event,
                             net.minecraft.core.Direction sideHit, boolean isEffective, float miningSpeedModifier) {
    }

    @Override
    public float modifyBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                                  BreakSpeedContext context, float speed) {
        if (context.pos() == null) {
            return speed;
        }
        int y = 72 - context.pos().getY();
        return y > 0 ? speed + (float)y / 30.0f : speed;
    }
}
