package com.pashalle.tinkport.modifier;

import com.pashalle.tinkport.event.LegacyTimedEffects;
import net.minecraftforge.event.entity.player.PlayerEvent;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedContext;
import slimeknights.tconstruct.library.modifiers.hook.mining.BreakSpeedModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/** Restores TCon 2 Momentum's escalating break-speed effect. */
public final class LegacyMomentumModifier extends Modifier implements BlockBreakModifierHook, BreakSpeedModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BLOCK_BREAK, ModifierHooks.BREAK_SPEED);
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context) {
        float miningSpeed = tool.getStats().get(ToolStats.MINING_SPEED);
        int duration = miningSpeed > 0.0f
                ? Math.max(1, (int)((10.0f / miningSpeed) * 1.5f * 20.0f))
                : 300;
        LegacyTimedEffects.increase(context.getLiving(), "momentum", duration, 1, 32);
    }

    @Override
    @Deprecated
    public void onBreakSpeed(IToolStackView tool, ModifierEntry modifier, PlayerEvent.BreakSpeed event,
                             net.minecraft.core.Direction sideHit, boolean isEffective, float miningSpeedModifier) {
    }

    @Override
    public float modifyBreakSpeed(IToolStackView tool, ModifierEntry modifier,
                                  BreakSpeedContext context, float speed) {
        int level = LegacyTimedEffects.getLevel(context.player(), "momentum");
        return speed + context.originalSpeed() * (level / 80.0f);
    }
}
