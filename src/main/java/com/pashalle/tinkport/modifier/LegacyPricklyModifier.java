package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.common.TinkerDamageTypes;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** Restores the randomized armor-piercing follow-up hit from Prickly. */
public final class LegacyPricklyModifier extends Modifier
        implements MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.MONSTER_MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        float damage = 0.5f + Math.max(-0.5f, (float)Modifier.RANDOM.nextGaussian() * 0.75f);
        if (damage <= 0.0f) {
            return;
        }

        LivingEntity attacker = context.getAttacker();
        int oldInvulnerability = target.invulnerableTime;
        target.invulnerableTime = 0;
        target.hurt(TinkerDamageTypes.source(target.level().registryAccess(),
                TinkerDamageTypes.PIERCING, attacker, attacker), damage);
        target.invulnerableTime = oldInvulnerability;
    }
}
