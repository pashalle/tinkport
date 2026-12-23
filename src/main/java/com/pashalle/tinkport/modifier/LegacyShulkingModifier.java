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
 * Port of Tinkers' Construct 2 ModShulking.
 *
 * The legacy modifier stored incremental progress from popped chorus fruit.
 * Every 50 fruit completed its single level and consumed one modifier slot.
 * The old duration formula was currentProgress / 2 + 10 ticks, with
 * Levitation I (amplifier 0). TCon 3's IncrementalModifierRecipe preserves
 * that progress in ModifierEntry#getAmount.
 */
public final class LegacyShulkingModifier extends Modifier
        implements MeleeHitModifierHook, MonsterMeleeHitModifierHook.RedirectAfter, ProjectileHitModifierHook {

    private static final int AMOUNT_PER_LEVEL = 50;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this,
                ModifierHooks.MELEE_HIT,
                ModifierHooks.MONSTER_MELEE_HIT,
                ModifierHooks.PROJECTILE_HIT);
    }

    private static void apply(ModifierEntry modifier, LivingEntity target) {
        if (!target.isAlive()) {
            return;
        }

        // A completed entry is no longer incremental, so use the original
        // 50-item threshold as the fallback. Partial entries expose their
        // exact current amount.
        int progress = modifier.getAmount(AMOUNT_PER_LEVEL);
        int duration = progress / 2 + 10;
        target.addEffect(new MobEffectInstance(MobEffects.LEVITATION, duration, 0));
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier,
                              ToolAttackContext context, float damageDealt) {
        LivingEntity target = context.getLivingTarget();
        if (target != null) {
            apply(modifier, target);
        }
    }

    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile,
                                         EntityHitResult hit, @Nullable LivingEntity attacker,
                                         @Nullable LivingEntity target, boolean notBlocked) {
        if (notBlocked && target != null) {
            apply(modifier, target);
        }
        return false;
    }
}
