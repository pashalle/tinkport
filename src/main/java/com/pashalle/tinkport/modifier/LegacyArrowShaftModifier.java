package com.pashalle.tinkport.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileShootModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.item.ModifiableArrowItem;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;
import java.util.Map;

/**
 * Restores TCon 2's arrow-shaft durability and bonus-ammo calculation.
 *
 * In 1.12 an Arrow item represented a quiver: its durability was converted to
 * shots at ten durability per arrow. TCon 3 stores arrows as stackable,
 * individual items, so the calculated legacy capacity is kept as a tool stat
 * and the matching Longbow/Shortbow adapters consume one stack item only after that
 * many projectile launches.
 */
public final class LegacyArrowShaftModifier extends Modifier
        implements ToolStatsModifierHook, ProjectileShootModifierHook {
    /** Persistent counter on the inventory arrow stack, in shots used from its current quiver. */
    static final ResourceLocation SPENT_KEY =
            new ResourceLocation("tinkport", "legacy_arrow_ammo_spent");

    private record ShaftStats(float durabilityModifier, int bonusAmmo) {}

    private static final Map<String, ShaftStats> SHAFTS = Map.of(
            "tconstruct:wood", new ShaftStats(1.0f, 0),
            "tconstruct:bone", new ShaftStats(0.9f, 5),
            "tconstruct:blaze", new ShaftStats(0.8f, 3),
            "tconstruct:bamboo", new ShaftStats(1.5f, 20),
            "tconstruct:ice", new ShaftStats(0.95f, 0),
            "tconstruct:end_rod", new ShaftStats(0.7f, 1)
    );

    /** Legacy fletching durability multipliers; accuracy is handled by LegacyFletchingModifier. */
    private static final Map<String, Float> FLETCHING_DURABILITY = Map.of(
            "tconstruct:feather", 1.0f,
            "tconstruct:leaves", 1.5f,
            "tconstruct:skyslime", 1.25f,
            "tconstruct:ichor", 1.25f,
            "tconstruct:enderslime", 1.25f
    );

    private static final int LEGACY_DURABILITY_PER_ARROW = 10;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS, ModifierHooks.PROJECTILE_SHOT);
    }

    /** True when all three arrow parts have exact TCon 2 durability equivalents. */
    static boolean hasLegacyCapacity(IToolContext context) {
        if (!(context.getItem() instanceof ModifiableArrowItem)
                || context.getMaterials().size() != 3) {
            return false;
        }
        String headId = context.getMaterials().get(0).getId().toString();
        String shaftId = context.getMaterials().get(1).getId().toString();
        String fletchingId = context.getMaterials().get(2).getId().toString();
        return LegacyBowStatsModifier.getLegacyHeadDurability(headId) >= 1
                && SHAFTS.containsKey(shaftId)
                && FLETCHING_DURABILITY.containsKey(fletchingId);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier,
                             ModifierStatsBuilder builder) {
        if (!hasLegacyCapacity(context)) {
            return;
        }

        String headId = context.getMaterials().get(0).getId().toString();
        String shaftId = context.getMaterials().get(1).getId().toString();
        String fletchingId = context.getMaterials().get(2).getId().toString();

        int headDurability = LegacyBowStatsModifier.getLegacyHeadDurability(headId);
        ShaftStats shaft = SHAFTS.get(shaftId);
        Float fletchingDurability = FLETCHING_DURABILITY.get(fletchingId);

        // TCon 2 ProjectileNBT order:
        //   head durability
        //   Math.round(durability * fletching modifier)
        //   Math.round(durability * shaft modifier) + bonusAmmo * 10
        int durability = Math.max(1, headDurability);
        durability = Math.round(durability * fletchingDurability);
        durability = Math.round(durability * shaft.durabilityModifier())
                + shaft.bonusAmmo() * LEGACY_DURABILITY_PER_ARROW;
        durability = Math.max(1, durability);

        // TCon 2 ProjectileCore converted durability to ammo by integer division.
        // TCon 3's DURABILITY stat has a minimum of one, so zero-ammo combinations
        // cannot be represented by this adapter and are clamped to one shot.
        int capacity = Math.max(1, durability / LEGACY_DURABILITY_PER_ARROW);
        ToolStats.DURABILITY.add(builder, capacity - builder.getStat(ToolStats.DURABILITY));
    }

    /**
     * The projectile item stack is copied from the inventory quiver. Reset the
     * copied counter before it becomes a recoverable arrow item, so picking up
     * a fired arrow gives a fresh quiver and does not copy the old quiver's use.
     */
    @Override
    public void onProjectileShoot(IToolStackView tool, ModifierEntry modifier,
                                  @Nullable LivingEntity shooter, ItemStack ammo,
                                  Projectile projectile, @Nullable AbstractArrow arrow,
                                  ModDataNBT persistentData, boolean primary) {
        if (!projectile.level().isClientSide && ammo.getItem() instanceof ModifiableArrowItem) {
            ToolStack.from(ammo).getPersistentData().remove(SPENT_KEY);
        }
    }
}