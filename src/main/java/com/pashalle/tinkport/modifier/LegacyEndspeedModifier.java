package com.pashalle.tinkport.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.TConstruct;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;

/** Restores the legacy Endspeed shaft's launch impulse, zero gravity, and drag compensation. */
public final class LegacyEndspeedModifier extends Modifier implements ProjectileShootModifierHook {
    public static final ResourceLocation FLAG = TConstruct.getResource("legacy_endspeed");
    public static final ResourceLocation WATER_INERTIA = TConstruct.getResource("legacy_projectile_water_inertia");

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_SHOT);
    }

    private static float waterInertia(ItemStack ammo) {
        if (ammo.getItem() instanceof ModifiableItem) {
            return ToolStack.from(ammo).getStats().get(ToolStats.WATER_INERTIA);
        }
        return 0.6f;
    }

    @Override
    public void onProjectileShoot(IToolStackView tool, ModifierEntry modifier,
                                  @Nullable LivingEntity shooter, ItemStack ammo, Projectile projectile,
                                  @Nullable AbstractArrow arrow, ModDataNBT persistentData, boolean primary) {
        projectile.setDeltaMovement(projectile.getDeltaMovement().scale(0.1d));
        projectile.setNoGravity(true);
        persistentData.putBoolean(FLAG, true);
        persistentData.putFloat(WATER_INERTIA, waterInertia(ammo));
    }
}
