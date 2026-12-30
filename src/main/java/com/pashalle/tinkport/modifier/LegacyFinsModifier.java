package com.pashalle.tinkport.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileLaunchModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.TConstruct;

import javax.annotation.Nullable;

/**
 * Restores the 1.12 Fins projectile movement hook.
 *
 * TCon 2 applied ordinary slowdown first, then Fins changed the projectile's
 * post-drag velocity to 0.992 of its pre-drag velocity while in water. TCon 3
 * has no per-projectile movement callback, so the adapter stores the actual
 * water inertia and the event handler applies the equivalent correction after
 * each server-side projectile tick.
 */
public final class LegacyFinsModifier extends Modifier
        implements ProjectileLaunchModifierHook, ProjectileShootModifierHook {
    public static final ResourceLocation WATER_INERTIA =
            TConstruct.getResource("legacy_fins_water_inertia");

    private static float getWaterInertia(ItemStack ammo) {
        if (ammo.getItem() instanceof ModifiableItem) {
            return ToolStack.from(ammo).getStats().get(ToolStats.WATER_INERTIA);
        }
        // Vanilla arrows use AbstractArrow's normal water inertia.
        return 0.6f;
    }

    private static void recordWaterInertia(ModDataNBT persistentData, float inertia) {
        persistentData.putFloat(WATER_INERTIA, inertia);
    }

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_LAUNCH, ModifierHooks.PROJECTILE_THROWN);
    }

    /** Compatibility path for callers using the older no-ammo TCon 3 overload. */
    @Deprecated
    @Override
    public void onProjectileLaunch(IToolStackView tool, ModifierEntry modifier,
                                  LivingEntity shooter, Projectile projectile,
                                  @Nullable AbstractArrow arrow, ModDataNBT persistentData,
                                  boolean primary) {
        recordWaterInertia(persistentData, 0.6f);
    }

    @Override
    public void onProjectileLaunch(IToolStackView tool, ModifierEntry modifier,
                                   LivingEntity shooter, ItemStack ammo, Projectile projectile,
                                   @Nullable AbstractArrow arrow, ModDataNBT persistentData,
                                   boolean primary) {
        recordWaterInertia(persistentData, getWaterInertia(ammo));
    }

    @Override
    public void onProjectileShoot(IToolStackView tool, ModifierEntry modifier,
                                  @Nullable LivingEntity shooter, ItemStack ammo,
                                  Projectile projectile, @Nullable AbstractArrow arrow,
                                  ModDataNBT persistentData, boolean primary) {
        recordWaterInertia(persistentData, getWaterInertia(ammo));
    }
}
