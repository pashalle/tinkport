package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

/** Restores the legacy 50% chance for a shaft trait to break on block impact. */
public final class LegacyBreakableModifier extends Modifier implements ProjectileHitModifierHook {
    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT);
    }

    @Override
    public boolean onProjectileHitsBlock(ModifierNBT modifiers, ModDataNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile,
                                         BlockHitResult hit, net.minecraft.world.entity.LivingEntity owner) {
        if (Modifier.RANDOM.nextFloat() < 0.5f) {
            projectile.discard();
            return true;
        }
        return false;
    }
}
