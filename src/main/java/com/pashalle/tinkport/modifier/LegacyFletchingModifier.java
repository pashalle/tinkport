package com.pashalle.tinkport.modifier;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.item.ModifiableArrowItem;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableLauncherItem;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;

/**
 * Restores the TCon 2 fletching accuracy and durability multiplier.
 * Legacy accuracy modifies projectile spread by a speed-dependent additive
 * amount, so it cannot be represented by TCon 3's multiplicative accuracy stat.
 */
public final class LegacyFletchingModifier extends Modifier
        implements ToolStatsModifierHook, ProjectileShootModifierHook {
    private final float legacyAccuracy;
    private final float durabilityMultiplier;

    public LegacyFletchingModifier(float legacyAccuracy, float durabilityMultiplier) {
        this.legacyAccuracy = legacyAccuracy;
        this.durabilityMultiplier = durabilityMultiplier;
    }

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS, ModifierHooks.PROJECTILE_SHOT);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier,
                             ModifierStatsBuilder builder) {
        // Complete legacy arrow combinations receive this multiplier inside the
        // shaft/quiver calculation. Mixed combinations still get the standalone
        // TCon 2 fletching durability modifier.
        if (!LegacyArrowShaftModifier.hasLegacyCapacity(context)) {
            ToolStats.DURABILITY.multiply(builder, durabilityMultiplier);
        }
    }

    /**
     * TCon 2 Arrow used:
     *   inaccuracy -= (1 - 1 / fletchingAccuracy) * projectileSpeed / 2
     * which is an additive increase for every legacy fletching accuracy below 1.
     *
     * TCon 3 has already applied the launcher and ammo's ordinary spread before
     * this hook runs. Add an independent Gaussian spread whose variance makes
     * the combined standard deviation equal to that legacy additive result.
     */
    @Override
    public void onProjectileShoot(IToolStackView tool, ModifierEntry modifier,
                                  @Nullable LivingEntity shooter, ItemStack ammo,
                                  Projectile projectile, @Nullable AbstractArrow arrow,
                                  ModDataNBT persistentData, boolean primary) {
        if (projectile.level().isClientSide || legacyAccuracy >= 1.0f
                || legacyAccuracy <= 0.0f) {
            return;
        }

        double speed = projectile.getDeltaMovement().length();
        float legacyBowPower = shooter == null ? -1.0f
                : LegacyBowStatsModifier.getLegacyLaunchPower(shooter);
        if (legacyBowPower >= 0.0f && tool.getItem() instanceof ModifiableArrowItem) {
            speed = legacyBowPower
                    * ConditionalStatModifierHook.getModifiedStat(tool, shooter, ToolStats.VELOCITY);
        }
        if (speed <= 1.0E-6 || !Double.isFinite(speed)) {
            return;
        }

        float launcherInaccuracy = getLauncherInaccuracy(shooter);
        float projectileInaccuracy = ModifierUtil.getInaccuracy(tool, shooter);
        double legacyExtra = (1.0 / legacyAccuracy - 1.0) * speed / 2.0;
        double targetInaccuracy = launcherInaccuracy + legacyExtra;
        double currentInaccuracy = launcherInaccuracy * projectileInaccuracy;
        double extraVariance = targetInaccuracy * targetInaccuracy
                - currentInaccuracy * currentInaccuracy;
        double extraInaccuracy = Math.sqrt(Math.max(0.0, extraVariance));
        if (extraInaccuracy <= 0.0) {
            return;
        }

        Vec3 direction = projectile.getDeltaMovement().normalize();
        double spread = 0.0075 * extraInaccuracy;
        double x = direction.x + projectile.level().getRandom().nextGaussian() * spread;
        double y = direction.y + projectile.level().getRandom().nextGaussian() * spread;
        double z = direction.z + projectile.level().getRandom().nextGaussian() * spread;
        projectile.setDeltaMovement(x * speed, y * speed, z * speed);
    }

    private static float getLauncherInaccuracy(@Nullable LivingEntity shooter) {
        if (shooter == null) {
            return 1.0f;
        }

        ItemStack used = shooter.getUseItem();
        if (!isModifiableToolOrLauncher(used)) {
            ItemStack mainHand = shooter.getMainHandItem();
            ItemStack offHand = shooter.getOffhandItem();
            if (isModifiableToolOrLauncher(mainHand)) {
                used = mainHand;
            } else if (isModifiableToolOrLauncher(offHand)) {
                used = offHand;
            }
        }

        if (isModifiableToolOrLauncher(used)) {
            return Math.max(0.0f,
                    ModifierUtil.getInaccuracy(ToolStack.from(used), shooter));
        }
        return 1.0f;
    }

    private static boolean isModifiableToolOrLauncher(ItemStack stack) {
        return stack.getItem() instanceof ModifiableItem
                || stack.getItem() instanceof ModifiableLauncherItem;
    }
}