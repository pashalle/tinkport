package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.common.TinkerDamageTypes;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.mining.BlockBreakModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.context.ToolHarvestContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores the rare 0.1 self-damage from the unused legacy Splinters trait. */
public final class LegacySplintersModifier extends Modifier implements BlockBreakModifierHook,
        MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.BLOCK_BREAK,
                ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT);
    }

    @Override
    public void afterBlockBreak(IToolStackView tool, ModifierEntry modifier, ToolHarvestContext context) {
        splinter(context.getLiving());
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        splinter(context.getAttacker());
    }

    @Override
    public void failedMeleeHit(IToolStackView tool, ModifierEntry modifier,
                               ToolAttackContext context, float damageAttempted) {
        splinter(context.getAttacker());
    }

    private static void splinter(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide || !holder.isAlive()
                || Modifier.RANDOM.nextInt(150) != 0) {
            return;
        }
        int oldInvulnerability = holder.invulnerableTime;
        holder.invulnerableTime = 0;
        holder.hurt(TinkerDamageTypes.source(holder.level().registryAccess(),
                TinkerDamageTypes.PIERCING, holder, holder), 0.1f);
        holder.invulnerableTime = oldInvulnerability;
    }
}
