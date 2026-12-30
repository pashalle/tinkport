package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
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
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;

/**
 * Restores TCon 2's progress-scaled Fiery on-hit effect.
 *
 * Every blaze powder contributes one progress. Fire duration is 1 + progress/8
 * seconds and secondary fire damage is progress/15. The modern TCon 3 Fiery
 * modifier has different per-level values and an armor counter effect, so this
 * compatibility modifier uses its own ID.
 */
public final class LegacyFieryModifier extends Modifier implements MeleeHitModifierHook,
        MonsterMeleeHitModifierHook.RedirectAfter, ProjectileHitModifierHook {
    private static final int ITEMS_PER_LEVEL = 25;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT,
                ModifierHooks.MONSTER_MELEE_HIT, ModifierHooks.PROJECTILE_HIT);
    }

    private static int getTotalProgress(ModifierEntry modifier) {
        if (modifier.getNeeded() > 0) {
            return modifier.intEffectiveLevel() * ITEMS_PER_LEVEL + modifier.getAmount(0);
        }
        return modifier.getLevel() * ITEMS_PER_LEVEL;
    }

    private static void applyFire(ModifierEntry modifier, LivingEntity target) {
        int progress = getTotalProgress(modifier);
        if (progress <= 0 || target.level().isClientSide || !target.isAlive()) {
            return;
        }

        target.setSecondsOnFire(1 + progress / 8);
        float fireDamage = progress / 15.0f;
        if (fireDamage > 0) {
            // The legacy code used an attributed fire DamageSource and applied
            // the secondary hit without knockback. The modern on_fire source
            // preserves fire-damage typing; vanilla handles fire immunity.
            target.hurt(target.damageSources().onFire(), fireDamage);
        }
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        if (context.getLivingTarget() != null && damageDealt > 0) {
            applyFire(modifier, context.getLivingTarget());
        }
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile,
                                         EntityHitResult hit, LivingEntity attacker, LivingEntity target) {
        if (target != null) {
            applyFire(modifier, target);
        }
        return false;
    }
}
