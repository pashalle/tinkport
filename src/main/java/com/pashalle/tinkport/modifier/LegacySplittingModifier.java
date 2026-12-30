package com.pashalle.tinkport.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.entity.ModifiableArrow;

import javax.annotation.Nullable;

/**
 * Restores the 1.12 shaft-level 50% split chance without changing launcher
 * ammo count or durability. The duplicated arrow is marked before firing so
 * it cannot recursively create further arrows.
 */
public final class LegacySplittingModifier extends Modifier implements ProjectileShootModifierHook {
    private static final ResourceLocation SPLIT_COPY =
            TConstruct.getResource("legacy_splitting_copy");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_SHOT);
    }

    @Override
    public void onProjectileShoot(IToolStackView tool, ModifierEntry modifier,
                                  @Nullable LivingEntity shooter, ItemStack ammo,
                                  Projectile projectile, @Nullable AbstractArrow arrow,
                                  ModDataNBT persistentData, boolean primary) {
        if (!primary || shooter == null || !(projectile instanceof ModifiableArrow)
                || persistentData.getBoolean(SPLIT_COPY)
                || Modifier.RANDOM.nextFloat() >= 0.5f) {
            return;
        }

        ModifiableArrow extra = new ModifiableArrow(shooter.level(), shooter);
        extra.onCreate(ammo.copyWithCount(1), shooter);
        extra.setPos(projectile.getX(), projectile.getY(), projectile.getZ());
        PersistentDataCapability.getOrWarn(extra).putBoolean(SPLIT_COPY, true);

        Vec3 velocity = projectile.getDeltaMovement();
        double speed = velocity.length();
        float statVelocity = 1.0f;
        if (ammo.getItem() instanceof ModifiableItem) {
            statVelocity = ConditionalStatModifierHook.getModifiedStat(ToolStack.from(ammo), shooter, ToolStats.VELOCITY);
        }
        if (statVelocity > 0.0f && Float.isFinite(statVelocity)) {
            speed /= statVelocity;
        }
        if (speed <= 0.0d || !Double.isFinite(speed)) {
            return;
        }

        extra.shoot(velocity.x, velocity.y, velocity.z, (float)speed, 3.0f);
        shooter.level().addFreshEntity(extra);
    }
}
