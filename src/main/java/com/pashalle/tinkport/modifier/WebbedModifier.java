package com.pashalle.tinkport.modifier;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MonsterMeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import javax.annotation.Nullable;

/**
 * Port of Tinkers' Construct 2 ModWebbed.
 *
 * The old modifier applied Slowness II for 20 ticks per modifier level on hit.
 * It had a maximum level of 3 and was a free modifier. The recipe and level cap
 * are data-driven; this class preserves the old hit timing on the TCon 3 hooks.
 */
public final class WebbedModifier extends Modifier
        implements MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter, ProjectileHitModifierHook {

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this,
                ModifierHooks.MELEE_HIT,
                ModifierHooks.MONSTER_MELEE_HIT,
                ModifierHooks.PROJECTILE_HIT);
    }

    private static void apply(ModifierEntry modifier, LivingEntity target, @Nullable net.minecraft.world.entity.Entity cause) {
        if (target.isAlive()) {
            int duration = modifier.getLevel() * 20;
            target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, duration, 1), cause);
        }
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        if (target != null) {
            apply(modifier, target, context.getAttacker());
        }
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile,
                                         EntityHitResult hit, @Nullable LivingEntity attacker,
                                         @Nullable LivingEntity target, boolean notBlocked) {
        if (notBlocked && target != null) {
            apply(modifier, target, projectile.getEffectSource());
        }
        return false;
    }
}
